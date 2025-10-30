package com.irrigation.dto;

import lombok.*;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ReportDTO {
    private Long id;
    private Long userId;
    private Long fieldId;
    private LocalDate startDate;
    private LocalDate endDate;
    private Double totalWaterUsed;
    private Double averageDailyUsage;
    private Double estimatedSavings;
    private String reportType;
    private String reportContent;
    private LocalDateTime createdAt;
}
