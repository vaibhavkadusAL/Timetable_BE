package com.amsa.timetable.controller;

import com.amsa.timetable.entity.FacultySubjectMapping;
import com.amsa.timetable.entity.User;
import com.amsa.timetable.service.FacultyService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/faculty")
public class FacultyController {

    private final FacultyService facultyService;

    public FacultyController(FacultyService facultyService) {
        this.facultyService = facultyService;
    }

    @GetMapping
    public ResponseEntity<List<User>> getAllFaculty() {
        return ResponseEntity.ok(facultyService.getAllFaculty());
    }

    @GetMapping("/teaching")
    public ResponseEntity<List<User>> getTeachingFaculty() {
        return ResponseEntity.ok(facultyService.getTeachingFaculty());
    }

    @GetMapping("/{id}")
    public ResponseEntity<User> getFacultyById(@PathVariable Long id) {
        return ResponseEntity.ok(facultyService.getFacultyById(id));
    }

    @PostMapping
    @PreAuthorize("hasAuthority('ROLE_SUPER_USER')")
    public ResponseEntity<User> createFaculty(@RequestBody User user) {
        return ResponseEntity.ok(facultyService.createFacultyUser(user));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAuthority('ROLE_SUPER_USER')")
    public ResponseEntity<Void> deleteFaculty(@PathVariable Long id) {
        facultyService.deleteFaculty(id);
        return ResponseEntity.noContent().build();
    }

    // --- Mappings & Preferred Slots ---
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
            @RequestBody List<FacultySubjectMapping> mappings) {
        return ResponseEntity.ok(facultyService.saveAllMappingsForFaculty(id, mappings));
    }

    @PostMapping("/mapping")
    public ResponseEntity<FacultySubjectMapping> saveMapping(@RequestBody FacultySubjectMapping mapping) {
        return ResponseEntity.ok(facultyService.saveMapping(mapping));
    }

    @DeleteMapping("/mapping/{id}")
    public ResponseEntity<Void> deleteMapping(@PathVariable Long id) {
        facultyService.deleteMapping(id);
        return ResponseEntity.noContent().build();
    }
}
