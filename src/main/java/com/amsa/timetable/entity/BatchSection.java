package com.amsa.timetable.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "batches")
public class BatchSection {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String course; // e.g. "BCA", "B.Tech CSE", "MCA"

    @Column(nullable = false)
    private Integer semester; // e.g. 1, 3, 5, 7

    @Column(nullable = false)
    private String section; // e.g. "A", "B", "C"

    @Column(nullable = false, unique = true)
    private String batchName; // e.g. "BCA 3rd Sem - Sec A", "B.Tech CSE 5th Sem - Sec A"

    private Integer studentCount = 45; // Batch student strength for capacity checks
    private Integer minWeeklyHours = 20; // Minimum weekly teaching hours
    private Integer maxWeeklyHours = 35; // Maximum weekly teaching hours

    @ManyToOne
    @JoinColumn(name = "default_room_id")
    private Room defaultRoom;

    private String department = "Computer Science & Engineering";
    private String academicYear = "2026-27";

    @Column(name = "batch_size")
    private Integer batchSize = 45;

    @Column(name = "status")
    private String status = "ACTIVE";

    @Column(name = "`year`")
    private Integer year = 2026;

    @Column(name = "created_at")
    private java.time.LocalDateTime createdAt = java.time.LocalDateTime.now();

    public BatchSection() {
        this.createdAt = java.time.LocalDateTime.now();
        this.status = "ACTIVE";
        this.year = 2026;
        this.batchSize = 45;
    }

    @PrePersist
    @PreUpdate
    public void onSaveOrUpdate() {
        if (this.createdAt == null) this.createdAt = java.time.LocalDateTime.now();
        if (this.status == null) this.status = "ACTIVE";
        if (this.year == null) this.year = 2026;
        if (this.batchSize == null && this.studentCount != null) this.batchSize = this.studentCount;
        if (this.studentCount == null && this.batchSize != null) this.studentCount = this.batchSize;
        if (this.batchName == null || this.batchName.trim().isEmpty()) {
            this.batchName = (this.course != null ? this.course : "Batch") + " " + (this.semester != null ? this.semester : 1) + "th Sem - Sec " + (this.section != null ? this.section : "A");
        }
    }

    public BatchSection(String course, Integer semester, String section, String batchName, Integer studentCount, Integer minWeeklyHours, Integer maxWeeklyHours, Room defaultRoom) {
        this.course = course;
        this.semester = semester;
        this.section = section;
        this.batchName = batchName;
        this.studentCount = studentCount;
        this.batchSize = studentCount;
        this.minWeeklyHours = minWeeklyHours;
        this.maxWeeklyHours = maxWeeklyHours;
        this.defaultRoom = defaultRoom;
        this.status = "ACTIVE";
        this.year = 2026;
        this.createdAt = java.time.LocalDateTime.now();
    }

    // Getters and Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getCourse() { return course; }
    public void setCourse(String course) { this.course = course; }

    public Integer getSemester() { return semester; }
    public void setSemester(Integer semester) { this.semester = semester; }

    public String getSection() { return section; }
    public void setSection(String section) { this.section = section; }

    public String getBatchName() { return batchName; }
    public void setBatchName(String batchName) { this.batchName = batchName; }

    public Integer getStudentCount() { return studentCount != null ? studentCount : batchSize; }
    public void setStudentCount(Integer studentCount) { 
        this.studentCount = studentCount; 
        this.batchSize = studentCount;
    }

    public Integer getBatchSize() { return batchSize; }
    public void setBatchSize(Integer batchSize) { 
        this.batchSize = batchSize; 
        this.studentCount = batchSize;
    }

    public Integer getYear() { return year; }
    public void setYear(Integer year) { this.year = year; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public Integer getMinWeeklyHours() { return minWeeklyHours; }
    public void setMinWeeklyHours(Integer minWeeklyHours) { this.minWeeklyHours = minWeeklyHours; }

    public Integer getMaxWeeklyHours() { return maxWeeklyHours; }
    public void setMaxWeeklyHours(Integer maxWeeklyHours) { this.maxWeeklyHours = maxWeeklyHours; }

    public Room getDefaultRoom() { return defaultRoom; }
    public void setDefaultRoom(Room defaultRoom) { this.defaultRoom = defaultRoom; }

    public String getDepartment() { return department; }
    public void setDepartment(String department) { this.department = department; }

    public String getAcademicYear() { return academicYear; }
    public void setAcademicYear(String academicYear) { this.academicYear = academicYear; }

    public java.time.LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(java.time.LocalDateTime createdAt) { this.createdAt = createdAt; }
}
