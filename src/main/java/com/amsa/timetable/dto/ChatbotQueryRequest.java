package com.amsa.timetable.dto;

public class ChatbotQueryRequest {
    private String query;
    private String sessionId;

    public ChatbotQueryRequest() {}
    public ChatbotQueryRequest(String query) { this.query = query; }
    public ChatbotQueryRequest(String query, String sessionId) {
        this.query = query;
        this.sessionId = sessionId;
    }

    public String getQuery() { return query; }
    public void setQuery(String query) { this.query = query; }

    public String getSessionId() { return sessionId; }
    public void setSessionId(String sessionId) { this.sessionId = sessionId; }
}
