package com.amsa.timetable.controller;

import com.amsa.timetable.dto.*;
import com.amsa.timetable.service.TimetableGenerationService;
import com.amsa.timetable.service.TimetableQueryService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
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
    @PreAuthorize("hasAnyAuthority('ROLE_SUPER_USER', 'ROLE_ADMIN', 'ROLE_HOD')")
    public ResponseEntity<GenerateResultDto> generateTimetable(@Valid @RequestBody(required = false) GenerateRequest request) {
        if (request == null) request = new GenerateRequest();
        return ResponseEntity.ok(generationService.generateTimetable(request));
    }

    @GetMapping("/grid")
    public ResponseEntity<TimetableGridDto> getGrid(
            @RequestParam(defaultValue = "ALL") String scopeType,
            @RequestParam(required = false) Long scopeId,
            Authentication auth) {
        boolean isTeacherOnly = isTeacherOnly(auth);
        return ResponseEntity.ok(queryService.getGridForPrincipal(scopeType, scopeId, auth != null ? auth.getName() : null, isTeacherOnly));
    }

    @GetMapping("/slots")
    public ResponseEntity<List<TimetableSlotDto>> getSlots(
            @RequestParam(required = false) Long batchId,
            @RequestParam(required = false) Long facultyId,
            @RequestParam(required = false) Long roomId,
            @RequestParam(required = false) Long labId,
            @RequestParam(required = false) String dayOfWeek,
            Authentication auth) {
        boolean isTeacherOnly = isTeacherOnly(auth);
        return ResponseEntity.ok(queryService.filterSlotsForPrincipal(batchId, facultyId, roomId, labId, dayOfWeek, auth != null ? auth.getName() : null, isTeacherOnly));
    }

    @PostMapping("/adjust")
    @PreAuthorize("hasAnyAuthority('ROLE_SUPER_USER', 'ROLE_ADMIN', 'ROLE_HOD')")
    public ResponseEntity<TimetableSlotDto> adjustSlot(@Valid @RequestBody ManualAdjustmentRequest request) {
        return ResponseEntity.ok(queryService.adjustSlot(request));
    }

    @PostMapping("/reset")
    @PreAuthorize("hasAnyAuthority('ROLE_SUPER_USER', 'ROLE_ADMIN', 'ROLE_HOD')")
    public ResponseEntity<Void> resetTimetable() {
        queryService.resetAll();
        return ResponseEntity.noContent().build();
    }

    private boolean isTeacherOnly(Authentication auth) {
        if (auth == null || auth.getAuthorities() == null) return false;
        boolean hasAdmin = auth.getAuthorities().stream()
                .anyMatch(a -> "ROLE_SUPER_USER".equals(a.getAuthority()) || "ROLE_ADMIN".equals(a.getAuthority()) || "ROLE_HOD".equals(a.getAuthority()));
        return !hasAdmin;
    }
}
