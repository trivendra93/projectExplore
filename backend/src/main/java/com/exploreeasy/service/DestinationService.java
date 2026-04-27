package com.exploreeasy.service;

import com.exploreeasy.model.Destination;
import com.exploreeasy.repository.DestinationRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class DestinationService {

    private final DestinationRepository destinationRepository;

    @Cacheable("trending-destinations")
    public List<Destination> getTrending() {
        return destinationRepository.findByIsTrendingTrue();
    }

    @Cacheable("top-destinations")
    public List<Destination> getTopRated() {
        return destinationRepository.findTop8ByOrderByRatingDesc();
    }

    public List<Destination> search(String query) {
        return destinationRepository.searchDestinations(query);
    }

    public List<Destination> filter(Double budget, String climate) {
        return destinationRepository.filterDestinations(budget, climate);
    }

    public Destination getById(Long id) {
        return destinationRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Destination not found: " + id));
    }

    public List<Destination> getAll() {
        return destinationRepository.findAll();
    }
}
