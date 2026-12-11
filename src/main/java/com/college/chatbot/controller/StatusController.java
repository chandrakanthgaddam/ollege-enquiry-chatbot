package com.college.chatbot.controller;

import com.college.chatbot.service.GeminiService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/api/status")
@CrossOrigin(origins = "*")
public class StatusController {

    private final GeminiService geminiService;

    @Value("${college.name:Apex Institute of Technology & Sciences}")
    private String collegeName;

    @Value("${college.short-name:AITS}")
    private String shortName;

    @Value("${college.helpline:+91-80-2345-6789}")
    private String helpline;

    @Value("${college.email:admissions@aits.edu.in}")
    private String email;

    @Value("${gemini.api.model:gemini-2.5-flash}")
    private String geminiModel;

    public StatusController(GeminiService geminiService) {
        this.geminiService = geminiService;
    }

    @GetMapping
    public ResponseEntity<Map<String, Object>> getStatus() {
        return ResponseEntity.ok(Map.of(
                "status", "UP",
                "collegeName", collegeName,
                "shortName", shortName,
                "helpline", helpline,
                "email", email,
                "geminiConfigured", geminiService.isConfigured(),
                "geminiModel", geminiModel
        ));
    }
}
