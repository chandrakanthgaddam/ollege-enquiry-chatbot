package com.college.chatbot.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record ChatRequest(
        @NotBlank(message = "Session ID is required")
        @Size(max = 100)
        String sessionId,

        @NotBlank(message = "Message cannot be empty")
        @Size(max = 2000)
        String message
) {
}
