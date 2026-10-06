package com.amsa.timetable.controller;

import com.amsa.timetable.dto.CsvPreviewResultDto;
import com.amsa.timetable.service.CsvService;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;

@RestController
@RequestMapping("/api/csv")
@PreAuthorize("hasAnyAuthority('ROLE_SUPER_USER', 'ROLE_ADMIN', 'ROLE_HOD')")
public class CsvController {

    private final CsvService csvService;

    public CsvController(CsvService csvService) {
        this.csvService = csvService;
    }

    // --- Preview & Validation ---
    @PostMapping("/preview/{type}")
    public ResponseEntity<CsvPreviewResultDto> previewCsv(
            @PathVariable String type,
            @RequestParam("file") MultipartFile file) throws IOException {
        return ResponseEntity.ok(csvService.previewAndValidateCsv(type, file.getBytes()));
    }

    // --- Commit Import ---
    @PostMapping("/commit/{type}")
    public ResponseEntity<Integer> commitCsvImport(
            @PathVariable String type,
            @RequestParam("file") MultipartFile file) throws IOException {
        return ResponseEntity.ok(csvService.commitImport(type, file.getBytes()));
    }

    // --- Exports ---
    @GetMapping("/export/timetable")
    public ResponseEntity<byte[]> exportTimetable() throws IOException {
        byte[] csv = csvService.exportTimetableToCsv();
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=amsa_timetable.csv")
                .contentType(MediaType.parseMediaType("text/csv"))
                .body(csv);
    }

    @GetMapping("/export/faculty")
    public ResponseEntity<byte[]> exportFaculty() throws IOException {
        byte[] csv = csvService.exportFacultyToCsv();
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=amsa_faculty.csv")
                .contentType(MediaType.parseMediaType("text/csv"))
                .body(csv);
    }

    @GetMapping("/export/rooms")
    public ResponseEntity<byte[]> exportRooms() throws IOException {
        byte[] csv = csvService.exportRoomsToCsv();
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=amsa_rooms.csv")
                .contentType(MediaType.parseMediaType("text/csv"))
                .body(csv);
    }

    @GetMapping("/export/labs")
    public ResponseEntity<byte[]> exportLabs() throws IOException {
        byte[] csv = csvService.exportLabsToCsv();
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=amsa_labs.csv")
                .contentType(MediaType.parseMediaType("text/csv"))
                .body(csv);
    }

    @GetMapping("/export/batches")
    public ResponseEntity<byte[]> exportBatches() throws IOException {
        byte[] csv = csvService.exportBatchesToCsv();
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=amsa_batches.csv")
                .contentType(MediaType.parseMediaType("text/csv"))
                .body(csv);
    }

    @GetMapping("/export/subjects")
    public ResponseEntity<byte[]> exportSubjects() throws IOException {
        byte[] csv = csvService.exportSubjectsToCsv();
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=amsa_subjects.csv")
                .contentType(MediaType.parseMediaType("text/csv"))
                .body(csv);
    }
}
