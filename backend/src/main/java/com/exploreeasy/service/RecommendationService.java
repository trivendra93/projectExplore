package com.exploreeasy.service;
import com.exploreeasy.model.Destination;
import com.exploreeasy.model.User;
import com.exploreeasy.repository.DestinationRepository;
import com.exploreeasy.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class RecommendationService {

    private final DestinationRepository destinationRepository;
    private final UserRepository        userRepository;

    /**
     * Returns destinations personalised to the user's budget and interests.
     * In production, replace the scoring logic with a Spring AI call.
     */
    public List<Destination> getRecommendations(String userEmail) {
        User user = userRepository.findByEmail(userEmail)
                .orElseThrow(() -> new UsernameNotFoundException("User not found"));

        List<Destination> all = destinationRepository.findAll();
        String interests  = user.getInterests() != null ? user.getInterests().toLowerCase(Locale.ROOT) : "";
        String budget     = user.getBudgetRange() != null ? user.getBudgetRange().toUpperCase(Locale.ROOT) : "MEDIUM";

        double maxCost = switch (budget) {
            case "LOW"    -> 50.0;
            case "HIGH"   -> Double.MAX_VALUE;
            default       -> 150.0;   // MEDIUM
        };

        return all.stream()
                .filter(d -> d.getAvgCostPerDay() == null
                        || d.getAvgCostPerDay().doubleValue() <= maxCost)
                .sorted(Comparator.comparingDouble(d -> -scoreDestination(d, interests)))
                .limit(6)
                .collect(Collectors.toList());
    }

    /**
     * Scores a destination against the user's interests.
     * Higher score = better match.
     */
    private double scoreDestination(Destination d, String interests) {
        double score = d.getRating() != null ? d.getRating() : 0.0;

        if (d.getTags() != null && !interests.isBlank()) {
            String[] userTags  = interests.split(",");
            String[] destTags  = d.getTags().toLowerCase(Locale.ROOT).split(",");
            for (String ut : userTags) {
                for (String dt : destTags) {
                    if (dt.strip().contains(ut.strip())) {
                        score += 1.5;   // bonus per matching tag
                    }
                }
            }
        }

        if (Boolean.TRUE.equals(d.getIsTrending())) score += 0.5;
        return score;
    }

    /** Returns trending destinations (public, no auth needed) */
    public List<Destination> getTrending() {
        return destinationRepository.findByIsTrendingTrue();
    }

    /** Budget-based filter */
    public List<Destination> getByBudget(String budgetRange) {
        double maxCost = switch (budgetRange.toUpperCase(Locale.ROOT)) {
            case "LOW"  -> 50.0;
            case "HIGH" -> Double.MAX_VALUE;
            default     -> 150.0;
        };
        return destinationRepository.findAll().stream()
                .filter(d -> d.getAvgCostPerDay() == null
                        || d.getAvgCostPerDay().doubleValue() <= maxCost)
                .collect(Collectors.toList());
    }
}
