package com.exploreeasy.controller;
import com.exploreeasy.model.Destination;
import com.exploreeasy.service.RecommendationService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/recommendations")
@RequiredArgsConstructor
public class RecommendationController {

    private final RecommendationService recommendationService;

    // GET /api/recommendations — personalised for logged-in user
    @GetMapping
    public ResponseEntity<List<Destination>> getRecommendations(
            @AuthenticationPrincipal UserDetails userDetails) {
        return ResponseEntity.ok(
                recommendationService.getRecommendations(userDetails.getUsername()));
    }

    // GET /api/recommendations/trending — public trending list
    @GetMapping("/trending")
    public ResponseEntity<List<Destination>> getTrending() {
        return ResponseEntity.ok(recommendationService.getTrending());
    }

    // GET /api/recommendations/budget?range=LOW|MEDIUM|HIGH
    @GetMapping("/budget")
    public ResponseEntity<List<Destination>> getByBudget(
            @RequestParam(defaultValue = "MEDIUM") String range) {
        return ResponseEntity.ok(recommendationService.getByBudget(range));
    }
}
