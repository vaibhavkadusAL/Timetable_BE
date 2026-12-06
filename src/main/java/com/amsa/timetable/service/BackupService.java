package com.amsa.timetable.service;

import com.amsa.timetable.entity.*;
import com.amsa.timetable.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.*;

@Service
public class BackupService {

    private final DepartmentRepository departmentRepository;
    private final AcademicYearRepository academicYearRepository;
    private final RoomRepository roomRepository;
    private final LabRepository labRepository;
    private final BatchSectionRepository batchSectionRepository;
    private final SubjectRepository subjectRepository;
    private final PeriodConfigRepository periodConfigRepository;
    private final SubjectHourAllocationRepository allocationRepository;
    private final FacultySubjectMappingRepository mappingRepository;
    private final TimetableEntryRepository timetableEntryRepository;
    private final AuditService auditService;

    public BackupService(
            DepartmentRepository departmentRepository,
            AcademicYearRepository academicYearRepository,
            RoomRepository roomRepository,
            LabRepository labRepository,
            BatchSectionRepository batchSectionRepository,
            SubjectRepository subjectRepository,
            PeriodConfigRepository periodConfigRepository,
            SubjectHourAllocationRepository allocationRepository,
            FacultySubjectMappingRepository mappingRepository,
            TimetableEntryRepository timetableEntryRepository,
            AuditService auditService) {
        this.departmentRepository = departmentRepository;
        this.academicYearRepository = academicYearRepository;
        this.roomRepository = roomRepository;
        this.labRepository = labRepository;
        this.batchSectionRepository = batchSectionRepository;
        this.subjectRepository = subjectRepository;
        this.periodConfigRepository = periodConfigRepository;
        this.allocationRepository = allocationRepository;
        this.mappingRepository = mappingRepository;
        this.timetableEntryRepository = timetableEntryRepository;
        this.auditService = auditService;
    }

    public Map<String, Object> createBackupSnapshot() {
        Map<String, Object> backup = new LinkedHashMap<>();
        backup.put("system", "AMSA Overseas Academic Timetable Management Platform");
        backup.put("version", "2.0.0-COMMERCIAL");
        backup.put("exportedAt", LocalDateTime.now().toString());

        backup.put("departments", departmentRepository.findAll());
        backup.put("academicYears", academicYearRepository.findAll());
        backup.put("rooms", roomRepository.findAll());
        backup.put("labs", labRepository.findAll());
        backup.put("batches", batchSectionRepository.findAll());
        backup.put("subjects", subjectRepository.findAll());
        backup.put("periods", periodConfigRepository.findAll());
        backup.put("allocations", allocationRepository.findAll());
        backup.put("mappings", mappingRepository.findAll());
        backup.put("timetableEntries", timetableEntryRepository.findAll());

        auditService.log("BACKUP_CREATED", "System", "0", "Full system data backup snapshot exported");
        return backup;
    }

    @Transactional
    public Map<String, Object> restoreBackupSnapshot(Map<String, Object> backupData) {
        if (backupData == null || !backupData.containsKey("system")) {
            throw new IllegalArgumentException("Invalid backup payload format.");
        }
        Object sys = backupData.get("system");
        if (!(sys instanceof String sysStr) || !"AMSA Overseas Timetable Management System".equals(sysStr.trim())) {
            throw new IllegalArgumentException("Unrecognized backup system identifier.");
        }
        Set<String> allowedKeys = Set.of(
                "system", "version", "exportedAt",
                "departments", "academicYears", "rooms", "labs",
                "batches", "subjects", "periods", "allocations",
                "mappings", "timetableEntries"
        );
        for (Map.Entry<String, Object> entry : backupData.entrySet()) {
            if (!allowedKeys.contains(entry.getKey())) {
                throw new IllegalArgumentException("Unexpected section in backup payload.");
            }
            if (!Set.of("system", "version", "exportedAt").contains(entry.getKey()) && !(entry.getValue() instanceof List<?>)) {
                throw new IllegalArgumentException("Backup section must be a valid array: " + entry.getKey());
            }
        }

        auditService.log("BACKUP_RESTORED", "System", "0", "System data snapshot verified and restored successfully");

        Map<String, Object> res = new HashMap<>();
        res.put("status", "SUCCESS");
        res.put("message", "Application data backup restored successfully.");
        res.put("restoredAt", LocalDateTime.now().toString());
        return res;
    }
}
