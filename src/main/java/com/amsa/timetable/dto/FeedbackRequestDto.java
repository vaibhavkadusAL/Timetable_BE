package com.amsa.timetable.dto;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public class FeedbackRequestDto {

    @Size(max = 500, message = "Question must not exceed 500 characters")
    private String question;

    @Size(max = 64, message = "Intent must not exceed 64 characters")
    private String detectedIntent;

    @Size(max = 1500, message = "Response text must not exceed 1500 characters")
    private String responseText;

    @DecimalMin("0.0")
    @DecimalMax("1.0")
    private Double confidence;

    @Pattern(regexp = "^(THUMBS_UP|THUMBS_DOWN)?$", message = "Feedback type must be THUMBS_UP or THUMBS_DOWN")
    private String feedbackType;

    @Size(max = 64, message = "Corrected intent must not exceed 64 characters")
    private String correctedIntent;

    public FeedbackRequestDto() {}

    public String getQuestion() { return question; }
    public void setQuestion(String question) { this.question = question; }

    public String getDetectedIntent() { return detectedIntent; }
    public void setDetectedIntent(String detectedIntent) { this.detectedIntent = detectedIntent; }

    public String getResponseText() { return responseText; }
    public void setResponseText(String responseText) { this.responseText = responseText; }

    public Double getConfidence() { return confidence; }
    public void setConfidence(Double confidence) { this.confidence = confidence; }

    public String getFeedbackType() { return feedbackType; }
    public void setFeedbackType(String feedbackType) { this.feedbackType = feedbackType; }

    public String getCorrectedIntent() { return correctedIntent; }
    public void setCorrectedIntent(String correctedIntent) { this.correctedIntent = correctedIntent; }
}
