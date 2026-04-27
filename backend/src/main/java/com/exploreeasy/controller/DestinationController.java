package com.exploreeasy.controller;

import com.exploreeasy.model.Destination;
import com.exploreeasy.service.DestinationService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/destinations")
@RequiredArgsConstructor
public class DestinationController {

    private final DestinationService destinationService;

    @GetMapping("/trending")
    public ResponseEntity<List<Destination>> getTrending() {
        return ResponseEntity.ok(destinationService.getTrending());
    }

    @GetMapping("/top-rated")
    public ResponseEntity<List<Destination>> getTopRated() {
        return ResponseEntity.ok(destinationService.getTopRated());
    }

    @GetMapping("/search")
    public ResponseEntity<List<Destination>> search(@RequestParam String q) {
        return ResponseEntity.ok(destinationService.search(q));
    }

    @GetMapping("/filter")
    public ResponseEntity<List<Destination>> filter(
            @RequestParam(required = false) Double budget,
            @RequestParam(required = false) String climate) {
        return ResponseEntity.ok(destinationService.filter(budget, climate));
    }

    @GetMapping("/{id}")
    public ResponseEntity<Destination> getById(@PathVariable Long id) {
        return ResponseEntity.ok(destinationService.getById(id));
    }

    @GetMapping
    public ResponseEntity<List<Destination>> getAll() {
        return ResponseEntity.ok(destinationService.getAll());
    }
}
