package com.amsa.timetable.dto;

import jakarta.validation.constraints.Size;
import java.util.List;

public class GenerateRequest {
    private boolean honorTeacherPreferences = true;
    private boolean balanceDailyLoad = true;
    private boolean minimizeGaps = true;

    @Size(max = 200, message = "Too many batch filters supplied")
    private List<Long> batchIds;

    public GenerateRequest() {}

    public boolean isHonorTeacherPreferences() { return honorTeacherPreferences; }
    public void setHonorTeacherPreferences(boolean honorTeacherPreferences) { this.honorTeacherPreferences = honorTeacherPreferences; }

    public boolean isBalanceDailyLoad() { return balanceDailyLoad; }
    public void setBalanceDailyLoad(boolean balanceDailyLoad) { this.balanceDailyLoad = balanceDailyLoad; }

    public boolean isMinimizeGaps() { return minimizeGaps; }
    public void setMinimizeGaps(boolean minimizeGaps) { this.minimizeGaps = minimizeGaps; }

    public List<Long> getBatchIds() { return batchIds; }
    public void setBatchIds(List<Long> batchIds) { this.batchIds = batchIds; }
}
