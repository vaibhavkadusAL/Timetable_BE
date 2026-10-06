package com.amsa.timetable.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "audit_logs")
public class AuditLog {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String actor; // username / role

    @Column(nullable = false)
    private String action; // "CREATE_ROOM", "GENERATE_TIMETABLE", "MANUAL_OVERRIDE", "LOGIN_SUCCESS", "CSV_IMPORT", etc.

    private String entityName; // "Room", "Timetable", "Faculty", etc.

    @Column(name = "entity_type")
    private String entityType;

    private String entityId;

    @Column(nullable = false)
    private LocalDateTime timestamp;

    @Column(length = 2000)
    private String details; // Description or before/after snapshot

    @Column(length = 2000)
    private String description;

    private String status = "SUCCESS"; // "SUCCESS", "FAILURE", "WARNING"

    public AuditLog() {
        this.timestamp = LocalDateTime.now();
        this.entityName = "SYSTEM";
        this.entityType = "SYSTEM";
        this.details = "";
        this.description = "";
    }

    public AuditLog(String actor, String action, String entityName, String entityId, String details, String status) {
        this.actor = actor;
        this.action = action;
        this.entityName = entityName != null ? entityName : "SYSTEM";
        this.entityType = entityName != null ? entityName : "SYSTEM";
        this.entityId = entityId;
        this.timestamp = LocalDateTime.now();
        this.details = details != null ? details : "";
        this.description = details != null ? details : "";
        this.status = status;
    }

    // Getters and Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getActor() { return actor; }
    public void setActor(String actor) { this.actor = actor; }

    public String getAction() { return action; }
    public void setAction(String action) { this.action = action; }

    public String getEntityName() { return entityName; }
    public void setEntityName(String entityName) { this.entityName = entityName; }

    public String getEntityType() { return entityType; }
    public void setEntityType(String entityType) { this.entityType = entityType; }

    public String getEntityId() { return entityId; }
    public void setEntityId(String entityId) { this.entityId = entityId; }

    public LocalDateTime getTimestamp() { return timestamp; }
    public void setTimestamp(LocalDateTime timestamp) { this.timestamp = timestamp; }

    public String getDetails() { return details; }
    public void setDetails(String details) { this.details = details; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
}
