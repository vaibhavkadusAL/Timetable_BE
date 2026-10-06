package com.amsa.timetable.repository;

import com.amsa.timetable.entity.Subject;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface SubjectRepository extends JpaRepository<Subject, Long> {
    Optional<Subject> findBySubjectCodeIgnoreCase(String subjectCode);
    Optional<Subject> findBySubjectNameIgnoreCase(String subjectName);
    List<Subject> findByCourseAndSemester(String course, Integer semester);
}
