package com.amsa.timetable.dto;

public class TimetableSlotDto {
    private Long id;
    private String dayOfWeek;
    private Integer periodNumber;
    private String startTime;
    private String endTime;
    private Integer durationHours;

    private Long batchId;
    private String batchName;
    private String course;
    private Integer semester;
    private String section;

    private Long subjectId;
    private String subjectCode;
    private String subjectName;

    private Long facultyId;
    private String facultyName;
    private String facultyDesignation;

    private Long roomId;
    private String roomNumber;
    private String roomBuilding;

    private Long labId;
    private String labName;
    private String labBuilding;

    private String sessionType; // "LECTURE" or "PRACTICAL"
    private boolean isLocked;
    private Integer timetableVersion;

    public TimetableSlotDto() {}

    public static TimetableSlotDto fromEntity(com.amsa.timetable.entity.TimetableEntry e) {
        if (e == null) return null;
        TimetableSlotDto dto = new TimetableSlotDto();
        dto.setId(e.getId());
        dto.setDayOfWeek(e.getDayOfWeek());
        dto.setPeriodNumber(e.getPeriodNumber());
        dto.setStartTime(e.getStartTime());
        dto.setEndTime(e.getEndTime());
        dto.setDurationHours(e.getDurationHours());

        if (e.getBatchSection() != null) {
            dto.setBatchId(e.getBatchSection().getId());
            dto.setBatchName(e.getBatchSection().getBatchName());
            dto.setCourse(e.getBatchSection().getCourse());
            dto.setSemester(e.getBatchSection().getSemester());
            dto.setSection(e.getBatchSection().getSection());
        }

        if (e.getSubject() != null) {
            dto.setSubjectId(e.getSubject().getId());
            dto.setSubjectCode(e.getSubject().getSubjectCode());
            dto.setSubjectName(e.getSubject().getSubjectName());
        }

        if (e.getFaculty() != null) {
            dto.setFacultyId(e.getFaculty().getId());
            dto.setFacultyName(e.getFaculty().getFullName());
            dto.setFacultyDesignation(e.getFaculty().getDesignation());
        }

        if (e.getRoom() != null) {
            dto.setRoomId(e.getRoom().getId());
            dto.setRoomNumber(e.getRoom().getRoomNumber());
            dto.setRoomBuilding(e.getRoom().getBuilding());
        }

        if (e.getLab() != null) {
            dto.setLabId(e.getLab().getId());
            dto.setLabName(e.getLab().getLabName());
            dto.setLabBuilding(e.getLab().getBuilding());
        }

        dto.setSessionType(e.getSessionType());
        dto.setLocked(e.isLocked());
        dto.setTimetableVersion(e.getTimetableVersion());
        return dto;
    }

    // Getters and Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getDayOfWeek() { return dayOfWeek; }
    public void setDayOfWeek(String dayOfWeek) { this.dayOfWeek = dayOfWeek; }

    public Integer getPeriodNumber() { return periodNumber; }
    public void setPeriodNumber(Integer periodNumber) { this.periodNumber = periodNumber; }

    public String getStartTime() { return startTime; }
    public void setStartTime(String startTime) { this.startTime = startTime; }

    public String getEndTime() { return endTime; }
    public void setEndTime(String endTime) { this.endTime = endTime; }

    public Integer getDurationHours() { return durationHours; }
    public void setDurationHours(Integer durationHours) { this.durationHours = durationHours; }

    public Long getBatchId() { return batchId; }
    public void setBatchId(Long batchId) { this.batchId = batchId; }

    public String getBatchName() { return batchName; }
    public void setBatchName(String batchName) { this.batchName = batchName; }

    public String getCourse() { return course; }
    public void setCourse(String course) { this.course = course; }

    public Integer getSemester() { return semester; }
    public void setSemester(Integer semester) { this.semester = semester; }

    public String getSection() { return section; }
    public void setSection(String section) { this.section = section; }

    public Long getSubjectId() { return subjectId; }
    public void setSubjectId(Long subjectId) { this.subjectId = subjectId; }

    public String getSubjectCode() { return subjectCode; }
    public void setSubjectCode(String subjectCode) { this.subjectCode = subjectCode; }

    public String getSubjectName() { return subjectName; }
    public void setSubjectName(String subjectName) { this.subjectName = subjectName; }

    public Long getFacultyId() { return facultyId; }
    public void setFacultyId(Long facultyId) { this.facultyId = facultyId; }

    public String getFacultyName() { return facultyName; }
    public void setFacultyName(String facultyName) { this.facultyName = facultyName; }

    public String getFacultyDesignation() { return facultyDesignation; }
    public void setFacultyDesignation(String facultyDesignation) { this.facultyDesignation = facultyDesignation; }

    public Long getRoomId() { return roomId; }
    public void setRoomId(Long roomId) { this.roomId = roomId; }

    public String getRoomNumber() { return roomNumber; }
    public void setRoomNumber(String roomNumber) { this.roomNumber = roomNumber; }

    public String getRoomBuilding() { return roomBuilding; }
    public void setRoomBuilding(String roomBuilding) { this.roomBuilding = roomBuilding; }

    public Long getLabId() { return labId; }
    public void setLabId(Long labId) { this.labId = labId; }

    public String getLabName() { return labName; }
    public void setLabName(String labName) { this.labName = labName; }

    public String getLabBuilding() { return labBuilding; }
    public void setLabBuilding(String labBuilding) { this.labBuilding = labBuilding; }

    public String getSessionType() { return sessionType; }
    public void setSessionType(String sessionType) { this.sessionType = sessionType; }

    public boolean isLocked() { return isLocked; }
    public void setLocked(boolean locked) { isLocked = locked; }

    public Integer getTimetableVersion() { return timetableVersion; }
    public void setTimetableVersion(Integer timetableVersion) { this.timetableVersion = timetableVersion; }
}
