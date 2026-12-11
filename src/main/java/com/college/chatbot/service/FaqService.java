package com.college.chatbot.service;

import com.college.chatbot.dto.FaqRequest;
import com.college.chatbot.model.CollegeFaq;
import com.college.chatbot.repository.CollegeFaqRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.stream.Collectors;

@Service
public class FaqService {

    private static final Set<String> STOP_WORDS = Set.of(
            "what", "is", "the", "are", "how", "can", "i", "for", "to", "in", "of",
            "and", "or", "a", "an", "do", "you", "have", "about", "tell", "me", "please", "college"
    );

    private final CollegeFaqRepository faqRepository;

    public FaqService(CollegeFaqRepository faqRepository) {
        this.faqRepository = faqRepository;
    }

    public List<CollegeFaq> getAllFaqs() {
        return faqRepository.findAll();
    }

    public List<CollegeFaq> searchFaqs(String query) {
        if (query == null || query.isBlank()) {
            return faqRepository.findAll();
        }
        return faqRepository.searchByTerm(query.trim());
    }

    @Transactional
    public CollegeFaq createFaq(FaqRequest request) {
        CollegeFaq faq = new CollegeFaq(
                request.category().trim(),
                request.question().trim(),
                request.answer().trim(),
                request.keywords() == null ? "" : request.keywords().trim()
        );
        return faqRepository.save(faq);
    }

    @Transactional
    public void deleteFaq(Long id) {
        faqRepository.deleteById(id);
    }

    /**
     * Finds the top matching FAQs from MySQL by scoring token overlaps against
     * question, category, keywords, and answer text.
     */
    public List<CollegeFaq> findRelevantFaqs(String userMessage, int limit) {
        List<CollegeFaq> allFaqs = faqRepository.findAll();
        if (userMessage == null || userMessage.isBlank() || allFaqs.isEmpty()) {
            return allFaqs.stream().limit(limit).toList();
        }

        List<String> tokens = Arrays.stream(userMessage.toLowerCase().split("[^a-z0-9]+"))
                .filter(t -> t.length() > 1 && !STOP_WORDS.contains(t))
                .distinct()
                .toList();

        if (tokens.isEmpty()) {
            return allFaqs.stream().limit(limit).toList();
        }

        return allFaqs.stream()
                .map(faq -> Map.entry(faq, scoreFaq(faq, tokens)))
                .filter(entry -> entry.getValue() > 0)
                .sorted((a, b) -> Integer.compare(b.getValue(), a.getValue()))
                .limit(limit)
                .map(Map.Entry::getKey)
                .collect(Collectors.toList());
    }

    private int scoreFaq(CollegeFaq faq, List<String> tokens) {
        String category = safeLower(faq.getCategory());
        String question = safeLower(faq.getQuestion());
        String keywords = safeLower(faq.getKeywords());
        String answer = safeLower(faq.getAnswer());

        int score = 0;
        for (String token : tokens) {
            if (keywords.contains(token)) score += 4;
            if (question.contains(token)) score += 3;
            if (category.contains(token)) score += 3;
            if (answer.contains(token)) score += 1;
        }
        return score;
    }

    private String safeLower(String value) {
        return value == null ? "" : value.toLowerCase();
    }
}
