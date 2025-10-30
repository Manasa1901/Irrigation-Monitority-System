package com.irrigation.repository;

import com.irrigation.entity.Field;
import com.irrigation.entity.WaterLog;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

@Repository
public interface WaterLogRepository extends JpaRepository<WaterLog, Long> {
    List<WaterLog> findByField(Field field);
    List<WaterLog> findByFieldAndLogDateBetween(Field field, LocalDate startDate, LocalDate endDate);
    
    @Query("SELECT SUM(w.waterUsed) FROM WaterLog w WHERE w.field = ?1 AND w.logDate BETWEEN ?2 AND ?3")
    Double getTotalWaterUsage(Field field, LocalDate startDate, LocalDate endDate);
}
