package com.amsa.timetable.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "rooms")
public class Room {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String roomNumber; // e.g. "Room 101", "CR-201"

    @Column(nullable = false)
    private String building; // e.g. "Main Academic Block", "Science Wing"

    @Column(name = "building_id")
    private Long buildingId = 1L;

    private Integer floor;
    private Integer capacity; // e.g. 60

    private String roomType; // "CLASSROOM", "SEMINAR_HALL", "AUDITORIUM"
    private boolean active = true;

    @Column(name = "name")
    private String legacyName;

    @Column(name = "status")
    private String status = "ACTIVE";

    @Column(name = "created_at")
    private java.time.LocalDateTime createdAt = java.time.LocalDateTime.now();

    public Room() {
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
        if (this.legacyName == null && this.roomNumber != null) this.legacyName = this.roomNumber;
        if (this.roomNumber == null && this.legacyName != null) this.roomNumber = this.legacyName;
    }

    public Room(String roomNumber, String building, Integer floor, Integer capacity, String roomType) {
        this.roomNumber = roomNumber;
        this.legacyName = roomNumber;
        this.building = building;
        this.floor = floor;
        this.capacity = capacity;
        this.roomType = roomType;
        this.active = true;
        this.status = "ACTIVE";
        this.createdAt = java.time.LocalDateTime.now();
    }

    // Getters and Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getRoomNumber() { return roomNumber != null ? roomNumber : legacyName; }
    public void setRoomNumber(String roomNumber) { 
        this.roomNumber = roomNumber; 
        this.legacyName = roomNumber;
    }

    public String getBuilding() { return building; }
    public void setBuilding(String building) { this.building = building; }

    public Long getBuildingId() { return buildingId; }
    public void setBuildingId(Long buildingId) { this.buildingId = buildingId; }

    public Integer getFloor() { return floor; }
    public void setFloor(Integer floor) { this.floor = floor; }

    public Integer getCapacity() { return capacity; }
    public void setCapacity(Integer capacity) { this.capacity = capacity; }

    public String getRoomType() { return roomType; }
    public void setRoomType(String roomType) { this.roomType = roomType; }

    public boolean isActive() { return active; }
    public void setActive(boolean active) { this.active = active; }

    public java.time.LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(java.time.LocalDateTime createdAt) { this.createdAt = createdAt; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
}
