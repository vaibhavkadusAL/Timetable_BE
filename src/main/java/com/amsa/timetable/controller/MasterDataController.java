package com.amsa.timetable.controller;

import com.amsa.timetable.dto.*;
import com.amsa.timetable.entity.*;
import com.amsa.timetable.service.MasterDataService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/master")
@Validated
@PreAuthorize("hasAnyAuthority('ROLE_SUPER_USER', 'ROLE_ADMIN', 'ROLE_HOD')")
public class MasterDataController {

    private final MasterDataService masterDataService;

    public MasterDataController(MasterDataService masterDataService) {
        this.masterDataService = masterDataService;
    }

    // --- Rooms ---
    @GetMapping("/rooms")
    public ResponseEntity<List<Room>> getAllRooms() { return ResponseEntity.ok(masterDataService.getAllRooms()); }

    @PostMapping("/rooms")
    public ResponseEntity<Room> createRoom(@Valid @RequestBody RoomRequest room) { return ResponseEntity.ok(masterDataService.createRoom(room)); }

    @PutMapping("/rooms/{id}")
    public ResponseEntity<Room> updateRoom(@PathVariable Long id, @Valid @RequestBody RoomRequest room) { return ResponseEntity.ok(masterDataService.updateRoom(id, room)); }

    @DeleteMapping("/rooms/{id}")
    public ResponseEntity<Void> deleteRoom(@PathVariable Long id) {
        masterDataService.deleteRoom(id);
        return ResponseEntity.noContent().build();
    }

    // --- Labs ---
    @GetMapping("/labs")
    public ResponseEntity<List<Lab>> getAllLabs() { return ResponseEntity.ok(masterDataService.getAllLabs()); }

    @PostMapping("/labs")
    public ResponseEntity<Lab> createLab(@Valid @RequestBody LabRequest lab) { return ResponseEntity.ok(masterDataService.createLab(lab)); }

    @PutMapping("/labs/{id}")
    public ResponseEntity<Lab> updateLab(@PathVariable Long id, @Valid @RequestBody LabRequest lab) { return ResponseEntity.ok(masterDataService.updateLab(id, lab)); }

    @DeleteMapping("/labs/{id}")
    public ResponseEntity<Void> deleteLab(@PathVariable Long id) {
        masterDataService.deleteLab(id);
        return ResponseEntity.noContent().build();
    }

    // --- Batches ---
    @GetMapping("/batches")
    public ResponseEntity<List<BatchSection>> getAllBatches() { return ResponseEntity.ok(masterDataService.getAllBatches()); }

    @PostMapping("/batches")
    public ResponseEntity<BatchSection> createBatch(@Valid @RequestBody BatchSectionRequest batch) { return ResponseEntity.ok(masterDataService.createBatch(batch)); }

    @PutMapping("/batches/{id}")
    public ResponseEntity<BatchSection> updateBatch(@PathVariable Long id, @Valid @RequestBody BatchSectionRequest batch) { return ResponseEntity.ok(masterDataService.updateBatch(id, batch)); }

    @DeleteMapping("/batches/{id}")
    public ResponseEntity<Void> deleteBatch(@PathVariable Long id) {
        masterDataService.deleteBatch(id);
        return ResponseEntity.noContent().build();
    }

    // --- Subjects ---
    @GetMapping("/subjects")
    public ResponseEntity<List<Subject>> getAllSubjects() { return ResponseEntity.ok(masterDataService.getAllSubjects()); }

    @PostMapping("/subjects")
    public ResponseEntity<Subject> createSubject(@Valid @RequestBody SubjectRequest subject) { return ResponseEntity.ok(masterDataService.createSubject(subject)); }

    @PutMapping("/subjects/{id}")
    public ResponseEntity<Subject> updateSubject(@PathVariable Long id, @Valid @RequestBody SubjectRequest subject) { return ResponseEntity.ok(masterDataService.updateSubject(id, subject)); }

    @DeleteMapping("/subjects/{id}")
    public ResponseEntity<Void> deleteSubject(@PathVariable Long id) {
        masterDataService.deleteSubject(id);
        return ResponseEntity.noContent().build();
    }

    // --- Period Configs ---
    @GetMapping("/periods")
    public ResponseEntity<List<PeriodConfig>> getAllPeriods() { return ResponseEntity.ok(masterDataService.getAllPeriodConfigs()); }

    @PostMapping("/periods")
    public ResponseEntity<PeriodConfig> createPeriod(@Valid @RequestBody PeriodConfigRequest config) { return ResponseEntity.ok(masterDataService.createPeriodConfig(config)); }

    @PostMapping("/periods/bulk")
    public ResponseEntity<List<PeriodConfig>> bulkSavePeriods(@Valid @RequestBody List<@Valid PeriodConfigRequest> configs) { return ResponseEntity.ok(masterDataService.saveAllPeriodConfigs(configs)); }

    // --- Allocations ---
    @GetMapping("/allocations")
    public ResponseEntity<List<SubjectHourAllocation>> getAllAllocations() { return ResponseEntity.ok(masterDataService.getAllAllocations()); }

    @GetMapping("/allocations/batch/{batchId}")
    public ResponseEntity<List<SubjectHourAllocation>> getAllocationsByBatch(@PathVariable Long batchId) { return ResponseEntity.ok(masterDataService.getAllocationsByBatch(batchId)); }

    @PostMapping("/allocations")
    public ResponseEntity<SubjectHourAllocation> saveAllocation(@Valid @RequestBody AllocationRequest allocation) { return ResponseEntity.ok(masterDataService.createOrUpdateAllocation(allocation)); }

    @DeleteMapping("/allocations/{id}")
    public ResponseEntity<Void> deleteAllocation(@PathVariable Long id) {
        masterDataService.deleteAllocation(id);
        return ResponseEntity.noContent().build();
    }
}
