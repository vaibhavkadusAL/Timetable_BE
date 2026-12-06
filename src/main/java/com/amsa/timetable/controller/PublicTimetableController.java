package com.amsa.timetable.controller;

import com.amsa.timetable.dto.TimetableGridDto;
import com.amsa.timetable.dto.TimetableSlotDto;
import com.amsa.timetable.entity.BatchSection;
import com.amsa.timetable.entity.Department;
import com.amsa.timetable.entity.AcademicYear;
import com.amsa.timetable.entity.Lab;
import com.amsa.timetable.entity.Room;
import com.amsa.timetable.repository.*;
import com.amsa.timetable.service.TimetableQueryService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.*;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/public")
public class PublicTimetableController {

    private final TimetableQueryService queryService;
    private final BatchSectionRepository batchSectionRepository;
    private final RoomRepository roomRepository;
    private final LabRepository labRepository;
    private final DepartmentRepository departmentRepository;
    private final AcademicYearRepository academicYearRepository;
    private final TimetableEntryRepository timetableEntryRepository;

    public PublicTimetableController(
            TimetableQueryService queryService,
            BatchSectionRepository batchSectionRepository,
            RoomRepository roomRepository,
            LabRepository labRepository,
            DepartmentRepository departmentRepository,
            AcademicYearRepository academicYearRepository,
            TimetableEntryRepository timetableEntryRepository) {
        this.queryService = queryService;
        this.batchSectionRepository = batchSectionRepository;
        this.roomRepository = roomRepository;
        this.labRepository = labRepository;
        this.departmentRepository = departmentRepository;
        this.academicYearRepository = academicYearRepository;
        this.timetableEntryRepository = timetableEntryRepository;
    }

    @GetMapping("/health")
    public ResponseEntity<Map<String, String>> health() {
        return ResponseEntity.ok(Map.of("status", "UP", "service", "timetable-backend"));
    }

    @GetMapping({"/structure", "/academic-structure"})
    public ResponseEntity<Map<String, Object>> getAcademicStructure() {
        Map<String, Object> structure = new HashMap<>();
        structure.put("academicYears", academicYearRepository.findAll());
        structure.put("departments", departmentRepository.findAll());
        structure.put("batches", batchSectionRepository.findAll());
        structure.put("rooms", roomRepository.findAll());
        structure.put("labs", labRepository.findAll());
        return ResponseEntity.ok(structure);
    }

    @GetMapping({"/grid", "/timetable/grid"})
    public ResponseEntity<TimetableGridDto> getPublicGrid(
            @RequestParam(defaultValue = "BATCH") String scopeType,
            @RequestParam(required = false) Long scopeId) {
        String normalizedScope = scopeType != null ? scopeType.trim().toUpperCase() : "BATCH";
        if (!"BATCH".equals(normalizedScope) && !"CLASS".equals(normalizedScope)
                && !"ROOM".equals(normalizedScope) && !"LAB".equals(normalizedScope)) {
            throw new IllegalArgumentException("Public timetable viewer supports only BATCH, CLASS, ROOM, or LAB scopes.");
        }
        String effectiveScope = "BATCH".equals(normalizedScope) ? "CLASS" : normalizedScope;
        return ResponseEntity.ok(queryService.getGrid(effectiveScope, scopeId != null ? scopeId : 1L));
    }

    @GetMapping({"/batch/{id}", "/timetable/batch/{id}"})
    public ResponseEntity<Map<String, Object>> getBatchTimetable(@PathVariable Long id) {
        Optional<BatchSection> batchOpt = batchSectionRepository.findById(id);
        if (batchOpt.isEmpty()) {
            return ResponseEntity.notFound().build();
        }
        BatchSection batch = batchOpt.get();
        List<TimetableSlotDto> slots = queryService.filterSlots(id, null, null, null, null);

        Map<String, Object> res = new HashMap<>();
        res.put("batchId", batch.getId());
        res.put("batchName", batch.getBatchName());
        res.put("course", batch.getCourse());
        res.put("semester", batch.getSemester());
        res.put("section", batch.getSection());
        res.put("department", batch.getDepartment());
        res.put("academicYear", batch.getAcademicYear());
        res.put("slots", slots);
        return ResponseEntity.ok(res);
    }

    @GetMapping({"/room/{roomNumber}", "/timetable/room/{roomNumber}"})
    public ResponseEntity<Map<String, Object>> getRoomTimetable(@PathVariable String roomNumber) {
        Optional<Room> roomOpt = roomRepository.findByRoomNumber(roomNumber);
        if (roomOpt.isPresent()) {
            Room room = roomOpt.get();
            List<TimetableSlotDto> slots = queryService.filterSlots(null, null, room.getId(), null, null);

            Map<String, Object> res = new HashMap<>();
            res.put("roomId", room.getId());
            res.put("roomNumber", room.getRoomNumber());
            res.put("building", room.getBuilding());
            res.put("capacity", room.getCapacity());
            res.put("roomType", room.getRoomType());
            res.put("slots", slots);
            return ResponseEntity.ok(res);
        }

        Optional<Lab> labOpt = labRepository.findAll().stream()
                .filter(l -> l.getLabName() != null && l.getLabName().equalsIgnoreCase(roomNumber))
                .findFirst();
        if (labOpt.isPresent()) {
            Lab lab = labOpt.get();
            List<TimetableSlotDto> slots = queryService.filterSlots(null, null, null, lab.getId(), null);

            Map<String, Object> res = new HashMap<>();
            res.put("labId", lab.getId());
            res.put("roomNumber", lab.getLabName());
            res.put("building", lab.getBuilding());
            res.put("capacity", lab.getCapacity());
            res.put("roomType", lab.getLabType());
            res.put("slots", slots);
            return ResponseEntity.ok(res);
        }

        return ResponseEntity.notFound().build();
    }
}
