package com.amsa.timetable.repository;

import com.amsa.timetable.entity.ChatbotFeedback;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ChatbotFeedbackRepository extends JpaRepository<ChatbotFeedback, Long> {
    List<ChatbotFeedback> findAllByOrderByCreatedAtDesc();
    List<ChatbotFeedback> findByFeedbackType(String feedbackType);
    long countByFeedbackType(String feedbackType);
}
