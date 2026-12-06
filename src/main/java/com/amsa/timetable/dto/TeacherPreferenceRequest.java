package com.amsa.timetable.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

import java.util.List;

public class TeacherPreferenceRequest {

    @Pattern(regexp = "(?i)^(MONDAY|TUESDAY|WEDNESDAY|THURSDAY|FRIDAY|SATURDAY)?$", message = "Invalid preferred day")
    private String preferredDay;

    @Min(value = 1, message = "Preferred period must be between 1 and 10")
    @Max(value = 10, message = "Preferred period must be between 1 and 10")
    private Integer preferredPeriodNumber;

    @Size(max = 250, message = "Preference note must not exceed 250 characters")
    private String preferenceNote;

    @Valid
    @Size(max = 50, message = "Too many preference entries submitted")
    private List<PreferenceItem> preferences;

    public String getPreferredDay() { return preferredDay; }
    public void setPreferredDay(String preferredDay) { this.preferredDay = preferredDay != null ? preferredDay.trim().toUpperCase() : null; }
    public Integer getPreferredPeriodNumber() { return preferredPeriodNumber; }
    public void setPreferredPeriodNumber(Integer preferredPeriodNumber) { this.preferredPeriodNumber = preferredPeriodNumber; }
    public String getPreferenceNote() { return preferenceNote; }
    public void setPreferenceNote(String preferenceNote) { this.preferenceNote = preferenceNote != null ? preferenceNote.trim() : null; }
    public List<PreferenceItem> getPreferences() { return preferences; }
    public void setPreferences(List<PreferenceItem> preferences) { this.preferences = preferences; }

    public static class PreferenceItem {
        @NotNull(message = "Mapping ID is required")
        @Positive(message = "Mapping ID must be positive")
        private Long id;

        @Pattern(regexp = "(?i)^(MONDAY|TUESDAY|WEDNESDAY|THURSDAY|FRIDAY|SATURDAY)?$", message = "Invalid preferred day")
        private String preferredDay;

        @Min(value = 1, message = "Preferred period must be between 1 and 10")
        @Max(value = 10, message = "Preferred period must be between 1 and 10")
        private Integer preferredPeriodNumber;

        @Size(max = 250, message = "Preference note must not exceed 250 characters")
        private String preferenceNote;

        public Long getId() { return id; }
        public void setId(Long id) { this.id = id; }
        public String getPreferredDay() { return preferredDay; }
        public void setPreferredDay(String preferredDay) { this.preferredDay = preferredDay != null ? preferredDay.trim().toUpperCase() : null; }
        public Integer getPreferredPeriodNumber() { return preferredPeriodNumber; }
        public void setPreferredPeriodNumber(Integer preferredPeriodNumber) { this.preferredPeriodNumber = preferredPeriodNumber; }
        public String getPreferenceNote() { return preferenceNote; }
        public void setPreferenceNote(String preferenceNote) { this.preferenceNote = preferenceNote != null ? preferenceNote.trim() : null; }
    }
}
