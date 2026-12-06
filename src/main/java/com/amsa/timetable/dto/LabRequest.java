package com.amsa.timetable.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public class LabRequest {

    @NotBlank(message = "Lab name is required")
    @Size(max = 80)
    private String labName;

    @NotBlank(message = "Building is required")
    @Size(max = 100)
    private String building;

    @Min(-5)
    @Max(50)
    private Integer floor = 1;

    @Min(1)
    @Max(500)
    private Integer capacity = 50;

    @Size(max = 60)
    private String labType = "COMPUTER_LAB";

    private boolean active = true;

    public String getLabName() { return labName; }
    public void setLabName(String labName) { this.labName = labName != null ? labName.trim() : null; }
    public String getBuilding() { return building; }
    public void setBuilding(String building) { this.building = building != null ? building.trim() : null; }
    public Integer getFloor() { return floor; }
    public void setFloor(Integer floor) { this.floor = floor; }
    public Integer getCapacity() { return capacity; }
    public void setCapacity(Integer capacity) { this.capacity = capacity; }
    public String getLabType() { return labType; }
    public void setLabType(String labType) { this.labType = labType; }
    public boolean isActive() { return active; }
    public void setActive(boolean active) { this.active = active; }
}
