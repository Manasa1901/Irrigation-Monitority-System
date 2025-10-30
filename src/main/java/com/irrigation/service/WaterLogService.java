package com.irrigation.service;

import com.irrigation.entity.Field;
import com.irrigation.entity.WaterLog;
import com.irrigation.repository.WaterLogRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
@Transactional
public class WaterLogService {

    private final WaterLogRepository waterLogRepository;

    public WaterLog createWaterLog(WaterLog waterLog) {
        waterLog.setCreatedAt(LocalDateTime.now());
        return waterLogRepository.save(waterLog);
    }

    public Optional<WaterLog> getWaterLogById(Long id) {
        return waterLogRepository.findById(id);
    }

    public List<WaterLog> getWaterLogsByField(Field field) {
        return waterLogRepository.findByField(field);
    }

    public List<WaterLog> getWaterLogsByFieldAndDateRange(Field field, LocalDate startDate, LocalDate endDate) {
        return waterLogRepository.findByFieldAndLogDateBetween(field, startDate, endDate);
    }

    public Double getTotalWaterUsage(Field field, LocalDate startDate, LocalDate endDate) {
        Double total = waterLogRepository.getTotalWaterUsage(field, startDate, endDate);
        return total != null ? total : 0.0;
    }

    public WaterLog updateWaterLog(WaterLog waterLog) {
        waterLog.setUpdatedAt(LocalDateTime.now());
        return waterLogRepository.save(waterLog);
    }

    public WaterLog saveWaterLog(WaterLog waterLog) {
        return waterLogRepository.save(waterLog);
    }

    public void deleteWaterLog(Long id) {
        waterLogRepository.deleteById(id);
    }

    public List<WaterLog> getAllWaterLogs() {
        return waterLogRepository.findAll();
    }
}
