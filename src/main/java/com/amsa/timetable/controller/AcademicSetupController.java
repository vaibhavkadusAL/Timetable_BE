package com.amsa.timetable.controller;

import com.amsa.timetable.dto.AcademicYearRequest;
import com.amsa.timetable.dto.DepartmentRequest;
import com.amsa.timetable.entity.AcademicYear;
import com.amsa.timetable.entity.Department;
import com.amsa.timetable.repository.AcademicYearRepository;
import com.amsa.timetable.repository.DepartmentRepository;
import com.amsa.timetable.service.AuditService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/academic")
@PreAuthorize("hasAnyAuthority('ROLE_SUPER_USER', 'ROLE_ADMIN', 'ROLE_HOD')")
public class AcademicSetupController {

    private final AcademicYearRepository academicYearRepository;
    private final DepartmentRepository departmentRepository;
    private final AuditService auditService;

    public AcademicSetupController(
            AcademicYearRepository academicYearRepository,
            DepartmentRepository departmentRepository,
            AuditService auditService) {
        this.academicYearRepository = academicYearRepository;
        this.departmentRepository = departmentRepository;
        this.auditService = auditService;
    }

    @GetMapping("/years")
    public ResponseEntity<List<AcademicYear>> getAllYears() {
        return ResponseEntity.ok(academicYearRepository.findAll());
    }

    @PostMapping("/years")
    public ResponseEntity<AcademicYear> createYear(@Valid @RequestBody AcademicYearRequest req) {
        String code = req.getEffectiveYearCode();
        if (code == null) code = "2026-27";
        String term = (req.getTerm() != null && !req.getTerm().isBlank()) ? req.getTerm().trim() : "ODD_SEMESTER";

        AcademicYear year = new AcademicYear(code, term, req.isCurrent(), req.getStartDate(), req.getEndDate());
        if (year.isCurrent()) {
            academicYearRepository.findAll().forEach(y -> {
                y.setCurrent(false);
                academicYearRepository.save(y);
            });
        }
        AcademicYear saved = academicYearRepository.save(year);
        auditService.log("CREATE_ACADEMIC_YEAR", "AcademicYear", saved.getId().toString(), "Created academic year: " + saved.getYearCode());
        return ResponseEntity.ok(saved);
    }

    @PutMapping("/years/{id}/set-current")
    @Transactional
    public ResponseEntity<AcademicYear> setCurrentYear(@PathVariable Long id) {
        AcademicYear current = academicYearRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Academic year not found."));
        academicYearRepository.findAll().forEach(y -> {
            y.setCurrent(false);
            academicYearRepository.save(y);
        });
        current.setCurrent(true);
        AcademicYear saved = academicYearRepository.save(current);
        auditService.log("SET_CURRENT_ACADEMIC_YEAR", "AcademicYear", saved.getId().toString(), "Set current academic year: " + saved.getYearCode());
        return ResponseEntity.ok(saved);
    }

    @DeleteMapping("/years/{id}")
    public ResponseEntity<Void> deleteYear(@PathVariable Long id) {
        academicYearRepository.deleteById(id);
        auditService.log("DELETE_ACADEMIC_YEAR", "AcademicYear", id.toString(), "Deleted academic year ID: " + id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/departments")
    public ResponseEntity<List<Department>> getAllDepartments() {
        return ResponseEntity.ok(departmentRepository.findAll());
    }

    @PostMapping("/departments")
    public ResponseEntity<Department> createDepartment(@Valid @RequestBody DepartmentRequest req) {
        String code = req.getEffectiveCode() != null ? req.getEffectiveCode().toUpperCase() : "DEPT";
        String name = req.getEffectiveName() != null ? req.getEffectiveName() : "Department of " + code;

        Department dept = new Department(code, name, req.getHodName(), req.getContactEmail(), req.getBuilding());
        if (req.getFloor() != null) dept.setFloor(req.getFloor());
        if (req.getDescription() != null) dept.setDescription(req.getDescription());
        if (req.getCoursesCount() != null) dept.setCoursesCount(req.getCoursesCount());
        dept.setActive(req.isActive());

        Department saved = departmentRepository.save(dept);
        auditService.log("CREATE_DEPARTMENT", "Department", saved.getId().toString(), "Created department: " + saved.getDepartmentName());
        return ResponseEntity.ok(saved);
    }

    @PutMapping("/departments/{id}")
    public ResponseEntity<Department> updateDepartment(@PathVariable Long id, @Valid @RequestBody DepartmentRequest req) {
        Department existing = departmentRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Department not found."));
        if (req.getEffectiveCode() != null) existing.setDepartmentCode(req.getEffectiveCode().toUpperCase());
        if (req.getEffectiveName() != null) existing.setDepartmentName(req.getEffectiveName());
        if (req.getHodName() != null) existing.setHodName(req.getHodName());
        if (req.getContactEmail() != null) existing.setContactEmail(req.getContactEmail());
        if (req.getBuilding() != null) existing.setBuilding(req.getBuilding());
        if (req.getFloor() != null) existing.setFloor(req.getFloor());
        if (req.getDescription() != null) existing.setDescription(req.getDescription());
        if (req.getCoursesCount() != null) existing.setCoursesCount(req.getCoursesCount());
        existing.setActive(req.isActive());

        Department saved = departmentRepository.save(existing);
        auditService.log("UPDATE_DEPARTMENT", "Department", saved.getId().toString(), "Updated department: " + saved.getDepartmentName());
        return ResponseEntity.ok(saved);
    }

    @DeleteMapping("/departments/{id}")
    public ResponseEntity<Void> deleteDepartment(@PathVariable Long id) {
        departmentRepository.deleteById(id);
        auditService.log("DELETE_DEPARTMENT", "Department", id.toString(), "Deleted department ID: " + id);
        return ResponseEntity.noContent().build();
    }
}
