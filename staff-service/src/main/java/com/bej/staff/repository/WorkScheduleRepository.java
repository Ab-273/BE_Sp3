package com.bej.staff.repository;

import com.bej.staff.entity.WorkSchedule;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface WorkScheduleRepository extends JpaRepository<WorkSchedule, String> {
    Optional<WorkSchedule> findByShiftIdAndWorkDate(Long shiftId, LocalDate workDate);
    List<WorkSchedule> findByWorkDateBetweenOrderByWorkDateAsc(LocalDate start, LocalDate end);
}
