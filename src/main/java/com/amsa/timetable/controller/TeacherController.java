package com.amsa.timetable.controller;

import com.amsa.timetable.dto.TimetableSlotDto;
import com.amsa.timetable.dto.UserProfileDto;
import com.amsa.timetable.entity.FacultySubjectMapping;
import com.amsa.timetable.service.TeacherService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/teacher/me")
@PreAuthorize("hasAnyAuthority('ROLE_TEACHER', 'ROLE_SUPER_USER', 'ROLE_ADMIN', 'ROLE_HOD')")
public class TeacherController {

    private final TeacherService teacherService;

    public TeacherController(TeacherService teacherService) {
        this.teacherService = teacherService;
    }

    @GetMapping("/profile")
    public ResponseEntity<UserProfileDto> getMyProfile(Authentication auth) {
        return ResponseEntity.ok(teacherService.getProfile(auth.getName()));
    }

    @GetMapping("/schedule")
    public ResponseEntity<List<TimetableSlotDto>> getMySchedule(Authentication auth) {
        return ResponseEntity.ok(teacherService.getMySchedule(auth.getName()));
    }

    @GetMapping("/subjects")
    public ResponseEntity<List<FacultySubjectMapping>> getMySubjects(Authentication auth) {
        return ResponseEntity.ok(teacherService.getMySubjects(auth.getName()));
    }

    @GetMapping("/workload")
    public ResponseEntity<Map<String, Object>> getMyWorkload(Authentication auth) {
        return ResponseEntity.ok(teacherService.getMyWorkload(auth.getName()));
    }

    @GetMapping({"/today", "/today-classes"})
    public ResponseEntity<Map<String, Object>> getTodayClasses(Authentication auth) {
        return ResponseEntity.ok(teacherService.getTodayClasses(auth.getName()));
    }

    @PostMapping("/preferences")
    public ResponseEntity<List<FacultySubjectMapping>> updateMyPreferences(
            Authentication auth,
            @RequestBody List<FacultySubjectMapping> mappings) {
        return ResponseEntity.ok(teacherService.updateMyPreferences(auth.getName(), mappings));
    }
}
