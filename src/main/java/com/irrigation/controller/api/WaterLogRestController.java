package com.irrigation.controller.api;

import com.irrigation.dto.ApiResponse;
import com.irrigation.dto.WaterLogDTO;
import com.irrigation.entity.Field;
import com.irrigation.entity.WaterLog;
import com.irrigation.service.FieldService;
import com.irrigation.service.WaterLogService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/water-logs")
@RequiredArgsConstructor
@CrossOrigin(origins = "*", maxAge = 3600)
public class WaterLogRestController {

    private final WaterLogService waterLogService;
    private final FieldService fieldService;

    @GetMapping
    public ResponseEntity<ApiResponse<List<WaterLogDTO>>> getAllWaterLogs() {
        try {
            List<WaterLog> logs = waterLogService.getAllWaterLogs();
            List<WaterLogDTO> logDTOs = logs.stream().map(this::convertToDTO).toList();
            return ResponseEntity.ok(ApiResponse.success("Water logs retrieved successfully", logDTOs));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(ApiResponse.error("Failed to retrieve water logs", e.getMessage()));
        }
    }

    @GetMapping("/field/{fieldId}")
    public ResponseEntity<ApiResponse<List<WaterLogDTO>>> getWaterLogsByField(@PathVariable Long fieldId) {
        try {
            Field field = fieldService.getFieldById(fieldId)
                    .orElseThrow(() -> new RuntimeException("Field not found"));
            List<WaterLog> logs = waterLogService.getWaterLogsByField(field);
            List<WaterLogDTO> logDTOs = logs.stream().map(this::convertToDTO).toList();
            return ResponseEntity.ok(ApiResponse.success("Field water logs retrieved successfully", logDTOs));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(ApiResponse.error("Field not found", e.getMessage()));
        }
    }

    @GetMapping("/field/{fieldId}/range")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getWaterLogsByDateRange(
            @PathVariable Long fieldId,
            @RequestParam String startDate,
            @RequestParam String endDate) {
        try {
            Field field = fieldService.getFieldById(fieldId)
                    .orElseThrow(() -> new RuntimeException("Field not found"));
            LocalDate start = LocalDate.parse(startDate);
            LocalDate end = LocalDate.parse(endDate);
            List<WaterLog> logs = waterLogService.getWaterLogsByFieldAndDateRange(field, start, end);
            Double totalUsage = waterLogService.getTotalWaterUsage(field, start, end);
            
            Map<String, Object> response = Map.of(
                    "logs", logs.stream().map(this::convertToDTO).toList(),
                    "totalUsage", totalUsage,
                    "startDate", startDate,
                    "endDate", endDate
            );
            return ResponseEntity.ok(ApiResponse.success("Water logs retrieved successfully", response));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(ApiResponse.error("Failed to retrieve water logs", e.getMessage()));
        }
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<WaterLogDTO>> getWaterLogById(@PathVariable Long id) {
        try {
            WaterLog log = waterLogService.getWaterLogById(id)
                    .orElseThrow(() -> new RuntimeException("Water log not found"));
            return ResponseEntity.ok(ApiResponse.success("Water log retrieved successfully", convertToDTO(log)));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(ApiResponse.error("Water log not found", e.getMessage()));
        }
    }

    @PostMapping
    public ResponseEntity<ApiResponse<WaterLogDTO>> createWaterLog(
            @Valid @RequestBody WaterLogDTO logDTO) {
        try {
            Field field = fieldService.getFieldById(logDTO.getFieldId())
                    .orElseThrow(() -> new RuntimeException("Field not found"));
            WaterLog log = new WaterLog();
            log.setField(field);
            log.setLogDate(logDTO.getLogDate());
            log.setWaterUsed(logDTO.getWaterUsed());
            log.setLogType(WaterLog.LogType.valueOf(logDTO.getLogType()));
            log.setNotes(logDTO.getNotes());
            WaterLog createdLog = waterLogService.createWaterLog(log);
            return ResponseEntity.status(HttpStatus.CREATED)
                    .body(ApiResponse.success("Water log created successfully", convertToDTO(createdLog)));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(ApiResponse.error("Failed to create water log", e.getMessage()));
        }
    }

    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<WaterLogDTO>> updateWaterLog(
            @PathVariable Long id,
            @Valid @RequestBody WaterLogDTO logDTO) {
        try {
            WaterLog log = waterLogService.getWaterLogById(id)
                    .orElseThrow(() -> new RuntimeException("Water log not found"));
            log.setLogDate(logDTO.getLogDate());
            log.setWaterUsed(logDTO.getWaterUsed());
            log.setLogType(WaterLog.LogType.valueOf(logDTO.getLogType()));
            log.setNotes(logDTO.getNotes());
            WaterLog updatedLog = waterLogService.updateWaterLog(log);
            return ResponseEntity.ok(ApiResponse.success("Water log updated successfully", convertToDTO(updatedLog)));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(ApiResponse.error("Failed to update water log", e.getMessage()));
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> deleteWaterLog(@PathVariable Long id) {
        try {
            waterLogService.deleteWaterLog(id);
            return ResponseEntity.ok(ApiResponse.success("Water log deleted successfully", null));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(ApiResponse.error("Failed to delete water log", e.getMessage()));
        }
    }

    private WaterLogDTO convertToDTO(WaterLog log) {
        return WaterLogDTO.builder()
                .id(log.getId())
                .fieldId(log.getField().getId())
                .logDate(log.getLogDate())
                .waterUsed(log.getWaterUsed())
                .logType(log.getLogType().name())
                .notes(log.getNotes())
                .createdAt(log.getCreatedAt())
                .updatedAt(log.getUpdatedAt())
                .build();
    }
}
