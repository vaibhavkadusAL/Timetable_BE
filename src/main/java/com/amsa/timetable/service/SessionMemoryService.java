package com.amsa.timetable.service;

import com.amsa.timetable.dto.ConversationContext;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.time.Instant;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class SessionMemoryService {

    private final Map<String, ConversationContext> sessions = new ConcurrentHashMap<>();
    private static final Duration SESSION_TIMEOUT = Duration.ofMinutes(30);

    public ConversationContext getOrCreateContext(String sessionId) {
        if (sessionId == null || sessionId.trim().isEmpty()) {
            sessionId = "default_session";
        }
        cleanupExpiredSessions();
        return sessions.computeIfAbsent(sessionId, ConversationContext::new);
    }

    public void updateContext(String sessionId, Map<String, String> entities, String intent, String query, String answer) {
        ConversationContext context = getOrCreateContext(sessionId);
        context.updateWithEntities(entities, intent, query, answer);
    }

    public void enrichEntitiesWithContext(String sessionId, String normalizedText, Map<String, String> entities) {
        ConversationContext context = getOrCreateContext(sessionId);

        // 1. Follow-up "his timetable" / "her timetable" / "his schedule"
        if ((normalizedText.contains("his timetable") || normalizedText.contains("her timetable") ||
             normalizedText.contains("his schedule") || normalizedText.contains("her schedule") ||
             normalizedText.contains("his classes") || normalizedText.contains("her classes") ||
             normalizedText.equals("show his timetable") || normalizedText.equals("show his schedule")) &&
            !entities.containsKey("faculty") && context.getLastFaculty() != null) {
            entities.put("faculty", context.getLastFaculty());
            if (context.getLastFacultyId() != null) {
                entities.put("facultyId", context.getLastFacultyId());
            }
        }

        // 2. Follow-up "which room" / "where is it" / "room number"
        if ((normalizedText.contains("which room") || normalizedText.contains("what room") ||
             normalizedText.contains("where is it") || normalizedText.contains("where is the class") ||
             normalizedText.contains("where does it happen")) &&
            !entities.containsKey("subject") && context.getLastSubject() != null) {
            entities.put("subject", context.getLastSubject());
            if (context.getLastSubjectCode() != null) {
                entities.put("subjectCode", context.getLastSubjectCode());
            }
        }

        // 3. Follow-up "what about wednesday" / "on friday" / "tuesday timetable"
        if ((normalizedText.startsWith("what about") || normalizedText.startsWith("how about") || normalizedText.startsWith("and on")) &&
            entities.containsKey("dayOfWeek")) {
            if (!entities.containsKey("faculty") && context.getLastFaculty() != null) {
                entities.put("faculty", context.getLastFaculty());
            } else if (!entities.containsKey("batch") && context.getLastBatch() != null) {
                entities.put("batch", context.getLastBatch());
            }
        }

        // 4. Follow-up "who teaches it" / "who teaches that"
        if ((normalizedText.contains("who teaches it") || normalizedText.contains("who teaches that") ||
             normalizedText.contains("who takes it") || normalizedText.contains("faculty for it")) &&
            !entities.containsKey("subject") && context.getLastSubject() != null) {
            entities.put("subject", context.getLastSubject());
        }
    }

    private void cleanupExpiredSessions() {
        Instant now = Instant.now();
        sessions.entrySet().removeIf(entry ->
                Duration.between(entry.getValue().getLastUpdated(), now).compareTo(SESSION_TIMEOUT) > 0
        );
    }
}
