package com.amsa.timetable.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "subjects")
public class Subject {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String subjectCode; // e.g. "BCA-301", "CS-502"

    @Column(nullable = false)
    private String subjectName; // e.g. "Core Java Programming", "Data Structures & Algorithms"

    @Column(nullable = false)
    private String course; // e.g. "BCA", "B.Tech CSE"

    @Column(nullable = false)
    private Integer semester; // e.g. 3

    private String department;
    private boolean practicalSupported; // true if it requires lab sessions

    @Column(name = "created_at")
    private java.time.LocalDateTime createdAt = java.time.LocalDateTime.now();

    @Column(name = "code")
    private String legacyCode;

    @Column(name = "name")
    private String legacyName;

    @Column(name = "status")
    private String status = "ACTIVE";

    @Column(name = "subject_type")
    private String legacySubjectType;

    public Subject() {
        this.createdAt = java.time.LocalDateTime.now();
        this.status = "ACTIVE";
    }

    @PrePersist
    @PreUpdate
    public void onSaveOrUpdate() {
        if (this.createdAt == null) this.createdAt = java.time.LocalDateTime.now();
        if (this.status == null) this.status = "ACTIVE";
        if (this.legacyCode == null && this.subjectCode != null) this.legacyCode = this.subjectCode;
        if (this.legacyName == null && this.subjectName != null) this.legacyName = this.subjectName;
        if (this.subjectCode == null && this.legacyCode != null) this.subjectCode = this.legacyCode;
        if (this.subjectName == null && this.legacyName != null) this.subjectName = this.legacyName;
        if (this.legacySubjectType == null) {
            this.legacySubjectType = this.practicalSupported ? "BOTH" : "THEORY";
        }
    }

    public Subject(String subjectCode, String subjectName, String course, Integer semester, String department, boolean practicalSupported) {
        this.subjectCode = subjectCode;
        this.subjectName = subjectName;
        this.legacyCode = subjectCode;
        this.legacyName = subjectName;
        this.course = course;
        this.semester = semester;
        this.department = department;
        this.practicalSupported = practicalSupported;
        this.legacySubjectType = practicalSupported ? "BOTH" : "THEORY";
        this.status = "ACTIVE";
        this.createdAt = java.time.LocalDateTime.now();
    }

    // Getters and Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getSubjectCode() { return subjectCode != null ? subjectCode : legacyCode; }
    public void setSubjectCode(String subjectCode) { 
        this.subjectCode = subjectCode; 
        this.legacyCode = subjectCode;
    }

    public String getSubjectName() { return subjectName != null ? subjectName : legacyName; }
    public void setSubjectName(String subjectName) { 
        this.subjectName = subjectName; 
        this.legacyName = subjectName;
    }

    public String getCourse() { return course; }
    public void setCourse(String course) { this.course = course; }

    public Integer getSemester() { return semester; }
    public void setSemester(Integer semester) { this.semester = semester; }

    public String getDepartment() { return department; }
    public void setDepartment(String department) { this.department = department; }

    public boolean isPracticalSupported() { return practicalSupported; }
    public void setPracticalSupported(boolean practicalSupported) { 
        this.practicalSupported = practicalSupported; 
        this.legacySubjectType = practicalSupported ? "BOTH" : "THEORY";
    }

    public java.time.LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(java.time.LocalDateTime createdAt) { this.createdAt = createdAt; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
}
