package com.amsa.timetable.controller;

import com.amsa.timetable.dto.*;
import com.amsa.timetable.service.TimetableGenerationService;
import com.amsa.timetable.service.TimetableQueryService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/timetable")
public class TimetableController {

    private final TimetableGenerationService generationService;
    private final TimetableQueryService queryService;

    public TimetableController(TimetableGenerationService generationService, TimetableQueryService queryService) {
        this.generationService = generationService;
        this.queryService = queryService;
    }

    @PostMapping("/generate")
    @PreAuthorize("hasAuthority('ROLE_SUPER_USER')")
    public ResponseEntity<GenerateResultDto> generateTimetable(@RequestBody(required = false) GenerateRequest request) {
        if (request == null) request = new GenerateRequest();
        return ResponseEntity.ok(generationService.generateTimetable(request));
    }

    @GetMapping("/grid")
    public ResponseEntity<TimetableGridDto> getGrid(
            @RequestParam(defaultValue = "ALL") String scopeType,
            @RequestParam(required = false) Long scopeId) {
        return ResponseEntity.ok(queryService.getGrid(scopeType, scopeId != null ? scopeId : 1L));
    }

    @GetMapping("/slots")
    public ResponseEntity<List<TimetableSlotDto>> getSlots(
            @RequestParam(required = false) Long batchId,
            @RequestParam(required = false) Long facultyId,
            @RequestParam(required = false) Long roomId,
            @RequestParam(required = false) Long labId,
            @RequestParam(required = false) String dayOfWeek) {
        return ResponseEntity.ok(queryService.filterSlots(batchId, facultyId, roomId, labId, dayOfWeek));
    }

    @PostMapping("/adjust")
    @PreAuthorize("hasAuthority('ROLE_SUPER_USER')")
    public ResponseEntity<TimetableSlotDto> adjustSlot(@RequestBody ManualAdjustmentRequest request) {
        return ResponseEntity.ok(queryService.adjustSlot(request));
    }

    @PostMapping("/reset")
    @PreAuthorize("hasAuthority('ROLE_SUPER_USER')")
    public ResponseEntity<Void> resetTimetable() {
        queryService.resetAll();
        return ResponseEntity.noContent().build();
    }
}
