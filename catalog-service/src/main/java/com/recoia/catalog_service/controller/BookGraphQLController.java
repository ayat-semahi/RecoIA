package com.recoia.catalog_service.controller;

import com.recoia.catalog_service.model.Book;
import com.recoia.catalog_service.repository.BookRepository;
import org.springframework.graphql.data.method.annotation.Argument;
import org.springframework.graphql.data.method.annotation.QueryMapping;
import org.springframework.stereotype.Controller;

import java.util.List;

@Controller
public class BookGraphQLController {

    private final BookRepository repo;

    public BookGraphQLController(BookRepository repo) { this.repo = repo; }

    @QueryMapping
    public List<Book> books(@Argument String genre, @Argument String q) {
        return repo.findAll().stream()
            .filter(b -> genre == null || genre.isBlank() || genre.equalsIgnoreCase(b.getGenre()))
            .filter(b -> q == null || q.isBlank()
                || (b.getTitre() != null && b.getTitre().toLowerCase().contains(q.toLowerCase()))
                || (b.getAuteur() != null && b.getAuteur().toLowerCase().contains(q.toLowerCase())))
            .toList();
    }

    @QueryMapping
    public Book book(@Argument Long id) {
        return repo.findById(id).orElse(null);
    }
}