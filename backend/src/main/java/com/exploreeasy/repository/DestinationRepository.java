package com.exploreeasy.repository;
import com.exploreeasy.model.Destination;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface DestinationRepository extends JpaRepository<Destination, Long> {

    List<Destination> findByIsTrendingTrue();

    List<Destination> findByCountryIgnoreCase(String country);

    @Query("SELECT d FROM Destination d WHERE " +
            "LOWER(d.name) LIKE LOWER(CONCAT('%',:query,'%')) OR " +
            "LOWER(d.country) LIKE LOWER(CONCAT('%',:query,'%')) OR " +
            "LOWER(d.tags) LIKE LOWER(CONCAT('%',:query,'%'))")
    List<Destination> searchDestinations(@Param("query") String query);

    @Query("SELECT d FROM Destination d WHERE " +
            "(:budget IS NULL OR d.avgCostPerDay <= :budget) AND " +
            "(:climate IS NULL OR d.climate = :climate)")
    List<Destination> filterDestinations(@Param("budget") Double budget,
                                         @Param("climate") String climate);

    List<Destination> findTop8ByOrderByRatingDesc();
}
