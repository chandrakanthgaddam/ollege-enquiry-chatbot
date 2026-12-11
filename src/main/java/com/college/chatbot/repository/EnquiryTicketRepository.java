package com.college.chatbot.repository;

import com.college.chatbot.model.EnquiryTicket;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface EnquiryTicketRepository extends JpaRepository<EnquiryTicket, Long> {

    List<EnquiryTicket> findAllByOrderByCreatedAtDesc();
}
