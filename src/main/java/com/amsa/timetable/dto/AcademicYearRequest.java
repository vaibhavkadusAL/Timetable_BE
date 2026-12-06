package com.amsa.timetable.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public class AcademicYearRequest {

    @Size(max = 32, message = "Year code must not exceed 32 characters")
    private String yearCode;

    @Size(max = 32, message = "Year name must not exceed 32 characters")
    private String yearName;

    @Pattern(regexp = "^(ODD_SEMESTER|EVEN_SEMESTER|ANNUAL|SUMMER_TERM)?$", message = "Invalid academic term")
    private String term;

    private boolean isCurrent = false;

    @Pattern(regexp = "^(\\d{4}-\\d{2}-\\d{2})?$", message = "Start date must use YYYY-MM-DD format")
    private String startDate;

    @Pattern(regexp = "^(\\d{4}-\\d{2}-\\d{2})?$", message = "End date must use YYYY-MM-DD format")
    private String endDate;

    public String getEffectiveYearCode() {
        if (yearCode != null && !yearCode.isBlank()) return yearCode.trim();
        if (yearName != null && !yearName.isBlank()) return yearName.trim();
        return null;
    }

    public String getYearCode() { return yearCode; }
    public void setYearCode(String yearCode) { this.yearCode = yearCode; }

    public String getYearName() { return yearName; }
    public void setYearName(String yearName) { this.yearName = yearName; }

    public String getTerm() { return term; }
    public void setTerm(String term) { this.term = term; }

    @JsonProperty("isCurrent")
    public boolean isCurrent() { return isCurrent; }
    @JsonProperty("isCurrent")
    public void setCurrent(boolean current) { isCurrent = current; }

    public String getStartDate() { return startDate; }
    public void setStartDate(String startDate) { this.startDate = startDate; }

    public String getEndDate() { return endDate; }
    public void setEndDate(String endDate) { this.endDate = endDate; }
}
