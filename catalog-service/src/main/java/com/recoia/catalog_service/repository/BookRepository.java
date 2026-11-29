package com.recoia.catalog_service.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.recoia.catalog_service.model.Book;

public interface BookRepository extends JpaRepository<Book, Long> {
    List<Book> findByTitreContainingIgnoreCaseOrAuteurContainingIgnoreCase(String titre, String auteur);
}