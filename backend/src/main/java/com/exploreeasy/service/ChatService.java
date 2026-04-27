package com.exploreeasy.service;

import org.springframework.stereotype.Service;

@Service
public class ChatService {
    public String chat(String message) {
        return "I am a dummy chat service: " + message;
    }

    public String generateItinerary(String destination, int days, String interests, String budget) {
        return "Dummy itinerary for " + destination;
    }

    public String recommendDestinations(String interests, String budget, String duration) {
        return "Dummy recommendations";
    }
}
