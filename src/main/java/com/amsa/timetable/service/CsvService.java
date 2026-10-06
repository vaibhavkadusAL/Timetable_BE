package com.amsa.timetable.service;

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
import java.util.List;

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

    public CsvService(
            RoomRepository roomRepository,
            LabRepository labRepository,
            BatchSectionRepository batchSectionRepository,
            SubjectRepository subjectRepository,
            UserRepository userRepository,
            SubjectHourAllocationRepository allocationRepository,
            TimetableEntryRepository timetableEntryRepository,
            PasswordEncoder passwordEncoder,
            AuditService auditService) {
        this.roomRepository = roomRepository;
        this.labRepository = labRepository;
        this.batchSectionRepository = batchSectionRepository;
        this.subjectRepository = subjectRepository;
        this.userRepository = userRepository;
        this.allocationRepository = allocationRepository;
        this.timetableEntryRepository = timetableEntryRepository;
        this.passwordEncoder = passwordEncoder;
        this.auditService = auditService;
    }

    // --- Export Timetable to CSV ---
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

    // --- Import Rooms from CSV ---
    @Transactional
    public int importRooms(InputStream is) throws IOException {
        int count = 0;
        try (BufferedReader reader = new BufferedReader(new InputStreamReader(is, StandardCharsets.UTF_8));
             CSVParser parser = new CSVParser(reader, CSVFormat.DEFAULT.builder().setHeader().setSkipHeaderRecord(true).setIgnoreHeaderCase(true).setTrim(true).build())) {

            for (CSVRecord rec : parser) {
                String roomNumber = rec.get("RoomNumber");
                String building = rec.get("Building");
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
            }
        }
        auditService.log("CSV_IMPORT", "Room", null, "Imported " + count + " rooms via CSV");
        return count;
    }

    // --- Import Subjects from CSV ---
    @Transactional
    public int importSubjects(InputStream is) throws IOException {
        int count = 0;
        try (BufferedReader reader = new BufferedReader(new InputStreamReader(is, StandardCharsets.UTF_8));
             CSVParser parser = new CSVParser(reader, CSVFormat.DEFAULT.builder().setHeader().setSkipHeaderRecord(true).setIgnoreHeaderCase(true).setTrim(true).build())) {

            for (CSVRecord rec : parser) {
                String code = rec.get("SubjectCode");
                String name = rec.get("SubjectName");
                String course = rec.get("Course");
                Integer sem = Integer.parseInt(rec.get("Semester"));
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
            }
        }
        auditService.log("CSV_IMPORT", "Subject", null, "Imported " + count + " subjects via CSV");
        return count;
    }
}
