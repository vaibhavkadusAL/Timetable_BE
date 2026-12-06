package com.amsa.timetable.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Positive;

public class ManualAdjustmentRequest {

    @NotNull(message = "Entry ID is required")
    @Positive(message = "Entry ID must be positive")
    private Long entryId;

    @NotBlank(message = "Target day is required")
    @Pattern(regexp = "(?i)^(MONDAY|TUESDAY|WEDNESDAY|THURSDAY|FRIDAY|SATURDAY)$", message = "Invalid target day")
    private String targetDay;

    @NotNull(message = "Target period is required")
    @Min(value = 1, message = "Period number must be between 1 and 8")
    @Max(value = 8, message = "Period number must be between 1 and 8")
    private Integer targetPeriodNumber;

    @Positive(message = "Room ID must be positive")
    private Long targetRoomId;

    @Positive(message = "Lab ID must be positive")
    private Long targetLabId;

    private boolean forceOverride = false;

    public ManualAdjustmentRequest() {}

    public Long getEntryId() { return entryId; }
    public void setEntryId(Long entryId) { this.entryId = entryId; }

    public String getTargetDay() { return targetDay; }
    public void setTargetDay(String targetDay) { this.targetDay = targetDay; }

    public Integer getTargetPeriodNumber() { return targetPeriodNumber; }
    public void setTargetPeriodNumber(Integer targetPeriodNumber) { this.targetPeriodNumber = targetPeriodNumber; }

    public Long getTargetRoomId() { return targetRoomId; }
    public void setTargetRoomId(Long targetRoomId) { this.targetRoomId = targetRoomId; }

    public Long getTargetLabId() { return targetLabId; }
    public void setTargetLabId(Long targetLabId) { this.targetLabId = targetLabId; }

    public boolean isForceOverride() { return forceOverride; }
    public void setForceOverride(boolean forceOverride) { this.forceOverride = forceOverride; }
}
