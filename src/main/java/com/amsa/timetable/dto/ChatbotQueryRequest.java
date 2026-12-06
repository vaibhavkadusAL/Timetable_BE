package com.amsa.timetable.dto;

import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public class ChatbotQueryRequest {

    @Size(max = 500, message = "Query must not exceed 500 characters")
    private String query;

    @Size(max = 500, message = "Message must not exceed 500 characters")
    private String message;

    @Size(max = 500, message = "Text must not exceed 500 characters")
    private String text;

    @Size(max = 80, message = "Session ID must not exceed 80 characters")
    @Pattern(regexp = "^[a-zA-Z0-9._-]*$", message = "Session ID contains invalid characters")
    private String sessionId;

    public ChatbotQueryRequest() {}
    public ChatbotQueryRequest(String query) { this.query = query; }
    public ChatbotQueryRequest(String query, String sessionId) {
        this.query = query;
        this.sessionId = sessionId;
    }

    public String getQuery() {
        if (query != null && !query.trim().isEmpty()) return query;
        if (message != null && !message.trim().isEmpty()) return message;
        if (text != null && !text.trim().isEmpty()) return text;
        return "";
    }
    public void setQuery(String query) { this.query = query; }

    public String getMessage() { return getQuery(); }
    public void setMessage(String message) { this.message = message; }

    public String getText() { return getQuery(); }
    public void setText(String text) { this.text = text; }

    public String getSessionId() { return (sessionId != null && !sessionId.isBlank()) ? sessionId.trim() : "default_session"; }
    public void setSessionId(String sessionId) { this.sessionId = sessionId; }
}
