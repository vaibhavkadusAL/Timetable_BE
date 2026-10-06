package com.amsa.timetable.dto;

public class FeedbackRequestDto {
    private String question;
    private String detectedIntent;
    private String responseText;
    private Double confidence;
    private String feedbackType; // THUMBS_UP, THUMBS_DOWN
    private String correctedIntent;

    public FeedbackRequestDto() {}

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
}
