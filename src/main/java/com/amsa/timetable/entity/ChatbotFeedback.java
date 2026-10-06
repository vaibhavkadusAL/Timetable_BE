package com.amsa.timetable.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "chatbot_feedback")
public class ChatbotFeedback {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "username")
    private String username;

    @Column(name = "user_role")
    private String userRole;

    @Column(name = "question", length = 1000, nullable = false)
    private String question;

    @Column(name = "detected_intent", length = 100)
    private String detectedIntent;

    @Column(name = "response_text", length = 3000)
    private String responseText;

    @Column(name = "confidence")
    private Double confidence;

    @Column(name = "feedback_type", length = 20) // THUMBS_UP, THUMBS_DOWN
    private String feedbackType;

    @Column(name = "corrected_intent", length = 100)
    private String correctedIntent;

    @Column(name = "admin_approved")
    private Boolean adminApproved = false;

    @Column(name = "created_at")
    private LocalDateTime createdAt = LocalDateTime.now();

    public ChatbotFeedback() {}

    @PrePersist
    public void onCreate() {
        if (this.createdAt == null) {
            this.createdAt = LocalDateTime.now();
        }
    }

    public ChatbotFeedback(String username, String userRole, String question, String detectedIntent,
                           String responseText, Double confidence, String feedbackType, String correctedIntent) {
        this.username = username;
        this.userRole = userRole;
        this.question = question;
        this.detectedIntent = detectedIntent;
        this.responseText = responseText;
        this.confidence = confidence;
        this.feedbackType = feedbackType;
        this.correctedIntent = correctedIntent;
        this.createdAt = LocalDateTime.now();
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getUserRole() {
        return userRole;
    }

    public void setUserRole(String userRole) {
        this.userRole = userRole;
    }

    public String getQuestion() {
        return question;
    }

    public void setQuestion(String question) {
        this.question = question;
    }

    public String getDetectedIntent() {
        return detectedIntent;
    }

    public void setDetectedIntent(String detectedIntent) {
        this.detectedIntent = detectedIntent;
    }

    public String getResponseText() {
        return responseText;
    }

    public void setResponseText(String responseText) {
        this.responseText = responseText;
    }

    public Double getConfidence() {
        return confidence;
    }

    public void setConfidence(Double confidence) {
        this.confidence = confidence;
    }

    public String getFeedbackType() {
        return feedbackType;
    }

    public void setFeedbackType(String feedbackType) {
        this.feedbackType = feedbackType;
    }

    public String getCorrectedIntent() {
        return correctedIntent;
    }

    public void setCorrectedIntent(String correctedIntent) {
        this.correctedIntent = correctedIntent;
    }

    public Boolean getAdminApproved() {
        return adminApproved;
    }

    public void setAdminApproved(Boolean adminApproved) {
        this.adminApproved = adminApproved;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
}
