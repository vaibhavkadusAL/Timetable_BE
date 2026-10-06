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

        AuditLog log = new AuditLog(actor, action, entityName, entityId, details, status != null ? status : "SUCCESS");
        auditLogRepository.save(log);
    }

    public void log(String action, String entityName, String entityId, String details) {
        log(action, entityName, entityId, details, "SUCCESS");
    }

    public List<AuditLog> getRecentLogs() {
        return auditLogRepository.findTop100ByOrderByTimestampDesc();
    }
}
