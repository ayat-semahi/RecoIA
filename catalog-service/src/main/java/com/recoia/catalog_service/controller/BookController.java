package com.recoia.catalog_service.controller;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.recoia.catalog_service.model.Book;
import com.recoia.catalog_service.repository.BookRepository;

@RestController
@RequestMapping("/api/books")
public class BookController {

    private final BookRepository repo;

    public BookController(BookRepository repo) { this.repo = repo; }

    @GetMapping
    public List<Book> all(@RequestParam(required = false) String q) {
        if (q != null && !q.isBlank()) {
            return repo.findByTitreContainingIgnoreCaseOrAuteurContainingIgnoreCase(q, q);
        }
        return repo.findAll();
    }

    @GetMapping("/{id}")
    public ResponseEntity<Book> one(@PathVariable Long id) {
        return repo.findById(id).map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    public Book create(@RequestBody Book book) {
        book.setId(null);
        return repo.save(book);
    }

    @PutMapping("/{id}")
    public ResponseEntity<Book> update(@PathVariable Long id, @RequestBody Book book) {
        return repo.findById(id).map(existing -> {
            existing.setTitre(book.getTitre());
            existing.setAuteur(book.getAuteur());
            existing.setGenre(book.getGenre());
            existing.setDescription(book.getDescription());
            existing.setImageUrl(book.getImageUrl());
            return ResponseEntity.ok(repo.save(existing));
        }).orElse(ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        if (!repo.existsById(id)) return ResponseEntity.notFound().build();
        repo.deleteById(id);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/import")
public ResponseEntity<String> importCsv(@RequestParam("file") org.springframework.web.multipart.MultipartFile file) throws Exception {
    int count = 0;
    try (var reader = new java.io.BufferedReader(
            new java.io.InputStreamReader(file.getInputStream(), java.nio.charset.StandardCharsets.UTF_8))) {
        String line = reader.readLine();               // ignore l'en-tête
        while ((line = reader.readLine()) != null) {
            String[] p = line.split(",", 5);
            if (p.length < 5) continue;
            Book b = new Book();
            b.setTitre(p[0].trim());
            b.setAuteur(p[1].trim());
            b.setGenre(p[2].trim());
            b.setDescription(p[3].trim());
            b.setImageUrl(p[4].trim());
            repo.save(b);
            count++;
        }
    }
    return ResponseEntity.ok(count + " livres importés");
}
}