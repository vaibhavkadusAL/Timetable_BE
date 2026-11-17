package com.amsa.timetable.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "subject_hour_allocations", uniqueConstraints = {
    @UniqueConstraint(columnNames = {"subject_id", "batch_id"})
})
public class SubjectHourAllocation {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "subject_id")
    private Subject subject;

    @ManyToOne(optional = false)
    @JoinColumn(name = "batch_id")
    private BatchSection batchSection;

    @Column(nullable = false)
    private Integer requiredWeeklyLectureHours = 3; // e.g. 3 or 4 hours

    @Column(nullable = false)
    private Integer requiredWeeklyPracticalHours = 0; // e.g. 2 or 4 hours (in 2-hr lab blocks)

    @Column(name = "created_at")
    private java.time.LocalDateTime createdAt = java.time.LocalDateTime.now();

    public SubjectHourAllocation() {
        this.createdAt = java.time.LocalDateTime.now();
    }

    @PrePersist
    public void onCreate() {
        if (this.createdAt == null) this.createdAt = java.time.LocalDateTime.now();
    }

    public SubjectHourAllocation(Subject subject, BatchSection batchSection, Integer requiredWeeklyLectureHours, Integer requiredWeeklyPracticalHours) {
        this.subject = subject;
        this.batchSection = batchSection;
        this.requiredWeeklyLectureHours = requiredWeeklyLectureHours;
        this.requiredWeeklyPracticalHours = requiredWeeklyPracticalHours;
        this.createdAt = java.time.LocalDateTime.now();
    }

    // Getters and Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Subject getSubject() { return subject; }
    public void setSubject(Subject subject) { this.subject = subject; }

    public BatchSection getBatchSection() { return batchSection; }
    public void setBatchSection(BatchSection batchSection) { this.batchSection = batchSection; }

    public Integer getRequiredWeeklyLectureHours() { return requiredWeeklyLectureHours; }
    public void setRequiredWeeklyLectureHours(Integer requiredWeeklyLectureHours) { this.requiredWeeklyLectureHours = requiredWeeklyLectureHours; }

    public Integer getRequiredWeeklyPracticalHours() { return requiredWeeklyPracticalHours; }
    public void setRequiredWeeklyPracticalHours(Integer requiredWeeklyPracticalHours) { this.requiredWeeklyPracticalHours = requiredWeeklyPracticalHours; }

    public java.time.LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(java.time.LocalDateTime createdAt) { this.createdAt = createdAt; }

    public Integer getTotalRequiredHours() {
        return (requiredWeeklyLectureHours != null ? requiredWeeklyLectureHours : 0) +
               (requiredWeeklyPracticalHours != null ? requiredWeeklyPracticalHours : 0);
    }
}
