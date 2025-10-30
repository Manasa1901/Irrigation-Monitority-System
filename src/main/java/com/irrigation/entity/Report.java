package com.irrigation.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "reports")
@Data
@NoArgsConstructor
@AllArgsConstructor

public class Report {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "field_id")
    private Field field;

    private LocalDate startDate;

    private LocalDate endDate;

    private Double totalWaterUsed; // in liters

    private Double averageDailyUsage; // in liters

    private Double estimatedSavings; // in liters

    private String reportType; // DAILY, WEEKLY, MONTHLY, SEASONAL

    @Column(columnDefinition = "LONGTEXT")
    private String reportContent;

    @Column(nullable = false)
    private LocalDateTime createdAt = LocalDateTime.now();

    private LocalDateTime updatedAt;
}
