package com.amsa.timetable.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "departments")
public class Department {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true, nullable = false)
    private String departmentCode; // e.g. "CSE", "IT", "BCA", "ECE"

    @Column(nullable = false)
    private String departmentName; // e.g. "Computer Science & Engineering"

    private String hodName; // e.g. "Dr. Sanjeev Roy"
    private String contactEmail;
    private String building; // e.g. "Academic Block A"
    private boolean active = true;

    private LocalDateTime createdAt = LocalDateTime.now();

    public Department() {}

    @PrePersist
    public void onCreate() {
        if (this.createdAt == null) {
            this.createdAt = LocalDateTime.now();
        }
    }

    public Department(String departmentCode, String departmentName, String hodName, String contactEmail, String building) {
        this.departmentCode = departmentCode;
        this.departmentName = departmentName;
        this.hodName = hodName;
        this.contactEmail = contactEmail;
        this.building = building;
        this.active = true;
        this.createdAt = LocalDateTime.now();
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getDepartmentCode() { return departmentCode; }
    public void setDepartmentCode(String departmentCode) { this.departmentCode = departmentCode; }

    public String getDepartmentName() { return departmentName; }
    public void setDepartmentName(String departmentName) { this.departmentName = departmentName; }

    public String getHodName() { return hodName; }
    public void setHodName(String hodName) { this.hodName = hodName; }

    public String getContactEmail() { return contactEmail; }
    public void setContactEmail(String contactEmail) { this.contactEmail = contactEmail; }

    public String getBuilding() { return building; }
    public void setBuilding(String building) { this.building = building; }

    public boolean isActive() { return active; }
    public void setActive(boolean active) { this.active = active; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
}
