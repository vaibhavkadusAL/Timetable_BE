package com.amsa.timetable.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public class RoomRequest {

    @NotBlank(message = "Room number is required")
    @Size(max = 50)
    private String roomNumber;

    @NotBlank(message = "Building is required")
    @Size(max = 100)
    private String building;

    @Min(-5)
    @Max(50)
    private Integer floor = 1;

    @Min(1)
    @Max(1000)
    private Integer capacity = 60;

    @Size(max = 40)
    private String roomType = "CLASSROOM";

    private boolean active = true;

    public String getRoomNumber() { return roomNumber; }
    public void setRoomNumber(String roomNumber) { this.roomNumber = roomNumber != null ? roomNumber.trim() : null; }
    public String getBuilding() { return building; }
    public void setBuilding(String building) { this.building = building != null ? building.trim() : null; }
    public Integer getFloor() { return floor; }
    public void setFloor(Integer floor) { this.floor = floor; }
    public Integer getCapacity() { return capacity; }
    public void setCapacity(Integer capacity) { this.capacity = capacity; }
    public String getRoomType() { return roomType; }
    public void setRoomType(String roomType) { this.roomType = roomType; }
    public boolean isActive() { return active; }
    public void setActive(boolean active) { this.active = active; }
}
