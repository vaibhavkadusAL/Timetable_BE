package com.amsa.timetable.dto;

import com.fasterxml.jackson.annotation.JsonAlias;
import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public class PeriodConfigRequest {

    @NotBlank(message = "Day of week is required")
    @Pattern(regexp = "(?i)^(MONDAY|TUESDAY|WEDNESDAY|THURSDAY|FRIDAY|SATURDAY)$")
    private String dayOfWeek;

    @NotNull
    @Min(1)
    @Max(10)
    private Integer periodNumber;

    @NotBlank
    @Size(max = 16)
    private String startTime;

    @NotBlank
    @Size(max = 16)
    private String endTime;

    @Min(1)
    @Max(4)
    private Integer durationHours = 1;

    @Size(max = 30)
    @JsonAlias("defaultSessionType")
    private String slotType = "LECTURE";

    @JsonProperty("isBreak")
    @JsonAlias("break")
    private boolean isBreak = false;

    public String getDayOfWeek() { return dayOfWeek; }
    public void setDayOfWeek(String dayOfWeek) { this.dayOfWeek = dayOfWeek != null ? dayOfWeek.trim().toUpperCase() : null; }
    public Integer getPeriodNumber() { return periodNumber; }
    public void setPeriodNumber(Integer periodNumber) { this.periodNumber = periodNumber; }
    public String getStartTime() { return startTime; }
    public void setStartTime(String startTime) { this.startTime = startTime != null ? startTime.trim() : null; }
    public String getEndTime() { return endTime; }
    public void setEndTime(String endTime) { this.endTime = endTime != null ? endTime.trim() : null; }
    public Integer getDurationHours() { return durationHours; }
    public void setDurationHours(Integer durationHours) { this.durationHours = durationHours; }
    public String getSlotType() { return slotType; }
    public void setSlotType(String slotType) { this.slotType = slotType != null ? slotType.trim().toUpperCase() : "LECTURE"; }
    @JsonProperty("isBreak")
    public boolean isBreak() { return isBreak; }
    @JsonProperty("isBreak")
    @JsonAlias("break")
    public void setBreak(boolean aBreak) { isBreak = aBreak; }
}
