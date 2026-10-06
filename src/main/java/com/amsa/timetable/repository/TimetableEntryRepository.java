package com.amsa.timetable.repository;

import com.amsa.timetable.entity.TimetableEntry;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface TimetableEntryRepository extends JpaRepository<TimetableEntry, Long> {

    List<TimetableEntry> findByBatchSectionId(Long batchId);

    List<TimetableEntry> findByFacultyId(Long facultyId);
    List<TimetableEntry> findByFacultyIdAndDayOfWeek(Long facultyId, String dayOfWeek);

    List<TimetableEntry> findByRoomId(Long roomId);

    List<TimetableEntry> findByLabId(Long labId);

    List<TimetableEntry> findByDayOfWeek(String dayOfWeek);

    List<TimetableEntry> findByDayOfWeekAndPeriodNumber(String dayOfWeek, Integer periodNumber);

    List<TimetableEntry> findByTimetableVersion(Integer timetableVersion);

    @Query("SELECT t FROM TimetableEntry t WHERE " +
           "(:batchId IS NULL OR t.batchSection.id = :batchId) AND " +
           "(:facultyId IS NULL OR t.faculty.id = :facultyId) AND " +
           "(:roomId IS NULL OR t.room.id = :roomId) AND " +
           "(:labId IS NULL OR t.lab.id = :labId) AND " +
           "(:dayOfWeek IS NULL OR LOWER(t.dayOfWeek) = LOWER(:dayOfWeek))")
    List<TimetableEntry> filterTimetable(
            @Param("batchId") Long batchId,
            @Param("facultyId") Long facultyId,
            @Param("roomId") Long roomId,
            @Param("labId") Long labId,
            @Param("dayOfWeek") String dayOfWeek
    );
}
