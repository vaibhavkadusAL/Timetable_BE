package com.amsa.timetable.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "academic_years")
public class AcademicYear {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true, nullable = false)
    private String yearCode; // e.g. "2026-27", "2025-26"

    @Column(nullable = false)
    private String term; // e.g. "ODD_SEMESTER", "EVEN_SEMESTER", "ANNUAL"

    private boolean isCurrent = false;
    private String startDate; // e.g. "2026-07-01"
    private String endDate;   // e.g. "2026-12-31"

    private LocalDateTime createdAt = LocalDateTime.now();

    public AcademicYear() {}

    @PrePersist
    public void onCreate() {
        if (this.createdAt == null) {
            this.createdAt = LocalDateTime.now();
        }
    }

    public AcademicYear(String yearCode, String term, boolean isCurrent, String startDate, String endDate) {
        this.yearCode = yearCode;
        this.term = term;
        this.isCurrent = isCurrent;
        this.startDate = startDate;
        this.endDate = endDate;
        this.createdAt = LocalDateTime.now();
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getYearCode() { return yearCode; }
    public void setYearCode(String yearCode) { this.yearCode = yearCode; }

    public String getTerm() { return term; }
    public void setTerm(String term) { this.term = term; }

    public boolean isCurrent() { return isCurrent; }
    public void setCurrent(boolean current) { isCurrent = current; }

    public String getStartDate() { return startDate; }
    public void setStartDate(String startDate) { this.startDate = startDate; }

    public String getEndDate() { return endDate; }
    public void setEndDate(String endDate) { this.endDate = endDate; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
}
