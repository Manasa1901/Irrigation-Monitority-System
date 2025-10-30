package com.irrigation.repository;

import com.irrigation.entity.Field;
import com.irrigation.entity.IrrigationSchedule;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface IrrigationScheduleRepository extends JpaRepository<IrrigationSchedule, Long> {
    List<IrrigationSchedule> findByField(Field field);
    List<IrrigationSchedule> findByFieldAndStatus(Field field, IrrigationSchedule.ScheduleStatus status);
    List<IrrigationSchedule> findByScheduledDateBetween(LocalDateTime startDate, LocalDateTime endDate);
}
