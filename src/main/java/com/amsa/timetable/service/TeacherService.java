package com.amsa.timetable.service;

import com.amsa.timetable.dto.TimetableSlotDto;
import com.amsa.timetable.dto.UserProfileDto;
import com.amsa.timetable.entity.*;
import com.amsa.timetable.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class TeacherService {

    private final UserRepository userRepository;
    private final FacultySubjectMappingRepository mappingRepository;
    private final TimetableEntryRepository timetableEntryRepository;
    private final SubjectRepository subjectRepository;
    private final AuditService auditService;

    public TeacherService(UserRepository userRepository,
                          FacultySubjectMappingRepository mappingRepository,
                          TimetableEntryRepository timetableEntryRepository,
                          SubjectRepository subjectRepository,
                          AuditService auditService) {
        this.userRepository = userRepository;
        this.mappingRepository = mappingRepository;
        this.timetableEntryRepository = timetableEntryRepository;
        this.subjectRepository = subjectRepository;
        this.auditService = auditService;
    }

    public User getAuthenticatedTeacher(String username) {
        return userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("Teacher not found: " + username));
    }

    public UserProfileDto getProfile(String username) {
        User user = getAuthenticatedTeacher(username);
        return new UserProfileDto(user.getId(), user.getUsername(), user.getFullName(),
                user.getEmail(), user.getDesignation(), user.getDepartment(), user.getRole());
    }

    public List<FacultySubjectMapping> getMySubjects(String username) {
        User teacher = getAuthenticatedTeacher(username);
        return mappingRepository.findByFacultyId(teacher.getId());
    }

    public List<TimetableSlotDto> getMySchedule(String username) {
        User teacher = getAuthenticatedTeacher(username);
        List<TimetableEntry> entries = timetableEntryRepository.findByFacultyId(teacher.getId());
        return entries.stream().map(TimetableSlotDto::fromEntity).collect(Collectors.toList());
    }

    public Map<String, Object> getMyWorkload(String username) {
        User teacher = getAuthenticatedTeacher(username);
        List<TimetableEntry> entries = timetableEntryRepository.findByFacultyId(teacher.getId());

        int lectureHours = entries.stream().filter(e -> "LECTURE".equalsIgnoreCase(e.getSessionType()))
                .mapToInt(TimetableEntry::getDurationHours).sum();
        int practicalHours = entries.stream().filter(e -> "PRACTICAL".equalsIgnoreCase(e.getSessionType()))
                .mapToInt(TimetableEntry::getDurationHours).sum();
        int totalHours = lectureHours + practicalHours;

        Set<String> batches = entries.stream().map(e -> e.getBatchSection().getBatchName()).collect(Collectors.toSet());
        Set<String> subjects = entries.stream().map(e -> e.getSubject().getSubjectName()).collect(Collectors.toSet());

        Map<String, Object> workload = new HashMap<>();
        workload.put("facultyId", teacher.getId());
        workload.put("facultyName", teacher.getFullName());
        workload.put("designation", teacher.getDesignation());
        workload.put("department", teacher.getDepartment());
        workload.put("lectureHours", lectureHours);
        workload.put("practicalHours", practicalHours);
        workload.put("totalWeeklyHours", totalHours);
        workload.put("assignedBatches", batches);
        workload.put("assignedSubjects", subjects);
        workload.put("totalSessions", entries.size());
        return workload;
    }

    public Map<String, Object> getTodayClasses(String username) {
        User teacher = getAuthenticatedTeacher(username);
        String todayName = LocalDate.now().getDayOfWeek().name(); // MONDAY, TUESDAY, etc.
        List<TimetableEntry> todayEntries = timetableEntryRepository.findByFacultyIdAndDayOfWeek(teacher.getId(), todayName);

        todayEntries.sort(Comparator.comparing(TimetableEntry::getPeriodNumber));
        List<TimetableSlotDto> slotDtos = todayEntries.stream().map(TimetableSlotDto::fromEntity).collect(Collectors.toList());

        Map<String, Object> res = new HashMap<>();
        res.put("dayOfWeek", todayName);
        res.put("totalClassesToday", slotDtos.size());
        res.put("classes", slotDtos);
        return res;
    }

    @Transactional
    public List<FacultySubjectMapping> updateMyPreferenceItems(String username, List<com.amsa.timetable.dto.TeacherPreferenceRequest.PreferenceItem> updatedMappings) {
        User teacher = getAuthenticatedTeacher(username);
        List<FacultySubjectMapping> existing = mappingRepository.findByFacultyId(teacher.getId());
        Map<Long, FacultySubjectMapping> existingMap = existing.stream().collect(Collectors.toMap(FacultySubjectMapping::getId, m -> m));

        for (com.amsa.timetable.dto.TeacherPreferenceRequest.PreferenceItem update : updatedMappings) {
            if (update.getId() != null && existingMap.containsKey(update.getId())) {
                FacultySubjectMapping m = existingMap.get(update.getId());
                if (update.getPreferredDay() != null) m.setPreferredDay(update.getPreferredDay());
                if (update.getPreferredPeriodNumber() != null) m.setPreferredPeriodNumber(update.getPreferredPeriodNumber());
                if (update.getPreferenceNote() != null) m.setPreferenceNote(sanitizeNote(update.getPreferenceNote()));
                mappingRepository.save(m);
            }
        }
        auditService.log("UPDATE_TEACHER_PREFERENCES", "FacultySubjectMapping", teacher.getId().toString(),
                "Teacher " + teacher.getUsername() + " updated slot preferences");
        return mappingRepository.findByFacultyId(teacher.getId());
    }

    @Transactional
    public List<FacultySubjectMapping> updateMyPreferences(String username, List<FacultySubjectMapping> updatedMappings) {
        User teacher = getAuthenticatedTeacher(username);
        List<FacultySubjectMapping> existing = mappingRepository.findByFacultyId(teacher.getId());
        Map<Long, FacultySubjectMapping> existingMap = existing.stream().collect(Collectors.toMap(FacultySubjectMapping::getId, m -> m));

        for (FacultySubjectMapping update : updatedMappings) {
            if (update.getId() != null && existingMap.containsKey(update.getId())) {
                FacultySubjectMapping m = existingMap.get(update.getId());
                if (update.getPreferredDay() != null) m.setPreferredDay(update.getPreferredDay());
                if (update.getPreferredPeriodNumber() != null) m.setPreferredPeriodNumber(update.getPreferredPeriodNumber());
                if (update.getPreferenceNote() != null) m.setPreferenceNote(sanitizeNote(update.getPreferenceNote()));
                mappingRepository.save(m);
            }
        }
        auditService.log("UPDATE_TEACHER_PREFERENCES", "FacultySubjectMapping", teacher.getId().toString(),
                "Teacher " + teacher.getUsername() + " updated slot preferences");
        return mappingRepository.findByFacultyId(teacher.getId());
    }

    @Transactional
    public List<FacultySubjectMapping> applyDefaultPreference(String username, String preferredDay, Integer preferredPeriodNumber, String preferenceNote) {
        User teacher = getAuthenticatedTeacher(username);
        List<FacultySubjectMapping> existing = mappingRepository.findByFacultyId(teacher.getId());
        for (FacultySubjectMapping m : existing) {
            if (preferredDay != null && !preferredDay.isBlank()) m.setPreferredDay(preferredDay);
            if (preferredPeriodNumber != null) m.setPreferredPeriodNumber(preferredPeriodNumber);
            if (preferenceNote != null) m.setPreferenceNote(sanitizeNote(preferenceNote));
        }
        mappingRepository.saveAll(existing);
        auditService.log("UPDATE_TEACHER_PREFERENCES", "FacultySubjectMapping", teacher.getId().toString(),
                "Teacher " + teacher.getUsername() + " updated slot preferences");
        return mappingRepository.findByFacultyId(teacher.getId());
    }

    private String sanitizeNote(String note) {
        if (note == null) return null;
        return note.replaceAll("[\\r\\n\\u0000-\\u001F\\u007F<>]", " ").trim();
    }
}
