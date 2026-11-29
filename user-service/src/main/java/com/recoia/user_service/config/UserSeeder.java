package com.recoia.user_service.config;

import com.recoia.user_service.model.User;
import com.recoia.user_service.repository.UserRepository;
import net.datafaker.Faker;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.util.*;

@Component
public class UserSeeder implements CommandLineRunner {

    private final UserRepository repo;
    private final PasswordEncoder encoder;

    public UserSeeder(UserRepository repo, PasswordEncoder encoder) {
        this.repo = repo;
        this.encoder = encoder;
    }

    @Override
    public void run(String... args) {
        if (repo.count() > 10) return;

        Faker faker = new Faker();
        Random random = new Random();
        List<String> genres = List.of("roman", "science-fiction", "histoire",
                "policier", "fantasy", "biographie", "poésie", "aventure");

        // Un administrateur
        if (!repo.existsByEmail("admin@recoia.com")) {
            User admin = new User();
            admin.setNom("Administrateur");
            admin.setEmail("admin@recoia.com");
            admin.setPassword(encoder.encode("admin123"));
            admin.setRole("ADMIN");
            repo.save(admin);
        }

        // 30 étudiants
        for (int i = 1; i <= 30; i++) {
            User u = new User();
            u.setNom(faker.name().fullName());
            u.setEmail("etudiant" + i + "@univ.dz");
            u.setPassword(encoder.encode("1234"));
            u.setRole("STUDENT");
            Set<String> interets = new HashSet<>();
            while (interets.size() < 3) {
                interets.add(genres.get(random.nextInt(genres.size())));
            }
            u.setInterets(interets);
            repo.save(u);
        }
    }
}