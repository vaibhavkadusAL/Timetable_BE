package com.amsa.timetable.dto;

import java.util.List;

public class GenerateRequest {
    private boolean honorTeacherPreferences = true;
    private boolean balanceDailyLoad = true;
    private boolean minimizeGaps = true;
    private List<Long> batchIds; // optional filter for specific batches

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
