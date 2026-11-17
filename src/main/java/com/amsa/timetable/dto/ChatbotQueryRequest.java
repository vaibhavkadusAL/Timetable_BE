package com.amsa.timetable.dto;

public class ChatbotQueryRequest {
    private String query;
    private String message;
    private String text;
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

    public String getSessionId() { return sessionId != null ? sessionId : "default_session"; }
    public void setSessionId(String sessionId) { this.sessionId = sessionId; }
}
