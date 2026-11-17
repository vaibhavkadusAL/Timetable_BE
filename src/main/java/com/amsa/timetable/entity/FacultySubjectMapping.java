package com.amsa.timetable.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "faculty_subject_mappings", uniqueConstraints = {
    @UniqueConstraint(name = "uk_faculty_sub_batch_type", columnNames = {"faculty_id", "subject_id", "batch_id", "session_type"})
})
public class FacultySubjectMapping {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "faculty_id")
    private User faculty;

    @ManyToOne(optional = false)
    @JoinColumn(name = "subject_id")
    private Subject subject;

    @ManyToOne(optional = false)
    @JoinColumn(name = "batch_id")
    private BatchSection batchSection;

    @Column(nullable = false)
    private String sessionType; // "LECTURE" or "PRACTICAL"

    private String preferredDay; // e.g. "MONDAY", "TUESDAY", or null / "ANY"
    private Integer preferredPeriodNumber; // e.g. 1, 2, 3, etc. or null / 0 for "ANY"
    private String preferenceNote; // e.g. "Prefers morning slots"

    @Column(name = "is_active")
    private boolean active = true;

    @Column(name = "created_at")
    private java.time.LocalDateTime createdAt = java.time.LocalDateTime.now();

    public FacultySubjectMapping() {
        this.createdAt = java.time.LocalDateTime.now();
        this.active = true;
    }

    @PrePersist
    @PreUpdate
    public void onSaveOrUpdate() {
        if (this.createdAt == null) this.createdAt = java.time.LocalDateTime.now();
    }

    public FacultySubjectMapping(User faculty, Subject subject, BatchSection batchSection, String sessionType, String preferredDay, Integer preferredPeriodNumber, String preferenceNote) {
        this.faculty = faculty;
        this.subject = subject;
        this.batchSection = batchSection;
        this.sessionType = sessionType;
        this.preferredDay = preferredDay;
        this.preferredPeriodNumber = preferredPeriodNumber;
        this.preferenceNote = preferenceNote;
        this.active = true;
        this.createdAt = java.time.LocalDateTime.now();
    }

    // Getters and Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public User getFaculty() { return faculty; }
    public void setFaculty(User faculty) { this.faculty = faculty; }

    public Subject getSubject() { return subject; }
    public void setSubject(Subject subject) { this.subject = subject; }

    public BatchSection getBatchSection() { return batchSection; }
    public void setBatchSection(BatchSection batchSection) { this.batchSection = batchSection; }

    public String getSessionType() { return sessionType; }
    public void setSessionType(String sessionType) { this.sessionType = sessionType; }

    public String getPreferredDay() { return preferredDay; }
    public void setPreferredDay(String preferredDay) { this.preferredDay = preferredDay; }

    public Integer getPreferredPeriodNumber() { return preferredPeriodNumber; }
    public void setPreferredPeriodNumber(Integer preferredPeriodNumber) { this.preferredPeriodNumber = preferredPeriodNumber; }

    public String getPreferenceNote() { return preferenceNote; }
    public void setPreferenceNote(String preferenceNote) { this.preferenceNote = preferenceNote; }

    public boolean isActive() { return active; }
    public void setActive(boolean active) { this.active = active; }

    public java.time.LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(java.time.LocalDateTime createdAt) { this.createdAt = createdAt; }
}
