package com.amsa.timetable.dto;

import com.amsa.timetable.entity.PeriodConfig;
import java.util.List;
import java.util.Map;

public class TimetableGridDto {
    private String scopeType; // "CLASS", "TEACHER", "ROOM", "LAB", "ALL"
    private Long scopeId;
    private String scopeName;
    private String scopeSubtitle;
    private List<String> days;
    private List<PeriodConfig> periods;
    private List<TimetableSlotDto> allSlots;
    // Map with key "DAY_PERIODNUMBER", e.g. "MONDAY_1" -> list of slots
    private Map<String, List<TimetableSlotDto>> grid;

    public TimetableGridDto() {}

    // Getters and Setters
    public String getScopeType() { return scopeType; }
    public void setScopeType(String scopeType) { this.scopeType = scopeType; }

    public Long getScopeId() { return scopeId; }
    public void setScopeId(Long scopeId) { this.scopeId = scopeId; }

    public String getScopeName() { return scopeName; }
    public void setScopeName(String scopeName) { this.scopeName = scopeName; }

    public String getScopeSubtitle() { return scopeSubtitle; }
    public void setScopeSubtitle(String scopeSubtitle) { this.scopeSubtitle = scopeSubtitle; }

    public List<String> getDays() { return days; }
    public void setDays(List<String> days) { this.days = days; }

    public List<PeriodConfig> getPeriods() { return periods; }
    public void setPeriods(List<PeriodConfig> periods) { this.periods = periods; }

    public List<TimetableSlotDto> getAllSlots() { return allSlots; }
    public void setAllSlots(List<TimetableSlotDto> allSlots) { this.allSlots = allSlots; }

    public Map<String, List<TimetableSlotDto>> getGrid() { return grid; }
    public void setGrid(Map<String, List<TimetableSlotDto>> grid) { this.grid = grid; }
}
