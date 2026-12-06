package com.amsa.timetable.repository;

import com.amsa.timetable.entity.TimetableEntry;
import jakarta.persistence.criteria.Predicate;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.List;

@Repository
public interface TimetableEntryRepository extends JpaRepository<TimetableEntry, Long>, JpaSpecificationExecutor<TimetableEntry> {

    List<TimetableEntry> findByBatchSectionId(Long batchId);

    List<TimetableEntry> findByFacultyId(Long facultyId);
    List<TimetableEntry> findByFacultyIdAndDayOfWeek(Long facultyId, String dayOfWeek);

    List<TimetableEntry> findByRoomId(Long roomId);

    List<TimetableEntry> findByLabId(Long labId);

    List<TimetableEntry> findByDayOfWeek(String dayOfWeek);

    List<TimetableEntry> findByDayOfWeekAndPeriodNumber(String dayOfWeek, Integer periodNumber);

    List<TimetableEntry> findByTimetableVersion(Integer timetableVersion);

    default List<TimetableEntry> filterTimetable(
            Long batchId,
            Long facultyId,
            Long roomId,
            Long labId,
            String dayOfWeek
    ) {
        return findAll((root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();
            if (batchId != null) {
                predicates.add(cb.equal(root.get("batchSection").get("id"), batchId));
            }
            if (facultyId != null) {
                predicates.add(cb.equal(root.get("faculty").get("id"), facultyId));
            }
            if (roomId != null) {
                predicates.add(cb.equal(root.get("room").get("id"), roomId));
            }
            if (labId != null) {
                predicates.add(cb.equal(root.get("lab").get("id"), labId));
            }
            if (dayOfWeek != null && !dayOfWeek.trim().isEmpty()) {
                predicates.add(cb.equal(cb.lower(root.get("dayOfWeek")), dayOfWeek.trim().toLowerCase()));
            }
            return cb.and(predicates.toArray(new Predicate[0]));
        });
    }
}
