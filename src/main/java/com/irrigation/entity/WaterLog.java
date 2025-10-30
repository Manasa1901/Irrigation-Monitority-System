package com.irrigation.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.*;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "water_logs")
@Data
@NoArgsConstructor
@AllArgsConstructor

public class WaterLog {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotNull(message = "Field is required")
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "field_id", nullable = false)
    private Field field;

    @NotNull(message = "Log date is required")
    private LocalDate logDate;

    @NotNull(message = "Water quantity is required")
    @Positive(message = "Water quantity must be positive")
    private Double waterUsed; // in liters

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private LogType logType = LogType.MANUAL;

    private String notes;

    @Column(nullable = false)
    private LocalDateTime createdAt = LocalDateTime.now();

    private LocalDateTime updatedAt;

    public enum LogType {
        MANUAL, AUTOMATED, SCHEDULED
    }
}
