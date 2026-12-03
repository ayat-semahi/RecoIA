package com.recoia.reco_service.service;

import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

import com.recoia.reco_service.dto.BookDto;

@Service
public class EmbeddingService {

    private final String url;
    private final String modele;
    private final String cle;

    private final RestClient http = RestClient.create();

    // cache : texte du livre -> vecteur (évite de rappeler l'API à chaque requête)
    private final Map<String, double[]> cache = new ConcurrentHashMap<>();

    public EmbeddingService(@Value("${ia.api.url}") String url,
                            @Value("${ia.api.model}") String modele,
                            @Value("${ia.api.key:}") String cle) {
        this.url = url;
        this.modele = modele;
        this.cle = cle;
    }

    private String texte(BookDto b) {
        return "Titre : " + b.titre() + ". Genre : " + b.genre()
                + ". Description : " + b.description();
    }

    /** Renvoie bookId -> vecteur. Vide si la clé est absente ou si l'API échoue. */
    public Map<Long, double[]> embedBooks(BookDto[] books) {
        if (cle == null || cle.isBlank()) {
            System.out.println(">>> IA désactivée : variable IA_API_KEY absente");
            return Map.of();
        }

        List<BookDto> manquants = Arrays.stream(books)
                .filter(b -> !cache.containsKey(texte(b))).toList();

        if (!manquants.isEmpty()) {
            try {
                // un seul appel pour tous les livres manquants
                Map<?, ?> reponse = http.post().uri(url)
                        .header("Authorization", "Bearer " + cle)
                        .contentType(MediaType.APPLICATION_JSON)
                        .body(Map.of("model", modele,
                                     "input", manquants.stream().map(this::texte).toList()))
                        .retrieve().body(Map.class);

                List<?> data = (List<?>) reponse.get("data");
                for (int i = 0; i < manquants.size(); i++) {
                    List<?> v = (List<?>) ((Map<?, ?>) data.get(i)).get("embedding");
                    double[] tab = new double[v.size()];
                    for (int k = 0; k < tab.length; k++) tab[k] = ((Number) v.get(k)).doubleValue();
                    cache.put(texte(manquants.get(i)), tab);
                }
            } catch (Exception e) {
                System.out.println(">>> IA indisponible (API) : " + e.getMessage());
            }
        }

        Map<Long, double[]> resultat = new HashMap<>();
        for (BookDto b : books) {
            double[] v = cache.get(texte(b));
            if (v != null) resultat.put(b.id(), v);
        }
        return resultat;
    }

    /** Similarité cosinus entre deux vecteurs. */
    public static double similarite(double[] a, double[] b) {
        double produit = 0, na = 0, nb = 0;
        for (int i = 0; i < a.length; i++) {
            produit += a[i] * b[i];
            na += a[i] * a[i];
            nb += b[i] * b[i];
        }
        if (na == 0 || nb == 0) return 0;
        return produit / (Math.sqrt(na) * Math.sqrt(nb));
    }
}