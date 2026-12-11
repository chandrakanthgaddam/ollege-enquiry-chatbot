package com.college.chatbot.service;

import com.college.chatbot.dto.EnquiryRequest;
import com.college.chatbot.model.EnquiryTicket;
import com.college.chatbot.repository.EnquiryTicketRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class EnquiryService {

    private final EnquiryTicketRepository enquiryRepository;

    public EnquiryService(EnquiryTicketRepository enquiryRepository) {
        this.enquiryRepository = enquiryRepository;
    }

    @Transactional
    public EnquiryTicket createTicket(EnquiryRequest request) {
        EnquiryTicket ticket = new EnquiryTicket();
        ticket.setStudentName(request.studentName().trim());
        ticket.setEmail(request.email().trim());
        ticket.setPhone(request.phone().trim());
        ticket.setCourseInterest(request.courseInterest().trim());
        ticket.setMessage(request.message().trim());
        ticket.setStatus("OPEN");
        return enquiryRepository.save(ticket);
    }

    public List<EnquiryTicket> getAllTickets() {
        return enquiryRepository.findAllByOrderByCreatedAtDesc();
    }
}
