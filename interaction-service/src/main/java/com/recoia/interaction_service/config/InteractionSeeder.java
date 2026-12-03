package com.recoia.interaction_service.config;

import com.recoia.interaction_service.model.Interaction;
import com.recoia.interaction_service.repository.InteractionRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.Random;

@Component
public class InteractionSeeder implements CommandLineRunner {

    private final InteractionRepository repo;

    public InteractionSeeder(InteractionRepository repo) { this.repo = repo; }

    @Override
    public void run(String... args) {
        if (repo.count() > 20) return;
        seed();
    }

    public void seed() {
        Random r = new Random();
        String[] types = {"VIEW", "VIEW", "RATING", "RATING", "FAVORITE", "FEEDBACK_YES", "FEEDBACK_NO", "RECOMMENDED"};

        for (long userId = 3; userId <= 32; userId++) {
            int nb = 8 + r.nextInt(8);   // 8 à 15 interactions par étudiant
            for (int k = 0; k < nb; k++) {
                Interaction i = new Interaction();
                i.setUserId(userId);
                i.setBookId(1L + r.nextInt(54));
                i.setType(types[r.nextInt(types.length)]);
                if (i.getType().equals("RATING")) i.setRating(1 + r.nextInt(5));
                i.setCreatedAt(LocalDateTime.now().minusDays(r.nextInt(30)));
                repo.save(i);
            }
        }
    }
}