package com.amsa.timetable.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "period_configs")
public class PeriodConfig {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String dayOfWeek; // "MONDAY", "TUESDAY", "WEDNESDAY", "THURSDAY", "FRIDAY", "SATURDAY"

    @Column(nullable = false)
    private Integer periodNumber; // 1 to 6/7

    @Column(nullable = false)
    private String startTime; // "09:00", "10:00", "11:15", "12:15", "13:45", "14:45"

    @Column(nullable = false)
    private String endTime; // "10:00", "11:00", "12:15", "13:15", "14:45", "15:45"

    @Column(nullable = false)
    private Integer durationHours; // 1 for lecture period, 2 for practical block

    @Column(nullable = false)
    private String slotType; // "LECTURE", "PRACTICAL", "BREAK", "LUNCH"

    private boolean isBreak = false;

    @Column(name = "created_at")
    private java.time.LocalDateTime createdAt = java.time.LocalDateTime.now();

    public PeriodConfig() {
        this.createdAt = java.time.LocalDateTime.now();
    }

    @PrePersist
    public void onCreate() {
        if (this.createdAt == null) this.createdAt = java.time.LocalDateTime.now();
    }

    public PeriodConfig(String dayOfWeek, Integer periodNumber, String startTime, String endTime, Integer durationHours, String slotType, boolean isBreak) {
        this.dayOfWeek = dayOfWeek;
        this.periodNumber = periodNumber;
        this.startTime = startTime;
        this.endTime = endTime;
        this.durationHours = durationHours;
        this.slotType = slotType;
        this.isBreak = isBreak;
        this.createdAt = java.time.LocalDateTime.now();
    }

    // Getters and Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getDayOfWeek() { return dayOfWeek; }
    public void setDayOfWeek(String dayOfWeek) { this.dayOfWeek = dayOfWeek; }

    public Integer getPeriodNumber() { return periodNumber; }
    public void setPeriodNumber(Integer periodNumber) { this.periodNumber = periodNumber; }

    public String getStartTime() { return startTime; }
    public void setStartTime(String startTime) { this.startTime = startTime; }

    public String getEndTime() { return endTime; }
    public void setEndTime(String endTime) { this.endTime = endTime; }

    public Integer getDurationHours() { return durationHours; }
    public void setDurationHours(Integer durationHours) { this.durationHours = durationHours; }

    public String getSlotType() { return slotType; }
    public void setSlotType(String slotType) { this.slotType = slotType; }

    public boolean isBreak() { return isBreak; }
    public void setBreak(boolean isBreak) { this.isBreak = isBreak; }

    public java.time.LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(java.time.LocalDateTime createdAt) { this.createdAt = createdAt; }
}
