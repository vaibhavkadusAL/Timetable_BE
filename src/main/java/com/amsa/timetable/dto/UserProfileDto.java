package com.amsa.timetable.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Size;

public class UserProfileDto {
    private Long id;
    private String username;

    @Size(min = 2, max = 100, message = "Full name must be between 2 and 100 characters")
    private String fullName;

    @Email(message = "Invalid email address")
    @Size(max = 120, message = "Email must not exceed 120 characters")
    private String email;

    @Size(max = 80, message = "Designation must not exceed 80 characters")
    private String designation;

    @Size(max = 80, message = "Department must not exceed 80 characters")
    private String department;

    private String role;

    public UserProfileDto() {}

    public UserProfileDto(Long id, String username, String fullName, String email, String designation, String department, String role) {
        this.id = id;
        this.username = username;
        this.fullName = fullName;
        this.email = email;
        this.designation = designation;
        this.department = department;
        this.role = role;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }

    public String getFullName() { return fullName; }
    public void setFullName(String fullName) { this.fullName = fullName; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getDesignation() { return designation; }
    public void setDesignation(String designation) { this.designation = designation; }

    public String getDepartment() { return department; }
    public void setDepartment(String department) { this.department = department; }

    public String getRole() { return role; }
    public void setRole(String role) { this.role = role; }
}
