package com.college.chatbot.repository;

import com.college.chatbot.model.ChatMessage;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ChatMessageRepository extends JpaRepository<ChatMessage, Long> {

    List<ChatMessage> findBySessionIdOrderByCreatedAtAscIdAsc(String sessionId);

    void deleteBySessionId(String sessionId);
}
