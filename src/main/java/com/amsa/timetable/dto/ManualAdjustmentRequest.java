package com.amsa.timetable.dto;

public class ManualAdjustmentRequest {
    private Long entryId;
    private String targetDay;
    private Integer targetPeriodNumber;
    private Long targetRoomId;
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
