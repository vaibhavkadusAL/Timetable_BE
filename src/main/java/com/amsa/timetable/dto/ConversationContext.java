package com.amsa.timetable.dto;

import java.time.Instant;
import java.util.HashMap;
import java.util.Map;

public class ConversationContext {
    private String sessionId;
    private String lastFaculty;
    private String lastFacultyId;
    private String lastSubject;
    private String lastSubjectCode;
    private String lastBatch;
    private String lastBatchId;
    private String lastRoom;
    private String lastLab;
    private String lastDay;
    private String lastTime;
    private String lastIntent;
    private String lastQuery;
    private String lastAnswer;
    private Instant lastUpdated = Instant.now();

    private Map<String, String> memoryAttributes = new HashMap<>();

    public ConversationContext() {}

    public ConversationContext(String sessionId) {
        this.sessionId = sessionId;
    }

    public void updateWithEntities(Map<String, String> entities, String intent, String query, String answer) {
        if (entities != null) {
            if (entities.containsKey("faculty")) {
                this.lastFaculty = entities.get("faculty");
                this.lastFacultyId = entities.get("facultyId");
            }
            if (entities.containsKey("subject")) {
                this.lastSubject = entities.get("subject");
                this.lastSubjectCode = entities.get("subjectCode");
            }
            if (entities.containsKey("batch")) {
                this.lastBatch = entities.get("batch");
                this.lastBatchId = entities.get("batchId");
            }
            if (entities.containsKey("room")) {
                this.lastRoom = entities.get("room");
            }
            if (entities.containsKey("lab")) {
                this.lastLab = entities.get("lab");
            }
            if (entities.containsKey("dayOfWeek")) {
                this.lastDay = entities.get("dayOfWeek");
            }
            if (entities.containsKey("time")) {
                this.lastTime = entities.get("time");
            }
        }
        if (intent != null && !intent.equals("UNKNOWN")) {
            this.lastIntent = intent;
        }
        this.lastQuery = query;
        this.lastAnswer = answer;
        this.lastUpdated = Instant.now();
    }

    public String getSessionId() {
        return sessionId;
    }

    public void setSessionId(String sessionId) {
        this.sessionId = sessionId;
    }

    public String getLastFaculty() {
        return lastFaculty;
    }

    public void setLastFaculty(String lastFaculty) {
        this.lastFaculty = lastFaculty;
    }

    public String getLastFacultyId() {
        return lastFacultyId;
    }

    public void setLastFacultyId(String lastFacultyId) {
        this.lastFacultyId = lastFacultyId;
    }

    public String getLastSubject() {
        return lastSubject;
    }

    public void setLastSubject(String lastSubject) {
        this.lastSubject = lastSubject;
    }

    public String getLastSubjectCode() {
        return lastSubjectCode;
    }

    public void setLastSubjectCode(String lastSubjectCode) {
        this.lastSubjectCode = lastSubjectCode;
    }

    public String getLastBatch() {
        return lastBatch;
    }

    public void setLastBatch(String lastBatch) {
        this.lastBatch = lastBatch;
    }

    public String getLastBatchId() {
        return lastBatchId;
    }

    public void setLastBatchId(String lastBatchId) {
        this.lastBatchId = lastBatchId;
    }

    public String getLastRoom() {
        return lastRoom;
    }

    public void setLastRoom(String lastRoom) {
        this.lastRoom = lastRoom;
    }

    public String getLastLab() {
        return lastLab;
    }

    public void setLastLab(String lastLab) {
        this.lastLab = lastLab;
    }

    public String getLastDay() {
        return lastDay;
    }

    public void setLastDay(String lastDay) {
        this.lastDay = lastDay;
    }

    public String getLastTime() {
        return lastTime;
    }

    public void setLastTime(String lastTime) {
        this.lastTime = lastTime;
    }

    public String getLastIntent() {
        return lastIntent;
    }

    public void setLastIntent(String lastIntent) {
        this.lastIntent = lastIntent;
    }

    public String getLastQuery() {
        return lastQuery;
    }

    public void setLastQuery(String lastQuery) {
        this.lastQuery = lastQuery;
    }

    public String getLastAnswer() {
        return lastAnswer;
    }

    public void setLastAnswer(String lastAnswer) {
        this.lastAnswer = lastAnswer;
    }

    public Instant getLastUpdated() {
        return lastUpdated;
    }

    public void setLastUpdated(Instant lastUpdated) {
        this.lastUpdated = lastUpdated;
    }

    public Map<String, String> getMemoryAttributes() {
        return memoryAttributes;
    }

    public void setMemoryAttributes(Map<String, String> memoryAttributes) {
        this.memoryAttributes = memoryAttributes;
    }
}
