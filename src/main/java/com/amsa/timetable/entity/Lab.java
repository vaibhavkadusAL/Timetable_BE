package com.amsa.timetable.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "labs")
public class Lab {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String labName; // e.g. "Computer Lab 1", "AI & Robotics Lab", "Electronics Lab"

    @Column(nullable = false)
    private String building; // e.g. "Main Academic Block", "IT Wing"

    @Column(name = "building_id")
    private Long buildingId = 1L;

    private Integer floor;
    private Integer capacity; // e.g. 35

    private String labType; // "COMPUTER_LAB", "ELECTRONICS_LAB", "PHYSICS_LAB", "CHEMISTRY_LAB"
    private boolean active = true;

    @Column(name = "name")
    private String legacyName;

    @Column(name = "status")
    private String status = "ACTIVE";

    @Column(name = "created_at")
    private java.time.LocalDateTime createdAt = java.time.LocalDateTime.now();

    public Lab() {
        this.createdAt = java.time.LocalDateTime.now();
        this.buildingId = 1L;
        this.status = "ACTIVE";
    }

    @PrePersist
    @PreUpdate
    public void onSaveOrUpdate() {
        if (this.buildingId == null) this.buildingId = 1L;
        if (this.createdAt == null) this.createdAt = java.time.LocalDateTime.now();
        if (this.status == null) this.status = "ACTIVE";
        if (this.legacyName == null && this.labName != null) this.legacyName = this.labName;
        if (this.labName == null && this.legacyName != null) this.labName = this.legacyName;
    }

    public Lab(String labName, String building, Integer floor, Integer capacity, String labType) {
        this.labName = labName;
        this.legacyName = labName;
        this.building = building;
        this.buildingId = 1L;
        this.floor = floor;
        this.capacity = capacity;
        this.labType = labType;
        this.active = true;
        this.status = "ACTIVE";
        this.createdAt = java.time.LocalDateTime.now();
    }

    // Getters and Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getLabName() { return labName != null ? labName : legacyName; }
    public void setLabName(String labName) { 
        this.labName = labName; 
        this.legacyName = labName;
    }

    public String getBuilding() { return building; }
    public void setBuilding(String building) { this.building = building; }

    public Long getBuildingId() { return buildingId; }
    public void setBuildingId(Long buildingId) { this.buildingId = buildingId; }

    public Integer getFloor() { return floor; }
    public void setFloor(Integer floor) { this.floor = floor; }

    public Integer getCapacity() { return capacity; }
    public void setCapacity(Integer capacity) { this.capacity = capacity; }

    public String getLabType() { return labType; }
    public void setLabType(String labType) { this.labType = labType; }

    public boolean isActive() { return active; }
    public void setActive(boolean active) { this.active = active; }

    public java.time.LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(java.time.LocalDateTime createdAt) { this.createdAt = createdAt; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
}
