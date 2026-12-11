package com.college.chatbot.repository;

import com.college.chatbot.model.CollegeFaq;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface CollegeFaqRepository extends JpaRepository<CollegeFaq, Long> {

    List<CollegeFaq> findByCategoryIgnoreCaseOrderByIdAsc(String category);

    @Query("""
            SELECT f FROM CollegeFaq f
            WHERE LOWER(f.question) LIKE LOWER(CONCAT('%', :term, '%'))
               OR LOWER(f.answer) LIKE LOWER(CONCAT('%', :term, '%'))
               OR LOWER(f.category) LIKE LOWER(CONCAT('%', :term, '%'))
               OR LOWER(COALESCE(f.keywords, '')) LIKE LOWER(CONCAT('%', :term, '%'))
            """)
    List<CollegeFaq> searchByTerm(@Param("term") String term);
}
