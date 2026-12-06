package com.amsa.timetable.controller;

import com.amsa.timetable.dto.TimetableSlotDto;
import com.amsa.timetable.dto.UserProfileDto;
import com.amsa.timetable.entity.FacultySubjectMapping;
import com.amsa.timetable.service.TeacherService;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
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
    private final ObjectMapper objectMapper;

    public TeacherController(TeacherService teacherService, ObjectMapper objectMapper) {
        this.teacherService = teacherService;
        this.objectMapper = objectMapper;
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
            @RequestBody JsonNode payload) {
        if (payload != null && payload.isArray()) {
            List<FacultySubjectMapping> mappings = objectMapper.convertValue(payload, new TypeReference<>() {});
            return ResponseEntity.ok(teacherService.updateMyPreferences(auth.getName(), mappings));
        }
        String preferredDay = payload != null && payload.hasNonNull("preferredDay") ? payload.get("preferredDay").asText() : null;
        Integer preferredPeriod = payload != null && payload.hasNonNull("preferredPeriodNumber") ? payload.get("preferredPeriodNumber").asInt() : null;
        String preferenceNote = payload != null && payload.hasNonNull("preferenceNote") ? payload.get("preferenceNote").asText() : null;
        return ResponseEntity.ok(teacherService.applyDefaultPreference(auth.getName(), preferredDay, preferredPeriod, preferenceNote));
    }
}
