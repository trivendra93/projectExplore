package com.exploreeasy.controller;
import com.exploreeasy.model.Review;
import com.exploreeasy.service.ReviewService;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/reviews")
@RequiredArgsConstructor
public class ReviewController {

    private final ReviewService reviewService;

    // POST /api/reviews — add review
    @PostMapping
    public ResponseEntity<Review> addReview(
            @AuthenticationPrincipal UserDetails userDetails,
            @RequestBody ReviewRequest req) {
        Review review = reviewService.addReview(
                userDetails.getUsername(),
                req.getDestinationId(),
                req.getRating(),
                req.getTitle(),
                req.getComment());
        return ResponseEntity.ok(review);
    }

    // GET /api/reviews/destination/{id} — all reviews for a destination
    @GetMapping("/destination/{id}")
    public ResponseEntity<List<Review>> getByDestination(@PathVariable Long id) {
        return ResponseEntity.ok(reviewService.getReviewsByDestination(id));
    }

    // GET /api/reviews/my — logged-in user's reviews
    @GetMapping("/my")
    public ResponseEntity<List<Review>> getMyReviews(
            @AuthenticationPrincipal UserDetails userDetails) {
        return ResponseEntity.ok(reviewService.getReviewsByUser(userDetails.getUsername()));
    }

    // DELETE /api/reviews/{id}
    @DeleteMapping("/{id}")
    public ResponseEntity<Map<String, String>> deleteReview(
            @PathVariable Long id,
            @AuthenticationPrincipal UserDetails userDetails) {
        reviewService.deleteReview(id, userDetails.getUsername());
        return ResponseEntity.ok(Map.of("message", "Review deleted"));
    }

    @Data
    static class ReviewRequest {
        private Long destinationId;
        private int rating;
        private String title;
        private String comment;
    }
}