package com.college.chatbot.service;

import com.college.chatbot.dto.ChatRequest;
import com.college.chatbot.dto.ChatResponse;
import com.college.chatbot.model.ChatMessage;
import com.college.chatbot.model.CollegeFaq;
import com.college.chatbot.repository.ChatMessageRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class ChatService {

    private final ChatMessageRepository chatMessageRepository;
    private final FaqService faqService;
    private final GeminiService geminiService;

    @Value("${college.name:Apex Institute of Technology & Sciences}")
    private String collegeName;

    @Value("${college.helpline:+91-80-2345-6789}")
    private String helpline;

    @Value("${college.email:admissions@aits.edu.in}")
    private String collegeEmail;

    public ChatService(
            ChatMessageRepository chatMessageRepository,
            FaqService faqService,
            GeminiService geminiService) {
        this.chatMessageRepository = chatMessageRepository;
        this.faqService = faqService;
        this.geminiService = geminiService;
    }

    @Transactional
    public ChatResponse processMessage(ChatRequest request) {
        String sessionId = request.sessionId().trim();
        String userText = request.message().trim();

        List<ChatMessage> historyBeforeCurrent = chatMessageRepository.findBySessionIdOrderByCreatedAtAscIdAsc(sessionId);

        ChatMessage userMessage = new ChatMessage(sessionId, "USER", userText, "USER_INPUT");
        chatMessageRepository.save(userMessage);

        List<CollegeFaq> relevantFaqs = faqService.findRelevantFaqs(userText, 4);
        if (relevantFaqs.isEmpty()) {
            relevantFaqs = faqService.getAllFaqs().stream().limit(4).toList();
        }

        Optional<String> geminiReply = geminiService.generateReply(userText, relevantFaqs, historyBeforeCurrent);

        String finalReply;
        String source;
        if (geminiReply.isPresent()) {
            finalReply = geminiReply.get();
            source = "GEMINI_AI";
        } else {
            finalReply = buildKnowledgeBaseFallback(userText, relevantFaqs);
            source = "KNOWLEDGE_BASE";
        }

        ChatMessage botMessage = new ChatMessage(sessionId, "BOT", finalReply, source);
        chatMessageRepository.save(botMessage);

        List<String> suggestions = relevantFaqs.stream()
                .map(CollegeFaq::getQuestion)
                .distinct()
                .limit(3)
                .collect(Collectors.toList());

        return new ChatResponse(
                sessionId,
                finalReply,
                source,
                geminiService.isConfigured(),
                suggestions,
                LocalDateTime.now()
        );
    }

    public List<ChatMessage> getHistory(String sessionId) {
        return chatMessageRepository.findBySessionIdOrderByCreatedAtAscIdAsc(sessionId);
    }

    @Transactional
    public void clearHistory(String sessionId) {
        chatMessageRepository.deleteBySessionId(sessionId);
    }

    private String buildKnowledgeBaseFallback(String userText, List<CollegeFaq> matchedFaqs) {
        String lower = userText.toLowerCase();
        if (lower.matches("^(hi|hello|hey|good morning|good afternoon|good evening).*")) {
            return "Hello! Welcome to **%s** Admissions Assistant.\n\nYou can ask me about courses, eligibility, fees, scholarships, hostel facilities, placements, or admission deadlines. How can I help you today?"
                    .formatted(collegeName);
        }

        List<CollegeFaq> strictMatches = faqService.findRelevantFaqs(userText, 2);
        if (!strictMatches.isEmpty()) {
            CollegeFaq top = strictMatches.get(0);
            StringBuilder sb = new StringBuilder();
            sb.append("**").append(top.getCategory()).append(" — ").append(top.getQuestion()).append("**\n\n");
            sb.append(top.getAnswer());
            if (strictMatches.size() > 1) {
                CollegeFaq second = strictMatches.get(1);
                sb.append("\n\n**Related:** ").append(second.getQuestion()).append("\n").append(second.getAnswer());
            }
            return sb.toString();
        }

        return "Thank you for your question about **%s**. While I couldn't find an exact match in the quick FAQ records, our admissions team will be happy to assist!\n\n- **Helpline:** %s\n- **Email:** %s\n- Or click **Submit Enquiry** above for a callback."
                .formatted(collegeName, helpline, collegeEmail);
    }
}
