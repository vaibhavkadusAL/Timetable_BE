package com.amsa.timetable.service;

import com.amsa.timetable.dto.ManualAdjustmentRequest;
import com.amsa.timetable.dto.TimetableGridDto;
import com.amsa.timetable.dto.TimetableSlotDto;
import com.amsa.timetable.entity.*;
import com.amsa.timetable.repository.*;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.stream.Collectors;

@Service
@Transactional(readOnly = true)
public class TimetableQueryService {

    private final TimetableEntryRepository timetableEntryRepository;
    private final BatchSectionRepository batchSectionRepository;
    private final UserRepository userRepository;
    private final RoomRepository roomRepository;
    private final LabRepository labRepository;
    private final PeriodConfigRepository periodConfigRepository;
    private final AuditService auditService;

    public TimetableQueryService(
            TimetableEntryRepository timetableEntryRepository,
            BatchSectionRepository batchSectionRepository,
            UserRepository userRepository,
            RoomRepository roomRepository,
            LabRepository labRepository,
            PeriodConfigRepository periodConfigRepository,
            AuditService auditService) {
        this.timetableEntryRepository = timetableEntryRepository;
        this.batchSectionRepository = batchSectionRepository;
        this.userRepository = userRepository;
        this.roomRepository = roomRepository;
        this.labRepository = labRepository;
        this.periodConfigRepository = periodConfigRepository;
        this.auditService = auditService;
    }

    public List<TimetableSlotDto> getAllSlots() {
        return timetableEntryRepository.findAll().stream()
                .map(this::mapToDto)
                .collect(Collectors.toList());
    }

    public List<TimetableSlotDto> filterSlots(Long batchId, Long facultyId, Long roomId, Long labId, String dayOfWeek) {
        return timetableEntryRepository.filterTimetable(batchId, facultyId, roomId, labId, dayOfWeek).stream()
                .map(this::mapToDto)
                .collect(Collectors.toList());
    }

    public List<TimetableSlotDto> filterSlotsForPrincipal(Long batchId, Long facultyId, Long roomId, Long labId, String dayOfWeek, String username, boolean isTeacherOnly) {
        if (isTeacherOnly) {
            User teacher = userRepository.findByUsername(username)
                    .orElseThrow(() -> new AccessDeniedException("Authenticated faculty profile not found."));
            if (facultyId != null && !facultyId.equals(teacher.getId())) {
                throw new AccessDeniedException("Faculty users cannot filter another faculty member's timetable slots.");
            }
            if (batchId == null && roomId == null && labId == null && facultyId == null) {
                facultyId = teacher.getId();
            }
        }
        return filterSlots(batchId, facultyId, roomId, labId, dayOfWeek);
    }

    public TimetableGridDto getGrid(String scopeType, Long scopeId) {
        return getGridForPrincipal(scopeType, scopeId, null, false);
    }

    public TimetableGridDto getGridForPrincipal(String scopeType, Long scopeId, String username, boolean isTeacherOnly) {
        String normalizedScope = scopeType != null ? scopeType.trim().toUpperCase() : "ALL";
        if (isTeacherOnly) {
            User teacher = userRepository.findByUsername(username)
                    .orElseThrow(() -> new AccessDeniedException("Authenticated faculty profile not found."));
            if ("ALL".equals(normalizedScope)) {
                throw new AccessDeniedException("Master timetable grid is restricted to HOD / Admin users.");
            }
            if ("TEACHER".equals(normalizedScope)) {
                if (scopeId != null && !scopeId.equals(teacher.getId())) {
                    throw new AccessDeniedException("You may only view your own faculty timetable grid.");
                }
                scopeId = teacher.getId();
            }
        }
        Long resolvedScopeId = scopeId != null ? scopeId : 1L;

        TimetableGridDto gridDto = new TimetableGridDto();
        gridDto.setScopeType(normalizedScope);
        gridDto.setScopeId(resolvedScopeId);

        List<PeriodConfig> periods = periodConfigRepository.findAllByOrderByDayOfWeekAscPeriodNumberAsc();
        Map<Integer, PeriodConfig> distinctPeriodsMap = new LinkedHashMap<>();
        for (PeriodConfig p : periods) {
            distinctPeriodsMap.putIfAbsent(p.getPeriodNumber(), p);
        }
        gridDto.setPeriods(new ArrayList<>(distinctPeriodsMap.values()));

        List<String> days = Arrays.asList("MONDAY", "TUESDAY", "WEDNESDAY", "THURSDAY", "FRIDAY", "SATURDAY");
        gridDto.setDays(days);

        List<TimetableEntry> entries;
        if ("CLASS".equalsIgnoreCase(normalizedScope)) {
            BatchSection batch = batchSectionRepository.findById(resolvedScopeId)
                    .orElseThrow(() -> new IllegalArgumentException("Batch not found: " + resolvedScopeId));
            gridDto.setScopeName(batch.getBatchName());
            gridDto.setScopeSubtitle(batch.getCourse() + " | Semester " + batch.getSemester() + " | Section " + batch.getSection());
            entries = timetableEntryRepository.findByBatchSectionId(resolvedScopeId);
        } else if ("TEACHER".equalsIgnoreCase(normalizedScope)) {
            User faculty = userRepository.findById(resolvedScopeId)
                    .orElseThrow(() -> new IllegalArgumentException("Faculty not found: " + resolvedScopeId));
            gridDto.setScopeName(faculty.getFullName());
            gridDto.setScopeSubtitle(faculty.getDesignation() + " - " + faculty.getDepartment());
            entries = timetableEntryRepository.findByFacultyId(resolvedScopeId);
        } else if ("ROOM".equalsIgnoreCase(normalizedScope)) {
            Room room = roomRepository.findById(resolvedScopeId)
                    .orElseThrow(() -> new IllegalArgumentException("Room not found: " + resolvedScopeId));
            gridDto.setScopeName("Room " + room.getRoomNumber());
            gridDto.setScopeSubtitle(room.getBuilding() + " (Capacity: " + room.getCapacity() + ")");
            entries = timetableEntryRepository.findByRoomId(resolvedScopeId);
        } else if ("LAB".equalsIgnoreCase(normalizedScope)) {
            Lab lab = labRepository.findById(resolvedScopeId)
                    .orElseThrow(() -> new IllegalArgumentException("Lab not found: " + resolvedScopeId));
            gridDto.setScopeName(lab.getLabName());
            gridDto.setScopeSubtitle(lab.getBuilding() + " (Capacity: " + lab.getCapacity() + ")");
            entries = timetableEntryRepository.findByLabId(resolvedScopeId);
        } else if ("ALL".equalsIgnoreCase(normalizedScope)) {
            gridDto.setScopeName("Master Timetable Matrix");
            gridDto.setScopeSubtitle("All Classes, Rooms, Labs, and Faculty");
            entries = timetableEntryRepository.findAll();
        } else {
            throw new IllegalArgumentException("Unsupported timetable scopeType: " + normalizedScope);
        }

        List<TimetableSlotDto> slotDtos = entries.stream().map(this::mapToDto).collect(Collectors.toList());
        gridDto.setAllSlots(slotDtos);

        Map<String, List<TimetableSlotDto>> cellMap = new HashMap<>();
        for (TimetableSlotDto slot : slotDtos) {
            String key = slot.getDayOfWeek().toUpperCase() + "_" + slot.getPeriodNumber();
            cellMap.computeIfAbsent(key, k -> new ArrayList<>()).add(slot);
        }
        gridDto.setGrid(cellMap);

        return gridDto;
    }

    @Transactional
    public TimetableSlotDto adjustSlot(ManualAdjustmentRequest request) {
        TimetableEntry entry = timetableEntryRepository.findById(request.getEntryId())
                .orElseThrow(() -> new IllegalArgumentException("Timetable entry not found: " + request.getEntryId()));

        String targetDay = request.getTargetDay().toUpperCase();
        Integer targetPeriod = request.getTargetPeriodNumber();

        // 1. Conflict Validation
        List<TimetableEntry> conflictingEntries = timetableEntryRepository.findByDayOfWeekAndPeriodNumber(targetDay, targetPeriod);

        for (TimetableEntry existing : conflictingEntries) {
            if (existing.getId().equals(entry.getId())) continue;

            if (existing.getBatchSection().getId().equals(entry.getBatchSection().getId())) {
                if (!request.isForceOverride()) {
                    throw new IllegalArgumentException("Conflict: Batch " + entry.getBatchSection().getBatchName() +
                            " already has a session (" + existing.getSubject().getSubjectName() + ") on " + targetDay + " Period " + targetPeriod);
                }
            }

            if (existing.getFaculty().getId().equals(entry.getFaculty().getId())) {
                if (!request.isForceOverride()) {
                    throw new IllegalArgumentException("Conflict: Faculty " + entry.getFaculty().getFullName() +
                            " is already scheduled for " + existing.getBatchSection().getBatchName() + " on " + targetDay + " Period " + targetPeriod);
                }
            }

            if (entry.getRoom() != null && existing.getRoom() != null && existing.getRoom().getId().equals(entry.getRoom().getId())) {
                if (!request.isForceOverride()) {
                    throw new IllegalArgumentException("Conflict: Room " + entry.getRoom().getRoomNumber() +
                            " is occupied by " + existing.getBatchSection().getBatchName() + " on " + targetDay + " Period " + targetPeriod);
                }
            }
            if (entry.getLab() != null && existing.getLab() != null && existing.getLab().getId().equals(entry.getLab().getId())) {
                if (!request.isForceOverride()) {
                    throw new IllegalArgumentException("Conflict: Lab " + entry.getLab().getLabName() +
                            " is occupied by " + existing.getBatchSection().getBatchName() + " on " + targetDay + " Period " + targetPeriod);
                }
            }
        }

        // Apply update
        entry.setDayOfWeek(targetDay);
        entry.setPeriodNumber(targetPeriod);
        if (request.getTargetRoomId() != null) {
            Room r = roomRepository.findById(request.getTargetRoomId()).orElse(null);
            if (r != null) entry.setRoom(r);
        }
        if (request.getTargetLabId() != null) {
            Lab l = labRepository.findById(request.getTargetLabId()).orElse(null);
            if (l != null) entry.setLab(l);
        }
        entry.setLocked(true); // lock user adjusted slot

        TimetableEntry saved = timetableEntryRepository.save(entry);
        auditService.log("MANUAL_SLOT_ADJUST", "TimetableEntry", saved.getId().toString(),
                "Manually moved session for " + saved.getSubject().getSubjectName() + " to " + targetDay + " Period " + targetPeriod);

        return mapToDto(saved);
    }

    @Transactional
    public void resetAll() {
        timetableEntryRepository.deleteAll();
        auditService.log("RESET_TIMETABLE", "Timetable", null, "Cleared all active timetable entries");
    }

    public TimetableSlotDto mapToDto(TimetableEntry entry) {
        TimetableSlotDto dto = new TimetableSlotDto();
        dto.setId(entry.getId());
        dto.setDayOfWeek(entry.getDayOfWeek());
        dto.setPeriodNumber(entry.getPeriodNumber());
        dto.setStartTime(entry.getStartTime());
        dto.setEndTime(entry.getEndTime());
        dto.setDurationHours(entry.getDurationHours());

        if (entry.getBatchSection() != null) {
            dto.setBatchId(entry.getBatchSection().getId());
            dto.setBatchName(entry.getBatchSection().getBatchName());
            dto.setCourse(entry.getBatchSection().getCourse());
            dto.setSemester(entry.getBatchSection().getSemester());
            dto.setSection(entry.getBatchSection().getSection());
        }

        if (entry.getSubject() != null) {
            dto.setSubjectId(entry.getSubject().getId());
            dto.setSubjectCode(entry.getSubject().getSubjectCode());
            dto.setSubjectName(entry.getSubject().getSubjectName());
        }

        if (entry.getFaculty() != null) {
            dto.setFacultyId(entry.getFaculty().getId());
            dto.setFacultyName(entry.getFaculty().getFullName());
            dto.setFacultyDesignation(entry.getFaculty().getDesignation());
        }

        if (entry.getRoom() != null) {
            dto.setRoomId(entry.getRoom().getId());
            dto.setRoomNumber(entry.getRoom().getRoomNumber());
            dto.setRoomBuilding(entry.getRoom().getBuilding());
        }

        if (entry.getLab() != null) {
            dto.setLabId(entry.getLab().getId());
            dto.setLabName(entry.getLab().getLabName());
            dto.setLabBuilding(entry.getLab().getBuilding());
        }

        dto.setSessionType(entry.getSessionType());
        dto.setLocked(entry.isLocked());
        dto.setTimetableVersion(entry.getTimetableVersion());

        return dto;
    }
}
