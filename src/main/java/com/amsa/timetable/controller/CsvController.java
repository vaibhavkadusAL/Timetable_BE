package com.amsa.timetable.controller;

import com.amsa.timetable.dto.CsvPreviewResultDto;
import com.amsa.timetable.service.CsvService;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.Locale;
import java.util.Set;

@RestController
@RequestMapping("/api/csv")
@PreAuthorize("hasAnyAuthority('ROLE_SUPER_USER', 'ROLE_ADMIN', 'ROLE_HOD')")
public class CsvController {

    private static final long MAX_CSV_SIZE_BYTES = 2L * 1024 * 1024;
    private static final Set<String> ALLOWED_CONTENT_TYPES = Set.of(
            "text/csv",
            "application/csv",
            "application/vnd.ms-excel",
            "text/plain",
            "application/octet-stream"
    );

    private final CsvService csvService;

    public CsvController(CsvService csvService) {
        this.csvService = csvService;
    }

    // --- Preview & Validation (path and query param aliases) ---
    @PostMapping("/preview/{type}")
    public ResponseEntity<CsvPreviewResultDto> previewCsvPath(
            @PathVariable String type,
            @RequestParam("file") MultipartFile file) throws IOException {
        return handlePreview(type, file);
    }

    @PostMapping("/preview")
    public ResponseEntity<CsvPreviewResultDto> previewCsvQuery(
            @RequestParam("entityType") String entityType,
            @RequestParam("file") MultipartFile file) throws IOException {
        return handlePreview(entityType, file);
    }

    // --- Commit Import (path and query param aliases) ---
    @PostMapping("/commit/{type}")
    public ResponseEntity<Integer> commitCsvImportPath(
            @PathVariable String type,
            @RequestParam("file") MultipartFile file) throws IOException {
        return handleCommit(type, file);
    }

    @PostMapping("/commit")
    public ResponseEntity<Integer> commitCsvImportQuery(
            @RequestParam("entityType") String entityType,
            @RequestParam("file") MultipartFile file) throws IOException {
        return handleCommit(entityType, file);
    }

    private ResponseEntity<CsvPreviewResultDto> handlePreview(String entityType, MultipartFile file) throws IOException {
        validateUploadedFile(file);
        return ResponseEntity.ok(csvService.previewAndValidateCsv(entityType, file.getBytes()));
    }

    private ResponseEntity<Integer> handleCommit(String entityType, MultipartFile file) throws IOException {
        validateUploadedFile(file);
        return ResponseEntity.ok(csvService.commitImport(entityType, file.getBytes()));
    }

    private void validateUploadedFile(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new IllegalArgumentException("Uploaded CSV file cannot be empty.");
        }
        if (file.getSize() > MAX_CSV_SIZE_BYTES) {
            throw new IllegalArgumentException("CSV file exceeds the 2MB upload size limit.");
        }
        String rawFilename = file.getOriginalFilename();
        if (rawFilename == null || rawFilename.isBlank()) {
            throw new IllegalArgumentException("CSV filename is required.");
        }
        String cleanFilename = StringUtils.cleanPath(rawFilename);
        if (cleanFilename.contains("..") || cleanFilename.contains("/") || cleanFilename.contains("\\")
                || !cleanFilename.toLowerCase(Locale.ROOT).endsWith(".csv")) {
            throw new IllegalArgumentException("Invalid file name or extension. Only plain .csv files are permitted.");
        }
        String contentType = file.getContentType();
        if (contentType != null && !contentType.isBlank()) {
            String normalizedType = contentType.split(";")[0].trim().toLowerCase(Locale.ROOT);
            if (!ALLOWED_CONTENT_TYPES.contains(normalizedType)) {
                throw new IllegalArgumentException("Unsupported CSV MIME type.");
            }
        }
    }

    // --- Exports ---
    @GetMapping("/export/timetable")
    public ResponseEntity<byte[]> exportTimetable() throws IOException {
        return buildCsvDownload("amsa_timetable.csv", csvService.exportTimetableToCsv());
    }

    @GetMapping("/export/faculty")
    public ResponseEntity<byte[]> exportFaculty() throws IOException {
        return buildCsvDownload("amsa_faculty.csv", csvService.exportFacultyToCsv());
    }

    @GetMapping("/export/rooms")
    public ResponseEntity<byte[]> exportRooms() throws IOException {
        return buildCsvDownload("amsa_rooms.csv", csvService.exportRoomsToCsv());
    }

    @GetMapping("/export/labs")
    public ResponseEntity<byte[]> exportLabs() throws IOException {
        return buildCsvDownload("amsa_labs.csv", csvService.exportLabsToCsv());
    }

    @GetMapping("/export/batches")
    public ResponseEntity<byte[]> exportBatches() throws IOException {
        return buildCsvDownload("amsa_batches.csv", csvService.exportBatchesToCsv());
    }

    @GetMapping("/export/subjects")
    public ResponseEntity<byte[]> exportSubjects() throws IOException {
        return buildCsvDownload("amsa_subjects.csv", csvService.exportSubjectsToCsv());
    }

    private ResponseEntity<byte[]> buildCsvDownload(String filename, byte[] body) {
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + filename + "\"")
                .header("X-Content-Type-Options", "nosniff")
                .header(HttpHeaders.CACHE_CONTROL, "no-store")
                .contentType(MediaType.parseMediaType("text/csv; charset=UTF-8"))
                .body(body);
    }
}
