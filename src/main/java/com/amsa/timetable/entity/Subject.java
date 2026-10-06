package com.amsa.timetable.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "subjects")
public class Subject {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String subjectCode; // e.g. "BCA-301", "CS-502"

    @Column(nullable = false)
    private String subjectName; // e.g. "Core Java Programming", "Data Structures & Algorithms"

    @Column(nullable = false)
    private String course; // e.g. "BCA", "B.Tech CSE"

    @Column(nullable = false)
    private Integer semester; // e.g. 3

    private String department;
    private boolean practicalSupported; // true if it requires lab sessions

    public Subject() {}

    public Subject(String subjectCode, String subjectName, String course, Integer semester, String department, boolean practicalSupported) {
        this.subjectCode = subjectCode;
        this.subjectName = subjectName;
        this.course = course;
        this.semester = semester;
        this.department = department;
        this.practicalSupported = practicalSupported;
    }

    // Getters and Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getSubjectCode() { return subjectCode; }
    public void setSubjectCode(String subjectCode) { this.subjectCode = subjectCode; }

    public String getSubjectName() { return subjectName; }
    public void setSubjectName(String subjectName) { this.subjectName = subjectName; }

    public String getCourse() { return course; }
    public void setCourse(String course) { this.course = course; }

    public Integer getSemester() { return semester; }
    public void setSemester(Integer semester) { this.semester = semester; }

    public String getDepartment() { return department; }
    public void setDepartment(String department) { this.department = department; }

    public boolean isPracticalSupported() { return practicalSupported; }
    public void setPracticalSupported(boolean practicalSupported) { this.practicalSupported = practicalSupported; }
}
