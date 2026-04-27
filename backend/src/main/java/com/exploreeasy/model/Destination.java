package com.exploreeasy.model;
import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "destinations")
@Data @NoArgsConstructor @AllArgsConstructor @Builder
public class Destination {

    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 150)
    private String name;

    @Column(nullable = false, length = 100)
    private String country;

    @Column(length = 100)
    private String city;

    @Column(columnDefinition = "TEXT")
    private String description;

    @Column(name = "image_url", length = 500)
    private String imageUrl;

    @Column(length = 300)
    private String tags;

    @Column(name = "avg_cost_per_day", precision = 10, scale = 2)
    private BigDecimal avgCostPerDay;

    @Column(length = 10)
    @Builder.Default
    private String currency = "USD";

    @Column(length = 50)
    private String climate;

    @Column(name = "best_season", length = 100)
    private String bestSeason;

    @Builder.Default
    private Float rating = 0.0f;

    @Column(name = "review_count")
    @Builder.Default
    private Integer reviewCount = 0;

    @Column(precision = 10, scale = 6)
    private BigDecimal latitude;

    @Column(precision = 10, scale = 6)
    private BigDecimal longitude;

    @Column(name = "is_trending")
    @Builder.Default
    private Boolean isTrending = false;

    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    @PrePersist
    protected void onCreate() { createdAt = LocalDateTime.now(); }
}