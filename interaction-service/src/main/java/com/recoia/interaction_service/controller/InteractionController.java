package com.recoia.interaction_service.controller;

import com.recoia.interaction_service.model.Interaction;
import com.recoia.interaction_service.repository.InteractionRepository;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/interactions")
public class InteractionController {

    private final InteractionRepository repo;

    public InteractionController(InteractionRepository repo) { this.repo = repo; }

    @PostMapping
    public Interaction add(@RequestBody Interaction i) {
        i.setId(null);
        return repo.save(i);
    }

    @GetMapping("/stats")
public java.util.Map<String, Object> stats() {
    java.util.Map<String, Object> m = new java.util.LinkedHashMap<>();
    m.put("topViews", top("VIEW"));
    m.put("topFavorites", top("FAVORITE"));
    m.put("feedbackYes", repo.countByType("FEEDBACK_YES"));
    m.put("feedbackNo", repo.countByType("FEEDBACK_NO"));
    m.put("totalInteractions", repo.count());
    return m;
}

private List<java.util.Map<String, Object>> top(String type) {
    return repo.topBooksByType(type).stream().limit(5)
        .map(row -> java.util.Map.<String, Object>of("bookId", row[0], "count", row[1]))
        .toList();
}

    @GetMapping("/user/{userId}")
    public List<Interaction> byUser(@PathVariable Long userId,
                                    @RequestParam(required = false) String type) {
        return type == null ? repo.findByUserId(userId)
                            : repo.findByUserIdAndType(userId, type);
    }

    @GetMapping("/book/{bookId}")
    public List<Interaction> byBook(@PathVariable Long bookId) {
        return repo.findByBookId(bookId);
    }

    @DeleteMapping("/{id}")
    public void delete(@PathVariable Long id) { repo.deleteById(id); }

    
}