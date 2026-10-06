package com.amsa.timetable.dto;

public class ConflictDiagnostic {
    private String severity; // "ERROR" (Hard constraint violation), "WARNING" (Soft constraint compromise)
    private String category; // "CAPACITY_SHORTFALL", "FACULTY_OVERLOAD", "ROOM_UNAVAILABLE", "UNASSIGNED_SUBJECT", "SLOT_EXHAUSTION"
    private String batchName;
    private String subjectName;
    private String facultyName;
    private String description;
    private String shortfallDetails;
    private String suggestedResolution;

    public ConflictDiagnostic() {}

    public ConflictDiagnostic(String severity, String category, String batchName, String subjectName, String facultyName, String description, String shortfallDetails, String suggestedResolution) {
        this.severity = severity;
        this.category = category;
        this.batchName = batchName;
        this.subjectName = subjectName;
        this.facultyName = facultyName;
        this.description = description;
        this.shortfallDetails = shortfallDetails;
        this.suggestedResolution = suggestedResolution;
    }

    public static ConflictDiagnostic error(String category, String batchName, String subjectName, String description, String shortfallDetails, String suggestedResolution) {
        return new ConflictDiagnostic("ERROR", category, batchName, subjectName, null, description, shortfallDetails, suggestedResolution);
    }

    public static ConflictDiagnostic warning(String category, String facultyName, String description, String suggestion) {
        return new ConflictDiagnostic("WARNING", category, null, null, facultyName, description, null, suggestion);
    }

    // Getters and Setters
    public String getSeverity() { return severity; }
    public void setSeverity(String severity) { this.severity = severity; }

    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }

    public String getBatchName() { return batchName; }
    public void setBatchName(String batchName) { this.batchName = batchName; }

    public String getSubjectName() { return subjectName; }
    public void setSubjectName(String subjectName) { this.subjectName = subjectName; }

    public String getFacultyName() { return facultyName; }
    public void setFacultyName(String facultyName) { this.facultyName = facultyName; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public String getShortfallDetails() { return shortfallDetails; }
    public void setShortfallDetails(String shortfallDetails) { this.shortfallDetails = shortfallDetails; }

    public String getSuggestedResolution() { return suggestedResolution; }
    public void setSuggestedResolution(String suggestedResolution) { this.suggestedResolution = suggestedResolution; }
}
