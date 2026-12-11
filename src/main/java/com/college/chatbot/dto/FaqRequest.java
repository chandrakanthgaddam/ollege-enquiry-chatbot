package com.college.chatbot.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record FaqRequest(
        @NotBlank(message = "Category is required")
        @Size(max = 80)
        String category,

        @NotBlank(message = "Question is required")
        @Size(max = 300)
        String question,

        @NotBlank(message = "Answer is required")
        @Size(max = 4000)
        String answer,

        @Size(max = 300)
        String keywords
) {
}
