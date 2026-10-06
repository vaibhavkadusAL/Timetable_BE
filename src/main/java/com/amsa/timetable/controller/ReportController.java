package com.amsa.timetable.controller;

import com.amsa.timetable.service.ReportService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/reports")
@PreAuthorize("hasAnyAuthority('ROLE_SUPER_USER', 'ROLE_ADMIN', 'ROLE_HOD')")
public class ReportController {

    private final ReportService reportService;

    public ReportController(ReportService reportService) {
        this.reportService = reportService;
    }

    @GetMapping("/dashboard-stats")
    public ResponseEntity<Map<String, Object>> getDashboardStats() {
        return ResponseEntity.ok(reportService.getDashboardSummary());
    }

    @GetMapping("/faculty-workload")
    public ResponseEntity<List<Map<String, Object>>> getFacultyWorkload(
            @RequestParam(required = false) String department,
            @RequestParam(required = false) String course) {
        return ResponseEntity.ok(reportService.getFacultyWorkloadReport(department, course));
    }

    @GetMapping("/room-utilization")
    public ResponseEntity<List<Map<String, Object>>> getRoomUtilization() {
        return ResponseEntity.ok(reportService.getRoomUtilizationReport());
    }
}
