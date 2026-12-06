package com.amsa.timetable.service;

import com.amsa.timetable.dto.CsvPreviewResultDto;
import com.amsa.timetable.dto.CsvPreviewResultDto.RowError;
import com.amsa.timetable.entity.*;
import com.amsa.timetable.repository.*;
import com.amsa.timetable.security.PasswordPolicyValidator;
import org.apache.commons.csv.CSVFormat;
import org.apache.commons.csv.CSVParser;
import org.apache.commons.csv.CSVPrinter;
import org.apache.commons.csv.CSVRecord;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.security.SecureRandom;
import java.util.*;
import java.util.regex.Pattern;

@Service
public class CsvService {

    private static final int MAX_CSV_BYTES = 2 * 1024 * 1024;
    private static final int MAX_CSV_ROWS = 2000;
    private static final Set<String> ALLOWED_TYPES = Set.of("rooms", "labs", "batches", "subjects", "faculty");
    private static final Set<String> ALLOWED_CSV_ROLES = Set.of("ROLE_TEACHER", "ROLE_HOD");
    private static final Pattern USERNAME_PATTERN = Pattern.compile("^[a-zA-Z0-9._-]{3,50}$");
    private static final Pattern EMAIL_PATTERN = Pattern.compile("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$");
    private static final Pattern HTML_SCRIPT_PATTERN = Pattern.compile("(?is)(<\\s*/?\\s*(script|iframe|svg|object|embed)|<!doctype\\s+html|<html|javascript:)");
    private static final SecureRandom SECURE_RANDOM = new SecureRandom();
    private static final String TEMP_PW_UPPER = "ABCDEFGHJKLMNPQRSTUVWXYZ";
    private static final String TEMP_PW_LOWER = "abcdefghijkmnopqrstuvwxyz";
    private static final String TEMP_PW_DIGITS = "23456789";
    private static final String TEMP_PW_SPECIAL = "!@#$%^&*";

    private final RoomRepository roomRepository;
    private final LabRepository labRepository;
    private final BatchSectionRepository batchSectionRepository;
    private final SubjectRepository subjectRepository;
    private final UserRepository userRepository;
    private final SubjectHourAllocationRepository allocationRepository;
    private final TimetableEntryRepository timetableEntryRepository;
    private final PasswordEncoder passwordEncoder;
    private final PasswordPolicyValidator passwordPolicyValidator;
    private final AuditService auditService;
    private final NotificationService notificationService;

    public CsvService(
            RoomRepository roomRepository,
            LabRepository labRepository,
            BatchSectionRepository batchSectionRepository,
            SubjectRepository subjectRepository,
            UserRepository userRepository,
            SubjectHourAllocationRepository allocationRepository,
            TimetableEntryRepository timetableEntryRepository,
            PasswordEncoder passwordEncoder,
            PasswordPolicyValidator passwordPolicyValidator,
            AuditService auditService,
            NotificationService notificationService) {
        this.roomRepository = roomRepository;
        this.labRepository = labRepository;
        this.batchSectionRepository = batchSectionRepository;
        this.subjectRepository = subjectRepository;
        this.userRepository = userRepository;
        this.allocationRepository = allocationRepository;
        this.timetableEntryRepository = timetableEntryRepository;
        this.passwordEncoder = passwordEncoder;
        this.passwordPolicyValidator = passwordPolicyValidator;
        this.auditService = auditService;
        this.notificationService = notificationService;
    }

    // --- 1. Preview & Validate CSV ---
    public CsvPreviewResultDto previewAndValidateCsv(String entityType, byte[] csvBytes) throws IOException {
        String normalizedType = validateCsvPayload(entityType, csvBytes);

        CsvPreviewResultDto result = new CsvPreviewResultDto();
        result.setEntityType(normalizedType);

        try (BufferedReader reader = new BufferedReader(new InputStreamReader(new ByteArrayInputStream(csvBytes), StandardCharsets.UTF_8));
             CSVParser parser = new CSVParser(reader, CSVFormat.DEFAULT.builder().setHeader().setSkipHeaderRecord(true).setIgnoreHeaderCase(true).setTrim(true).build())) {

            int rowNum = 1;
            int validCount = 0;
            int invalidCount = 0;
            List<RowError> errors = new ArrayList<>();
            List<Map<String, String>> previewList = new ArrayList<>();

            for (CSVRecord rec : parser) {
                if (rowNum > MAX_CSV_ROWS) {
                    throw new IllegalArgumentException("CSV file exceeds maximum allowed row limit (" + MAX_CSV_ROWS + " rows).");
                }
                rowNum++;
                Map<String, String> rowMap = new LinkedHashMap<>();
                boolean rowValid = true;

                for (String header : parser.getHeaderNames()) {
                    if (rec.isSet(header)) {
                        rowMap.put(header, sanitizeCellText(rec.get(header)));
                    }
                }

                if ("rooms".equals(normalizedType)) {
                    if (!rec.isSet("RoomNumber") || rec.get("RoomNumber").trim().isEmpty()) {
                        errors.add(new RowError(rowNum, "RoomNumber", "RoomNumber is required"));
                        rowValid = false;
                    }
                    rowValid &= validateOptionalInt(rec, "Floor", -5, 50, rowNum, errors);
                    rowValid &= validateOptionalInt(rec, "Capacity", 1, 1000, rowNum, errors);
                } else if ("labs".equals(normalizedType)) {
                    if (!rec.isSet("LabName") || rec.get("LabName").trim().isEmpty()) {
                        errors.add(new RowError(rowNum, "LabName", "LabName is required"));
                        rowValid = false;
                    }
                    rowValid &= validateOptionalInt(rec, "Floor", -5, 50, rowNum, errors);
                    rowValid &= validateOptionalInt(rec, "Capacity", 1, 500, rowNum, errors);
                } else if ("subjects".equals(normalizedType)) {
                    if (!rec.isSet("SubjectCode") || rec.get("SubjectCode").trim().isEmpty()) {
                        errors.add(new RowError(rowNum, "SubjectCode", "SubjectCode is required"));
                        rowValid = false;
                    }
                    if (!rec.isSet("SubjectName") || rec.get("SubjectName").trim().isEmpty()) {
                        errors.add(new RowError(rowNum, "SubjectName", "SubjectName is required"));
                        rowValid = false;
                    }
                    rowValid &= validateOptionalInt(rec, "Semester", 1, 12, rowNum, errors);
                } else if ("batches".equals(normalizedType)) {
                    if (!rec.isSet("BatchName") || rec.get("BatchName").trim().isEmpty()) {
                        errors.add(new RowError(rowNum, "BatchName", "BatchName is required"));
                        rowValid = false;
                    }
                    rowValid &= validateOptionalInt(rec, "Semester", 1, 12, rowNum, errors);
                    rowValid &= validateOptionalInt(rec, "StudentCount", 1, 500, rowNum, errors);
                } else if ("faculty".equals(normalizedType)) {
                    String username = rec.isSet("Username") ? rec.get("Username").trim() : "";
                    if (username.isEmpty() || !USERNAME_PATTERN.matcher(username).matches()) {
                        errors.add(new RowError(rowNum, "Username", "Username must be 3-50 valid characters (letters, digits, ., _, -)"));
                        rowValid = false;
                    }
                    if (!rec.isSet("FullName") || rec.get("FullName").trim().isEmpty()) {
                        errors.add(new RowError(rowNum, "FullName", "FullName is required"));
                        rowValid = false;
                    }
                    if (rec.isSet("Email") && !rec.get("Email").trim().isEmpty()
                            && !EMAIL_PATTERN.matcher(rec.get("Email").trim()).matches()) {
                        errors.add(new RowError(rowNum, "Email", "Invalid email address format"));
                        rowValid = false;
                    }
                    if (rec.isSet("Role") && !rec.get("Role").trim().isEmpty()) {
                        String requestedRole = rec.get("Role").trim().toUpperCase(Locale.ROOT);
                        if (!ALLOWED_CSV_ROLES.contains(requestedRole)) {
                            errors.add(new RowError(rowNum, "Role", "CSV role must be ROLE_TEACHER or ROLE_HOD"));
                            rowValid = false;
                        }
                    }
                    if (rec.isSet("Password") && !rec.get("Password").isBlank()) {
                        try {
                            passwordPolicyValidator.validateOrThrow(rec.get("Password"), username);
                        } catch (IllegalArgumentException ex) {
                            errors.add(new RowError(rowNum, "Password", ex.getMessage()));
                            rowValid = false;
                        }
                    }
                }

                if (rowValid) {
                    validCount++;
                } else {
                    invalidCount++;
                }

                if (previewList.size() < 25) {
                    previewList.add(rowMap);
                }
            }

            result.setTotalRows(validCount + invalidCount);
            result.setValidRows(validCount);
            result.setInvalidRows(invalidCount);
            result.setCanImport(invalidCount == 0 && validCount > 0);
            result.setErrors(errors);
            result.setPreviewRows(previewList);
        }

        return result;
    }

    // --- 2. Confirm & Commit Import ---
    @Transactional
    public int commitImport(String entityType, byte[] csvBytes) throws IOException {
        CsvPreviewResultDto validation = previewAndValidateCsv(entityType, csvBytes);
        if (!validation.isCanImport()) {
            String firstErr = validation.getErrors().isEmpty()
                    ? "CSV contains no valid rows to import."
                    : "Row " + validation.getErrors().get(0).getRowNumber() + " (" + validation.getErrors().get(0).getColumn() + "): " + validation.getErrors().get(0).getErrorMessage();
            throw new IllegalArgumentException("CSV validation failed: " + firstErr);
        }

        String normalizedType = validation.getEntityType();
        int count = 0;
        try (BufferedReader reader = new BufferedReader(new InputStreamReader(new ByteArrayInputStream(csvBytes), StandardCharsets.UTF_8));
             CSVParser parser = new CSVParser(reader, CSVFormat.DEFAULT.builder().setHeader().setSkipHeaderRecord(true).setIgnoreHeaderCase(true).setTrim(true).build())) {

            for (CSVRecord rec : parser) {
                if ("rooms".equals(normalizedType)) {
                    String roomNumber = sanitizeCellText(rec.get("RoomNumber"));
                    String building = rec.isSet("Building") && !rec.get("Building").isBlank() ? sanitizeCellText(rec.get("Building")) : "Academic Block A";
                    Integer floor = parseIntOrDefault(rec, "Floor", 1);
                    Integer capacity = parseIntOrDefault(rec, "Capacity", 60);
                    String roomType = rec.isSet("RoomType") && !rec.get("RoomType").isBlank() ? sanitizeCellText(rec.get("RoomType")) : "CLASSROOM";

                    Room room = roomRepository.findByRoomNumberIgnoreCase(roomNumber).orElse(new Room());
                    room.setRoomNumber(roomNumber);
                    room.setBuilding(building);
                    room.setFloor(floor);
                    room.setCapacity(capacity);
                    room.setRoomType(roomType);
                    room.setActive(true);
                    roomRepository.save(room);
                    count++;
                } else if ("labs".equals(normalizedType)) {
                    String labName = sanitizeCellText(rec.get("LabName"));
                    String building = rec.isSet("Building") && !rec.get("Building").isBlank() ? sanitizeCellText(rec.get("Building")) : "Computer Block";
                    Integer floor = parseIntOrDefault(rec, "Floor", 1);
                    Integer capacity = parseIntOrDefault(rec, "Capacity", 35);
                    String labType = rec.isSet("LabType") && !rec.get("LabType").isBlank()
                            ? sanitizeCellText(rec.get("LabType"))
                            : (rec.isSet("Specialization") && !rec.get("Specialization").isBlank() ? sanitizeCellText(rec.get("Specialization")) : "COMPUTER_LAB");

                    Lab lab = labRepository.findByLabNameIgnoreCase(labName).orElse(new Lab());
                    lab.setLabName(labName);
                    lab.setBuilding(building);
                    lab.setFloor(floor);
                    lab.setCapacity(capacity);
                    lab.setLabType(labType);
                    lab.setActive(true);
                    labRepository.save(lab);
                    count++;
                } else if ("subjects".equals(normalizedType)) {
                    String code = sanitizeCellText(rec.get("SubjectCode"));
                    String name = sanitizeCellText(rec.get("SubjectName"));
                    String course = rec.isSet("Course") && !rec.get("Course").isBlank() ? sanitizeCellText(rec.get("Course")) : "BCA";
                    Integer sem = parseIntOrDefault(rec, "Semester", 1);
                    String dept = rec.isSet("Department") && !rec.get("Department").isBlank() ? sanitizeCellText(rec.get("Department")) : "Computer Science";
                    boolean practical = rec.isSet("PracticalSupported") && Boolean.parseBoolean(rec.get("PracticalSupported").trim());

                    Subject subject = subjectRepository.findBySubjectCodeIgnoreCase(code).orElse(new Subject());
                    subject.setSubjectCode(code);
                    subject.setSubjectName(name);
                    subject.setCourse(course);
                    subject.setSemester(sem);
                    subject.setDepartment(dept);
                    subject.setPracticalSupported(practical);
                    subjectRepository.save(subject);
                    count++;
                } else if ("batches".equals(normalizedType)) {
                    String course = rec.isSet("Course") && !rec.get("Course").isBlank() ? sanitizeCellText(rec.get("Course")) : "BCA";
                    Integer sem = parseIntOrDefault(rec, "Semester", 1);
                    String section = rec.isSet("Section") && !rec.get("Section").isBlank() ? sanitizeCellText(rec.get("Section")) : "A";
                    String name = sanitizeCellText(rec.get("BatchName"));
                    Integer students = parseIntOrDefault(rec, "StudentCount", 45);

                    BatchSection batch = batchSectionRepository.findByBatchNameIgnoreCase(name).orElse(new BatchSection());
                    batch.setCourse(course);
                    batch.setSemester(sem);
                    batch.setSection(section);
                    batch.setBatchName(name);
                    batch.setStudentCount(students);
                    batchSectionRepository.save(batch);
                    count++;
                } else if ("faculty".equals(normalizedType)) {
                    String username = rec.get("Username").trim();
                    String fullName = sanitizeCellText(rec.get("FullName"));
                    String email = rec.isSet("Email") && !rec.get("Email").isBlank() ? sanitizeCellText(rec.get("Email")) : username + "@amsaoverseas.edu";
                    String desig = rec.isSet("Designation") && !rec.get("Designation").isBlank() ? sanitizeCellText(rec.get("Designation")) : "Assistant Professor";
                    String dept = rec.isSet("Department") && !rec.get("Department").isBlank() ? sanitizeCellText(rec.get("Department")) : "Computer Science";
                    String requestedRole = rec.isSet("Role") && !rec.get("Role").isBlank() ? rec.get("Role").trim().toUpperCase(Locale.ROOT) : "ROLE_TEACHER";
                    if (!ALLOWED_CSV_ROLES.contains(requestedRole)) {
                        throw new IllegalArgumentException("Unsupported role in CSV faculty import.");
                    }

                    User user = userRepository.findByUsername(username).orElse(new User());
                    user.setUsername(username);
                    user.setFullName(fullName);
                    user.setEmail(email);
                    user.setDesignation(desig);
                    user.setDepartment(dept);
                    if (!"ROLE_SUPER_USER".equals(user.getRole())) {
                        user.setRole(requestedRole);
                    }
                    if (user.getId() == null) {
                        String suppliedPassword = rec.isSet("Password") && !rec.get("Password").isBlank()
                                ? rec.get("Password")
                                : generateStrongTempPassword();
                        passwordPolicyValidator.validateOrThrow(suppliedPassword, username);
                        user.setPassword(passwordEncoder.encode(suppliedPassword));
                    }
                    userRepository.save(user);
                    count++;
                }
            }
        }

        auditService.log("CSV_IMPORT_COMMITTED", normalizedType, null, "Imported " + count + " " + normalizedType + " records via CSV");
        notificationService.createNotification("CSV Import Completed", "Successfully imported " + count + " " + normalizedType + " records.", "IMPORT", "ROLE_SUPER_USER", null);
        return count;
    }

    // --- 3. CSV Exports (Formula-Injection Hardened) ---
    public byte[] exportTimetableToCsv() throws IOException {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        try (CSVPrinter printer = new CSVPrinter(new OutputStreamWriter(out, StandardCharsets.UTF_8),
                CSVFormat.DEFAULT.builder().setHeader("Day", "Period", "Start Time", "End Time", "Batch", "Course", "Semester", "Section", "Subject Code", "Subject Name", "Faculty", "Venue Type", "Venue Name", "Building").build())) {

            List<TimetableEntry> entries = timetableEntryRepository.findAll();
            for (TimetableEntry e : entries) {
                String venueType = e.getRoom() != null ? "Room" : "Lab";
                String venueName = e.getRoom() != null ? e.getRoom().getRoomNumber() : (e.getLab() != null ? e.getLab().getLabName() : "-");
                String building = e.getRoom() != null ? e.getRoom().getBuilding() : (e.getLab() != null ? e.getLab().getBuilding() : "-");

                printer.printRecord(
                        escapeCsvCell(e.getDayOfWeek()),
                        e.getPeriodNumber(),
                        escapeCsvCell(e.getStartTime()),
                        escapeCsvCell(e.getEndTime()),
                        escapeCsvCell(e.getBatchSection().getBatchName()),
                        escapeCsvCell(e.getBatchSection().getCourse()),
                        e.getBatchSection().getSemester(),
                        escapeCsvCell(e.getBatchSection().getSection()),
                        escapeCsvCell(e.getSubject().getSubjectCode()),
                        escapeCsvCell(e.getSubject().getSubjectName()),
                        escapeCsvCell(e.getFaculty().getFullName()),
                        escapeCsvCell(venueType),
                        escapeCsvCell(venueName),
                        escapeCsvCell(building)
                );
            }
        }
        return out.toByteArray();
    }

    public byte[] exportFacultyToCsv() throws IOException {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        try (CSVPrinter printer = new CSVPrinter(new OutputStreamWriter(out, StandardCharsets.UTF_8),
                CSVFormat.DEFAULT.builder().setHeader("Username", "FullName", "Email", "Designation", "Department", "Role").build())) {
            for (User u : userRepository.findAll()) {
                printer.printRecord(
                        escapeCsvCell(u.getUsername()),
                        escapeCsvCell(u.getFullName()),
                        escapeCsvCell(u.getEmail()),
                        escapeCsvCell(u.getDesignation()),
                        escapeCsvCell(u.getDepartment()),
                        escapeCsvCell(u.getRole())
                );
            }
        }
        return out.toByteArray();
    }

    public byte[] exportRoomsToCsv() throws IOException {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        try (CSVPrinter printer = new CSVPrinter(new OutputStreamWriter(out, StandardCharsets.UTF_8),
                CSVFormat.DEFAULT.builder().setHeader("RoomNumber", "Building", "Floor", "Capacity", "RoomType").build())) {
            for (Room r : roomRepository.findAll()) {
                printer.printRecord(
                        escapeCsvCell(r.getRoomNumber()),
                        escapeCsvCell(r.getBuilding()),
                        r.getFloor(),
                        r.getCapacity(),
                        escapeCsvCell(r.getRoomType())
                );
            }
        }
        return out.toByteArray();
    }

    public byte[] exportLabsToCsv() throws IOException {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        try (CSVPrinter printer = new CSVPrinter(new OutputStreamWriter(out, StandardCharsets.UTF_8),
                CSVFormat.DEFAULT.builder().setHeader("LabName", "Building", "Floor", "Capacity", "LabType").build())) {
            for (Lab l : labRepository.findAll()) {
                printer.printRecord(
                        escapeCsvCell(l.getLabName()),
                        escapeCsvCell(l.getBuilding()),
                        l.getFloor(),
                        l.getCapacity(),
                        escapeCsvCell(l.getLabType())
                );
            }
        }
        return out.toByteArray();
    }

    public byte[] exportBatchesToCsv() throws IOException {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        try (CSVPrinter printer = new CSVPrinter(new OutputStreamWriter(out, StandardCharsets.UTF_8),
                CSVFormat.DEFAULT.builder().setHeader("Course", "Semester", "Section", "BatchName", "StudentCount", "Department").build())) {
            for (BatchSection b : batchSectionRepository.findAll()) {
                printer.printRecord(
                        escapeCsvCell(b.getCourse()),
                        b.getSemester(),
                        escapeCsvCell(b.getSection()),
                        escapeCsvCell(b.getBatchName()),
                        b.getStudentCount(),
                        escapeCsvCell(b.getDepartment())
                );
            }
        }
        return out.toByteArray();
    }

    public byte[] exportSubjectsToCsv() throws IOException {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        try (CSVPrinter printer = new CSVPrinter(new OutputStreamWriter(out, StandardCharsets.UTF_8),
                CSVFormat.DEFAULT.builder().setHeader("SubjectCode", "SubjectName", "Course", "Semester", "Department", "PracticalSupported").build())) {
            for (Subject s : subjectRepository.findAll()) {
                printer.printRecord(
                        escapeCsvCell(s.getSubjectCode()),
                        escapeCsvCell(s.getSubjectName()),
                        escapeCsvCell(s.getCourse()),
                        s.getSemester(),
                        escapeCsvCell(s.getDepartment()),
                        s.isPracticalSupported()
                );
            }
        }
        return out.toByteArray();
    }

    // --- Helpers & Security Checks ---
    private String validateCsvPayload(String entityType, byte[] csvBytes) {
        if (entityType == null || entityType.isBlank()) {
            throw new IllegalArgumentException("CSV entityType is required.");
        }
        String normalizedType = entityType.trim().toLowerCase(Locale.ROOT);
        if (!ALLOWED_TYPES.contains(normalizedType)) {
            throw new IllegalArgumentException("Unsupported CSV entityType: " + normalizedType);
        }
        if (csvBytes == null || csvBytes.length == 0) {
            throw new IllegalArgumentException("CSV file payload is empty.");
        }
        if (csvBytes.length > MAX_CSV_BYTES) {
            throw new IllegalArgumentException("CSV file exceeds maximum allowed size (2MB).");
        }
        for (byte b : csvBytes) {
            if (b == 0) {
                throw new IllegalArgumentException("Binary/NUL bytes are not allowed in CSV uploads.");
            }
        }
        if (startsWith(csvBytes, "%PDF") || startsWith(csvBytes, "PK\u0003\u0004") || startsWith(csvBytes, "MZ")) {
            throw new IllegalArgumentException("Invalid file content: uploaded payload does not appear to be plain CSV text.");
        }
        String textPreview = new String(csvBytes, StandardCharsets.UTF_8);
        if (HTML_SCRIPT_PATTERN.matcher(textPreview).find()) {
            throw new IllegalArgumentException("Potentially malicious HTML/script content detected in CSV upload.");
        }
        return normalizedType;
    }

    private boolean startsWith(byte[] bytes, String asciiPrefix) {
        if (bytes.length < asciiPrefix.length()) return false;
        for (int i = 0; i < asciiPrefix.length(); i++) {
            if ((bytes[i] & 0xFF) != (asciiPrefix.charAt(i) & 0xFF)) return false;
        }
        return true;
    }

    private boolean validateOptionalInt(CSVRecord rec, String column, int min, int max, int rowNum, List<RowError> errors) {
        if (!rec.isSet(column) || rec.get(column).trim().isEmpty()) {
            return true;
        }
        try {
            int val = Integer.parseInt(rec.get(column).trim());
            if (val < min || val > max) {
                errors.add(new RowError(rowNum, column, column + " must be between " + min + " and " + max));
                return false;
            }
            return true;
        } catch (NumberFormatException ex) {
            errors.add(new RowError(rowNum, column, column + " must be a valid integer"));
            return false;
        }
    }

    private int parseIntOrDefault(CSVRecord rec, String column, int fallback) {
        if (!rec.isSet(column) || rec.get(column).trim().isEmpty()) {
            return fallback;
        }
        return Integer.parseInt(rec.get(column).trim());
    }

    private String sanitizeCellText(String val) {
        if (val == null) return "";
        return val.replaceAll("[\\r\\n\\u0000-\\u001F\\u007F<>]", " ").trim();
    }

    /**
     * Neutralizes spreadsheet formula injection (CSV Injection) on exports.
     */
    private String escapeCsvCell(String val) {
        if (val == null) return "";
        String cleaned = val.replace("\r", " ").replace("\n", " ");
        if (cleaned.isEmpty()) return "";
        char first = cleaned.charAt(0);
        if (first == '=' || first == '+' || first == '-' || first == '@' || first == '\t') {
            return "'" + cleaned;
        }
        return cleaned;
    }

    private String generateStrongTempPassword() {
        List<Character> chars = new ArrayList<>();
        chars.add(TEMP_PW_UPPER.charAt(SECURE_RANDOM.nextInt(TEMP_PW_UPPER.length())));
        chars.add(TEMP_PW_LOWER.charAt(SECURE_RANDOM.nextInt(TEMP_PW_LOWER.length())));
        chars.add(TEMP_PW_DIGITS.charAt(SECURE_RANDOM.nextInt(TEMP_PW_DIGITS.length())));
        chars.add(TEMP_PW_SPECIAL.charAt(SECURE_RANDOM.nextInt(TEMP_PW_SPECIAL.length())));
        String all = TEMP_PW_UPPER + TEMP_PW_LOWER + TEMP_PW_DIGITS + TEMP_PW_SPECIAL;
        while (chars.size() < 20) {
            chars.add(all.charAt(SECURE_RANDOM.nextInt(all.length())));
        }
        Collections.shuffle(chars, SECURE_RANDOM);
        StringBuilder sb = new StringBuilder(chars.size());
        for (char c : chars) sb.append(c);
        return sb.toString();
    }
}
