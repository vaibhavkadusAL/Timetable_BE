package com.amsa.timetable.service;

import com.amsa.timetable.dto.ManualAdjustmentRequest;
import com.amsa.timetable.dto.TimetableGridDto;
import com.amsa.timetable.dto.TimetableSlotDto;
import com.amsa.timetable.entity.*;
import com.amsa.timetable.repository.*;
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

    public TimetableGridDto getGrid(String scopeType, Long scopeId) {
        TimetableGridDto gridDto = new TimetableGridDto();
        gridDto.setScopeType(scopeType.toUpperCase());
        gridDto.setScopeId(scopeId);

        List<PeriodConfig> periods = periodConfigRepository.findAllByOrderByDayOfWeekAscPeriodNumberAsc();
        // Get unique periods by period number for column headers
        Map<Integer, PeriodConfig> distinctPeriodsMap = new LinkedHashMap<>();
        for (PeriodConfig p : periods) {
            distinctPeriodsMap.putIfAbsent(p.getPeriodNumber(), p);
        }
        gridDto.setPeriods(new ArrayList<>(distinctPeriodsMap.values()));

        List<String> days = Arrays.asList("MONDAY", "TUESDAY", "WEDNESDAY", "THURSDAY", "FRIDAY", "SATURDAY");
        gridDto.setDays(days);

        List<TimetableEntry> entries;
        if ("CLASS".equalsIgnoreCase(scopeType)) {
            BatchSection batch = batchSectionRepository.findById(scopeId)
                    .orElseThrow(() -> new RuntimeException("Batch not found: " + scopeId));
            gridDto.setScopeName(batch.getBatchName());
            gridDto.setScopeSubtitle(batch.getCourse() + " | Semester " + batch.getSemester() + " | Section " + batch.getSection());
            entries = timetableEntryRepository.findByBatchSectionId(scopeId);
        } else if ("TEACHER".equalsIgnoreCase(scopeType)) {
            User faculty = userRepository.findById(scopeId)
                    .orElseThrow(() -> new RuntimeException("Faculty not found: " + scopeId));
            gridDto.setScopeName(faculty.getFullName());
            gridDto.setScopeSubtitle(faculty.getDesignation() + " - " + faculty.getDepartment());
            entries = timetableEntryRepository.findByFacultyId(scopeId);
        } else if ("ROOM".equalsIgnoreCase(scopeType)) {
            Room room = roomRepository.findById(scopeId)
                    .orElseThrow(() -> new RuntimeException("Room not found: " + scopeId));
            gridDto.setScopeName("Room " + room.getRoomNumber());
            gridDto.setScopeSubtitle(room.getBuilding() + " (Capacity: " + room.getCapacity() + ")");
            entries = timetableEntryRepository.findByRoomId(scopeId);
        } else if ("LAB".equalsIgnoreCase(scopeType)) {
            Lab lab = labRepository.findById(scopeId)
                    .orElseThrow(() -> new RuntimeException("Lab not found: " + scopeId));
            gridDto.setScopeName(lab.getLabName());
            gridDto.setScopeSubtitle(lab.getBuilding() + " (Capacity: " + lab.getCapacity() + ")");
            entries = timetableEntryRepository.findByLabId(scopeId);
        } else {
            // ALL / MASTER GRID
            gridDto.setScopeName("Master Timetable Matrix");
            gridDto.setScopeSubtitle("All Classes, Rooms, Labs, and Faculty");
            entries = timetableEntryRepository.findAll();
        }

        List<TimetableSlotDto> slotDtos = entries.stream().map(this::mapToDto).collect(Collectors.toList());
        gridDto.setAllSlots(slotDtos);

        // Group by "DAY_PERIODNUMBER"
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
                .orElseThrow(() -> new RuntimeException("Timetable entry not found: " + request.getEntryId()));

        String targetDay = request.getTargetDay().toUpperCase();
        Integer targetPeriod = request.getTargetPeriodNumber();

        // 1. Conflict Validation
        List<TimetableEntry> conflictingEntries = timetableEntryRepository.findByDayOfWeekAndPeriodNumber(targetDay, targetPeriod);

        for (TimetableEntry existing : conflictingEntries) {
            if (existing.getId().equals(entry.getId())) continue;

            // Batch clash check
            if (existing.getBatchSection().getId().equals(entry.getBatchSection().getId())) {
                if (!request.isForceOverride()) {
                    throw new RuntimeException("Conflict: Batch " + entry.getBatchSection().getBatchName() +
                            " already has a session (" + existing.getSubject().getSubjectName() + ") on " + targetDay + " Period " + targetPeriod);
                }
            }

            // Faculty clash check
            if (existing.getFaculty().getId().equals(entry.getFaculty().getId())) {
                if (!request.isForceOverride()) {
                    throw new RuntimeException("Conflict: Faculty " + entry.getFaculty().getFullName() +
                            " is already scheduled for " + existing.getBatchSection().getBatchName() + " on " + targetDay + " Period " + targetPeriod);
                }
            }

            // Room / Lab clash check
            if (entry.getRoom() != null && existing.getRoom() != null && existing.getRoom().getId().equals(entry.getRoom().getId())) {
                if (!request.isForceOverride()) {
                    throw new RuntimeException("Conflict: Room " + entry.getRoom().getRoomNumber() +
                            " is occupied by " + existing.getBatchSection().getBatchName() + " on " + targetDay + " Period " + targetPeriod);
                }
            }
            if (entry.getLab() != null && existing.getLab() != null && existing.getLab().getId().equals(entry.getLab().getId())) {
                if (!request.isForceOverride()) {
                    throw new RuntimeException("Conflict: Lab " + entry.getLab().getLabName() +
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
