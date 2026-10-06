package com.amsa.timetable.dto;

public class ChatbotQueryRequest {
    private String query;

    public ChatbotQueryRequest() {}
    public ChatbotQueryRequest(String query) { this.query = query; }

    public String getQuery() { return query; }
    public void setQuery(String query) { this.query = query; }
}
