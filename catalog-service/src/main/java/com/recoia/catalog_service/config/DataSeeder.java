package com.recoia.catalog_service.config;

import com.recoia.catalog_service.model.Book;
import com.recoia.catalog_service.repository.BookRepository;
import net.datafaker.Faker;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class DataSeeder implements CommandLineRunner {

    private final BookRepository repo;

    public DataSeeder(BookRepository repo) { this.repo = repo; }

    @Override
    public void run(String... args) {
        if (repo.count() > 10) return;   // ne regénère pas si déjà rempli

        Faker faker = new Faker();
        List<String> genres = List.of("roman", "science-fiction", "histoire",
                "policier", "fantasy", "biographie", "poésie", "aventure");

        for (int i = 1; i <= 50; i++) {
            Book b = new Book();
            String genre = genres.get(i % genres.size());
            b.setTitre(faker.book().title());
            b.setAuteur(faker.book().author());
            b.setGenre(genre);
            b.setDescription(faker.lorem().paragraph(3));
            b.setImageUrl("https://picsum.photos/seed/livre" + i + "/200/300");
            repo.save(b);
        }
    }
}