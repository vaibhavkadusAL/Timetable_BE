package com.amsa.timetable.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public class SubjectRequest {

    @NotBlank(message = "Subject code is required")
    @Size(max = 30)
    private String subjectCode;

    @NotBlank(message = "Subject name is required")
    @Size(max = 120)
    private String subjectName;

    @NotBlank(message = "Course is required")
    @Size(max = 60)
    private String course;

    @NotNull(message = "Semester is required")
    @Min(1)
    @Max(12)
    private Integer semester;

    @Size(max = 100)
    private String department;

    private boolean practicalSupported;

    public String getSubjectCode() { return subjectCode; }
    public void setSubjectCode(String subjectCode) { this.subjectCode = subjectCode != null ? subjectCode.trim() : null; }
    public String getSubjectName() { return subjectName; }
    public void setSubjectName(String subjectName) { this.subjectName = subjectName != null ? subjectName.trim() : null; }
    public String getCourse() { return course; }
    public void setCourse(String course) { this.course = course != null ? course.trim() : null; }
    public Integer getSemester() { return semester; }
    public void setSemester(Integer semester) { this.semester = semester; }
    public String getDepartment() { return department; }
    public void setDepartment(String department) { this.department = department != null ? department.trim() : null; }
    public boolean isPracticalSupported() { return practicalSupported; }
    public void setPracticalSupported(boolean practicalSupported) { this.practicalSupported = practicalSupported; }
}
