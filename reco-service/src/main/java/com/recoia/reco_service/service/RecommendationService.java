package com.recoia.reco_service.service;

import com.recoia.grpc.BooksReply;
import com.recoia.grpc.BooksRequest;
import com.recoia.grpc.CatalogGrpcGrpc;
import com.recoia.reco_service.dto.*;
import io.grpc.ManagedChannel;
import io.grpc.ManagedChannelBuilder;
import java.util.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

@Service
public class RecommendationService {

    private static final int NB_VOISINS = 10;
    private static final double POIDS_IA = 6.0;

    private final RestClient interactions = RestClient.create("http://localhost:8083");

    private final EmbeddingService embeddings;

    public RecommendationService(EmbeddingService embeddings) {
        this.embeddings = embeddings;
    }

    // ---------- Livres via gRPC ----------
    private List<BookDto> fetchBooks() {
        ManagedChannel ch = ManagedChannelBuilder
                .forAddress("localhost", 9090).usePlaintext().build();
        try {
            BooksReply reply = CatalogGrpcGrpc.newBlockingStub(ch)
                    .getBooks(BooksRequest.newBuilder().build());
            return reply.getBooksList().stream()
                    .map(b -> new BookDto(b.getId(), b.getTitre(), b.getAuteur(),
                            b.getGenre(), b.getDescription(), b.getImageUrl()))
                    .toList();
        } finally {
            ch.shutdown();
        }
    }

    // ---------- Poids d'une interaction ----------
    private double poids(InteractionDto i) {
        return switch (i.type()) {
            case "RATING" -> (i.rating() == null ? 0.0 : i.rating() - 3.0);
            case "FAVORITE" -> 2.0;
            case "FEEDBACK_YES" -> 1.0;
            case "FEEDBACK_NO" -> -2.0;
            default -> 0.2;
        };
    }

    // ---------- Similarité cosinus entre deux profils (Map) ----------
    private double cosinus(Map<Long, Double> a, Map<Long, Double> b) {
        double produit = 0, normeA = 0, normeB = 0;
        for (Map.Entry<Long, Double> e : a.entrySet()) {
            normeA += e.getValue() * e.getValue();
            Double autre = b.get(e.getKey());
            if (autre != null) produit += e.getValue() * autre;
        }
        for (double v : b.values()) normeB += v * v;
        if (normeA == 0 || normeB == 0) return 0;
        return produit / (Math.sqrt(normeA) * Math.sqrt(normeB));
    }

    // ---------- Filtrage collaboratif (user-based) ----------
    private Map<Long, Double> collaboratif(Long userId, InteractionDto[] toutes) {
        Map<Long, Map<Long, Double>> profils = new HashMap<>();
        for (InteractionDto i : toutes) {
            if ("RECOMMENDED".equals(i.type())) continue;
            profils.computeIfAbsent(i.userId(), k -> new HashMap<>())
                   .merge(i.bookId(), poids(i), Double::sum);
        }

        Map<Long, Double> scores = new HashMap<>();
        Map<Long, Double> moi = profils.get(userId);
        if (moi == null || moi.isEmpty()) return scores;

        List<Map.Entry<Long, Double>> voisins = new ArrayList<>();
        for (Map.Entry<Long, Map<Long, Double>> e : profils.entrySet()) {
            if (e.getKey().equals(userId)) continue;
            double s = cosinus(moi, e.getValue());
            if (s > 0) voisins.add(Map.entry(e.getKey(), s));
        }
        voisins.sort((x, y) -> Double.compare(y.getValue(), x.getValue()));
        List<Map.Entry<Long, Double>> proches = voisins.stream().limit(NB_VOISINS).toList();

        System.out.println(">>> Filtrage collaboratif : " + proches.size()
                + " voisins proches pour l'étudiant " + userId);

        for (Map.Entry<Long, Double> v : proches) {
            for (Map.Entry<Long, Double> item : profils.get(v.getKey()).entrySet()) {
                scores.merge(item.getKey(), v.getValue() * item.getValue(), Double::sum);
            }
        }
        return scores;
    }

    // ---------- Modèle d'IA : embeddings ----------
    private Map<Long, Double> scoreIA(InteractionDto[] history, BookDto[] books) {
        Map<Long, Double> scores = new HashMap<>();
        Map<Long, double[]> vecteurs = embeddings.embedBooks(books);
        if (vecteurs.isEmpty()) return scores;           // IA indisponible : on l'ignore

        int dim = vecteurs.values().iterator().next().length;
        double[] profil = new double[dim];
        boolean vide = true;

        // profil de l'étudiant = somme pondérée des vecteurs des livres avec lesquels il a interagi
        for (InteractionDto i : history) {
            if ("RECOMMENDED".equals(i.type())) continue;
            double[] v = vecteurs.get(i.bookId());
            double w = poids(i);
            if (v == null || w == 0) continue;
            for (int k = 0; k < dim; k++) profil[k] += w * v[k];
            vide = false;
        }
        if (vide) return scores;                          // pas d'historique : pas de profil

        for (BookDto b : books) {
            double[] v = vecteurs.get(b.id());
            if (v != null) scores.put(b.id(), EmbeddingService.similarite(profil, v));
        }
        System.out.println(">>> IA : " + vecteurs.size() + " livres vectorisés (API d'embeddings)");
        return scores;
    }

    // ---------- Recommandations ----------
    public List<Recommendation> recommend(Long userId, Set<String> interets, int limit) {

        if (userId == null || userId <= 0) return List.of();

        BookDto[] books = fetchBooks().toArray(new BookDto[0]);
        if (books.length == 0) return List.of();

        InteractionDto[] history = interactions.get()
                .uri("/api/interactions/user/{id}", userId)
                .retrieve().body(InteractionDto[].class);
        if (history == null) history = new InteractionDto[0];

        InteractionDto[] toutes = interactions.get()
                .uri("/api/interactions/all")
                .retrieve().body(InteractionDto[].class);
        if (toutes == null) toutes = new InteractionDto[0];

        Set<Long> dejaReco = new HashSet<>();
        for (InteractionDto i : history) {
            if ("RECOMMENDED".equals(i.type())) dejaReco.add(i.bookId());
        }

        // Partie 1 : filtrage par contenu (genres)
        Set<Long> seen = new HashSet<>();
        Set<Long> rejected = new HashSet<>();
        Set<Long> acceptes = new HashSet<>();
        Map<String, Double> genreWeight = new HashMap<>();

        for (InteractionDto i : history) {
            if ("RECOMMENDED".equals(i.type())) continue;
            seen.add(i.bookId());
            if ("FEEDBACK_NO".equals(i.type())) rejected.add(i.bookId());
            if ("FEEDBACK_YES".equals(i.type())) acceptes.add(i.bookId());
            for (BookDto b : books) {
                if (!b.id().equals(i.bookId()) || b.genre() == null) continue;
                genreWeight.merge(b.genre().toLowerCase(), poids(i), Double::sum);
            }
        }

        // Partie 2 : filtrage collaboratif (autres étudiants)
        Map<Long, Double> collab = collaboratif(userId, toutes);

        // Partie 3 : modèle d'IA (embeddings)
        Map<Long, Double> ia = scoreIA(history, books);

        // Score hybride = contenu + collaboratif + IA
        List<Recommendation> result = new ArrayList<>();
        for (BookDto b : books) {
            if (rejected.contains(b.id())) continue;
            if (seen.contains(b.id()) && !acceptes.contains(b.id())) continue;

            String g = b.genre() == null ? "" : b.genre().toLowerCase();
            double score = genreWeight.getOrDefault(g, 0.0);
            if (interets != null && interets.stream().anyMatch(x -> x.equalsIgnoreCase(g))) {
                score += 3;
            }
            score += collab.getOrDefault(b.id(), 0.0);
            score += POIDS_IA * ia.getOrDefault(b.id(), 0.0);

            result.add(new Recommendation(b, Math.round(score * 100) / 100.0));
        }

        result.sort((a, b) -> Double.compare(b.score(), a.score()));
        List<Recommendation> top = result.stream().limit(limit).toList();

        // Enregistre les livres recommandés pour le dashboard (une fois par étudiant)
        for (Recommendation r : top) {
            if (dejaReco.contains(r.book().id())) continue;
            interactions.post()
                    .uri("/api/interactions")
                    .contentType(org.springframework.http.MediaType.APPLICATION_JSON)
                    .body(Map.of("userId", userId, "bookId", r.book().id(), "type", "RECOMMENDED"))
                    .retrieve()
                    .toBodilessEntity();
        }

        return top;
    }
}