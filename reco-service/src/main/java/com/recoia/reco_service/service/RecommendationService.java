
package com.recoia.reco_service.service;

import com.recoia.reco_service.dto.*;
import com.recoia.grpc.BooksReply;
import com.recoia.grpc.BooksRequest;
import com.recoia.grpc.CatalogGrpcGrpc;

import io.grpc.ManagedChannel;
import io.grpc.ManagedChannelBuilder;

import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

import java.util.*;

@Service
public class RecommendationService {

    // REST client for the interaction service
    private final RestClient interactions =
            RestClient.create("http://localhost:8083");

    // Retrieve books from catalog-service using gRPC
    private List<BookDto> fetchBooks() {

        ManagedChannel ch = ManagedChannelBuilder
                .forAddress("localhost", 9090)
                .usePlaintext()
                .build();

        try {
            BooksReply reply = CatalogGrpcGrpc
                    .newBlockingStub(ch)
                    .getBooks(BooksRequest.newBuilder().build());

            return reply.getBooksList().stream()
                    .map(b -> new BookDto(
                            b.getId(),
                            b.getTitre(),
                            b.getAuteur(),
                            b.getGenre(),
                            b.getDescription(),
                            b.getImageUrl()
                    ))
                    .toList();

        } finally {
            ch.shutdown();
        }
    }

    public List<Recommendation> recommend(
            Long userId,
            Set<String> interets,
            int limit) {

        // Get books through gRPC
        BookDto[] books = fetchBooks().toArray(new BookDto[0]);

        // Get user interaction history through REST
        InteractionDto[] history = interactions.get()
                .uri("/api/interactions/user/{id}", userId)
                .retrieve()
                .body(InteractionDto[].class);

        if (history == null) {
            history = new InteractionDto[0];
        }

        if (books.length == 0) {
            return List.of();
        }

        Set<Long> seen = new HashSet<>();
        Map<String, Double> genreWeight = new HashMap<>();
        Set<Long> rejected = new HashSet<>();

        for (InteractionDto i : history) {
            seen.add(i.bookId());

            for (BookDto b : books) {
                if (!b.id().equals(i.bookId()) || b.genre() == null) {
                    continue;
                }

                double w = switch (i.type()) {
                    case "RATING" ->
                            (i.rating() == null ? 3 : i.rating()) - 3;
                    case "FAVORITE" -> 2;
                    case "FEEDBACK_YES" -> 1;
                    case "FEEDBACK_NO" -> {
                        rejected.add(i.bookId());
                        yield -2;
                    }
                    default -> 0.2;
                };

                genreWeight.merge(
                        b.genre().toLowerCase(),
                        w,
                        Double::sum
                );
            }
        }

        List<Recommendation> result = new ArrayList<>();

        for (BookDto b : books) {
            if (seen.contains(b.id()) || rejected.contains(b.id())) {
                continue;
            }

            String g = b.genre() == null
                    ? ""
                    : b.genre().toLowerCase();

            double score = genreWeight.getOrDefault(g, 0.0);

            if (interets != null &&
                    interets.stream().anyMatch(x -> x.equalsIgnoreCase(g))) {
                score += 3;
            }

            result.add(new Recommendation(b, score));
        }

        result.sort((a, b) ->
                Double.compare(b.score(), a.score()));

        return result.stream()
                .limit(limit)
                .toList();
    }
}
