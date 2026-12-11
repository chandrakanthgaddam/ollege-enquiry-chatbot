package com.college.chatbot.controller;

import com.college.chatbot.dto.EnquiryRequest;
import com.college.chatbot.model.EnquiryTicket;
import com.college.chatbot.service.EnquiryService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/enquiries")
@CrossOrigin(origins = "*")
public class EnquiryController {

    private final EnquiryService enquiryService;

    public EnquiryController(EnquiryService enquiryService) {
        this.enquiryService = enquiryService;
    }

    @PostMapping
    public ResponseEntity<EnquiryTicket> submitEnquiry(@Valid @RequestBody EnquiryRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(enquiryService.createTicket(request));
    }

    @GetMapping
    public ResponseEntity<List<EnquiryTicket>> getAllEnquiries() {
        return ResponseEntity.ok(enquiryService.getAllTickets());
    }
}
