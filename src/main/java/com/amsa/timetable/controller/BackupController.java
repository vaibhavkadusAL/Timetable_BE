package com.amsa.timetable.controller;

import com.amsa.timetable.service.BackupService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/backup")
@PreAuthorize("hasAnyAuthority('ROLE_SUPER_USER', 'ROLE_ADMIN', 'ROLE_HOD')")
public class BackupController {

    private final BackupService backupService;

    public BackupController(BackupService backupService) {
        this.backupService = backupService;
    }

    @GetMapping("/export")
    public ResponseEntity<Map<String, Object>> exportBackup() {
        return ResponseEntity.ok(backupService.createBackupSnapshot());
    }

    @PostMapping("/restore")
    public ResponseEntity<Map<String, Object>> restoreBackup(@RequestBody Map<String, Object> payload) {
        return ResponseEntity.ok(backupService.restoreBackupSnapshot(payload));
    }
}
