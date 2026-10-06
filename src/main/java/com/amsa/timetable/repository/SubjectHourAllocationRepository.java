package com.amsa.timetable.repository;

import com.amsa.timetable.entity.SubjectHourAllocation;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface SubjectHourAllocationRepository extends JpaRepository<SubjectHourAllocation, Long> {
    List<SubjectHourAllocation> findByBatchSectionId(Long batchId);
    Optional<SubjectHourAllocation> findBySubjectIdAndBatchSectionId(Long subjectId, Long batchId);
}
