package com.exploreeasy.repository;


import com.exploreeasy.model.Review;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ReviewRepository extends JpaRepository<Review, Long> {
    List<Review> findByDestinationIdOrderByCreatedAtDesc(Long destinationId);
    List<Review> findByUserIdOrderByCreatedAtDesc(Long userId);

    @Query("SELECT AVG(r.rating) FROM Review r WHERE r.destination.id = :destId")
    Double avgRatingByDestination(@Param("destId") Long destId);

    boolean existsByUserIdAndDestinationId(Long userId, Long destinationId);
}