package com.college.chatbot.controller;

import com.college.chatbot.dto.FaqRequest;
import com.college.chatbot.model.CollegeFaq;
import com.college.chatbot.service.FaqService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/faqs")
@CrossOrigin(origins = "*")
public class FaqController {

    private final FaqService faqService;

    public FaqController(FaqService faqService) {
        this.faqService = faqService;
    }

    @GetMapping
    public ResponseEntity<List<CollegeFaq>> listFaqs(@RequestParam(required = false) String q) {
        return ResponseEntity.ok(faqService.searchFaqs(q));
    }

    @PostMapping
    public ResponseEntity<CollegeFaq> addFaq(@Valid @RequestBody FaqRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(faqService.createFaq(request));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteFaq(@PathVariable Long id) {
        faqService.deleteFaq(id);
        return ResponseEntity.noContent().build();
    }
}
