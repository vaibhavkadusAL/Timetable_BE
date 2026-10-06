package com.amsa.timetable.repository;

import com.amsa.timetable.entity.PeriodConfig;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface PeriodConfigRepository extends JpaRepository<PeriodConfig, Long> {
    List<PeriodConfig> findAllByOrderByDayOfWeekAscPeriodNumberAsc();
    List<PeriodConfig> findByDayOfWeekOrderByPeriodNumberAsc(String dayOfWeek);
    List<PeriodConfig> findByIsBreakFalse();
}
