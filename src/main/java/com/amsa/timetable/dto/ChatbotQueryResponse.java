package com.amsa.timetable.dto;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class ChatbotQueryResponse {
    private String query;
    private String intent;
    private double confidence;
    private Map<String, String> entities = new HashMap<>();
    private String answer;
    private List<TimetableSlotDto> matchedSlots = new ArrayList<>();
    private boolean isAmbiguous = false;
    private List<String> suggestions = new ArrayList<>();
    private long responseTimeMs;
    private boolean offlineCompliant = true;

    public ChatbotQueryResponse() {}

    public ChatbotQueryResponse(String query, String intent, double confidence, Map<String, String> entities, String answer) {
        this.query = query;
        this.intent = intent;
        this.confidence = confidence;
        this.entities = entities;
        this.answer = answer;
    }

    // Getters and Setters
    public String getQuery() { return query; }
    public void setQuery(String query) { this.query = query; }

    public String getIntent() { return intent; }
    public void setIntent(String intent) { this.intent = intent; }

    public double getConfidence() { return confidence; }
    public void setConfidence(double confidence) { this.confidence = confidence; }

    public Map<String, String> getEntities() { return entities; }
    public void setEntities(Map<String, String> entities) { this.entities = entities; }

    public String getAnswer() { return answer; }
    public void setAnswer(String answer) { this.answer = answer; }

    public String getReply() { return answer; }
    public void setReply(String reply) { this.answer = reply; }

    public String getResponse() { return answer; }
    public void setResponse(String response) { this.answer = response; }

    public List<TimetableSlotDto> getMatchedSlots() { return matchedSlots; }
    public void setMatchedSlots(List<TimetableSlotDto> matchedSlots) { this.matchedSlots = matchedSlots; }

    public boolean isAmbiguous() { return isAmbiguous; }
    public void setAmbiguous(boolean ambiguous) { isAmbiguous = ambiguous; }

    public List<String> getSuggestions() { return suggestions; }
    public void setSuggestions(List<String> suggestions) { this.suggestions = suggestions; }

    public long getResponseTimeMs() { return responseTimeMs; }
    public void setResponseTimeMs(long responseTimeMs) { this.responseTimeMs = responseTimeMs; }

    public boolean isOfflineCompliant() { return offlineCompliant; }
    public void setOfflineCompliant(boolean offlineCompliant) { this.offlineCompliant = offlineCompliant; }
}
