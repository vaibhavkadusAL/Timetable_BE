package com.amsa.timetable.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

public class AllocationRequest {

    @NotNull(message = "Subject reference is required")
    @Valid
    private IdRef subject;

    @NotNull(message = "Batch reference is required")
    @Valid
    private IdRef batchSection;

    @Min(0)
    @Max(20)
    private Integer requiredWeeklyLectureHours = 0;

    @Min(0)
    @Max(20)
    private Integer requiredWeeklyPracticalHours = 0;

    public IdRef getSubject() { return subject; }
    public void setSubject(IdRef subject) { this.subject = subject; }
    public IdRef getBatchSection() { return batchSection; }
    public void setBatchSection(IdRef batchSection) { this.batchSection = batchSection; }
    public Integer getRequiredWeeklyLectureHours() { return requiredWeeklyLectureHours; }
    public void setRequiredWeeklyLectureHours(Integer requiredWeeklyLectureHours) { this.requiredWeeklyLectureHours = requiredWeeklyLectureHours; }
    public Integer getRequiredWeeklyPracticalHours() { return requiredWeeklyPracticalHours; }
    public void setRequiredWeeklyPracticalHours(Integer requiredWeeklyPracticalHours) { this.requiredWeeklyPracticalHours = requiredWeeklyPracticalHours; }
}
