package com.amsa.timetable.repository;

import com.amsa.timetable.entity.AcademicYear;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface AcademicYearRepository extends JpaRepository<AcademicYear, Long> {
    Optional<AcademicYear> findByYearCode(String yearCode);
    Optional<AcademicYear> findByIsCurrentTrue();
    boolean existsByYearCode(String yearCode);
}
