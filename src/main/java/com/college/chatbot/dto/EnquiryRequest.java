package com.college.chatbot.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record EnquiryRequest(
        @NotBlank(message = "Student name is required")
        @Size(max = 120)
        String studentName,

        @NotBlank(message = "Email is required")
        @Email(message = "Please enter a valid email address")
        @Size(max = 150)
        String email,

        @NotBlank(message = "Phone number is required")
        @Size(max = 30)
        String phone,

        @NotBlank(message = "Course of interest is required")
        @Size(max = 120)
        String courseInterest,

        @NotBlank(message = "Enquiry message is required")
        @Size(max = 2000)
        String message
) {
}
