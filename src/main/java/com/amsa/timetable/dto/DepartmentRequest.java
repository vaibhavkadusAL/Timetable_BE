package com.amsa.timetable.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Size;

public class DepartmentRequest {

    @Size(max = 20, message = "Department code must not exceed 20 characters")
    private String code;

    @Size(max = 20, message = "Department code must not exceed 20 characters")
    private String departmentCode;

    @Size(max = 120, message = "Department name must not exceed 120 characters")
    private String name;

    @Size(max = 120, message = "Department name must not exceed 120 characters")
    private String departmentName;

    @Size(max = 100)
    private String hodName;

    @Email(message = "Invalid contact email")
    @Size(max = 120)
    private String contactEmail;

    @Size(max = 100)
    private String building;

    @Size(max = 40)
    private String floor;

    @Size(max = 500)
    private String description;

    @Min(1)
    @Max(50)
    private Integer coursesCount;

    private boolean active = true;

    public String getEffectiveCode() {
        if (departmentCode != null && !departmentCode.isBlank()) return departmentCode.trim();
        if (code != null && !code.isBlank()) return code.trim();
        return null;
    }

    public String getEffectiveName() {
        if (departmentName != null && !departmentName.isBlank()) return departmentName.trim();
        if (name != null && !name.isBlank()) return name.trim();
        return null;
    }

    public String getCode() { return code; }
    public void setCode(String code) { this.code = code; }
    public String getDepartmentCode() { return departmentCode; }
    public void setDepartmentCode(String departmentCode) { this.departmentCode = departmentCode; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getDepartmentName() { return departmentName; }
    public void setDepartmentName(String departmentName) { this.departmentName = departmentName; }
    public String getHodName() { return hodName; }
    public void setHodName(String hodName) { this.hodName = hodName; }
    public String getContactEmail() { return contactEmail; }
    public void setContactEmail(String contactEmail) { this.contactEmail = contactEmail; }
    public String getBuilding() { return building; }
    public void setBuilding(String building) { this.building = building; }
    public String getFloor() { return floor; }
    public void setFloor(String floor) { this.floor = floor; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public Integer getCoursesCount() { return coursesCount; }
    public void setCoursesCount(Integer coursesCount) { this.coursesCount = coursesCount; }
    public boolean isActive() { return active; }
    public void setActive(boolean active) { this.active = active; }
}
