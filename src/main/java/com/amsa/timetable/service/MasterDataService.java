package com.amsa.timetable.service;

import com.amsa.timetable.entity.*;
import com.amsa.timetable.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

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
    public Room getRoomById(Long id) { return roomRepository.findById(id).orElseThrow(() -> new RuntimeException("Room not found: " + id)); }
    public Room createRoom(Room room) {
        Room saved = roomRepository.save(room);
        auditService.log("CREATE_ROOM", "Room", saved.getId().toString(), "Created room: " + saved.getRoomNumber());
        return saved;
    }
    public Room updateRoom(Long id, Room room) {
        Room existing = getRoomById(id);
        existing.setRoomNumber(room.getRoomNumber());
        existing.setBuilding(room.getBuilding());
        existing.setFloor(room.getFloor());
        existing.setCapacity(room.getCapacity());
        existing.setRoomType(room.getRoomType());
        existing.setActive(room.isActive());
        Room saved = roomRepository.save(existing);
        auditService.log("UPDATE_ROOM", "Room", saved.getId().toString(), "Updated room: " + saved.getRoomNumber());
        return saved;
    }
    public void deleteRoom(Long id) {
        Room r = getRoomById(id);
        roomRepository.delete(r);
        auditService.log("DELETE_ROOM", "Room", id.toString(), "Deleted room: " + r.getRoomNumber());
    }

    // --- Labs ---
    public List<Lab> getAllLabs() { return labRepository.findAll(); }
    public Lab getLabById(Long id) { return labRepository.findById(id).orElseThrow(() -> new RuntimeException("Lab not found: " + id)); }
    public Lab createLab(Lab lab) {
        Lab saved = labRepository.save(lab);
        auditService.log("CREATE_LAB", "Lab", saved.getId().toString(), "Created lab: " + saved.getLabName());
        return saved;
    }
    public Lab updateLab(Long id, Lab lab) {
        Lab existing = getLabById(id);
        existing.setLabName(lab.getLabName());
        existing.setBuilding(lab.getBuilding());
        existing.setFloor(lab.getFloor());
        existing.setCapacity(lab.getCapacity());
        existing.setLabType(lab.getLabType());
        existing.setActive(lab.isActive());
        Lab saved = labRepository.save(existing);
        auditService.log("UPDATE_LAB", "Lab", saved.getId().toString(), "Updated lab: " + saved.getLabName());
        return saved;
    }
    public void deleteLab(Long id) {
        Lab l = getLabById(id);
        labRepository.delete(l);
        auditService.log("DELETE_LAB", "Lab", id.toString(), "Deleted lab: " + l.getLabName());
    }

    // --- Batches ---
    public List<BatchSection> getAllBatches() { return batchSectionRepository.findAll(); }
    public BatchSection getBatchById(Long id) { return batchSectionRepository.findById(id).orElseThrow(() -> new RuntimeException("Batch not found: " + id)); }
    public BatchSection createBatch(BatchSection batch) {
        BatchSection saved = batchSectionRepository.save(batch);
        auditService.log("CREATE_BATCH", "BatchSection", saved.getId().toString(), "Created batch: " + saved.getBatchName());
        return saved;
    }
    public BatchSection updateBatch(Long id, BatchSection batch) {
        BatchSection existing = getBatchById(id);
        existing.setCourse(batch.getCourse());
        existing.setSemester(batch.getSemester());
        existing.setSection(batch.getSection());
        existing.setBatchName(batch.getBatchName());
        existing.setStudentCount(batch.getStudentCount());
        existing.setMinWeeklyHours(batch.getMinWeeklyHours());
        existing.setMaxWeeklyHours(batch.getMaxWeeklyHours());
        existing.setDefaultRoom(batch.getDefaultRoom());
        BatchSection saved = batchSectionRepository.save(existing);
        auditService.log("UPDATE_BATCH", "BatchSection", saved.getId().toString(), "Updated batch: " + saved.getBatchName());
        return saved;
    }
    public void deleteBatch(Long id) {
        BatchSection b = getBatchById(id);
        batchSectionRepository.delete(b);
        auditService.log("DELETE_BATCH", "BatchSection", id.toString(), "Deleted batch: " + b.getBatchName());
    }

    // --- Subjects ---
    public List<Subject> getAllSubjects() { return subjectRepository.findAll(); }
    public Subject getSubjectById(Long id) { return subjectRepository.findById(id).orElseThrow(() -> new RuntimeException("Subject not found: " + id)); }
    public Subject createSubject(Subject subject) {
        Subject saved = subjectRepository.save(subject);
        auditService.log("CREATE_SUBJECT", "Subject", saved.getId().toString(), "Created subject: " + saved.getSubjectCode());
        return saved;
    }
    public Subject updateSubject(Long id, Subject subject) {
        Subject existing = getSubjectById(id);
        existing.setSubjectCode(subject.getSubjectCode());
        existing.setSubjectName(subject.getSubjectName());
        existing.setCourse(subject.getCourse());
        existing.setSemester(subject.getSemester());
        existing.setDepartment(subject.getDepartment());
        existing.setPracticalSupported(subject.isPracticalSupported());
        Subject saved = subjectRepository.save(existing);
        auditService.log("UPDATE_SUBJECT", "Subject", saved.getId().toString(), "Updated subject: " + saved.getSubjectCode());
        return saved;
    }
    public void deleteSubject(Long id) {
        Subject s = getSubjectById(id);
        subjectRepository.delete(s);
        auditService.log("DELETE_SUBJECT", "Subject", id.toString(), "Deleted subject: " + s.getSubjectCode());
    }

    // --- Period Configs ---
    public List<PeriodConfig> getAllPeriodConfigs() { return periodConfigRepository.findAllByOrderByDayOfWeekAscPeriodNumberAsc(); }
    public PeriodConfig createPeriodConfig(PeriodConfig config) {
        PeriodConfig saved = periodConfigRepository.save(config);
        auditService.log("CREATE_PERIOD_CONFIG", "PeriodConfig", saved.getId().toString(), "Configured period " + saved.getPeriodNumber() + " on " + saved.getDayOfWeek());
        return saved;
    }
    public List<PeriodConfig> saveAllPeriodConfigs(List<PeriodConfig> configs) {
        periodConfigRepository.deleteAll();
        List<PeriodConfig> saved = periodConfigRepository.saveAll(configs);
        auditService.log("BULK_SAVE_PERIODS", "PeriodConfig", null, "Updated entire period structure (" + saved.size() + " slots)");
        return saved;
    }

    // --- Subject-Hour Allocations ---
    public List<SubjectHourAllocation> getAllAllocations() { return allocationRepository.findAll(); }
    public List<SubjectHourAllocation> getAllocationsByBatch(Long batchId) { return allocationRepository.findByBatchSectionId(batchId); }
    public SubjectHourAllocation createOrUpdateAllocation(SubjectHourAllocation allocation) {
        SubjectHourAllocation saved = allocationRepository.save(allocation);
        auditService.log("SAVE_ALLOCATION", "SubjectHourAllocation", saved.getId().toString(),
                "Set hours for Subject " + saved.getSubject().getSubjectCode() + " in " + saved.getBatchSection().getBatchName() + " (L:" + saved.getRequiredWeeklyLectureHours() + ", P:" + saved.getRequiredWeeklyPracticalHours() + ")");
        return saved;
    }
    public void deleteAllocation(Long id) {
        allocationRepository.deleteById(id);
        auditService.log("DELETE_ALLOCATION", "SubjectHourAllocation", id.toString(), "Deleted hour allocation");
    }
}
