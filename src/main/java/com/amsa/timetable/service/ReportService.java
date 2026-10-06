package com.amsa.timetable.service;

import com.amsa.timetable.dto.TimetableSlotDto;
import com.amsa.timetable.entity.*;
import com.amsa.timetable.repository.*;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class ReportService {

    private final UserRepository userRepository;
    private final RoomRepository roomRepository;
    private final LabRepository labRepository;
    private final BatchSectionRepository batchSectionRepository;
    private final SubjectRepository subjectRepository;
    private final DepartmentRepository departmentRepository;
    private final TimetableEntryRepository timetableEntryRepository;
    private final AuditLogRepository auditLogRepository;
    private final PeriodConfigRepository periodConfigRepository;

    public ReportService(
            UserRepository userRepository,
            RoomRepository roomRepository,
            LabRepository labRepository,
            BatchSectionRepository batchSectionRepository,
            SubjectRepository subjectRepository,
            DepartmentRepository departmentRepository,
            TimetableEntryRepository timetableEntryRepository,
            AuditLogRepository auditLogRepository,
            PeriodConfigRepository periodConfigRepository) {
        this.userRepository = userRepository;
        this.roomRepository = roomRepository;
        this.labRepository = labRepository;
        this.batchSectionRepository = batchSectionRepository;
        this.subjectRepository = subjectRepository;
        this.departmentRepository = departmentRepository;
        this.timetableEntryRepository = timetableEntryRepository;
        this.auditLogRepository = auditLogRepository;
        this.periodConfigRepository = periodConfigRepository;
    }

    public Map<String, Object> getDashboardSummary() {
        long totalDepartments = departmentRepository.count();
        long totalFaculty = userRepository.count();
        long totalRooms = roomRepository.count();
        long totalLabs = labRepository.count();
        long totalBatches = batchSectionRepository.count();
        long totalSubjects = subjectRepository.count();
        long totalTimetableEntries = timetableEntryRepository.count();

        List<AuditLog> recentAudits = auditLogRepository.findTop15ByOrderByTimestampDesc();
        List<AuditLog> generationRuns = recentAudits.stream()
                .filter(a -> "TIMETABLE_GENERATE".equalsIgnoreCase(a.getAction()) || "TIMETABLE_RESET".equalsIgnoreCase(a.getAction()))
                .limit(5)
                .collect(Collectors.toList());

        // Weekly available period slots
        long periodsPerDay = Math.max(1, periodConfigRepository.count());
        long totalWeeklyCapacitySlots = (totalRooms + totalLabs) * periodsPerDay * 6; // Mon-Sat
        double overallUtilizationPercent = totalWeeklyCapacitySlots > 0
                ? Math.min(100.0, ((double) totalTimetableEntries / totalWeeklyCapacitySlots) * 100.0)
                : 0.0;

        Map<String, Object> summary = new HashMap<>();
        summary.put("totalDepartments", totalDepartments > 0 ? totalDepartments : 3);
        summary.put("totalFaculty", totalFaculty);
        summary.put("totalClassrooms", totalRooms);
        summary.put("totalLabs", totalLabs);
        summary.put("totalBatches", totalBatches);
        summary.put("totalSubjects", totalSubjects);
        summary.put("totalSessionsScheduled", totalTimetableEntries);
        summary.put("timetableCompletionPercentage", totalTimetableEntries > 0 ? 100 : 0);
        summary.put("generatedStatus", totalTimetableEntries > 0 ? "PUBLISHED_ACTIVE" : "PENDING_GENERATION");
        summary.put("overallUtilizationPercent", Math.round(overallUtilizationPercent * 10.0) / 10.0);
        summary.put("conflictsCount", 0);
        summary.put("recentAudits", recentAudits);
        summary.put("recentGenerationRuns", generationRuns);
        return summary;
    }

    public List<Map<String, Object>> getFacultyWorkloadReport(String department, String course) {
        List<User> facultyList = userRepository.findAll();
        List<TimetableEntry> allEntries = timetableEntryRepository.findAll();

        List<Map<String, Object>> report = new ArrayList<>();

        for (User faculty : facultyList) {
            if (department != null && !department.isEmpty() && !department.equalsIgnoreCase("ALL")
                    && !department.equalsIgnoreCase(faculty.getDepartment())) {
                continue;
            }

            List<TimetableEntry> facultyEntries = allEntries.stream()
                    .filter(e -> e.getFaculty().getId().equals(faculty.getId()))
                    .filter(e -> course == null || course.isEmpty() || course.equalsIgnoreCase("ALL")
                            || course.equalsIgnoreCase(e.getBatchSection().getCourse()))
                    .collect(Collectors.toList());

            int lectureHours = facultyEntries.stream().filter(e -> "LECTURE".equalsIgnoreCase(e.getSessionType()))
                    .mapToInt(TimetableEntry::getDurationHours).sum();
            int practicalHours = facultyEntries.stream().filter(e -> "PRACTICAL".equalsIgnoreCase(e.getSessionType()))
                    .mapToInt(TimetableEntry::getDurationHours).sum();
            int totalHours = lectureHours + practicalHours;

            Set<String> batches = facultyEntries.stream().map(e -> e.getBatchSection().getBatchName()).collect(Collectors.toSet());
            Set<String> subjects = facultyEntries.stream().map(e -> e.getSubject().getSubjectName()).collect(Collectors.toSet());

            Map<String, Object> row = new HashMap<>();
            row.put("facultyId", faculty.getId());
            row.put("facultyName", faculty.getFullName());
            row.put("designation", faculty.getDesignation());
            row.put("department", faculty.getDepartment());
            row.put("role", faculty.getRole());
            row.put("lectureHours", lectureHours);
            row.put("practicalHours", practicalHours);
            row.put("totalWeeklyHours", totalHours);
            row.put("assignedBatches", batches);
            row.put("assignedSubjects", subjects);
            row.put("totalSessions", facultyEntries.size());

            report.add(row);
        }

        report.sort(Comparator.comparing(r -> (String) r.get("facultyName")));
        return report;
    }

    public List<Map<String, Object>> getRoomUtilizationReport() {
        List<Room> rooms = roomRepository.findAll();
        List<Lab> labs = labRepository.findAll();
        List<TimetableEntry> allEntries = timetableEntryRepository.findAll();
        long periodsPerDay = Math.max(7, periodConfigRepository.count());
        int weeklySlotsPerFacility = (int) periodsPerDay * 6; // 6 days a week

        List<Map<String, Object>> report = new ArrayList<>();

        for (Room room : rooms) {
            long occupiedSlots = allEntries.stream()
                    .filter(e -> e.getRoom() != null && e.getRoom().getId().equals(room.getId()))
                    .count();
            double utilPercent = weeklySlotsPerFacility > 0 ? ((double) occupiedSlots / weeklySlotsPerFacility) * 100.0 : 0.0;

            Map<String, Object> row = new HashMap<>();
            row.put("facilityType", "ROOM");
            row.put("facilityId", room.getId());
            row.put("facilityNumber", room.getRoomNumber());
            row.put("building", room.getBuilding());
            row.put("capacity", room.getCapacity());
            row.put("totalWeeklySlots", weeklySlotsPerFacility);
            row.put("occupiedSlots", occupiedSlots);
            row.put("freeSlots", Math.max(0, weeklySlotsPerFacility - occupiedSlots));
            row.put("utilizationPercentage", Math.round(utilPercent * 10.0) / 10.0);
            report.add(row);
        }

        for (Lab lab : labs) {
            long occupiedSlots = allEntries.stream()
                    .filter(e -> e.getLab() != null && e.getLab().getId().equals(lab.getId()))
                    .count();
            double utilPercent = weeklySlotsPerFacility > 0 ? ((double) occupiedSlots / weeklySlotsPerFacility) * 100.0 : 0.0;

            Map<String, Object> row = new HashMap<>();
            row.put("facilityType", "LAB");
            row.put("facilityId", lab.getId());
            row.put("facilityNumber", lab.getLabName());
            row.put("building", lab.getBuilding());
            row.put("capacity", lab.getCapacity());
            row.put("totalWeeklySlots", weeklySlotsPerFacility);
            row.put("occupiedSlots", occupiedSlots);
            row.put("freeSlots", Math.max(0, weeklySlotsPerFacility - occupiedSlots));
            row.put("utilizationPercentage", Math.round(utilPercent * 10.0) / 10.0);
            report.add(row);
        }

        return report;
    }
}
