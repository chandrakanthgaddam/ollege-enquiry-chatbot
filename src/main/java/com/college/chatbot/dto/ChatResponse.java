package com.college.chatbot.dto;

import java.time.LocalDateTime;
import java.util.List;

public record ChatResponse(
        String sessionId,
        String reply,
        String source,
        boolean geminiConfigured,
        List<String> suggestedQuestions,
        LocalDateTime timestamp
) {
}
