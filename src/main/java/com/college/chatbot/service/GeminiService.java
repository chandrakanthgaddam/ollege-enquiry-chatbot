package com.college.chatbot.service;

import com.college.chatbot.model.ChatMessage;
import com.college.chatbot.model.CollegeFaq;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * Integrates with the Google Gemini REST API (generateContent) to produce
 * context-aware answers grounded in the college's MySQL FAQ knowledge base.
 */
@Service
public class GeminiService {

    private static final Logger log = LoggerFactory.getLogger(GeminiService.class);

    private final ObjectMapper objectMapper;
    private final HttpClient httpClient;

    @Value("${gemini.api.key:}")
    private String apiKey;

    @Value("${gemini.api.model:gemini-2.5-flash}")
    private String model;

    @Value("${gemini.api.base-url:https://generativelanguage.googleapis.com/v1beta}")
    private String baseUrl;

    @Value("${college.name:Apex Institute of Technology & Sciences}")
    private String collegeName;

    @Value("${college.helpline:+91-80-2345-6789}")
    private String helpline;

    @Value("${college.email:admissions@aits.edu.in}")
    private String collegeEmail;

    public GeminiService(ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
        this.httpClient = HttpClient.newBuilder()
                .connectTimeout(Duration.ofSeconds(10))
                .build();
    }

    public boolean isConfigured() {
        return apiKey != null && !apiKey.isBlank();
    }

    /**
     * Generates an AI response using Google Gemini API when configured.
     * Returns Optional.empty() if the API key is missing or the request fails,
     * allowing the caller to fall back cleanly to the local knowledge base.
     */
    public Optional<String> generateReply(
            String userMessage,
            List<CollegeFaq> relevantFaqs,
            List<ChatMessage> recentHistory) {

        if (!isConfigured()) {
            return Optional.empty();
        }

        try {
            String endpoint = String.format("%s/models/%s:generateContent?key=%s", baseUrl, model, apiKey.trim());
            String requestBody = buildRequestPayload(userMessage, relevantFaqs, recentHistory);

            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(endpoint))
                    .timeout(Duration.ofSeconds(20))
                    .header("Content-Type", "application/json")
                    .POST(HttpRequest.BodyPublishers.ofString(requestBody))
                    .build();

            HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());

            if (response.statusCode() < 200 || response.statusCode() >= 300) {
                log.warn("Gemini API returned status {}: {}", response.statusCode(), response.body());
                return Optional.empty();
            }

            JsonNode root = objectMapper.readTree(response.body());
            JsonNode candidates = root.path("candidates");
            if (candidates.isArray() && !candidates.isEmpty()) {
                JsonNode parts = candidates.get(0).path("content").path("parts");
                if (parts.isArray() && !parts.isEmpty()) {
                    String text = parts.get(0).path("text").asText("");
                    if (!text.isBlank()) {
                        return Optional.of(text.trim());
                    }
                }
            }
            log.warn("Gemini API response did not contain candidate text");
            return Optional.empty();
        } catch (Exception ex) {
            log.warn("Failed to call Gemini API, falling back to knowledge base: {}", ex.getMessage());
            return Optional.empty();
        }
    }

    private String buildRequestPayload(
            String userMessage,
            List<CollegeFaq> relevantFaqs,
            List<ChatMessage> recentHistory) throws Exception {

        ObjectNode root = objectMapper.createObjectNode();

        String kbContext = relevantFaqs.isEmpty()
                ? "No specific FAQ entries matched directly; answer general college enquiry questions politely and advise contacting admissions for exact official details."
                : relevantFaqs.stream()
                        .map(faq -> String.format("[%s] Q: %s\nA: %s", faq.getCategory(), faq.getQuestion(), faq.getAnswer()))
                        .collect(Collectors.joining("\n\n"));

        String systemPrompt = """
                You are the official AI College Enquiry Assistant for %s.
                Help prospective students, parents, and applicants with clear, accurate, concise answers.
                Use the verified College Knowledge Base below as your primary source of truth.
                If a specific fee, seat count, or date is not covered in the knowledge base, do not fabricate numbers—politely direct the student to submit an Enquiry Ticket or reach %s / %s.
                Keep responses structured with short bullet points where helpful.

                Verified College Knowledge Base:
                %s
                """.formatted(collegeName, helpline, collegeEmail, kbContext);

        ObjectNode systemInstruction = root.putObject("system_instruction");
        systemInstruction.putArray("parts").addObject().put("text", systemPrompt);

        ArrayNode contents = root.putArray("contents");
        int startIdx = Math.max(0, recentHistory.size() - 6);
        for (int i = startIdx; i < recentHistory.size(); i++) {
            ChatMessage msg = recentHistory.get(i);
            String geminiRole = "USER".equalsIgnoreCase(msg.getRole()) ? "user" : "model";
            ObjectNode turn = contents.addObject();
            turn.put("role", geminiRole);
            turn.putArray("parts").addObject().put("text", msg.getContent());
        }

        ObjectNode currentTurn = contents.addObject();
        currentTurn.put("role", "user");
        currentTurn.putArray("parts").addObject().put("text", userMessage);

        ObjectNode generationConfig = root.putObject("generationConfig");
        generationConfig.put("temperature", 0.4);
        generationConfig.put("maxOutputTokens", 600);

        return objectMapper.writeValueAsString(root);
    }
}
