package com.amsa.timetable.dto;

import java.util.ArrayList;
import java.util.List;

public class GenerateResultDto {
    private boolean success;
    private String statusMessage;
    private int totalSessionsScheduled;
    private int totalLectureHoursScheduled;
    private int totalPracticalHoursScheduled;
    private boolean hardConstraintsSatisfied;
    private double softConstraintSatisfactionPercent;
    private int version;
    private long executionTimeMs;
    private List<ConflictDiagnostic> diagnostics = new ArrayList<>();
    private List<String> warnings = new ArrayList<>();

    public GenerateResultDto() {}

    public boolean isSuccess() { return success; }
    public void setSuccess(boolean success) { this.success = success; }

    public String getStatusMessage() { return statusMessage; }
    public void setStatusMessage(String statusMessage) { this.statusMessage = statusMessage; }

    public int getTotalSessionsScheduled() { return totalSessionsScheduled; }
    public void setTotalSessionsScheduled(int totalSessionsScheduled) { this.totalSessionsScheduled = totalSessionsScheduled; }

    public int getTotalLectureHoursScheduled() { return totalLectureHoursScheduled; }
    public void setTotalLectureHoursScheduled(int totalLectureHoursScheduled) { this.totalLectureHoursScheduled = totalLectureHoursScheduled; }

    public int getTotalPracticalHoursScheduled() { return totalPracticalHoursScheduled; }
    public void setTotalPracticalHoursScheduled(int totalPracticalHoursScheduled) { this.totalPracticalHoursScheduled = totalPracticalHoursScheduled; }

    public boolean isHardConstraintsSatisfied() { return hardConstraintsSatisfied; }
    public void setHardConstraintsSatisfied(boolean hardConstraintsSatisfied) { this.hardConstraintsSatisfied = hardConstraintsSatisfied; }

    public double getSoftConstraintSatisfactionPercent() { return softConstraintSatisfactionPercent; }
    public void setSoftConstraintSatisfactionPercent(double softConstraintSatisfactionPercent) { this.softConstraintSatisfactionPercent = softConstraintSatisfactionPercent; }

    public int getVersion() { return version; }
    public void setVersion(int version) { this.version = version; }

    public long getExecutionTimeMs() { return executionTimeMs; }
    public void setExecutionTimeMs(long executionTimeMs) { this.executionTimeMs = executionTimeMs; }

    public List<ConflictDiagnostic> getDiagnostics() { return diagnostics; }
    public void setDiagnostics(List<ConflictDiagnostic> diagnostics) { this.diagnostics = diagnostics; }

    public List<String> getWarnings() { return warnings; }
    public void setWarnings(List<String> warnings) { this.warnings = warnings; }
}
