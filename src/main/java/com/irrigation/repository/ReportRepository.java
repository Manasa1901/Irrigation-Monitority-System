package com.irrigation.repository;

import com.irrigation.entity.Report;
import com.irrigation.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ReportRepository extends JpaRepository<Report, Long> {
    List<Report> findByUser(User user);
    List<Report> findByUserAndReportType(User user, String reportType);
}
