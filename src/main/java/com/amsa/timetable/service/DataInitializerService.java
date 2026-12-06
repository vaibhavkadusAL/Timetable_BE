package com.amsa.timetable.service;

import com.amsa.timetable.dto.GenerateRequest;
import com.amsa.timetable.entity.*;
import com.amsa.timetable.repository.*;
import com.amsa.timetable.security.PasswordPolicyValidator;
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

    @Value("${app.env:production}")
    private String appEnv;

    @Value("${app.seed.academic-data:false}")
    private boolean seedAcademicData;

    @Value("${app.bootstrap.admin-username:}")
    private String bootstrapAdminUsername;

    @Value("${app.bootstrap.admin-password:}")
    private String bootstrapAdminPassword;

    @Value("${app.bootstrap.faculty-password:}")
    private String bootstrapFacultyPassword;

    @Value("${app.bootstrap.rotate-passwords:false}")
    private boolean rotateBootstrapPasswords;

    private final PasswordPolicyValidator passwordPolicyValidator;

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
            TimetableGenerationService generationService,
            PasswordPolicyValidator passwordPolicyValidator) {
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
        this.passwordPolicyValidator = passwordPolicyValidator;
    }

    @Override
    public void run(String... args) {
        log.info("Initializing AMSA Academic Timetable System (Environment: {})...", appEnv);

        boolean bootstrapUsersProvided = (bootstrapAdminUsername != null && !bootstrapAdminUsername.isBlank()
                && bootstrapAdminPassword != null && !bootstrapAdminPassword.isBlank());

        if (!seedAcademicData && !bootstrapUsersProvided) {
            log.info("Startup bootstrap seeding disabled; preserving existing database state.");
            return;
        }

        // 0. Seed Academic Years & Departments
        if (seedAcademicData && academicYearRepository.count() == 0) {
            AcademicYear ay2627 = new AcademicYear("2026-27", "ODD_SEMESTER", true, "2026-07-01", "2026-12-31");
            AcademicYear ay2526 = new AcademicYear("2025-26", "EVEN_SEMESTER", false, "2026-01-01", "2026-06-30");
            academicYearRepository.saveAll(List.of(ay2627, ay2526));
        }

        if (seedAcademicData && departmentRepository.count() == 0) {
            Department dCse = new Department("CSE", "Computer Science & Engineering", "Dr. Sanjeev Roy", "hod.cs@amsaoverseas.edu", "Academic Block A");
            Department dIt = new Department("IT", "Information Technology", "Prof. Priya Verma", "it.dept@amsaoverseas.edu", "IT Complex");
            Department dAi = new Department("AI&DS", "Artificial Intelligence & Data Science", "Dr. Meenakshi Iyer", "aids@amsaoverseas.edu", "Tech Hub Wing");
            departmentRepository.saveAll(List.of(dCse, dIt, dAi));
        }

        // 1. Bootstrap / Rotate Admin & Faculty Users ONLY from explicit configured environment variables
        if (bootstrapUsersProvided) {
            String cleanAdmin = bootstrapAdminUsername.trim();
            passwordPolicyValidator.validateOrThrow(bootstrapAdminPassword, cleanAdmin);
            User admin = userRepository.findByUsername(cleanAdmin).orElse(null);
            if (admin == null) {
                admin = new User(cleanAdmin, passwordEncoder.encode(bootstrapAdminPassword),
                        "Dr. Sanjeev Roy (HOD)", "hod.cs@amsaoverseas.edu",
                        "Head of Department & Academic Coordinator", "Computer Science & Engineering", "ROLE_SUPER_USER");
                userRepository.save(admin);
                log.info("Bootstrapped administrative user [username={}]", cleanAdmin);
            } else if (rotateBootstrapPasswords) {
                admin.setPassword(passwordEncoder.encode(bootstrapAdminPassword));
                userRepository.save(admin);
                log.info("Rotated password for administrative user [username={}]", cleanAdmin);
            }
        }

        User f1 = findOrSeedTeacher("abhishek", "Dr. Abhishek Sharma", "abhishek@amsaoverseas.edu", "Associate Professor", "Computer Science");
        User f2 = findOrSeedTeacher("priya", "Prof. Priya Verma", "priya@amsaoverseas.edu", "Assistant Professor", "Information Technology");
        User f3 = findOrSeedTeacher("rajesh", "Dr. Rajesh Kumar", "rajesh@amsaoverseas.edu", "Professor", "Computer Science");
        User f4 = findOrSeedTeacher("sunita", "Prof. Sunita Patil", "sunita@amsaoverseas.edu", "Assistant Professor", "Computer Applications");
        User f5 = findOrSeedTeacher("vikram", "Dr. Vikram Malhotra", "vikram@amsaoverseas.edu", "Associate Professor", "Computer Engineering");
        User f6 = findOrSeedTeacher("ananya", "Prof. Ananya Sen", "ananya@amsaoverseas.edu", "Assistant Professor", "Data Science");
        User f7 = findOrSeedTeacher("rohit", "Prof. Rohit Mehta", "rohit@amsaoverseas.edu", "Assistant Professor", "Software Engineering");
        User f8 = findOrSeedTeacher("meenakshi", "Dr. Meenakshi Iyer", "meenakshi@amsaoverseas.edu", "Professor", "Artificial Intelligence");

        if (!seedAcademicData) {
            return;
        }

        // 2. Ensure Classrooms (10 Rooms)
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
        for (Room r : rooms) {
            if (roomRepository.findByRoomNumber(r.getRoomNumber()).isEmpty()) {
                roomRepository.save(r);
            }
        }
        List<Room> savedRooms = roomRepository.findAll();

        // 3. Ensure Laboratories (5 Labs)
        List<Lab> labs = List.of(
                new Lab("Computer Lab 1", "Main Academic Block", 1, 55, "COMPUTER_LAB"),
                new Lab("Computer Lab 2", "Main Academic Block", 1, 55, "COMPUTER_LAB"),
                new Lab("AI & Robotics Lab", "IT Complex", 4, 45, "ADVANCED_AI_LAB"),
                new Lab("Electronics & IoT Lab", "Science Wing", 3, 45, "ELECTRONICS_LAB"),
                new Lab("Software Engineering Lab", "Main Academic Block", 2, 50, "SOFTWARE_LAB")
        );
        for (Lab l : labs) {
            if (labRepository.findAll().stream().noneMatch(existing -> existing.getLabName().equalsIgnoreCase(l.getLabName()))) {
                labRepository.save(l);
            }
        }
        List<Lab> savedLabs = labRepository.findAll();

        // 4. Seed Period Configurations (Monday through Saturday, 6 working periods)
        if (periodConfigRepository.count() == 0) {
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
        }

        // 5. Seed Batches / Sections
        Room defRoom0 = savedRooms.size() > 0 ? savedRooms.get(0) : null;
        Room defRoom1 = savedRooms.size() > 1 ? savedRooms.get(1) : defRoom0;
        Room defRoom2 = savedRooms.size() > 2 ? savedRooms.get(2) : defRoom0;
        Room defRoom4 = savedRooms.size() > 4 ? savedRooms.get(4) : defRoom0;

        BatchSection bca3A = batchSectionRepository.findByBatchNameIgnoreCase("BCA 3rd Sem - Sec A")
                .orElseGet(() -> batchSectionRepository.save(new BatchSection("BCA", 3, "A", "BCA 3rd Sem - Sec A", 45, 20, 32, defRoom0)));
        bca3A.setDepartment("Computer Science & Engineering");
        bca3A.setAcademicYear("2026-27");
        if (bca3A.getDefaultRoom() == null && defRoom0 != null) bca3A.setDefaultRoom(defRoom0);
        batchSectionRepository.save(bca3A);

        BatchSection bca3B = batchSectionRepository.findByBatchNameIgnoreCase("BCA 3rd Sem - Sec B")
                .orElseGet(() -> batchSectionRepository.save(new BatchSection("BCA", 3, "B", "BCA 3rd Sem - Sec B", 45, 20, 32, defRoom1)));
        bca3B.setDepartment("Computer Science & Engineering");
        bca3B.setAcademicYear("2026-27");
        if (bca3B.getDefaultRoom() == null && defRoom1 != null) bca3B.setDefaultRoom(defRoom1);
        batchSectionRepository.save(bca3B);

        BatchSection btech5A = batchSectionRepository.findByBatchNameIgnoreCase("B.Tech CSE 5th Sem - Sec A")
                .orElseGet(() -> batchSectionRepository.save(new BatchSection("B.Tech CSE", 5, "A", "B.Tech CSE 5th Sem - Sec A", 52, 22, 34, defRoom2)));
        btech5A.setDepartment("Computer Science & Engineering");
        btech5A.setAcademicYear("2026-27");
        if (btech5A.getDefaultRoom() == null && defRoom2 != null) btech5A.setDefaultRoom(defRoom2);
        batchSectionRepository.save(btech5A);

        BatchSection mca1A = batchSectionRepository.findByBatchNameIgnoreCase("MCA 1st Sem - Sec A")
                .orElseGet(() -> batchSectionRepository.save(new BatchSection("MCA", 1, "A", "MCA 1st Sem - Sec A", 38, 18, 30, defRoom4)));
        mca1A.setDepartment("Computer Science & Engineering");
        mca1A.setAcademicYear("2026-27");
        if (mca1A.getDefaultRoom() == null && defRoom4 != null) mca1A.setDefaultRoom(defRoom4);
        batchSectionRepository.save(mca1A);

        // Clean up or fix any legacy blank batch names in DB
        batchSectionRepository.findAll().forEach(b -> {
            if (b.getBatchName() == null || b.getBatchName().trim().isEmpty()) {
                b.setBatchName(b.getCourse() + " " + b.getSemester() + "th Sem - Sec " + b.getSection());
                if (b.getDepartment() == null) b.setDepartment("Computer Science & Engineering");
                if (b.getAcademicYear() == null) b.setAcademicYear("2026-27");
                batchSectionRepository.save(b);
            }
        });

        // 6. Seed Subjects
        Subject sJava = subjectRepository.findBySubjectCodeIgnoreCase("BCA-301")
                .orElseGet(() -> subjectRepository.save(new Subject("BCA-301", "Core Java Programming", "BCA", 3, "Computer Science", true)));
        Subject sDbms = subjectRepository.findBySubjectCodeIgnoreCase("BCA-302")
                .orElseGet(() -> subjectRepository.save(new Subject("BCA-302", "Database Management Systems", "BCA", 3, "Computer Science", true)));
        Subject sOs = subjectRepository.findBySubjectCodeIgnoreCase("BCA-303")
                .orElseGet(() -> subjectRepository.save(new Subject("BCA-303", "Operating Systems", "BCA", 3, "Computer Science", false)));
        Subject sWeb = subjectRepository.findBySubjectCodeIgnoreCase("BCA-304")
                .orElseGet(() -> subjectRepository.save(new Subject("BCA-304", "Web Technologies", "BCA", 3, "Information Technology", true)));

        Subject sAlgo = subjectRepository.findBySubjectCodeIgnoreCase("CS-501")
                .orElseGet(() -> subjectRepository.save(new Subject("CS-501", "Design & Analysis of Algorithms", "B.Tech CSE", 5, "Computer Engineering", true)));
        Subject sNet = subjectRepository.findBySubjectCodeIgnoreCase("CS-502")
                .orElseGet(() -> subjectRepository.save(new Subject("CS-502", "Computer Networks", "B.Tech CSE", 5, "Computer Engineering", true)));
        Subject sSe = subjectRepository.findBySubjectCodeIgnoreCase("CS-503")
                .orElseGet(() -> subjectRepository.save(new Subject("CS-503", "Software Engineering", "B.Tech CSE", 5, "Software Engineering", false)));

        Subject sPyMl = subjectRepository.findBySubjectCodeIgnoreCase("MCA-101")
                .orElseGet(() -> subjectRepository.save(new Subject("MCA-101", "Advanced Python & ML", "MCA", 1, "Data Science", true)));
        Subject sCloud = subjectRepository.findBySubjectCodeIgnoreCase("MCA-102")
                .orElseGet(() -> subjectRepository.save(new Subject("MCA-102", "Cloud Computing & DevOps", "MCA", 1, "Computer Science", false)));

        // 7. Seed Subject Hour Allocations (Weekly Lecture and Practical Hours)
        if (allocationRepository.count() == 0) {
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
        }

        if (f1 != null && f2 != null && f3 != null && f4 != null && f5 != null && f6 != null && f7 != null && f8 != null) {
            // 8. Seed Faculty Subject Mappings & Preferred Slots
            List<FacultySubjectMapping> defaultMappings = List.of(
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

            for (FacultySubjectMapping dm : defaultMappings) {
                boolean exists = mappingRepository.findAll().stream().anyMatch(m ->
                        m.getBatchSection() != null && m.getBatchSection().getId().equals(dm.getBatchSection().getId()) &&
                        m.getSubject() != null && m.getSubject().getId().equals(dm.getSubject().getId()) &&
                        m.getSessionType() != null && m.getSessionType().equalsIgnoreCase(dm.getSessionType())
                );
                if (!exists) {
                    mappingRepository.save(dm);
                }
            }
        }

        // 9. Notifications
        if (notificationRepository.count() == 0) {
            Notification n1 = new Notification("Timetable Published", "Academic Timetable for Odd Semester (2026-27) is published and active.", "TIMETABLE", "ALL", null);
            Notification n2 = new Notification("Welcome to AMSA Platform", "Commercial Academic Timetable Management System with Offline AI is now active.", "INFO", "ALL", null);
            notificationRepository.saveAll(List.of(n1, n2));
        }

        // 10. Automatically generate initial conflict-free timetable if not already generated
        if (timetableEntryRepository.count() == 0) {
            log.info("Triggering automated timetable generation on startup...");
            GenerateRequest genReq = new GenerateRequest();
            genReq.setHonorTeacherPreferences(true);
            genReq.setBalanceDailyLoad(true);
            genReq.setMinimizeGaps(true);
            var res = generationService.generateTimetable(genReq);
            if (res.isSuccess()) {
                log.info("Automated timetable generation complete. Total sessions scheduled: {}", res.getTotalSessionsScheduled());
            } else {
                log.warn("Automated timetable generation notice: {}", res.getStatusMessage());
            }
        }

        log.info("Startup initialization complete. System ready!");
    }

    private User findOrSeedTeacher(String username, String fullName, String email, String designation, String department) {
        User existing = userRepository.findByUsername(username).orElse(null);
        boolean hasBootstrapPass = bootstrapFacultyPassword != null && !bootstrapFacultyPassword.isBlank();
        if (existing != null) {
            if (rotateBootstrapPasswords && hasBootstrapPass) {
                passwordPolicyValidator.validateOrThrow(bootstrapFacultyPassword, username);
                existing.setPassword(passwordEncoder.encode(bootstrapFacultyPassword));
                return userRepository.save(existing);
            }
            return existing;
        }
        if (!hasBootstrapPass) {
            return null;
        }
        passwordPolicyValidator.validateOrThrow(bootstrapFacultyPassword, username);
        User created = new User(username, passwordEncoder.encode(bootstrapFacultyPassword),
                fullName, email, designation, department, "ROLE_TEACHER");
        return userRepository.save(created);
    }
}
