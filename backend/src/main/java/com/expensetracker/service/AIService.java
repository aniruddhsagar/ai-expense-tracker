package com.expensetracker.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.List;
import java.util.Map;

/**
 * Thin wrapper around the OpenAI Chat Completions API.
 * Used to auto-categorize a free-text expense description into a spending category,
 * and to generate a short natural-language summary of a user's monthly spending.
 *
 * If no API key is configured, falls back to simple keyword matching so the
 * app still works end-to-end during local development / demos.
 */
@Service
public class AIService {

    @Value("${openai.api.key}")
    private String apiKey;

    @Value("${openai.api.url}")
    private String apiUrl;

    private final RestTemplate restTemplate = new RestTemplate();

    private static final List<String> CATEGORIES = List.of(
            "Food", "Transport", "Shopping", "Bills", "Entertainment", "Health", "Other"
    );

    public String categorizeExpense(String description) {
        if (apiKey == null || apiKey.isBlank()) {
            return fallbackCategorize(description);
        }

        try {
            String prompt = "Classify this expense into exactly one of these categories: "
                    + String.join(", ", CATEGORIES)
                    + ". Reply with only the category word, nothing else.\nExpense: \"" + description + "\"";

            Map<String, Object> body = Map.of(
                    "model", "gpt-4o-mini",
                    "messages", List.of(Map.of("role", "user", "content", prompt)),
                    "temperature", 0
            );

            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            headers.setBearerAuth(apiKey);

            HttpEntity<Map<String, Object>> request = new HttpEntity<>(body, headers);
            Map<String, Object> response = restTemplate.postForObject(apiUrl, request, Map.class);

            String category = extractContent(response).trim();
            return CATEGORIES.contains(category) ? category : fallbackCategorize(description);

        } catch (Exception e) {
            // Never let an AI/network hiccup break expense creation
            return fallbackCategorize(description);
        }
    }

    @SuppressWarnings("unchecked")
    private String extractContent(Map<String, Object> response) {
        List<Map<String, Object>> choices = (List<Map<String, Object>>) response.get("choices");
        Map<String, Object> message = (Map<String, Object>) choices.get(0).get("message");
        return (String) message.get("content");
    }

    /** Simple keyword-based fallback so the app works without an API key. */
    private String fallbackCategorize(String description) {
        String text = description.toLowerCase();
        if (text.matches(".*(food|grocery|restaurant|dmart|zomato|swiggy|cafe).*")) return "Food";
        if (text.matches(".*(uber|ola|petrol|fuel|bus|train|metro|cab).*")) return "Transport";
        if (text.matches(".*(amazon|flipkart|clothes|shopping|myntra).*")) return "Shopping";
        if (text.matches(".*(electricity|bill|recharge|rent|wifi|internet).*")) return "Bills";
        if (text.matches(".*(movie|netflix|game|concert|spotify).*")) return "Entertainment";
        if (text.matches(".*(medicine|doctor|hospital|pharmacy).*")) return "Health";
        return "Other";
    }
}
