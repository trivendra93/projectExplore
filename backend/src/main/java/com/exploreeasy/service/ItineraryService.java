package com.exploreeasy.service;


import com.exploreeasy.model.Booking;
import com.exploreeasy.model.Itinerary;
import com.exploreeasy.repository.BookingRepository;
import com.exploreeasy.repository.ItineraryRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ItineraryService {

    private final ItineraryRepository itineraryRepository;
    private final BookingRepository bookingRepository;

    public List<Itinerary> getItinerary(Long bookingId) {
        return itineraryRepository.findByBookingIdOrderByDayNumber(bookingId);
    }

    @Transactional
    public List<Itinerary> generateItinerary(Long bookingId) {
        Booking booking = bookingRepository.findById(bookingId)
                .orElseThrow(() -> new RuntimeException("Booking not found"));

        // Delete existing itinerary entries for this booking
        List<Itinerary> existing = itineraryRepository.findByBookingIdOrderByDayNumber(bookingId);
        itineraryRepository.deleteAll(existing);

        long days = ChronoUnit.DAYS.between(booking.getStartDate(), booking.getEndDate());
        String destination = booking.getDestination().getName();
        String country     = booking.getDestination().getCountry();
        String tags        = booking.getDestination().getTags();

        List<Itinerary> itinerary = new ArrayList<>();

        for (int day = 1; day <= days; day++) {
            String title, description, activities;

            if (day == 1) {
                title       = "Arrival Day — Welcome to " + destination;
                description = "Settle in, explore your neighbourhood, and get a feel for " + destination + ".";
                activities  = "[\"Check into hotel & freshen up\",\"Explore nearby streets & local market\",\"Dinner at a popular local restaurant\",\"Evening stroll and orientation walk\"]";
            } else if (day == days) {
                title       = "Departure Day — Farewell " + destination;
                description = "Last morning to grab souvenirs and head to the airport.";
                activities  = "[\"Enjoy a leisurely breakfast\",\"Last-minute souvenir shopping\",\"Check out of hotel\",\"Transfer to airport\"]";
            } else {
                title       = "Day " + day + " — Exploring " + destination;
                description = "Full-day exploration of the best " + destination + " has to offer based on your interests: " + tags + ".";
                activities  = generateDayActivities(destination, country, tags, day);
            }

            Itinerary entry = Itinerary.builder()
                    .booking(booking)
                    .dayNumber(day)
                    .title(title)
                    .description(description)
                    .activities(activities)
                    .build();

            itinerary.add(itineraryRepository.save(entry));
        }

        return itinerary;
    }

    private String generateDayActivities(String dest, String country, String tags, int day) {
        // In production, this calls the AI service (OpenAI/Spring AI).
        // Here we return smart template-based activities based on tags.
        if (tags != null && tags.contains("beach")) {
            return "[\"Morning swim at the beach\",\"Snorkelling or water sports\",\"Beachside lunch with fresh seafood\",\"Sunset viewing from the coast\",\"Dinner at a seafront restaurant\"]";
        } else if (tags != null && tags.contains("culture")) {
            return "[\"Visit a historic temple or museum\",\"Traditional cooking class\",\"Local market tour\",\"Cultural show or performance in the evening\",\"Dinner with authentic local cuisine\"]";
        } else if (tags != null && tags.contains("adventure")) {
            return "[\"Morning hike or trekking trail\",\"Adventure activity (zip-line/rafting/climbing)\",\"Packed lunch in nature\",\"Explore hidden gems off the tourist trail\",\"Relaxing dinner and rest\"]";
        } else {
            return "[\"Morning sightseeing tour\",\"Visit top-rated attraction in " + dest + "\",\"Local lunch\",\"Afternoon free time & shopping\",\"Dinner and evening entertainment\"]";
        }
    }
}
