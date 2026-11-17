package com.amsa.timetable.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "departments")
public class Department {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "department_code")
    private String departmentCode = "GEN"; // e.g. "CSE", "IT", "BCA", "ECE"

    @Column(name = "code")
    private String code = "GEN";

    @Column(name = "department_name")
    private String departmentName = "General Department"; // e.g. "Computer Science & Engineering"

    @Column(name = "name")
    private String name = "General Department";

    private String hodName = "Department Head"; // e.g. "Dr. Sanjeev Roy"
    private String contactEmail;
    private String building = "Main Academic Block"; // e.g. "Academic Block A"
    private String floor = "1st Floor";
    private String description;
    private Integer coursesCount = 3;
    private boolean active = true;

    private LocalDateTime createdAt = LocalDateTime.now();

    public Department() {
        if (this.createdAt == null) this.createdAt = LocalDateTime.now();
    }

    @PrePersist
    @PreUpdate
    public void onCreate() {
        if (this.createdAt == null) {
            this.createdAt = LocalDateTime.now();
        }
        if (this.code == null || this.code.trim().isEmpty()) {
            this.code = (this.departmentCode != null && !this.departmentCode.isBlank()) ? this.departmentCode : "GEN";
        }
        if (this.departmentCode == null || this.departmentCode.trim().isEmpty()) {
            this.departmentCode = this.code;
        }
        if (this.name == null || this.name.trim().isEmpty()) {
            this.name = (this.departmentName != null && !this.departmentName.isBlank()) ? this.departmentName : "Department of " + this.code;
        }
        if (this.departmentName == null || this.departmentName.trim().isEmpty()) {
            this.departmentName = this.name;
        }
    }

    public Department(String departmentCode, String departmentName, String hodName, String contactEmail, String building) {
        this.departmentCode = departmentCode != null ? departmentCode : "DEPT";
        this.code = this.departmentCode;
        this.departmentName = departmentName != null ? departmentName : "Department";
        this.name = this.departmentName;
        this.hodName = hodName;
        this.contactEmail = contactEmail;
        this.building = building;
        this.active = true;
        this.createdAt = LocalDateTime.now();
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getDepartmentCode() { return departmentCode; }
    public void setDepartmentCode(String departmentCode) {
        if (departmentCode != null && !departmentCode.trim().isEmpty()) {
            this.departmentCode = departmentCode;
        }
    }

    // Alias for frontend code
    public String getCode() { return departmentCode; }
    public void setCode(String code) {
        if (code != null && !code.trim().isEmpty()) {
            this.departmentCode = code;
        }
    }

    public String getDepartmentName() { return departmentName; }
    public void setDepartmentName(String departmentName) {
        if (departmentName != null && !departmentName.trim().isEmpty()) {
            this.departmentName = departmentName;
        }
    }

    // Alias for frontend name
    public String getName() { return departmentName; }
    public void setName(String name) {
        if (name != null && !name.trim().isEmpty()) {
            this.departmentName = name;
        }
    }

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

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
}
