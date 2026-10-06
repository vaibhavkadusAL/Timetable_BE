package com.amsa.timetable.controller;

import com.amsa.timetable.service.CsvService;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.Map;

@RestController
@RequestMapping("/api/csv")
public class CsvController {

    private final CsvService csvService;

    public CsvController(CsvService csvService) {
        this.csvService = csvService;
    }

    @GetMapping("/export/timetable")
    public ResponseEntity<byte[]> exportTimetable() throws IOException {
        byte[] csvData = csvService.exportTimetableToCsv();
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=timetable_export.csv")
                .contentType(MediaType.parseMediaType("text/csv"))
                .body(csvData);
    }

    @PostMapping("/import/rooms")
    @PreAuthorize("hasAuthority('ROLE_SUPER_USER')")
    public ResponseEntity<Map<String, Object>> importRooms(@RequestParam("file") MultipartFile file) throws IOException {
        int count = csvService.importRooms(file.getInputStream());
        return ResponseEntity.ok(Map.of("message", "Successfully imported " + count + " rooms.", "count", count));
    }

    @PostMapping("/import/subjects")
    @PreAuthorize("hasAuthority('ROLE_SUPER_USER')")
    public ResponseEntity<Map<String, Object>> importSubjects(@RequestParam("file") MultipartFile file) throws IOException {
        int count = csvService.importSubjects(file.getInputStream());
        return ResponseEntity.ok(Map.of("message", "Successfully imported " + count + " subjects.", "count", count));
    }
}
