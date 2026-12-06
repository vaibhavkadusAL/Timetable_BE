package com.amsa.timetable.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "timetable_entries")
public class TimetableEntry {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String dayOfWeek; // "MONDAY", "TUESDAY", "WEDNESDAY", "THURSDAY", "FRIDAY", "SATURDAY"

    @Column(nullable = false)
    private String startTime; // e.g. "09:00"

    @Column(nullable = false)
    private String endTime; // e.g. "10:00" or "11:00"

    @Column(nullable = false)
    private Integer periodNumber; // 1, 2, 3, etc.

    @Column(nullable = false)
    private Integer durationHours; // 1 for lecture, 2 for practical block

    @ManyToOne(optional = false)
    @JoinColumn(name = "batch_id")
    private BatchSection batchSection;

    @ManyToOne(optional = false)
    @JoinColumn(name = "subject_id")
    private Subject subject;

    @ManyToOne(optional = false)
    @JoinColumn(name = "faculty_id")
    private User faculty;

    @ManyToOne
    @JoinColumn(name = "room_id")
    private Room room; // Used for LECTURE

    @ManyToOne
    @JoinColumn(name = "lab_id")
    private Lab lab; // Used for PRACTICAL

    @Column(nullable = false)
    private String sessionType; // "LECTURE" or "PRACTICAL"

    @Column(name = "academic_year")
    private String academicYear = "2026-27";

    @Column(name = "status")
    private String status = "FINALIZED";

    @Column(name = "`day`")
    private String legacyDay;

    @Column(name = "period_id")
    private Long periodId = 1L;

    private boolean isLocked = false; // Prevents auto-regeneration overriding manual adjustments
    private Integer timetableVersion = 1;

    private LocalDateTime createdAt = LocalDateTime.now();

    public TimetableEntry() {
        this.createdAt = LocalDateTime.now();
        this.academicYear = "2026-27";
        this.status = "FINALIZED";
        this.periodId = 1L;
    }

    @PrePersist
    @PreUpdate
    public void onSaveOrUpdate() {
        if (this.createdAt == null) this.createdAt = LocalDateTime.now();
        if (this.academicYear == null) this.academicYear = "2026-27";
        if (this.status == null) this.status = "FINALIZED";
        if (this.periodId == null) {
            this.periodId = this.periodNumber != null ? Long.valueOf(this.periodNumber) : 1L;
        }
        if (this.legacyDay == null && this.dayOfWeek != null) this.legacyDay = this.dayOfWeek;
        if (this.dayOfWeek == null && this.legacyDay != null) this.dayOfWeek = this.legacyDay;
    }

    public TimetableEntry(String dayOfWeek, String startTime, String endTime, Integer periodNumber, Integer durationHours,
                          BatchSection batchSection, Subject subject, User faculty, Room room, Lab lab,
                          String sessionType, Integer timetableVersion) {
        this.dayOfWeek = dayOfWeek;
        this.legacyDay = dayOfWeek;
        this.startTime = startTime;
        this.endTime = endTime;
        this.periodNumber = periodNumber;
        this.periodId = periodNumber != null ? Long.valueOf(periodNumber) : 1L;
        this.durationHours = durationHours;
        this.batchSection = batchSection;
        this.subject = subject;
        this.faculty = faculty;
        this.room = room;
        this.lab = lab;
        this.sessionType = sessionType;
        this.timetableVersion = timetableVersion;
        this.academicYear = "2026-27";
        this.status = "FINALIZED";
        this.createdAt = LocalDateTime.now();
    }

    // Getters and Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getDayOfWeek() { return dayOfWeek != null ? dayOfWeek : legacyDay; }
    public void setDayOfWeek(String dayOfWeek) { 
        this.dayOfWeek = dayOfWeek; 
        this.legacyDay = dayOfWeek;
    }

    public String getStartTime() { return startTime; }
    public void setStartTime(String startTime) { this.startTime = startTime; }

    public String getEndTime() { return endTime; }
    public void setEndTime(String endTime) { this.endTime = endTime; }

    public Integer getPeriodNumber() { return periodNumber; }
    public void setPeriodNumber(Integer periodNumber) { 
        this.periodNumber = periodNumber; 
        this.periodId = periodNumber != null ? Long.valueOf(periodNumber) : 1L;
    }

    public Integer getDurationHours() { return durationHours; }
    public void setDurationHours(Integer durationHours) { this.durationHours = durationHours; }

    public BatchSection getBatchSection() { return batchSection; }
    public void setBatchSection(BatchSection batchSection) { this.batchSection = batchSection; }

    public Subject getSubject() { return subject; }
    public void setSubject(Subject subject) { this.subject = subject; }

    public User getFaculty() { return faculty; }
    public void setFaculty(User faculty) { this.faculty = faculty; }

    public Room getRoom() { return room; }
    public void setRoom(Room room) { this.room = room; }

    public Lab getLab() { return lab; }
    public void setLab(Lab lab) { this.lab = lab; }

    public String getSessionType() { return sessionType; }
    public void setSessionType(String sessionType) { this.sessionType = sessionType; }

    public boolean isLocked() { return isLocked; }
    public void setLocked(boolean locked) { isLocked = locked; }

    public Integer getTimetableVersion() { return timetableVersion; }
    public void setTimetableVersion(Integer timetableVersion) { this.timetableVersion = timetableVersion; }

    public String getAcademicYear() { return academicYear; }
    public void setAcademicYear(String academicYear) { this.academicYear = academicYear; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
}
