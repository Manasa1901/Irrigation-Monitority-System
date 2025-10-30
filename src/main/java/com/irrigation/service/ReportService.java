package com.irrigation.service;

import com.irrigation.entity.Field;
import com.irrigation.entity.Report;
import com.irrigation.entity.User;
import com.irrigation.entity.WaterLog;
import com.irrigation.repository.ReportRepository;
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
public class ReportService {

    private final ReportRepository reportRepository;
    private final WaterLogRepository waterLogRepository;

    public Report generateReport(User user, Field field, LocalDate startDate, LocalDate endDate, String reportType) {
        List<WaterLog> logs = waterLogRepository.findByFieldAndLogDateBetween(field, startDate, endDate);

        Double totalWaterUsed = logs.stream()
                .mapToDouble(WaterLog::getWaterUsed)
                .sum();

        long daysBetween = java.time.temporal.ChronoUnit.DAYS.between(startDate, endDate) + 1;
        Double averageDailyUsage = daysBetween > 0 ? totalWaterUsed / daysBetween : 0.0;

        Report report = new Report();
        report.setUser(user);
        report.setField(field);
        report.setStartDate(startDate);
        report.setEndDate(endDate);
        report.setTotalWaterUsed(totalWaterUsed);
        report.setAverageDailyUsage(averageDailyUsage);
        report.setReportType(reportType);
        report.setCreatedAt(LocalDateTime.now());

        return reportRepository.save(report);
    }

    public Optional<Report> getReportById(Long id) {
        return reportRepository.findById(id);
    }

    public List<Report> getReportsByUser(User user) {
        return reportRepository.findByUser(user);
    }

    public List<Report> getReportsByUserAndType(User user, String reportType) {
        return reportRepository.findByUserAndReportType(user, reportType);
    }

    public Report updateReport(Report report) {
        report.setUpdatedAt(LocalDateTime.now());
        return reportRepository.save(report);
    }

    public void deleteReport(Long id) {
        reportRepository.deleteById(id);
    }
}
