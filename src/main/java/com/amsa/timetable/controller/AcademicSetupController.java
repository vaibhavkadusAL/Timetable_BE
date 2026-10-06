package com.amsa.timetable.controller;

import com.amsa.timetable.entity.AcademicYear;
import com.amsa.timetable.entity.Department;
import com.amsa.timetable.repository.AcademicYearRepository;
import com.amsa.timetable.repository.DepartmentRepository;
import com.amsa.timetable.service.AuditService;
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

    // --- Academic Years ---
    @GetMapping("/years")
    public ResponseEntity<List<AcademicYear>> getAllYears() {
        return ResponseEntity.ok(academicYearRepository.findAll());
    }

    @PostMapping("/years")
    public ResponseEntity<AcademicYear> createYear(@RequestBody AcademicYear year) {
        if (year.getTerm() == null || year.getTerm().trim().isEmpty()) {
            year.setTerm("ODD_SEMESTER");
        }
        if (year.getYearCode() == null || year.getYearCode().trim().isEmpty()) {
            year.setYearCode("2026-27");
        }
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
        academicYearRepository.findAll().forEach(y -> {
            y.setCurrent(false);
            academicYearRepository.save(y);
        });
        AcademicYear current = academicYearRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Academic year not found: " + id));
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

    // --- Departments ---
    @GetMapping("/departments")
    public ResponseEntity<List<Department>> getAllDepartments() {
        return ResponseEntity.ok(departmentRepository.findAll());
    }

    @PostMapping("/departments")
    public ResponseEntity<Department> createDepartment(@RequestBody Department dept) {
        if (dept.getDepartmentCode() == null || dept.getDepartmentCode().trim().isEmpty()) {
            dept.setDepartmentCode("DEPT");
        }
        if (dept.getDepartmentName() == null || dept.getDepartmentName().trim().isEmpty()) {
            dept.setDepartmentName("Department of " + dept.getDepartmentCode());
        }
        Department saved = departmentRepository.save(dept);
        auditService.log("CREATE_DEPARTMENT", "Department", saved.getId().toString(), "Created department: " + saved.getDepartmentName());
        return ResponseEntity.ok(saved);
    }

    @PutMapping("/departments/{id}")
    public ResponseEntity<Department> updateDepartment(@PathVariable Long id, @RequestBody Department dept) {
        Department existing = departmentRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Department not found: " + id));
        existing.setDepartmentCode(dept.getDepartmentCode());
        existing.setDepartmentName(dept.getDepartmentName());
        existing.setHodName(dept.getHodName());
        existing.setContactEmail(dept.getContactEmail());
        existing.setBuilding(dept.getBuilding());
        existing.setActive(dept.isActive());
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
