package com.exploreeasy.service;

import com.exploreeasy.model.Destination;
import com.exploreeasy.model.Review;
import com.exploreeasy.model.User;
import com.exploreeasy.repository.DestinationRepository;
import com.exploreeasy.repository.ReviewRepository;
import com.exploreeasy.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ReviewService {

    private final ReviewRepository reviewRepository;
    private final UserRepository userRepository;
    private final DestinationRepository destinationRepository;

    @Transactional
    public Review addReview(String userEmail, Long destinationId,
            int rating, String title, String comment) {

        User user = userRepository.findByEmail(userEmail)
                .orElseThrow(() -> new UsernameNotFoundException("User not found"));

        Destination destination = destinationRepository.findById(destinationId)
                .orElseThrow(() -> new RuntimeException("Destination not found"));

        Review review = Review.builder()
                .user(user)
                .destination(destination)
                .rating(rating)
                .title(title)
                .comment(comment)
                .build();

        Review saved = reviewRepository.save(review);

        // Recalculate destination average rating
        List<Review> reviews = reviewRepository.findByDestinationIdOrderByCreatedAtDesc(destinationId);
        double avg = reviews.stream().mapToInt(Review::getRating).average().orElse(0.0);
        destination.setRating((float) Math.round(avg * 10) / 10);
        destination.setReviewCount(reviews.size());
        destinationRepository.save(destination);

        return saved;
    }

    public List<Review> getReviewsByDestination(Long destinationId) {
        return reviewRepository.findByDestinationIdOrderByCreatedAtDesc(destinationId);
    }

    public List<Review> getReviewsByUser(String userEmail) {
        User user = userRepository.findByEmail(userEmail)
                .orElseThrow(() -> new UsernameNotFoundException("User not found"));
        return reviewRepository.findByUserIdOrderByCreatedAtDesc(user.getId());
    }

    @Transactional
    public void deleteReview(Long reviewId, String userEmail) {
        Review review = reviewRepository.findById(reviewId)
                .orElseThrow(() -> new RuntimeException("Review not found"));
        if (!review.getUser().getEmail().equals(userEmail)) {
            throw new RuntimeException("Unauthorized");
        }
        reviewRepository.delete(review);
    }
}
