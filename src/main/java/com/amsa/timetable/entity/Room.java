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

    private Integer floor;
    private Integer capacity; // e.g. 60

    private String roomType; // "CLASSROOM", "SEMINAR_HALL", "AUDITORIUM"
    private boolean active = true;

    public Room() {}

    public Room(String roomNumber, String building, Integer floor, Integer capacity, String roomType) {
        this.roomNumber = roomNumber;
        this.building = building;
        this.floor = floor;
        this.capacity = capacity;
        this.roomType = roomType;
        this.active = true;
    }

    // Getters and Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getRoomNumber() { return roomNumber; }
    public void setRoomNumber(String roomNumber) { this.roomNumber = roomNumber; }

    public String getBuilding() { return building; }
    public void setBuilding(String building) { this.building = building; }

    public Integer getFloor() { return floor; }
    public void setFloor(Integer floor) { this.floor = floor; }

    public Integer getCapacity() { return capacity; }
    public void setCapacity(Integer capacity) { this.capacity = capacity; }

    public String getRoomType() { return roomType; }
    public void setRoomType(String roomType) { this.roomType = roomType; }

    public boolean isActive() { return active; }
    public void setActive(boolean active) { this.active = active; }
}
