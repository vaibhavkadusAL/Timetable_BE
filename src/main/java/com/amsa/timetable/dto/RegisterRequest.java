package com.amsa.timetable.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public class RegisterRequest {

    @NotBlank(message = "Username is required")
    @Size(min = 3, max = 50, message = "Username must be between 3 and 50 characters")
    @Pattern(regexp = "^[a-zA-Z0-9._-]+$", message = "Username may contain letters, digits, dots, underscores, or hyphens only")
    private String username;

    @NotBlank(message = "Password is required")
    @Size(min = 10, max = 128, message = "Password must be at least 10 characters")
    private String password;

    @NotBlank(message = "Full name is required")
    @Size(min = 2, max = 100, message = "Full name must not exceed 100 characters")
    private String fullName;

    @Email(message = "Invalid email format")
    @Size(max = 120, message = "Email must not exceed 120 characters")
    private String email;

    @Size(max = 80, message = "Designation must not exceed 80 characters")
    private String designation;

    @Size(max = 80, message = "Department must not exceed 80 characters")
    private String department;

    @Pattern(regexp = "^(ROLE_TEACHER|ROLE_SUPER_USER|ROLE_HOD|ROLE_ADMIN)?$", message = "Invalid role")
    private String role;

    public RegisterRequest() {}

    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username != null ? username.trim() : null; }

    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }

    public String getFullName() { return fullName; }
    public void setFullName(String fullName) { this.fullName = fullName != null ? fullName.trim() : null; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email != null ? email.trim() : null; }

    public String getDesignation() { return designation; }
    public void setDesignation(String designation) { this.designation = designation != null ? designation.trim() : null; }

    public String getDepartment() { return department; }
    public void setDepartment(String department) { this.department = department != null ? department.trim() : null; }

    public String getRole() { return role; }
    public void setRole(String role) { this.role = role; }
}
