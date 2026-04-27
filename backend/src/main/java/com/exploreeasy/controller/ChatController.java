package com.exploreeasy.controller;


import com.exploreeasy.service.ChatService;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/chat")
@RequiredArgsConstructor
public class ChatController {

    private final ChatService chatService;

    @PostMapping("/message")
    public ResponseEntity<Map<String, String>> chat(@RequestBody MessageRequest req) {
        String reply = chatService.chat(req.getMessage());
        return ResponseEntity.ok(Map.of("reply", reply));
    }

    @PostMapping("/itinerary")
    public ResponseEntity<Map<String, String>> itinerary(@RequestBody ItineraryRequest req) {
        String result = chatService.generateItinerary(
                req.getDestination(), req.getDays(), req.getInterests(), req.getBudget());
        return ResponseEntity.ok(Map.of("itinerary", result));
    }

    @PostMapping("/recommend")
    public ResponseEntity<Map<String, String>> recommend(@RequestBody RecommendRequest req) {
        String result = chatService.recommendDestinations(
                req.getInterests(), req.getBudget(), req.getDuration());
        return ResponseEntity.ok(Map.of("recommendations", result));
    }

    @Data static class MessageRequest   { private String message; }
    @Data static class ItineraryRequest { private String destination; private int days; private String interests; private String budget; }
    @Data static class RecommendRequest { private String interests; private String budget; private String duration; }
}
