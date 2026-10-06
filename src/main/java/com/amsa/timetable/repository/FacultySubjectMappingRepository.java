package com.amsa.timetable.repository;

import com.amsa.timetable.entity.FacultySubjectMapping;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface FacultySubjectMappingRepository extends JpaRepository<FacultySubjectMapping, Long> {
    List<FacultySubjectMapping> findByFacultyId(Long facultyId);
    List<FacultySubjectMapping> findByBatchSectionId(Long batchId);
    List<FacultySubjectMapping> findBySubjectId(Long subjectId);
    List<FacultySubjectMapping> findBySubjectIdAndBatchSectionId(Long subjectId, Long batchId);
}
