package com.amsa.timetable.repository;

import com.amsa.timetable.entity.BatchSection;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface BatchSectionRepository extends JpaRepository<BatchSection, Long> {
    Optional<BatchSection> findByBatchNameIgnoreCase(String batchName);
    List<BatchSection> findByCourseAndSemester(String course, Integer semester);
}
