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
    private static final int MAX_SESSIONS = 2000;

    public ConversationContext getOrCreateContext(String sessionId) {
        return getOrCreateContext("anon", sessionId);
    }

    public ConversationContext getOrCreateContext(String principalScope, String sessionId) {
        String scopedKey = buildScopedKey(principalScope, sessionId);
        cleanupExpiredSessions();
        if (sessions.size() >= MAX_SESSIONS && !sessions.containsKey(scopedKey)) {
            evictOldestSession();
        }
        return sessions.computeIfAbsent(scopedKey, ConversationContext::new);
    }

    public void updateContext(String sessionId, Map<String, String> entities, String intent, String query, String answer) {
        updateContext("anon", sessionId, entities, intent, query, answer);
    }

    public void updateContext(String principalScope, String sessionId, Map<String, String> entities, String intent, String query, String answer) {
        ConversationContext context = getOrCreateContext(principalScope, sessionId);
        context.updateWithEntities(entities, intent, query, answer);
    }

    public void enrichEntitiesWithContext(String sessionId, String normalizedText, Map<String, String> entities) {
        enrichEntitiesWithContext("anon", sessionId, normalizedText, entities);
    }

    public void enrichEntitiesWithContext(String principalScope, String sessionId, String normalizedText, Map<String, String> entities) {
        ConversationContext context = getOrCreateContext(principalScope, sessionId);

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

    private String buildScopedKey(String principalScope, String sessionId) {
        String cleanScope = (principalScope == null || principalScope.isBlank())
                ? "anon"
                : principalScope.trim().replaceAll("[^a-zA-Z0-9._:-]", "");
        String cleanSession = (sessionId == null || sessionId.isBlank())
                ? "default_session"
                : sessionId.trim().replaceAll("[^a-zA-Z0-9._-]", "");
        if (cleanSession.length() > 64) {
            cleanSession = cleanSession.substring(0, 64);
        }
        return cleanScope + ":" + cleanSession;
    }

    private void cleanupExpiredSessions() {
        Instant now = Instant.now();
        sessions.entrySet().removeIf(entry ->
                Duration.between(entry.getValue().getLastUpdated(), now).compareTo(SESSION_TIMEOUT) > 0
        );
    }

    private void evictOldestSession() {
        String oldestKey = null;
        Instant oldestTime = Instant.MAX;
        for (Map.Entry<String, ConversationContext> e : sessions.entrySet()) {
            if (e.getValue().getLastUpdated().isBefore(oldestTime)) {
                oldestTime = e.getValue().getLastUpdated();
                oldestKey = e.getKey();
            }
        }
        if (oldestKey != null) {
            sessions.remove(oldestKey);
        }
    }
}
