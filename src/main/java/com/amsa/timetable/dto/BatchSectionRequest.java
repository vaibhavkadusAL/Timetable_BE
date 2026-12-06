package com.amsa.timetable.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public class BatchSectionRequest {

    @NotBlank(message = "Course is required")
    @Size(max = 60)
    private String course;

    @NotNull(message = "Semester is required")
    @Min(1)
    @Max(12)
    private Integer semester;

    @NotBlank(message = "Section is required")
    @Size(max = 20)
    private String section;

    @NotBlank(message = "Batch name is required")
    @Size(max = 120)
    private String batchName;

    @Min(1)
    @Max(500)
    private Integer studentCount = 45;

    @Min(0)
    @Max(60)
    private Integer minWeeklyHours = 20;

    @Min(1)
    @Max(60)
    private Integer maxWeeklyHours = 35;

    @Size(max = 100)
    private String department;

    @Valid
    private IdRef defaultRoom;

    public String getCourse() { return course; }
    public void setCourse(String course) { this.course = course != null ? course.trim() : null; }
    public Integer getSemester() { return semester; }
    public void setSemester(Integer semester) { this.semester = semester; }
    public String getSection() { return section; }
    public void setSection(String section) { this.section = section != null ? section.trim() : null; }
    public String getBatchName() { return batchName; }
    public void setBatchName(String batchName) { this.batchName = batchName != null ? batchName.trim() : null; }
    public Integer getStudentCount() { return studentCount; }
    public void setStudentCount(Integer studentCount) { this.studentCount = studentCount; }
    public Integer getMinWeeklyHours() { return minWeeklyHours; }
    public void setMinWeeklyHours(Integer minWeeklyHours) { this.minWeeklyHours = minWeeklyHours; }
    public Integer getMaxWeeklyHours() { return maxWeeklyHours; }
    public void setMaxWeeklyHours(Integer maxWeeklyHours) { this.maxWeeklyHours = maxWeeklyHours; }
    public String getDepartment() { return department; }
    public void setDepartment(String department) { this.department = department != null ? department.trim() : null; }
    public IdRef getDefaultRoom() { return defaultRoom; }
    public void setDefaultRoom(IdRef defaultRoom) { this.defaultRoom = defaultRoom; }
}
