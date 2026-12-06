package com.amsa.timetable.service;

import com.amsa.timetable.entity.AuditLog;
import com.amsa.timetable.repository.AuditLogRepository;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class AuditService {

    private final AuditLogRepository auditLogRepository;

    public AuditService(AuditLogRepository auditLogRepository) {
        this.auditLogRepository = auditLogRepository;
    }

    public void log(String action, String entityName, String entityId, String details, String status) {
        String actor = "SYSTEM";
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth != null && auth.isAuthenticated() && !auth.getName().equals("anonymousUser")) {
            actor = auth.getName();
        }

        String safeAction = sanitize(action, 100);
        String safeEntity = sanitize(entityName, 100);
        String safeId = sanitize(entityId, 100);
        String safeDetails = sanitize(details, 500);
        String safeStatus = sanitize(status != null ? status : "SUCCESS", 40);

        AuditLog log = new AuditLog(actor, safeAction, safeEntity, safeId, safeDetails, safeStatus);
        auditLogRepository.save(log);
    }

    private static String sanitize(String input, int maxLen) {
        if (input == null) return null;
        String cleaned = input.replaceAll("[\\r\\n\\t\\p{Cntrl}]", " ").trim();
        return cleaned.length() > maxLen ? cleaned.substring(0, maxLen) : cleaned;
    }

    public void log(String action, String entityName, String entityId, String details) {
        log(action, entityName, entityId, details, "SUCCESS");
    }

    public List<AuditLog> getRecentLogs() {
        return auditLogRepository.findTop100ByOrderByTimestampDesc();
    }
}
