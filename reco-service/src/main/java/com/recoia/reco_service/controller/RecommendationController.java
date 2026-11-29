package com.recoia.reco_service.controller;

import com.recoia.reco_service.dto.Recommendation;
import com.recoia.reco_service.service.RecommendationService;
import org.springframework.web.bind.annotation.*;

import java.util.*;

@RestController
@RequestMapping("/api/recommendations")
public class RecommendationController {

    private final RecommendationService service;

    public RecommendationController(RecommendationService service) { this.service = service; }

    @GetMapping("/{userId}")
    public List<Recommendation> get(@PathVariable Long userId,
                                    @RequestParam(required = false) List<String> interets,
                                    @RequestParam(defaultValue = "10") int limit) {
        return service.recommend(userId, interets == null ? Set.of() : new HashSet<>(interets), limit);
    }
}