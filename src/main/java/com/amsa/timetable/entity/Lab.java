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

    private Integer floor;
    private Integer capacity; // e.g. 35

    private String labType; // "COMPUTER_LAB", "ELECTRONICS_LAB", "PHYSICS_LAB", "CHEMISTRY_LAB"
    private boolean active = true;

    public Lab() {}

    public Lab(String labName, String building, Integer floor, Integer capacity, String labType) {
        this.labName = labName;
        this.building = building;
        this.floor = floor;
        this.capacity = capacity;
        this.labType = labType;
        this.active = true;
    }

    // Getters and Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getLabName() { return labName; }
    public void setLabName(String labName) { this.labName = labName; }

    public String getBuilding() { return building; }
    public void setBuilding(String building) { this.building = building; }

    public Integer getFloor() { return floor; }
    public void setFloor(Integer floor) { this.floor = floor; }

    public Integer getCapacity() { return capacity; }
    public void setCapacity(Integer capacity) { this.capacity = capacity; }

    public String getLabType() { return labType; }
    public void setLabType(String labType) { this.labType = labType; }

    public boolean isActive() { return active; }
    public void setActive(boolean active) { this.active = active; }
}
