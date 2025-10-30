package com.irrigation.service;

import com.irrigation.entity.Field;
import com.irrigation.entity.IrrigationSchedule;
import com.irrigation.repository.IrrigationScheduleRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
@Transactional
public class IrrigationScheduleService {

    private final IrrigationScheduleRepository scheduleRepository;

    public IrrigationSchedule createSchedule(IrrigationSchedule schedule) {
        schedule.setCreatedAt(LocalDateTime.now());
        return scheduleRepository.save(schedule);
    }

    public Optional<IrrigationSchedule> getScheduleById(Long id) {
        return scheduleRepository.findById(id);
    }

    public List<IrrigationSchedule> getSchedulesByField(Field field) {
        return scheduleRepository.findByField(field);
    }

    public List<IrrigationSchedule> getPendingSchedulesByField(Field field) {
        return scheduleRepository.findByFieldAndStatus(field, IrrigationSchedule.ScheduleStatus.PENDING);
    }

    public List<IrrigationSchedule> getSchedulesByDateRange(LocalDateTime startDate, LocalDateTime endDate) {
        return scheduleRepository.findByScheduledDateBetween(startDate, endDate);
    }

    public IrrigationSchedule updateSchedule(IrrigationSchedule schedule) {
        schedule.setUpdatedAt(LocalDateTime.now());
        return scheduleRepository.save(schedule);
    }

    public IrrigationSchedule completeSchedule(Long scheduleId) {
        Optional<IrrigationSchedule> schedule = scheduleRepository.findById(scheduleId);
        if (schedule.isPresent()) {
            IrrigationSchedule s = schedule.get();
            s.setStatus(IrrigationSchedule.ScheduleStatus.COMPLETED);
            s.setCompletedAt(LocalDateTime.now());
            s.setUpdatedAt(LocalDateTime.now());
            return scheduleRepository.save(s);
        }
        return null;
    }

    public IrrigationSchedule saveSchedule(IrrigationSchedule schedule) {
        return scheduleRepository.save(schedule);
    }

    public void deleteSchedule(Long id) {
        scheduleRepository.deleteById(id);
    }
}
