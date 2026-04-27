package com.exploreeasy.service;

import com.exploreeasy.model.ChatMessage;
import com.exploreeasy.model.User;
import com.exploreeasy.repository.ChatMessageRepository;
import com.exploreeasy.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.reactive.function.client.WebClient;

import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;

@Service
@Slf4j
public class AiChatService {

    private final ChatMessageRepository chatMessageRepository;
    private final UserRepository userRepository;
    private final WebClient geminiWebClient;

    public AiChatService(ChatMessageRepository chatMessageRepository,
                         UserRepository userRepository,
                         WebClient geminiWebClient) {
        this.chatMessageRepository = chatMessageRepository;
        this.userRepository = userRepository;
        this.geminiWebClient = geminiWebClient;
    }

    @Transactional
    public Map<String, String> chat(String userEmail, String userMessage, String sessionId) {
        User user = userRepository.findByEmail(userEmail)
                .orElseThrow(() -> new UsernameNotFoundException("User not found"));

        if (sessionId == null || sessionId.isBlank()) {
            sessionId = UUID.randomUUID().toString();
        }

        chatMessageRepository.save(ChatMessage.builder()
                .user(user).sender(ChatMessage.Sender.USER)
                .message(userMessage).sessionId(sessionId).build());

        String botReply = callGemini(userMessage, user);

        chatMessageRepository.save(ChatMessage.builder()
                .user(user).sender(ChatMessage.Sender.BOT)
                .message(botReply).sessionId(sessionId).build());

        return Map.of("reply", botReply, "sessionId", sessionId);
    }

    public List<ChatMessage> getChatHistory(String userEmail) {
        User user = userRepository.findByEmail(userEmail)
                .orElseThrow(() -> new UsernameNotFoundException("User not found"));
        return chatMessageRepository.findByUserIdOrderByCreatedAtAsc(user.getId());
    }

    public List<ChatMessage> getSessionHistory(String sessionId) {
        return chatMessageRepository.findBySessionIdOrderByCreatedAtAsc(sessionId);
    }

    private String callGemini(String userMessage, User user) {
        try {
            String prompt = String.format(
                "You are ExploreEasy, a friendly AI travel assistant. " +
                "User budget: %s. User interests: %s. " +
                "Answer concisely using markdown. User says: %s",
                user.getBudgetRange() != null ? user.getBudgetRange() : "MEDIUM",
                user.getInterests()   != null ? user.getInterests()   : "general travel",
                userMessage
            );

            Map<String, Object> requestBody = Map.of(
                "contents", List.of(
                    Map.of("parts", List.of(Map.of("text", prompt)))
                )
            );

            Map response = geminiWebClient.post()
                    .bodyValue(requestBody)
                    .retrieve()
                    .bodyToMono(Map.class)
                    .block();

            List candidates = (List) response.get("candidates");
            Map first = (Map) candidates.get(0);
            Map content = (Map) first.get("content");
            List parts = (List) content.get("parts");
            return (String) ((Map) parts.get(0)).get("text");

        } catch (Exception e) {
            log.warn("Gemini API call failed, using fallback: {}", e.getMessage());
            return fallbackResponse(userMessage, user);
        }
    }

    private String fallbackResponse(String message, User user) {
        String lower     = message.toLowerCase(Locale.ROOT);
        String budget    = user.getBudgetRange() != null ? user.getBudgetRange() : "MEDIUM";
        String interests = user.getInterests()   != null ? user.getInterests()   : "travel";

        if (isGreeting(lower))       return greetingReply();
        if (isRecommendation(lower)) return recommendationReply(budget, interests);
        if (isBudgetQuery(lower))    return budgetReply();
        if (isSeasonQuery(lower))    return seasonReply();
        if (isVisaQuery(lower))      return visaReply();
        if (isPackingQuery(lower))   return packingReply();
        return defaultReply();
    }

    private boolean isGreeting(String s)       { return s.contains("hello") || s.contains("hi") || s.contains("hey"); }
    private boolean isRecommendation(String s) { return s.contains("recommend") || s.contains("suggest") || s.contains("where"); }
    private boolean isBudgetQuery(String s)    { return s.contains("budget") || s.contains("cost") || s.contains("cheap"); }
    private boolean isSeasonQuery(String s)    { return s.contains("best time") || s.contains("when to visit") || s.contains("season"); }
    private boolean isVisaQuery(String s)      { return s.contains("visa") || s.contains("passport"); }
    private boolean isPackingQuery(String s)   { return s.contains("pack") || s.contains("luggage") || s.contains("bag"); }

    private String greetingReply()    { return "Hello! I'm your ExploreEasy AI travel assistant. Where would you like to travel? ✈"; }
    private String budgetReply()      { return "For budget travel, **Bali** (~$45/day), **Goa** (~$30/day), and **Machu Picchu** (~$80/day) offer incredible value!"; }
    private String seasonReply()      { return "For **Bali**: April–October, **Japan**: March–May (cherry blossoms), **Greece**: June–August. Which destination are you considering?"; }
    private String visaReply()        { return "Visa requirements vary by nationality. Check your government's official travel advisory for the most accurate info."; }
    private String packingReply()     { return "Pack light with versatile clothing, carry a universal adapter, download offline maps, and keep documents in a waterproof pouch!"; }
    private String defaultReply()     { return "I can help with destination recommendations, trip planning, budget advice, and itineraries. Could you tell me more?"; }

    private String recommendationReply(String budget, String interests) {
        return switch (budget.toUpperCase(Locale.ROOT)) {
            case "LOW"  -> "Based on your budget, I recommend **Bali, Indonesia** or **Goa, India** — amazing experiences under $50/day!";
            case "HIGH" -> "For luxury, **Santorini, Greece** or **Dubai, UAE** are perfect — world-class dining and stunning views!";
            default     -> "Based on your interests (" + interests + "), I'd suggest **Kyoto, Japan** for culture or **Bali** for adventure. Want me to plan your trip?";
        };
    }
}
