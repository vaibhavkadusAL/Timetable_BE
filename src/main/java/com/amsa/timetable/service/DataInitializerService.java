package com.amsa.timetable.service;

import com.amsa.timetable.dto.GenerateRequest;
import com.amsa.timetable.entity.*;
import com.amsa.timetable.repository.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class DataInitializerService implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(DataInitializerService.class);

    private final UserRepository userRepository;
    private final RoomRepository roomRepository;
    private final LabRepository labRepository;
    private final BatchSectionRepository batchSectionRepository;
    private final SubjectRepository subjectRepository;
    private final PeriodConfigRepository periodConfigRepository;
    private final SubjectHourAllocationRepository allocationRepository;
    private final FacultySubjectMappingRepository mappingRepository;
    private final DepartmentRepository departmentRepository;
    private final AcademicYearRepository academicYearRepository;
    private final NotificationRepository notificationRepository;
    private final TimetableEntryRepository timetableEntryRepository;
    private final PasswordEncoder passwordEncoder;
    private final TimetableGenerationService generationService;

    @Value("${app.env:development}")
    private String appEnv;

    public DataInitializerService(
            UserRepository userRepository,
            RoomRepository roomRepository,
            LabRepository labRepository,
            BatchSectionRepository batchSectionRepository,
            SubjectRepository subjectRepository,
            PeriodConfigRepository periodConfigRepository,
            SubjectHourAllocationRepository allocationRepository,
            FacultySubjectMappingRepository mappingRepository,
            DepartmentRepository departmentRepository,
            AcademicYearRepository academicYearRepository,
            NotificationRepository notificationRepository,
            TimetableEntryRepository timetableEntryRepository,
            PasswordEncoder passwordEncoder,
            TimetableGenerationService generationService) {
        this.userRepository = userRepository;
        this.roomRepository = roomRepository;
        this.labRepository = labRepository;
        this.batchSectionRepository = batchSectionRepository;
        this.subjectRepository = subjectRepository;
        this.periodConfigRepository = periodConfigRepository;
        this.allocationRepository = allocationRepository;
        this.mappingRepository = mappingRepository;
        this.departmentRepository = departmentRepository;
        this.academicYearRepository = academicYearRepository;
        this.notificationRepository = notificationRepository;
        this.timetableEntryRepository = timetableEntryRepository;
        this.passwordEncoder = passwordEncoder;
        this.generationService = generationService;
    }

    @Override
    public void run(String... args) {
        log.info("Initializing AMSA Academic Timetable System (Environment: {})...", appEnv);

        if (timetableEntryRepository.count() > 0) {
            log.info("Timetable entries already exist. Skipping initialization.");
            return;
        }

        if (subjectRepository.count() > 0) {
            log.info("Master data exists. Triggering automated timetable generation...");
            generationService.generateTimetable(new GenerateRequest());
            log.info("Automated timetable generation complete.");
            return;
        }

        // Only seed demo credentials and dataset in development mode
        if (!"development".equalsIgnoreCase(appEnv) && !"dev".equalsIgnoreCase(appEnv) && !"test".equalsIgnoreCase(appEnv)) {
            log.info("Production mode active: Automated demo data seeding skipped.");
            return;
        }

        log.info("Seeding realistic academic dataset for development...");

        // 0. Seed Academic Years & Departments
        AcademicYear ay2627 = new AcademicYear("2026-27", "ODD_SEMESTER", true, "2026-07-01", "2026-12-31");
        AcademicYear ay2526 = new AcademicYear("2025-26", "EVEN_SEMESTER", false, "2026-01-01", "2026-06-30");
        academicYearRepository.saveAll(List.of(ay2627, ay2526));

        Department dCse = new Department("CSE", "Computer Science & Engineering", "Dr. Sanjeev Roy", "hod.cs@amsaoverseas.edu", "Academic Block A");
        Department dIt = new Department("IT", "Information Technology", "Prof. Priya Verma", "it.dept@amsaoverseas.edu", "IT Complex");
        Department dAi = new Department("AI&DS", "Artificial Intelligence & Data Science", "Dr. Meenakshi Iyer", "aids@amsaoverseas.edu", "Tech Hub Wing");
        departmentRepository.saveAll(List.of(dCse, dIt, dAi));

        // 1. Seed Users (HOD / Admin & Teaching Staff)
        User admin = userRepository.findByUsername("admin").orElse(null);
        if (admin == null) {
            admin = new User("admin", passwordEncoder.encode("admin123"), "Dr. Sanjeev Roy (HOD)", "hod.cs@amsaoverseas.edu", "Head of Department & Academic Coordinator", "Computer Science & Engineering", "ROLE_SUPER_USER");
            userRepository.save(admin);
        }

        User f1 = userRepository.findByUsername("abhishek").orElseGet(() -> new User("abhishek", passwordEncoder.encode("Teacher@123"), "Dr. Abhishek Sharma", "abhishek@amsaoverseas.edu", "Associate Professor", "Computer Science", "ROLE_TEACHER"));
        User f2 = userRepository.findByUsername("priya").orElseGet(() -> new User("priya", passwordEncoder.encode("Teacher@123"), "Prof. Priya Verma", "priya@amsaoverseas.edu", "Assistant Professor", "Information Technology", "ROLE_TEACHER"));
        User f3 = userRepository.findByUsername("rajesh").orElseGet(() -> new User("rajesh", passwordEncoder.encode("Teacher@123"), "Dr. Rajesh Kumar", "rajesh@amsaoverseas.edu", "Professor", "Computer Science", "ROLE_TEACHER"));
        User f4 = userRepository.findByUsername("sunita").orElseGet(() -> new User("sunita", passwordEncoder.encode("Teacher@123"), "Prof. Sunita Patil", "sunita@amsaoverseas.edu", "Assistant Professor", "Computer Applications", "ROLE_TEACHER"));
        User f5 = userRepository.findByUsername("vikram").orElseGet(() -> new User("vikram", passwordEncoder.encode("Teacher@123"), "Dr. Vikram Malhotra", "vikram@amsaoverseas.edu", "Associate Professor", "Computer Engineering", "ROLE_TEACHER"));
        User f6 = userRepository.findByUsername("ananya").orElseGet(() -> new User("ananya", passwordEncoder.encode("Teacher@123"), "Prof. Ananya Sen", "ananya@amsaoverseas.edu", "Assistant Professor", "Data Science", "ROLE_TEACHER"));
        User f7 = userRepository.findByUsername("rohit").orElseGet(() -> new User("rohit", passwordEncoder.encode("Teacher@123"), "Prof. Rohit Mehta", "rohit@amsaoverseas.edu", "Assistant Professor", "Software Engineering", "ROLE_TEACHER"));
        User f8 = userRepository.findByUsername("meenakshi").orElseGet(() -> new User("meenakshi", passwordEncoder.encode("Teacher@123"), "Dr. Meenakshi Iyer", "meenakshi@amsaoverseas.edu", "Professor", "Artificial Intelligence", "ROLE_TEACHER"));

        List<User> faculties = userRepository.saveAll(List.of(f1, f2, f3, f4, f5, f6, f7, f8));

        // 2. Seed Classrooms (10 Rooms)
        List<Room> rooms = List.of(
                new Room("Room 101", "Main Academic Block", 1, 60, "CLASSROOM"),
                new Room("Room 102", "Main Academic Block", 1, 60, "CLASSROOM"),
                new Room("Room 201", "Main Academic Block", 2, 70, "CLASSROOM"),
                new Room("Room 202", "Main Academic Block", 2, 70, "CLASSROOM"),
                new Room("Room 204", "Main Academic Block", 2, 65, "CLASSROOM"),
                new Room("Room 301", "Science Wing", 3, 80, "CLASSROOM"),
                new Room("Room 302", "Science Wing", 3, 80, "CLASSROOM"),
                new Room("Room 401", "IT Complex", 4, 65, "CLASSROOM"),
                new Room("Room 402", "IT Complex", 4, 65, "CLASSROOM"),
                new Room("Room 501", "Seminar Wing", 5, 120, "SEMINAR_HALL")
        );
        List<Room> savedRooms = roomRepository.saveAll(rooms);

        // 3. Seed Laboratories (5 Labs)
        List<Lab> labs = List.of(
                new Lab("Computer Lab 1", "Main Academic Block", 1, 55, "COMPUTER_LAB"),
                new Lab("Computer Lab 2", "Main Academic Block", 1, 55, "COMPUTER_LAB"),
                new Lab("AI & Robotics Lab", "IT Complex", 4, 45, "ADVANCED_AI_LAB"),
                new Lab("Electronics & IoT Lab", "Science Wing", 3, 45, "ELECTRONICS_LAB"),
                new Lab("Software Engineering Lab", "Main Academic Block", 2, 50, "SOFTWARE_LAB")
        );
        List<Lab> savedLabs = labRepository.saveAll(labs);

        // 4. Seed Period Configurations (Monday through Saturday, 6 working periods)
        List<PeriodConfig> periods = new ArrayList<>();
        String[] days = {"MONDAY", "TUESDAY", "WEDNESDAY", "THURSDAY", "FRIDAY", "SATURDAY"};
        for (String d : days) {
            periods.add(new PeriodConfig(d, 1, "09:00", "10:00", 1, "LECTURE", false));
            periods.add(new PeriodConfig(d, 2, "10:00", "11:00", 1, "LECTURE", false));
            periods.add(new PeriodConfig(d, 3, "11:15", "12:15", 1, "LECTURE", false));
            periods.add(new PeriodConfig(d, 4, "12:15", "13:15", 1, "LECTURE", false));
            periods.add(new PeriodConfig(d, 5, "14:00", "15:00", 1, "LECTURE", false));
            periods.add(new PeriodConfig(d, 6, "15:00", "16:00", 1, "LECTURE", false));
        }
        periodConfigRepository.saveAll(periods);

        // 5. Seed Batches / Sections
        BatchSection bca3A = new BatchSection("BCA", 3, "A", "BCA 3rd Sem - Sec A", 45, 20, 32, savedRooms.get(0));
        bca3A.setDepartment("Computer Science & Engineering");
        bca3A.setAcademicYear("2026-27");

        BatchSection bca3B = new BatchSection("BCA", 3, "B", "BCA 3rd Sem - Sec B", 45, 20, 32, savedRooms.get(1));
        bca3B.setDepartment("Computer Science & Engineering");
        bca3B.setAcademicYear("2026-27");

        BatchSection btech5A = new BatchSection("B.Tech CSE", 5, "A", "B.Tech CSE 5th Sem - Sec A", 52, 22, 34, savedRooms.get(2));
        btech5A.setDepartment("Computer Science & Engineering");
        btech5A.setAcademicYear("2026-27");

        BatchSection mca1A = new BatchSection("MCA", 1, "A", "MCA 1st Sem - Sec A", 38, 18, 30, savedRooms.get(4));
        mca1A.setDepartment("Computer Science & Engineering");
        mca1A.setAcademicYear("2026-27");

        List<BatchSection> savedBatches = batchSectionRepository.saveAll(List.of(bca3A, bca3B, btech5A, mca1A));

        // 6. Seed Subjects
        Subject sJava = new Subject("BCA-301", "Core Java Programming", "BCA", 3, "Computer Science", true);
        Subject sDbms = new Subject("BCA-302", "Database Management Systems", "BCA", 3, "Computer Science", true);
        Subject sOs = new Subject("BCA-303", "Operating Systems", "BCA", 3, "Computer Science", false);
        Subject sWeb = new Subject("BCA-304", "Web Technologies", "BCA", 3, "Information Technology", true);

        Subject sAlgo = new Subject("CS-501", "Design & Analysis of Algorithms", "B.Tech CSE", 5, "Computer Engineering", true);
        Subject sNet = new Subject("CS-502", "Computer Networks", "B.Tech CSE", 5, "Computer Engineering", true);
        Subject sSe = new Subject("CS-503", "Software Engineering", "B.Tech CSE", 5, "Software Engineering", false);

        Subject sPyMl = new Subject("MCA-101", "Advanced Python & ML", "MCA", 1, "Data Science", true);
        Subject sCloud = new Subject("MCA-102", "Cloud Computing & DevOps", "MCA", 1, "Computer Science", false);

        List<Subject> savedSubjects = subjectRepository.saveAll(List.of(sJava, sDbms, sOs, sWeb, sAlgo, sNet, sSe, sPyMl, sCloud));

        // 7. Seed Subject Hour Allocations (Weekly Lecture and Practical Hours)
        List<SubjectHourAllocation> allocations = List.of(
                // BCA 3A
                new SubjectHourAllocation(sJava, bca3A, 3, 2),
                new SubjectHourAllocation(sDbms, bca3A, 3, 2),
                new SubjectHourAllocation(sOs, bca3A, 3, 0),
                new SubjectHourAllocation(sWeb, bca3A, 3, 2),

                // BCA 3B
                new SubjectHourAllocation(sJava, bca3B, 3, 2),
                new SubjectHourAllocation(sDbms, bca3B, 3, 2),
                new SubjectHourAllocation(sOs, bca3B, 3, 0),
                new SubjectHourAllocation(sWeb, bca3B, 3, 2),

                // B.Tech CSE 5A
                new SubjectHourAllocation(sAlgo, btech5A, 4, 2),
                new SubjectHourAllocation(sNet, btech5A, 3, 2),
                new SubjectHourAllocation(sSe, btech5A, 3, 0),

                // MCA 1A
                new SubjectHourAllocation(sPyMl, mca1A, 4, 2),
                new SubjectHourAllocation(sCloud, mca1A, 3, 0)
        );
        allocationRepository.saveAll(allocations);

        // 8. Seed Faculty Subject Mappings & Preferred Slots
        List<FacultySubjectMapping> mappings = List.of(
                // BCA 3A
                new FacultySubjectMapping(f1, sJava, bca3A, "LECTURE", "MONDAY", 1, "Prefers Monday morning"),
                new FacultySubjectMapping(f1, sJava, bca3A, "PRACTICAL", "TUESDAY", 5, "Lab afternoon preferred"),
                new FacultySubjectMapping(f2, sDbms, bca3A, "LECTURE", "WEDNESDAY", 2, "Wednesday 2nd period"),
                new FacultySubjectMapping(f2, sDbms, bca3A, "PRACTICAL", "THURSDAY", 5, "Thursday lab"),
                new FacultySubjectMapping(f3, sOs, bca3A, "LECTURE", "MONDAY", 3, "Morning slot preferred"),
                new FacultySubjectMapping(f4, sWeb, bca3A, "LECTURE", "FRIDAY", 2, "Friday morning"),
                new FacultySubjectMapping(f4, sWeb, bca3A, "PRACTICAL", "FRIDAY", 5, "Friday lab block"),

                // BCA 3B
                new FacultySubjectMapping(f1, sJava, bca3B, "LECTURE", "TUESDAY", 1, null),
                new FacultySubjectMapping(f1, sJava, bca3B, "PRACTICAL", "WEDNESDAY", 5, null),
                new FacultySubjectMapping(f2, sDbms, bca3B, "LECTURE", "THURSDAY", 2, null),
                new FacultySubjectMapping(f2, sDbms, bca3B, "PRACTICAL", "MONDAY", 5, null),
                new FacultySubjectMapping(f3, sOs, bca3B, "LECTURE", "TUESDAY", 3, null),
                new FacultySubjectMapping(f4, sWeb, bca3B, "LECTURE", "WEDNESDAY", 3, null),
                new FacultySubjectMapping(f4, sWeb, bca3B, "PRACTICAL", "THURSDAY", 3, null),

                // B.Tech CSE 5A
                new FacultySubjectMapping(f5, sAlgo, btech5A, "LECTURE", "MONDAY", 2, "Monday period 2 preferred"),
                new FacultySubjectMapping(f5, sAlgo, btech5A, "PRACTICAL", "MONDAY", 5, "Monday lab block"),
                new FacultySubjectMapping(f6, sNet, btech5A, "LECTURE", "TUESDAY", 2, null),
                new FacultySubjectMapping(f6, sNet, btech5A, "PRACTICAL", "WEDNESDAY", 3, null),
                new FacultySubjectMapping(f7, sSe, btech5A, "LECTURE", "THURSDAY", 1, null),

                // MCA 1A
                new FacultySubjectMapping(f8, sPyMl, mca1A, "LECTURE", "TUESDAY", 4, null),
                new FacultySubjectMapping(f8, sPyMl, mca1A, "PRACTICAL", "FRIDAY", 3, null),
                new FacultySubjectMapping(f3, sCloud, mca1A, "LECTURE", "SATURDAY", 2, null)
        );
        mappingRepository.saveAll(mappings);

        // 9. Notifications
        Notification n1 = new Notification("Timetable Published", "Academic Timetable for Odd Semester (2026-27) is published and active.", "TIMETABLE", "ALL", null);
        Notification n2 = new Notification("Welcome to AMSA Platform", "Commercial Academic Timetable Management System with Offline AI is now active.", "INFO", "ALL", null);
        notificationRepository.saveAll(List.of(n1, n2));

        // 10. Automatically generate initial conflict-free timetable
        log.info("Triggering automated timetable generation on startup...");
        GenerateRequest genReq = new GenerateRequest();
        genReq.setHonorTeacherPreferences(true);
        genReq.setBalanceDailyLoad(true);
        genReq.setMinimizeGaps(true);
        generationService.generateTimetable(genReq);

        log.info("Startup initialization complete. System ready!");
    }
}
