package com.amsa.timetable.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "academic_years")
public class AcademicYear {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "year_code", unique = true, nullable = false)
    private String yearCode = "2026-27"; // e.g. "2026-27", "2025-26"

    @Column(nullable = false)
    private String term = "ODD_SEMESTER"; // e.g. "ODD_SEMESTER", "EVEN_SEMESTER", "ANNUAL"

    private boolean isCurrent = false;
    private String startDate = "2026-07-01"; // e.g. "2026-07-01"
    private String endDate = "2027-06-30";   // e.g. "2026-12-31"

    private LocalDateTime createdAt = LocalDateTime.now();

    public AcademicYear() {
        if (this.term == null) this.term = "ODD_SEMESTER";
        if (this.yearCode == null) this.yearCode = "2026-27";
        if (this.createdAt == null) this.createdAt = LocalDateTime.now();
    }

    @PrePersist
    @PreUpdate
    public void onCreate() {
        if (this.createdAt == null) {
            this.createdAt = LocalDateTime.now();
        }
        if (this.term == null || this.term.trim().isEmpty()) {
            this.term = "ODD_SEMESTER";
        }
        if (this.yearCode == null || this.yearCode.trim().isEmpty()) {
            this.yearCode = "2026-27";
        }
    }

    public AcademicYear(String yearCode, String term, boolean isCurrent, String startDate, String endDate) {
        this.yearCode = (yearCode != null && !yearCode.trim().isEmpty()) ? yearCode : "2026-27";
        this.term = (term != null && !term.trim().isEmpty()) ? term : "ODD_SEMESTER";
        this.isCurrent = isCurrent;
        this.startDate = startDate;
        this.endDate = endDate;
        this.createdAt = LocalDateTime.now();
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getYearCode() { return yearCode; }
    public void setYearCode(String yearCode) {
        if (yearCode != null && !yearCode.trim().isEmpty()) {
            this.yearCode = yearCode;
        }
    }

    // Alias for frontend compatibility (yearName <-> yearCode)
    public String getYearName() { return yearCode; }
    public void setYearName(String yearName) {
        if (yearName != null && !yearName.trim().isEmpty()) {
            this.yearCode = yearName;
        }
    }

    public String getTerm() { return term != null ? term : "ODD_SEMESTER"; }
    public void setTerm(String term) {
        this.term = (term != null && !term.trim().isEmpty()) ? term : "ODD_SEMESTER";
    }

    public boolean isCurrent() { return isCurrent; }
    public void setCurrent(boolean current) { isCurrent = current; }

    public String getStartDate() { return startDate; }
    public void setStartDate(String startDate) { this.startDate = startDate; }

    public String getEndDate() { return endDate; }
    public void setEndDate(String endDate) { this.endDate = endDate; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
}
