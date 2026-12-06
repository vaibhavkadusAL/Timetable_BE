package com.amsa.timetable.controller;

import com.amsa.timetable.dto.CreateFacultyRequest;
import com.amsa.timetable.dto.FacultyMappingRequest;
import com.amsa.timetable.dto.UserProfileDto;
import com.amsa.timetable.entity.FacultySubjectMapping;
import com.amsa.timetable.service.FacultyService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/faculty")
@PreAuthorize("hasAnyAuthority('ROLE_SUPER_USER', 'ROLE_ADMIN', 'ROLE_HOD')")
public class FacultyController {

    private final FacultyService facultyService;

    public FacultyController(FacultyService facultyService) {
        this.facultyService = facultyService;
    }

    @GetMapping
    public ResponseEntity<List<UserProfileDto>> getAllFaculty() {
        return ResponseEntity.ok(facultyService.getAllFaculty());
    }

    @GetMapping("/teaching")
    public ResponseEntity<List<UserProfileDto>> getTeachingFaculty() {
        return ResponseEntity.ok(facultyService.getTeachingFaculty());
    }

    @GetMapping("/{id}")
    public ResponseEntity<UserProfileDto> getFacultyById(@PathVariable Long id) {
        return ResponseEntity.ok(facultyService.getFacultyById(id));
    }

    @PostMapping
    public ResponseEntity<UserProfileDto> createFaculty(@Valid @RequestBody CreateFacultyRequest request) {
        return ResponseEntity.ok(facultyService.createFacultyUser(request));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteFaculty(@PathVariable Long id, Authentication auth) {
        facultyService.deleteFaculty(id, auth != null ? auth.getName() : null);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/mappings")
    public ResponseEntity<List<FacultySubjectMapping>> getAllMappings() {
        return ResponseEntity.ok(facultyService.getAllMappings());
    }

    @GetMapping("/{id}/subjects")
    public ResponseEntity<List<FacultySubjectMapping>> getMappingsByFaculty(@PathVariable Long id) {
        return ResponseEntity.ok(facultyService.getMappingsByFaculty(id));
    }

    @PostMapping("/{id}/subjects/bulk")
    public ResponseEntity<List<FacultySubjectMapping>> saveAllMappingsForFaculty(
            @PathVariable Long id,
            @Valid @RequestBody List<@Valid FacultyMappingRequest> mappings) {
        return ResponseEntity.ok(facultyService.saveAllMappingsForFaculty(id, mappings));
    }

    @PostMapping("/mapping")
    public ResponseEntity<FacultySubjectMapping> saveMapping(@Valid @RequestBody FacultyMappingRequest mapping) {
        return ResponseEntity.ok(facultyService.saveMapping(mapping));
    }

    @DeleteMapping("/mapping/{id}")
    public ResponseEntity<Void> deleteMapping(@PathVariable Long id) {
        facultyService.deleteMapping(id);
        return ResponseEntity.noContent().build();
    }
}
