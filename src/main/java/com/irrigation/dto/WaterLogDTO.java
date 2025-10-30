package com.irrigation.dto;

import lombok.*;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class WaterLogDTO {
    private Long id;
    private Long fieldId;
    private LocalDate logDate;
    private Double waterUsed;
    private String logType;
    private String notes;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
