package com.exploreeasy.controller;


import com.exploreeasy.model.Itinerary;
import com.exploreeasy.service.ItineraryService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/itinerary")
@RequiredArgsConstructor
public class ItineraryController {

    private final ItineraryService itineraryService;

    // GET /api/itinerary/{bookingId} — fetch itinerary for a booking
    @GetMapping("/{bookingId}")
    public ResponseEntity<List<Itinerary>> getItinerary(@PathVariable Long bookingId) {
        return ResponseEntity.ok(itineraryService.getItinerary(bookingId));
    }

    // POST /api/itinerary/{bookingId}/generate — AI-generate itinerary
    @PostMapping("/{bookingId}/generate")
    public ResponseEntity<List<Itinerary>> generateItinerary(@PathVariable Long bookingId) {
        return ResponseEntity.ok(itineraryService.generateItinerary(bookingId));
    }
}
