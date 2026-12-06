package com.amsa.timetable.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public class FacultyMappingRequest {

    private Long id;

    @Valid
    private IdRef faculty;

    @NotNull(message = "Subject reference is required")
    @Valid
    private IdRef subject;

    @NotNull(message = "Batch reference is required")
    @Valid
    private IdRef batchSection;

    @Pattern(regexp = "(?i)^(LECTURE|PRACTICAL)$", message = "Session type must be LECTURE or PRACTICAL")
    private String sessionType = "LECTURE";

    @Pattern(regexp = "(?i)^(MONDAY|TUESDAY|WEDNESDAY|THURSDAY|FRIDAY|SATURDAY|ANY)?$", message = "Invalid preferred day")
    private String preferredDay;

    @Min(0)
    @Max(8)
    private Integer preferredPeriodNumber;

    @Size(max = 250, message = "Preference note must not exceed 250 characters")
    private String preferenceNote;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public IdRef getFaculty() { return faculty; }
    public void setFaculty(IdRef faculty) { this.faculty = faculty; }
    public IdRef getSubject() { return subject; }
    public void setSubject(IdRef subject) { this.subject = subject; }
    public IdRef getBatchSection() { return batchSection; }
    public void setBatchSection(IdRef batchSection) { this.batchSection = batchSection; }
    public String getSessionType() { return sessionType; }
    public void setSessionType(String sessionType) { this.sessionType = sessionType; }
    public String getPreferredDay() { return preferredDay; }
    public void setPreferredDay(String preferredDay) { this.preferredDay = preferredDay; }
    public Integer getPreferredPeriodNumber() { return preferredPeriodNumber; }
    public void setPreferredPeriodNumber(Integer preferredPeriodNumber) { this.preferredPeriodNumber = preferredPeriodNumber; }
    public String getPreferenceNote() { return preferenceNote; }
    public void setPreferenceNote(String preferenceNote) { this.preferenceNote = preferenceNote; }
}
