package com.amsa.timetable.dto;

import java.util.Map;

public class ChatbotTestCase {
    private int id;
    private String question;
    private String expectedIntent;
    private Map<String, String> expectedEntities;
    private String category; // "FACULTY", "SUBJECT", "ROOM", "LAB", "SCHEDULE", "TYPO", "ALIAS", "UNKNOWN"
    private String testVariation; // "EXACT", "TYPO", "SYNONYM", "COMPLEX", "EDGE_CASE"

    public ChatbotTestCase() {}

    public ChatbotTestCase(int id, String question, String expectedIntent, Map<String, String> expectedEntities, String category, String testVariation) {
        this.id = id;
        this.question = question;
        this.expectedIntent = expectedIntent;
        this.expectedEntities = expectedEntities;
        this.category = category;
        this.testVariation = testVariation;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getQuestion() { return question; }
    public void setQuestion(String question) { this.question = question; }

    public String getExpectedIntent() { return expectedIntent; }
    public void setExpectedIntent(String expectedIntent) { this.expectedIntent = expectedIntent; }

    public Map<String, String> getExpectedEntities() { return expectedEntities; }
    public void setExpectedEntities(Map<String, String> expectedEntities) { this.expectedEntities = expectedEntities; }

    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }

    public String getTestVariation() { return testVariation; }
    public void setTestVariation(String testVariation) { this.testVariation = testVariation; }
}
