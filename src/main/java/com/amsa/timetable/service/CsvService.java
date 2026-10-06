package com.amsa.timetable.service;

import com.amsa.timetable.dto.CsvPreviewResultDto;
import com.amsa.timetable.dto.CsvPreviewResultDto.RowError;
import com.amsa.timetable.entity.*;
import com.amsa.timetable.repository.*;
import org.apache.commons.csv.CSVFormat;
import org.apache.commons.csv.CSVParser;
import org.apache.commons.csv.CSVPrinter;
import org.apache.commons.csv.CSVRecord;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.*;

@Service
public class CsvService {

    private final RoomRepository roomRepository;
    private final LabRepository labRepository;
    private final BatchSectionRepository batchSectionRepository;
    private final SubjectRepository subjectRepository;
    private final UserRepository userRepository;
    private final SubjectHourAllocationRepository allocationRepository;
    private final TimetableEntryRepository timetableEntryRepository;
    private final PasswordEncoder passwordEncoder;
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
        this.auditService = auditService;
        this.notificationService = notificationService;
    }

    // --- 1. Preview & Validate CSV ---
    public CsvPreviewResultDto previewAndValidateCsv(String entityType, byte[] csvBytes) throws IOException {
        CsvPreviewResultDto result = new CsvPreviewResultDto();
        result.setEntityType(entityType);

        try (BufferedReader reader = new BufferedReader(new InputStreamReader(new ByteArrayInputStream(csvBytes), StandardCharsets.UTF_8));
             CSVParser parser = new CSVParser(reader, CSVFormat.DEFAULT.builder().setHeader().setSkipHeaderRecord(true).setIgnoreHeaderCase(true).setTrim(true).build())) {

            int rowNum = 1;
            int validCount = 0;
            int invalidCount = 0;
            List<RowError> errors = new ArrayList<>();
            List<Map<String, String>> previewList = new ArrayList<>();

            for (CSVRecord rec : parser) {
                rowNum++;
                Map<String, String> rowMap = new LinkedHashMap<>();
                boolean rowValid = true;

                for (String header : parser.getHeaderNames()) {
                    if (rec.isSet(header)) {
                        rowMap.put(header, rec.get(header));
                    }
                }

                // Entity-specific validation
                if ("rooms".equalsIgnoreCase(entityType)) {
                    if (!rec.isSet("RoomNumber") || rec.get("RoomNumber").trim().isEmpty()) {
                        errors.add(new RowError(rowNum, "RoomNumber", "RoomNumber is required"));
                        rowValid = false;
                    }
                } else if ("labs".equalsIgnoreCase(entityType)) {
                    if (!rec.isSet("LabName") || rec.get("LabName").trim().isEmpty()) {
                        errors.add(new RowError(rowNum, "LabName", "LabName is required"));
                        rowValid = false;
                    }
                } else if ("subjects".equalsIgnoreCase(entityType)) {
                    if (!rec.isSet("SubjectCode") || rec.get("SubjectCode").trim().isEmpty()) {
                        errors.add(new RowError(rowNum, "SubjectCode", "SubjectCode is required"));
                        rowValid = false;
                    }
                    if (!rec.isSet("SubjectName") || rec.get("SubjectName").trim().isEmpty()) {
                        errors.add(new RowError(rowNum, "SubjectName", "SubjectName is required"));
                        rowValid = false;
                    }
                } else if ("batches".equalsIgnoreCase(entityType)) {
                    if (!rec.isSet("BatchName") || rec.get("BatchName").trim().isEmpty()) {
                        errors.add(new RowError(rowNum, "BatchName", "BatchName is required"));
                        rowValid = false;
                    }
                } else if ("faculty".equalsIgnoreCase(entityType)) {
                    if (!rec.isSet("Username") || rec.get("Username").trim().isEmpty()) {
                        errors.add(new RowError(rowNum, "Username", "Username is required"));
                        rowValid = false;
                    }
                    if (!rec.isSet("FullName") || rec.get("FullName").trim().isEmpty()) {
                        errors.add(new RowError(rowNum, "FullName", "FullName is required"));
                        rowValid = false;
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
        int count = 0;
        try (BufferedReader reader = new BufferedReader(new InputStreamReader(new ByteArrayInputStream(csvBytes), StandardCharsets.UTF_8));
             CSVParser parser = new CSVParser(reader, CSVFormat.DEFAULT.builder().setHeader().setSkipHeaderRecord(true).setIgnoreHeaderCase(true).setTrim(true).build())) {

            for (CSVRecord rec : parser) {
                if ("rooms".equalsIgnoreCase(entityType)) {
                    String roomNumber = rec.get("RoomNumber");
                    String building = rec.isSet("Building") ? rec.get("Building") : "Academic Block A";
                    Integer floor = rec.isSet("Floor") ? Integer.parseInt(rec.get("Floor")) : 1;
                    Integer capacity = rec.isSet("Capacity") ? Integer.parseInt(rec.get("Capacity")) : 60;
                    String roomType = rec.isSet("RoomType") ? rec.get("RoomType") : "CLASSROOM";

                    Room room = roomRepository.findByRoomNumberIgnoreCase(roomNumber).orElse(new Room());
                    room.setRoomNumber(roomNumber);
                    room.setBuilding(building);
                    room.setFloor(floor);
                    room.setCapacity(capacity);
                    room.setRoomType(roomType);
                    room.setActive(true);
                    roomRepository.save(room);
                    count++;
                } else if ("labs".equalsIgnoreCase(entityType)) {
                    String labName = rec.get("LabName");
                    String building = rec.isSet("Building") ? rec.get("Building") : "Computer Block";
                    Integer floor = rec.isSet("Floor") ? Integer.parseInt(rec.get("Floor")) : 1;
                    Integer capacity = rec.isSet("Capacity") ? Integer.parseInt(rec.get("Capacity")) : 35;
                    String labType = rec.isSet("LabType") ? rec.get("LabType") : (rec.isSet("Specialization") ? rec.get("Specialization") : "COMPUTER_LAB");

                    Lab lab = labRepository.findByLabNameIgnoreCase(labName).orElse(new Lab());
                    lab.setLabName(labName);
                    lab.setBuilding(building);
                    lab.setFloor(floor);
                    lab.setCapacity(capacity);
                    lab.setLabType(labType);
                    lab.setActive(true);
                    labRepository.save(lab);
                    count++;
                } else if ("subjects".equalsIgnoreCase(entityType)) {
                    String code = rec.get("SubjectCode");
                    String name = rec.get("SubjectName");
                    String course = rec.isSet("Course") ? rec.get("Course") : "BCA";
                    Integer sem = rec.isSet("Semester") ? Integer.parseInt(rec.get("Semester")) : 1;
                    String dept = rec.isSet("Department") ? rec.get("Department") : "Computer Science";
                    boolean practical = rec.isSet("PracticalSupported") && Boolean.parseBoolean(rec.get("PracticalSupported"));

                    Subject subject = subjectRepository.findBySubjectCodeIgnoreCase(code).orElse(new Subject());
                    subject.setSubjectCode(code);
                    subject.setSubjectName(name);
                    subject.setCourse(course);
                    subject.setSemester(sem);
                    subject.setDepartment(dept);
                    subject.setPracticalSupported(practical);
                    subjectRepository.save(subject);
                    count++;
                } else if ("batches".equalsIgnoreCase(entityType)) {
                    String course = rec.isSet("Course") ? rec.get("Course") : "BCA";
                    Integer sem = rec.isSet("Semester") ? Integer.parseInt(rec.get("Semester")) : 1;
                    String section = rec.isSet("Section") ? rec.get("Section") : "A";
                    String name = rec.get("BatchName");
                    Integer students = rec.isSet("StudentCount") ? Integer.parseInt(rec.get("StudentCount")) : 45;

                    BatchSection batch = batchSectionRepository.findByBatchNameIgnoreCase(name).orElse(new BatchSection());
                    batch.setCourse(course);
                    batch.setSemester(sem);
                    batch.setSection(section);
                    batch.setBatchName(name);
                    batch.setStudentCount(students);
                    batchSectionRepository.save(batch);
                    count++;
                } else if ("faculty".equalsIgnoreCase(entityType)) {
                    String username = rec.get("Username");
                    String fullName = rec.get("FullName");
                    String email = rec.isSet("Email") ? rec.get("Email") : username + "@amsaoverseas.edu";
                    String desig = rec.isSet("Designation") ? rec.get("Designation") : "Assistant Professor";
                    String dept = rec.isSet("Department") ? rec.get("Department") : "Computer Science";
                    String role = rec.isSet("Role") ? rec.get("Role") : "ROLE_TEACHER";

                    User user = userRepository.findByUsername(username).orElse(new User());
                    user.setUsername(username);
                    user.setFullName(fullName);
                    user.setEmail(email);
                    user.setDesignation(desig);
                    user.setDepartment(dept);
                    user.setRole(role);
                    if (user.getId() == null) {
                        user.setPassword(passwordEncoder.encode("Teacher@123"));
                    }
                    userRepository.save(user);
                    count++;
                }
            }
        }

        auditService.log("CSV_IMPORT_COMMITTED", entityType, null, "Imported " + count + " " + entityType + " records via CSV");
        notificationService.createNotification("CSV Import Completed", "Successfully imported " + count + " " + entityType + " records.", "IMPORT", "ROLE_SUPER_USER", null);
        return count;
    }

    // --- 3. CSV Exports ---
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
                        e.getDayOfWeek(),
                        e.getPeriodNumber(),
                        e.getStartTime(),
                        e.getEndTime(),
                        e.getBatchSection().getBatchName(),
                        e.getBatchSection().getCourse(),
                        e.getBatchSection().getSemester(),
                        e.getBatchSection().getSection(),
                        e.getSubject().getSubjectCode(),
                        e.getSubject().getSubjectName(),
                        e.getFaculty().getFullName(),
                        venueType,
                        venueName,
                        building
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
                printer.printRecord(u.getUsername(), u.getFullName(), u.getEmail(), u.getDesignation(), u.getDepartment(), u.getRole());
            }
        }
        return out.toByteArray();
    }

    public byte[] exportRoomsToCsv() throws IOException {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        try (CSVPrinter printer = new CSVPrinter(new OutputStreamWriter(out, StandardCharsets.UTF_8),
                CSVFormat.DEFAULT.builder().setHeader("RoomNumber", "Building", "Floor", "Capacity", "RoomType").build())) {
            for (Room r : roomRepository.findAll()) {
                printer.printRecord(r.getRoomNumber(), r.getBuilding(), r.getFloor(), r.getCapacity(), r.getRoomType());
            }
        }
        return out.toByteArray();
    }

    public byte[] exportLabsToCsv() throws IOException {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        try (CSVPrinter printer = new CSVPrinter(new OutputStreamWriter(out, StandardCharsets.UTF_8),
                CSVFormat.DEFAULT.builder().setHeader("LabName", "Building", "Floor", "Capacity", "LabType").build())) {
            for (Lab l : labRepository.findAll()) {
                printer.printRecord(l.getLabName(), l.getBuilding(), l.getFloor(), l.getCapacity(), l.getLabType());
            }
        }
        return out.toByteArray();
    }

    public byte[] exportBatchesToCsv() throws IOException {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        try (CSVPrinter printer = new CSVPrinter(new OutputStreamWriter(out, StandardCharsets.UTF_8),
                CSVFormat.DEFAULT.builder().setHeader("Course", "Semester", "Section", "BatchName", "StudentCount", "Department").build())) {
            for (BatchSection b : batchSectionRepository.findAll()) {
                printer.printRecord(b.getCourse(), b.getSemester(), b.getSection(), b.getBatchName(), b.getStudentCount(), b.getDepartment());
            }
        }
        return out.toByteArray();
    }

    public byte[] exportSubjectsToCsv() throws IOException {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        try (CSVPrinter printer = new CSVPrinter(new OutputStreamWriter(out, StandardCharsets.UTF_8),
                CSVFormat.DEFAULT.builder().setHeader("SubjectCode", "SubjectName", "Course", "Semester", "Department", "PracticalSupported").build())) {
            for (Subject s : subjectRepository.findAll()) {
                printer.printRecord(s.getSubjectCode(), s.getSubjectName(), s.getCourse(), s.getSemester(), s.getDepartment(), s.isPracticalSupported());
            }
        }
        return out.toByteArray();
    }
}
