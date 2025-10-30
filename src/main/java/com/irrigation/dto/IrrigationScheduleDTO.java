package com.irrigation.dto;

import lombok.*;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class IrrigationScheduleDTO {
    private Long id;
    private Long fieldId;
    private LocalDateTime scheduledDate;
    private Integer durationMinutes;
    private Double waterQuantity;
    private String status;
    private String notes;
    private LocalDateTime createdAt;
    private LocalDateTime completedAt;
}
