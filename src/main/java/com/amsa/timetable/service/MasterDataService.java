package com.amsa.timetable.service;

import com.amsa.timetable.dto.*;
import com.amsa.timetable.entity.*;
import com.amsa.timetable.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@Transactional
public class MasterDataService {

    private final RoomRepository roomRepository;
    private final LabRepository labRepository;
    private final BatchSectionRepository batchSectionRepository;
    private final SubjectRepository subjectRepository;
    private final PeriodConfigRepository periodConfigRepository;
    private final SubjectHourAllocationRepository allocationRepository;
    private final AuditService auditService;

    public MasterDataService(RoomRepository roomRepository, LabRepository labRepository,
                             BatchSectionRepository batchSectionRepository, SubjectRepository subjectRepository,
                             PeriodConfigRepository periodConfigRepository, SubjectHourAllocationRepository allocationRepository,
                             AuditService auditService) {
        this.roomRepository = roomRepository;
        this.labRepository = labRepository;
        this.batchSectionRepository = batchSectionRepository;
        this.subjectRepository = subjectRepository;
        this.periodConfigRepository = periodConfigRepository;
        this.allocationRepository = allocationRepository;
        this.auditService = auditService;
    }

    // --- Rooms ---
    public List<Room> getAllRooms() { return roomRepository.findAll(); }
    public Room getRoomById(Long id) { return roomRepository.findById(id).orElseThrow(() -> new IllegalArgumentException("Room not found: " + id)); }
    public Room createRoom(RoomRequest request) {
        Room room = new Room();
        applyRoomRequest(room, request);
        Room saved = roomRepository.save(room);
        auditService.log("CREATE_ROOM", "Room", saved.getId().toString(), "Created room: " + saved.getRoomNumber());
        return saved;
    }
    public Room updateRoom(Long id, RoomRequest request) {
        Room existing = getRoomById(id);
        applyRoomRequest(existing, request);
        Room saved = roomRepository.save(existing);
        auditService.log("UPDATE_ROOM", "Room", saved.getId().toString(), "Updated room: " + saved.getRoomNumber());
        return saved;
    }
    public void deleteRoom(Long id) {
        Room r = getRoomById(id);
        roomRepository.delete(r);
        auditService.log("DELETE_ROOM", "Room", id.toString(), "Deleted room: " + r.getRoomNumber());
    }

    private void applyRoomRequest(Room target, RoomRequest request) {
        target.setRoomNumber(request.getRoomNumber());
        target.setBuilding(request.getBuilding());
        target.setFloor(request.getFloor() != null ? request.getFloor() : 1);
        target.setCapacity(request.getCapacity() != null ? request.getCapacity() : 60);
        target.setRoomType(request.getRoomType() != null && !request.getRoomType().isBlank() ? request.getRoomType().trim() : "CLASSROOM");
        target.setActive(request.isActive());
    }

    // --- Labs ---
    public List<Lab> getAllLabs() { return labRepository.findAll(); }
    public Lab getLabById(Long id) { return labRepository.findById(id).orElseThrow(() -> new IllegalArgumentException("Lab not found: " + id)); }
    public Lab createLab(LabRequest request) {
        Lab lab = new Lab();
        applyLabRequest(lab, request);
        Lab saved = labRepository.save(lab);
        auditService.log("CREATE_LAB", "Lab", saved.getId().toString(), "Created lab: " + saved.getLabName());
        return saved;
    }
    public Lab updateLab(Long id, LabRequest request) {
        Lab existing = getLabById(id);
        applyLabRequest(existing, request);
        Lab saved = labRepository.save(existing);
        auditService.log("UPDATE_LAB", "Lab", saved.getId().toString(), "Updated lab: " + saved.getLabName());
        return saved;
    }
    public void deleteLab(Long id) {
        Lab l = getLabById(id);
        labRepository.delete(l);
        auditService.log("DELETE_LAB", "Lab", id.toString(), "Deleted lab: " + l.getLabName());
    }

    private void applyLabRequest(Lab target, LabRequest request) {
        target.setLabName(request.getLabName());
        target.setBuilding(request.getBuilding());
        target.setFloor(request.getFloor() != null ? request.getFloor() : 1);
        target.setCapacity(request.getCapacity() != null ? request.getCapacity() : 50);
        target.setLabType(request.getLabType() != null && !request.getLabType().isBlank() ? request.getLabType().trim() : "COMPUTER_LAB");
        target.setActive(request.isActive());
    }

    // --- Batches ---
    public List<BatchSection> getAllBatches() { return batchSectionRepository.findAll(); }
    public BatchSection getBatchById(Long id) { return batchSectionRepository.findById(id).orElseThrow(() -> new IllegalArgumentException("Batch not found: " + id)); }
    public BatchSection createBatch(BatchSectionRequest request) {
        BatchSection batch = new BatchSection();
        applyBatchRequest(batch, request);
        BatchSection saved = batchSectionRepository.save(batch);
        auditService.log("CREATE_BATCH", "BatchSection", saved.getId().toString(), "Created batch: " + saved.getBatchName());
        return saved;
    }
    public BatchSection updateBatch(Long id, BatchSectionRequest request) {
        BatchSection existing = getBatchById(id);
        applyBatchRequest(existing, request);
        BatchSection saved = batchSectionRepository.save(existing);
        auditService.log("UPDATE_BATCH", "BatchSection", saved.getId().toString(), "Updated batch: " + saved.getBatchName());
        return saved;
    }
    public void deleteBatch(Long id) {
        BatchSection b = getBatchById(id);
        batchSectionRepository.delete(b);
        auditService.log("DELETE_BATCH", "BatchSection", id.toString(), "Deleted batch: " + b.getBatchName());
    }

    private void applyBatchRequest(BatchSection target, BatchSectionRequest request) {
        target.setCourse(request.getCourse());
        target.setSemester(request.getSemester());
        target.setSection(request.getSection());
        target.setBatchName(request.getBatchName());
        target.setStudentCount(request.getStudentCount() != null ? request.getStudentCount() : 45);
        target.setMinWeeklyHours(request.getMinWeeklyHours() != null ? request.getMinWeeklyHours() : 20);
        target.setMaxWeeklyHours(request.getMaxWeeklyHours() != null ? request.getMaxWeeklyHours() : 35);
        if (request.getDepartment() != null && !request.getDepartment().isBlank()) {
            target.setDepartment(request.getDepartment());
        }
        if (request.getDefaultRoom() != null && request.getDefaultRoom().getId() != null) {
            target.setDefaultRoom(getRoomById(request.getDefaultRoom().getId()));
        } else if (request.getDefaultRoom() == null) {
            target.setDefaultRoom(null);
        }
    }

    // --- Subjects ---
    public List<Subject> getAllSubjects() { return subjectRepository.findAll(); }
    public Subject getSubjectById(Long id) { return subjectRepository.findById(id).orElseThrow(() -> new IllegalArgumentException("Subject not found: " + id)); }
    public Subject createSubject(SubjectRequest request) {
        Subject subject = new Subject();
        applySubjectRequest(subject, request);
        Subject saved = subjectRepository.save(subject);
        auditService.log("CREATE_SUBJECT", "Subject", saved.getId().toString(), "Created subject: " + saved.getSubjectCode());
        return saved;
    }
    public Subject updateSubject(Long id, SubjectRequest request) {
        Subject existing = getSubjectById(id);
        applySubjectRequest(existing, request);
        Subject saved = subjectRepository.save(existing);
        auditService.log("UPDATE_SUBJECT", "Subject", saved.getId().toString(), "Updated subject: " + saved.getSubjectCode());
        return saved;
    }
    public void deleteSubject(Long id) {
        Subject s = getSubjectById(id);
        subjectRepository.delete(s);
        auditService.log("DELETE_SUBJECT", "Subject", id.toString(), "Deleted subject: " + s.getSubjectCode());
    }

    private void applySubjectRequest(Subject target, SubjectRequest request) {
        target.setSubjectCode(request.getSubjectCode());
        target.setSubjectName(request.getSubjectName());
        target.setCourse(request.getCourse());
        target.setSemester(request.getSemester());
        target.setDepartment(request.getDepartment());
        target.setPracticalSupported(request.isPracticalSupported());
    }

    // --- Period Configs ---
    public List<PeriodConfig> getAllPeriodConfigs() { return periodConfigRepository.findAllByOrderByDayOfWeekAscPeriodNumberAsc(); }
    public PeriodConfig createPeriodConfig(PeriodConfigRequest request) {
        PeriodConfig config = toPeriodConfig(request);
        PeriodConfig saved = periodConfigRepository.save(config);
        auditService.log("CREATE_PERIOD_CONFIG", "PeriodConfig", saved.getId().toString(), "Configured period " + saved.getPeriodNumber() + " on " + saved.getDayOfWeek());
        return saved;
    }
    public List<PeriodConfig> saveAllPeriodConfigs(List<PeriodConfigRequest> configs) {
        if (configs == null || configs.isEmpty() || configs.size() > 100) {
            throw new IllegalArgumentException("Period configuration list must contain between 1 and 100 entries.");
        }
        periodConfigRepository.deleteAll();
        List<PeriodConfig> entities = configs.stream().map(this::toPeriodConfig).collect(Collectors.toList());
        List<PeriodConfig> saved = periodConfigRepository.saveAll(entities);
        auditService.log("BULK_SAVE_PERIODS", "PeriodConfig", null, "Updated entire period structure (" + saved.size() + " slots)");
        return saved;
    }

    private PeriodConfig toPeriodConfig(PeriodConfigRequest request) {
        return new PeriodConfig(
                request.getDayOfWeek(),
                request.getPeriodNumber(),
                request.getStartTime(),
                request.getEndTime(),
                request.getDurationHours() != null ? request.getDurationHours() : 1,
                request.getSlotType() != null && !request.getSlotType().isBlank() ? request.getSlotType() : "LECTURE",
                request.isBreak()
        );
    }

    // --- Subject-Hour Allocations ---
    public List<SubjectHourAllocation> getAllAllocations() { return allocationRepository.findAll(); }
    public List<SubjectHourAllocation> getAllocationsByBatch(Long batchId) { return allocationRepository.findByBatchSectionId(batchId); }
    public SubjectHourAllocation createOrUpdateAllocation(AllocationRequest request) {
        Subject subject = getSubjectById(request.getSubject().getId());
        BatchSection batch = getBatchById(request.getBatchSection().getId());

        SubjectHourAllocation allocation = allocationRepository
                .findBySubjectIdAndBatchSectionId(subject.getId(), batch.getId())
                .orElse(new SubjectHourAllocation());
        allocation.setSubject(subject);
        allocation.setBatchSection(batch);
        allocation.setRequiredWeeklyLectureHours(request.getRequiredWeeklyLectureHours() != null ? request.getRequiredWeeklyLectureHours() : 0);
        allocation.setRequiredWeeklyPracticalHours(request.getRequiredWeeklyPracticalHours() != null ? request.getRequiredWeeklyPracticalHours() : 0);

        SubjectHourAllocation saved = allocationRepository.save(allocation);
        auditService.log("SAVE_ALLOCATION", "SubjectHourAllocation", saved.getId().toString(),
                "Set hours for Subject " + saved.getSubject().getSubjectCode() + " in " + saved.getBatchSection().getBatchName() + " (L:" + saved.getRequiredWeeklyLectureHours() + ", P:" + saved.getRequiredWeeklyPracticalHours() + ")");
        return saved;
    }
    public void deleteAllocation(Long id) {
        if (!allocationRepository.existsById(id)) {
            throw new IllegalArgumentException("Allocation not found: " + id);
        }
        allocationRepository.deleteById(id);
        auditService.log("DELETE_ALLOCATION", "SubjectHourAllocation", id.toString(), "Deleted hour allocation");
    }
}
