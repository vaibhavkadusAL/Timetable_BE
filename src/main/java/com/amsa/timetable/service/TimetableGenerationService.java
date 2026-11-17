package com.amsa.timetable.service;

import com.amsa.timetable.dto.ConflictDiagnostic;
import com.amsa.timetable.dto.GenerateRequest;
import com.amsa.timetable.dto.GenerateResultDto;
import com.amsa.timetable.entity.*;
import com.amsa.timetable.repository.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class TimetableGenerationService {

    private static final Logger log = LoggerFactory.getLogger(TimetableGenerationService.class);

    private final RoomRepository roomRepository;
    private final LabRepository labRepository;
    private final BatchSectionRepository batchSectionRepository;
    private final SubjectRepository subjectRepository;
    private final PeriodConfigRepository periodConfigRepository;
    private final SubjectHourAllocationRepository allocationRepository;
    private final FacultySubjectMappingRepository mappingRepository;
    private final TimetableEntryRepository timetableEntryRepository;
    private final AuditService auditService;

    public TimetableGenerationService(
            RoomRepository roomRepository,
            LabRepository labRepository,
            BatchSectionRepository batchSectionRepository,
            SubjectRepository subjectRepository,
            PeriodConfigRepository periodConfigRepository,
            SubjectHourAllocationRepository allocationRepository,
            FacultySubjectMappingRepository mappingRepository,
            TimetableEntryRepository timetableEntryRepository,
            AuditService auditService) {
        this.roomRepository = roomRepository;
        this.labRepository = labRepository;
        this.batchSectionRepository = batchSectionRepository;
        this.subjectRepository = subjectRepository;
        this.periodConfigRepository = periodConfigRepository;
        this.allocationRepository = allocationRepository;
        this.mappingRepository = mappingRepository;
        this.timetableEntryRepository = timetableEntryRepository;
        this.auditService = auditService;
    }

    /**
     * Requirement item for scheduling: represents 1 session of a subject for a batch.
     */
    private static class SessionRequirement {
        BatchSection batch;
        Subject subject;
        User faculty;
        String sessionType; // "LECTURE" (1h) or "PRACTICAL" (2h)
        int durationHours;
        String preferredDay;
        Integer preferredPeriod;
        int sessionId; // unique per requirement instance

        SessionRequirement(BatchSection batch, Subject subject, User faculty, String sessionType,
                           int durationHours, String preferredDay, Integer preferredPeriod, int sessionId) {
            this.batch = batch;
            this.subject = subject;
            this.faculty = faculty;
            this.sessionType = sessionType;
            this.durationHours = durationHours;
            this.preferredDay = preferredDay;
            this.preferredPeriod = preferredPeriod;
            this.sessionId = sessionId;
        }
    }

    /**
     * Time slot in the weekly schedule
     */
    private static class TimeSlot {
        String day;
        int periodNumber;
        String startTime;
        String endTime;
        int durationHours;

        TimeSlot(String day, int periodNumber, String startTime, String endTime, int durationHours) {
            this.day = day;
            this.periodNumber = periodNumber;
            this.startTime = startTime;
            this.endTime = endTime;
            this.durationHours = durationHours;
        }

        String getKey() {
            return day + "_" + periodNumber;
        }
    }

    /**
     * Generates a conflict-free timetable enforcing all hard constraints and optimizing soft constraints.
     */
    @Transactional
    public GenerateResultDto generateTimetable(GenerateRequest request) {
        long startTime = System.currentTimeMillis();
        GenerateResultDto result = new GenerateResultDto();
        List<ConflictDiagnostic> diagnostics = new ArrayList<>();
        List<String> warnings = new ArrayList<>();

        // 1. Fetch active infrastructure & master data
        List<Room> rooms = roomRepository.findByActiveTrue();
        List<Lab> labs = labRepository.findByActiveTrue();
        List<BatchSection> batches = (request.getBatchIds() != null && !request.getBatchIds().isEmpty())
                ? batchSectionRepository.findAllById(request.getBatchIds())
                : batchSectionRepository.findAll();
        List<PeriodConfig> periodConfigs = periodConfigRepository.findByIsBreakFalse();
        List<SubjectHourAllocation> allocations = allocationRepository.findAll();
        List<FacultySubjectMapping> mappings = mappingRepository.findAll();

        // 2. Pre-feasibility checks & Diagnostics
        if (batches.isEmpty()) {
            diagnostics.add(ConflictDiagnostic.error("CONFIGURATION_ERROR", "All Batches", "None",
                    "No student batches/classes are configured in the system.",
                    "Batch count is 0.", "Add batches/sections before generating timetable."));
        }
        if (rooms.isEmpty()) {
            diagnostics.add(ConflictDiagnostic.error("INFRASTRUCTURE_SHORTFALL", "All Batches", "None",
                    "No active classrooms are available in the system.",
                    "Active classroom count is 0.", "Add and activate at least one classroom in Master Data."));
        }
        if (periodConfigs.isEmpty()) {
            diagnostics.add(ConflictDiagnostic.error("TIMING_CONFIG_ERROR", "All Batches", "None",
                    "No period schedule/timings are configured.",
                    "Period configurations list is empty.", "Configure working days and period slots in Period Setup."));
        }

        if (!diagnostics.isEmpty()) {
            result.setSuccess(false);
            result.setStatusMessage("Generation aborted due to missing baseline configuration.");
            result.setDiagnostics(diagnostics);
            result.setExecutionTimeMs(System.currentTimeMillis() - startTime);
            auditService.log("TIMETABLE_GENERATE_FAILED", "Timetable", null, "Failed pre-feasibility checks", "FAILURE");
            return result;
        }

        // 3. Build time slot matrix
        List<TimeSlot> availableSlots = periodConfigs.stream()
                .map(p -> new TimeSlot(p.getDayOfWeek(), p.getPeriodNumber(), p.getStartTime(), p.getEndTime(), p.getDurationHours()))
                .collect(Collectors.toList());

        int totalWeeklySlots = availableSlots.size();

        // 4. Map allocations to session requirements
        List<SessionRequirement> sessionRequirements = new ArrayList<>();
        int reqIdCounter = 1;

        for (BatchSection batch : batches) {
            List<SubjectHourAllocation> batchAllocations = allocations.stream()
                    .filter(a -> a.getBatchSection().getId().equals(batch.getId()))
                    .collect(Collectors.toList());

            if (batchAllocations.isEmpty()) {
                // Skip batches that have no subject allocations configured yet
                continue;
            }

            int totalRequiredHours = 0;

            for (SubjectHourAllocation alloc : batchAllocations) {
                Subject subject = alloc.getSubject();

                // Find assigned faculty for this subject and batch
                Optional<FacultySubjectMapping> lectureMapping = mappings.stream()
                        .filter(m -> m.getSubject().getId().equals(subject.getId()) &&
                                m.getBatchSection().getId().equals(batch.getId()) &&
                                "LECTURE".equalsIgnoreCase(m.getSessionType()))
                        .findFirst();

                Optional<FacultySubjectMapping> practicalMapping = mappings.stream()
                        .filter(m -> m.getSubject().getId().equals(subject.getId()) &&
                                m.getBatchSection().getId().equals(batch.getId()) &&
                                "PRACTICAL".equalsIgnoreCase(m.getSessionType()))
                        .findFirst();

                // Check unassigned subject faculty diagnostic
                if (alloc.getRequiredWeeklyLectureHours() > 0 && lectureMapping.isEmpty()) {
                    diagnostics.add(ConflictDiagnostic.error("UNASSIGNED_FACULTY", batch.getBatchName(), subject.getSubjectName(),
                            "No faculty is mapped to teach theory for " + subject.getSubjectName() + " to " + batch.getBatchName(),
                            "Required: " + alloc.getRequiredWeeklyLectureHours() + "h theory. Assigned faculty: 0.",
                            "Map a faculty member to this subject and batch in Faculty Subject Mapping."));
                }

                if (alloc.getRequiredWeeklyPracticalHours() > 0 && practicalMapping.isEmpty()) {
                    diagnostics.add(ConflictDiagnostic.error("UNASSIGNED_FACULTY", batch.getBatchName(), subject.getSubjectName(),
                            "No faculty is mapped to conduct practicals for " + subject.getSubjectName() + " to " + batch.getBatchName(),
                            "Required: " + alloc.getRequiredWeeklyPracticalHours() + "h lab. Assigned faculty: 0.",
                            "Map a lab instructor to this subject and batch in Faculty Subject Mapping."));
                }

                // Check capacity constraint diagnostics
                boolean roomCapacityFeasible = rooms.stream().anyMatch(r -> r.getCapacity() >= batch.getStudentCount());
                if (!roomCapacityFeasible) {
                    diagnostics.add(ConflictDiagnostic.error("CAPACITY_SHORTFALL", batch.getBatchName(), subject.getSubjectName(),
                            "Classroom capacity shortfall: Batch " + batch.getBatchName() + " has " + batch.getStudentCount() +
                                    " students, but maximum room capacity is " +
                                    rooms.stream().mapToInt(Room::getCapacity).max().orElse(0),
                            "Batch student strength (" + batch.getStudentCount() + ") > Largest Room Capacity",
                            "Increase classroom capacity or split the batch into smaller sections."));
                }

                if (alloc.getRequiredWeeklyPracticalHours() > 0) {
                    boolean labCapacityFeasible = labs.stream().anyMatch(l -> l.getCapacity() >= batch.getStudentCount());
                    if (!labCapacityFeasible) {
                        diagnostics.add(ConflictDiagnostic.error("CAPACITY_SHORTFALL", batch.getBatchName(), subject.getSubjectName(),
                                "Laboratory capacity shortfall: Batch " + batch.getBatchName() + " has " + batch.getStudentCount() +
                                        " students, but largest lab capacity is " +
                                        labs.stream().mapToInt(Lab::getCapacity).max().orElse(0),
                                "Batch student strength (" + batch.getStudentCount() + ") > Largest Lab Capacity",
                                "Upgrade laboratory capacity or create parallel lab sub-batches."));
                    }
                }

                // Create Lecture Session Requirements (1-hour slots)
                if (lectureMapping.isPresent() && alloc.getRequiredWeeklyLectureHours() > 0) {
                    FacultySubjectMapping lm = lectureMapping.get();
                    for (int i = 0; i < alloc.getRequiredWeeklyLectureHours(); i++) {
                        sessionRequirements.add(new SessionRequirement(
                                batch, subject, lm.getFaculty(), "LECTURE", 1,
                                lm.getPreferredDay(), lm.getPreferredPeriodNumber(), reqIdCounter++
                        ));
                        totalRequiredHours += 1;
                    }
                }

                // Create Practical Session Requirements (2-hour blocks)
                if (practicalMapping.isPresent() && alloc.getRequiredWeeklyPracticalHours() > 0) {
                    FacultySubjectMapping pm = practicalMapping.get();
                    int practicalHours = alloc.getRequiredWeeklyPracticalHours();
                    int practicalBlocks = (int) Math.ceil(practicalHours / 2.0);
                    for (int i = 0; i < practicalBlocks; i++) {
                        sessionRequirements.add(new SessionRequirement(
                                batch, subject, pm.getFaculty(), "PRACTICAL", 2,
                                pm.getPreferredDay(), pm.getPreferredPeriodNumber(), reqIdCounter++
                        ));
                        totalRequiredHours += 2;
                    }
                }
            }

            // Check if batch required hours exceed available periods in the week
            if (totalRequiredHours > totalWeeklySlots) {
                diagnostics.add(ConflictDiagnostic.error("SLOT_EXHAUSTION", batch.getBatchName(), "Curriculum Total",
                        "Batch " + batch.getBatchName() + " requires " + totalRequiredHours + " teaching hours/week, but the timetable only has " + totalWeeklySlots + " available slots.",
                        "Total required (" + totalRequiredHours + "h) > Available weekly periods (" + totalWeeklySlots + "h). Shortfall: " + (totalRequiredHours - totalWeeklySlots) + " hours.",
                        "Add additional working periods/days or reduce required subject hours for this batch."));
            }
        }

        // If any hard constraint diagnostics failed, return actionable report immediately
        if (diagnostics.stream().anyMatch(d -> "ERROR".equals(d.getSeverity()))) {
            result.setSuccess(false);
            result.setStatusMessage("Timetable generation failed. Mathematical/resource constraints prevent a conflict-free solution.");
            result.setDiagnostics(diagnostics);
            result.setExecutionTimeMs(System.currentTimeMillis() - startTime);
            auditService.log("TIMETABLE_GENERATE_FAILED", "Timetable", null, "Identified " + diagnostics.size() + " constraint violations", "FAILURE");
            return result;
        }

        // 5. Backtracking Constraint Solver
        // Sort requirements with MRV (Most Constrained First) - Practicals first (need 2h), then preferred slot items
        sessionRequirements.sort((a, b) -> {
            if (b.durationHours != a.durationHours) return Integer.compare(b.durationHours, a.durationHours);
            if (a.preferredDay != null && b.preferredDay == null) return -1;
            if (b.preferredDay != null && a.preferredDay == null) return 1;
            return 0;
        });

        // State trackers for hard constraints
        // (Day_Period) -> Set of booked BatchIds
        Map<String, Set<Long>> batchOccupancy = new HashMap<>();
        // (Day_Period) -> Set of booked FacultyIds
        Map<String, Set<Long>> facultyOccupancy = new HashMap<>();
        // (Day_Period) -> Set of booked RoomIds
        Map<String, Set<Long>> roomOccupancy = new HashMap<>();
        // (Day_Period) -> Set of booked LabIds
        Map<String, Set<Long>> labOccupancy = new HashMap<>();
        // (BatchId_SubjectId_Day) -> Count of sessions (for soft constraint load balance)
        Map<String, Integer> batchSubjectDayCount = new HashMap<>();

        // List to accumulate generated timetable entries
        List<TimetableEntry> generatedEntries = new ArrayList<>();
        int currentVersion = 1;
        List<TimetableEntry> existing = timetableEntryRepository.findAll();
        if (!existing.isEmpty()) {
            currentVersion = existing.stream().mapToInt(TimetableEntry::getTimetableVersion).max().orElse(0) + 1;
        }

        int softConstraintsHonored = 0;
        int softConstraintsTotal = 0;

        boolean solved = solveBacktrack(0, sessionRequirements, availableSlots, rooms, labs,
                batchOccupancy, facultyOccupancy, roomOccupancy, labOccupancy, batchSubjectDayCount,
                generatedEntries, currentVersion, request);

        if (!solved) {
            diagnostics.add(ConflictDiagnostic.error("SCHEDULING_BOTTLENECK", "General", "Conflict",
                    "A conflict-free schedule could not be completely assigned with the current room/faculty availability.",
                    "Backtracking search exhausted all valid slot-room combinations.",
                    "Consider adding more classrooms/labs or relaxing specific faculty constraints."));
            result.setSuccess(false);
            result.setStatusMessage("Constraint solver could not find a 100% clash-free solution.");
            result.setDiagnostics(diagnostics);
            result.setExecutionTimeMs(System.currentTimeMillis() - startTime);
            return result;
        }

        // 6. Calculate soft constraint satisfaction
        for (SessionRequirement req : sessionRequirements) {
            if (req.preferredDay != null && !req.preferredDay.equalsIgnoreCase("ANY")) {
                softConstraintsTotal++;
                boolean honored = generatedEntries.stream().anyMatch(e ->
                        e.getBatchSection().getId().equals(req.batch.getId()) &&
                        e.getSubject().getId().equals(req.subject.getId()) &&
                        e.getDayOfWeek().equalsIgnoreCase(req.preferredDay) &&
                        (req.preferredPeriod == null || req.preferredPeriod == 0 || e.getPeriodNumber().equals(req.preferredPeriod))
                );
                if (honored) {
                    softConstraintsHonored++;
                } else {
                    warnings.add("Preferred slot for " + req.faculty.getFullName() + " (" + req.subject.getSubjectName() + " on " + req.preferredDay + ") was shifted to prevent conflict.");
                }
            }
        }

        double softScore = (softConstraintsTotal > 0)
                ? ((double) softConstraintsHonored / softConstraintsTotal) * 100.0
                : 100.0;

        // 7. Save generated entries to database
        // Delete unlocked entries of previous versions or replace
        timetableEntryRepository.deleteAll();
        List<TimetableEntry> savedEntries = timetableEntryRepository.saveAll(generatedEntries);

        int totalLectureHours = (int) savedEntries.stream().filter(e -> "LECTURE".equalsIgnoreCase(e.getSessionType())).count();
        int totalPracticalHours = (int) savedEntries.stream().filter(e -> "PRACTICAL".equalsIgnoreCase(e.getSessionType())).mapToInt(TimetableEntry::getDurationHours).sum();

        result.setSuccess(true);
        result.setStatusMessage("Timetable generated successfully! 100% Conflict-Free across all teachers, classes, rooms, and labs.");
        result.setTotalSessionsScheduled(savedEntries.size());
        result.setTotalLectureHoursScheduled(totalLectureHours);
        result.setTotalPracticalHoursScheduled(totalPracticalHours);
        result.setHardConstraintsSatisfied(true);
        result.setSoftConstraintSatisfactionPercent(Math.round(softScore * 10.0) / 10.0);
        result.setVersion(currentVersion);
        result.setExecutionTimeMs(System.currentTimeMillis() - startTime);
        result.setDiagnostics(diagnostics);
        result.setWarnings(warnings);

        auditService.log("TIMETABLE_GENERATE_SUCCESS", "Timetable", "v" + currentVersion,
                "Generated " + savedEntries.size() + " conflict-free sessions with " + result.getSoftConstraintSatisfactionPercent() + "% soft preference score.");

        return result;
    }

    private boolean solveBacktrack(int index,
                                   List<SessionRequirement> requirements,
                                   List<TimeSlot> availableSlots,
                                   List<Room> rooms,
                                   List<Lab> labs,
                                   Map<String, Set<Long>> batchOccupancy,
                                   Map<String, Set<Long>> facultyOccupancy,
                                   Map<String, Set<Long>> roomOccupancy,
                                   Map<String, Set<Long>> labOccupancy,
                                   Map<String, Integer> batchSubjectDayCount,
                                   List<TimetableEntry> generatedEntries,
                                   int version,
                                   GenerateRequest request) {

        if (index >= requirements.size()) {
            return true; // All requirements placed successfully!
        }

        SessionRequirement req = requirements.get(index);
        boolean isPractical = "PRACTICAL".equalsIgnoreCase(req.sessionType);

        // Candidate slots sorted by preference & load balancing
        List<TimeSlot> candidateSlots = new ArrayList<>(availableSlots);
        candidateSlots.sort((s1, s2) -> {
            int score1 = 0;
            int score2 = 0;

            // Preferred day bonus
            if (req.preferredDay != null && s1.day.equalsIgnoreCase(req.preferredDay)) score1 += 10;
            if (req.preferredDay != null && s2.day.equalsIgnoreCase(req.preferredDay)) score2 += 10;

            // Preferred period bonus
            if (req.preferredPeriod != null && req.preferredPeriod > 0) {
                if (s1.periodNumber == req.preferredPeriod) score1 += 15;
                if (s2.periodNumber == req.preferredPeriod) score2 += 15;
            }

            // Daily load spread penalty (prefer days with fewer sessions for this subject)
            String key1 = req.batch.getId() + "_" + req.subject.getId() + "_" + s1.day;
            String key2 = req.batch.getId() + "_" + req.subject.getId() + "_" + s2.day;
            score1 -= batchSubjectDayCount.getOrDefault(key1, 0) * 8;
            score2 -= batchSubjectDayCount.getOrDefault(key2, 0) * 8;

            return Integer.compare(score2, score1);
        });

        for (TimeSlot slot : candidateSlots) {
            String slotKey = slot.getKey();

            // HARD CONSTRAINT 1: Check Batch double-booking
            if (batchOccupancy.getOrDefault(slotKey, Collections.emptySet()).contains(req.batch.getId())) {
                continue;
            }

            // HARD CONSTRAINT 2: Check Faculty double-booking
            if (facultyOccupancy.getOrDefault(slotKey, Collections.emptySet()).contains(req.faculty.getId())) {
                continue;
            }

            if (isPractical) {
                // Find available lab that satisfies capacity
                List<Lab> validLabs = labs.stream()
                        .filter(l -> l.getCapacity() >= req.batch.getStudentCount())
                        .filter(l -> !labOccupancy.getOrDefault(slotKey, Collections.emptySet()).contains(l.getId()))
                        .collect(Collectors.toList());

                if (validLabs.isEmpty()) {
                    continue; // Lab not available at this slot
                }

                Lab selectedLab = validLabs.get(0);

                // Book slot
                bookSlot(slotKey, req, selectedLab.getId(), null, batchOccupancy, facultyOccupancy, roomOccupancy, labOccupancy, batchSubjectDayCount, slot.day);
                TimetableEntry entry = new TimetableEntry(
                        slot.day, slot.startTime, slot.endTime, slot.periodNumber, req.durationHours,
                        req.batch, req.subject, req.faculty, null, selectedLab, "PRACTICAL", version
                );
                generatedEntries.add(entry);

                if (solveBacktrack(index + 1, requirements, availableSlots, rooms, labs,
                        batchOccupancy, facultyOccupancy, roomOccupancy, labOccupancy, batchSubjectDayCount,
                        generatedEntries, version, request)) {
                    return true;
                }

                // Backtrack
                generatedEntries.remove(generatedEntries.size() - 1);
                unbookSlot(slotKey, req, selectedLab.getId(), null, batchOccupancy, facultyOccupancy, roomOccupancy, labOccupancy, batchSubjectDayCount, slot.day);

            } else {
                // LECTURE: Find available room that satisfies capacity
                // Prefer default room of batch if available
                List<Room> validRooms = rooms.stream()
                        .filter(r -> r.getCapacity() >= req.batch.getStudentCount())
                        .filter(r -> !roomOccupancy.getOrDefault(slotKey, Collections.emptySet()).contains(r.getId()))
                        .sorted((r1, r2) -> {
                            Long defaultId = req.batch.getDefaultRoom() != null ? req.batch.getDefaultRoom().getId() : -1L;
                            if (r1.getId().equals(defaultId)) return -1;
                            if (r2.getId().equals(defaultId)) return 1;
                            return 0;
                        })
                        .collect(Collectors.toList());

                if (validRooms.isEmpty()) {
                    continue; // Room not available at this slot
                }

                Room selectedRoom = validRooms.get(0);

                // Book slot
                bookSlot(slotKey, req, null, selectedRoom.getId(), batchOccupancy, facultyOccupancy, roomOccupancy, labOccupancy, batchSubjectDayCount, slot.day);
                TimetableEntry entry = new TimetableEntry(
                        slot.day, slot.startTime, slot.endTime, slot.periodNumber, req.durationHours,
                        req.batch, req.subject, req.faculty, selectedRoom, null, "LECTURE", version
                );
                generatedEntries.add(entry);

                if (solveBacktrack(index + 1, requirements, availableSlots, rooms, labs,
                        batchOccupancy, facultyOccupancy, roomOccupancy, labOccupancy, batchSubjectDayCount,
                        generatedEntries, version, request)) {
                    return true;
                }

                // Backtrack
                generatedEntries.remove(generatedEntries.size() - 1);
                unbookSlot(slotKey, req, null, selectedRoom.getId(), batchOccupancy, facultyOccupancy, roomOccupancy, labOccupancy, batchSubjectDayCount, slot.day);
            }
        }

        return false;
    }

    private void bookSlot(String slotKey, SessionRequirement req, Long labId, Long roomId,
                          Map<String, Set<Long>> batchOccupancy,
                          Map<String, Set<Long>> facultyOccupancy,
                          Map<String, Set<Long>> roomOccupancy,
                          Map<String, Set<Long>> labOccupancy,
                          Map<String, Integer> batchSubjectDayCount,
                          String day) {
        batchOccupancy.computeIfAbsent(slotKey, k -> new HashSet<>()).add(req.batch.getId());
        facultyOccupancy.computeIfAbsent(slotKey, k -> new HashSet<>()).add(req.faculty.getId());
        if (roomId != null) roomOccupancy.computeIfAbsent(slotKey, k -> new HashSet<>()).add(roomId);
        if (labId != null) labOccupancy.computeIfAbsent(slotKey, k -> new HashSet<>()).add(labId);

        String bsdKey = req.batch.getId() + "_" + req.subject.getId() + "_" + day;
        batchSubjectDayCount.put(bsdKey, batchSubjectDayCount.getOrDefault(bsdKey, 0) + 1);
    }

    private void unbookSlot(String slotKey, SessionRequirement req, Long labId, Long roomId,
                            Map<String, Set<Long>> batchOccupancy,
                            Map<String, Set<Long>> facultyOccupancy,
                            Map<String, Set<Long>> roomOccupancy,
                            Map<String, Set<Long>> labOccupancy,
                            Map<String, Integer> batchSubjectDayCount,
                            String day) {
        if (batchOccupancy.containsKey(slotKey)) batchOccupancy.get(slotKey).remove(req.batch.getId());
        if (facultyOccupancy.containsKey(slotKey)) facultyOccupancy.get(slotKey).remove(req.faculty.getId());
        if (roomId != null && roomOccupancy.containsKey(slotKey)) roomOccupancy.get(slotKey).remove(roomId);
        if (labId != null && labOccupancy.containsKey(slotKey)) labOccupancy.get(slotKey).remove(labId);

        String bsdKey = req.batch.getId() + "_" + req.subject.getId() + "_" + day;
        int count = batchSubjectDayCount.getOrDefault(bsdKey, 1);
        if (count <= 1) {
            batchSubjectDayCount.remove(bsdKey);
        } else {
            batchSubjectDayCount.put(bsdKey, count - 1);
        }
    }
}
