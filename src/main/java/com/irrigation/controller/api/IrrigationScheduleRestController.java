package com.irrigation.controller.api;

import com.irrigation.dto.ApiResponse;
import com.irrigation.dto.IrrigationScheduleDTO;
import com.irrigation.entity.Field;
import com.irrigation.entity.IrrigationSchedule;
import com.irrigation.service.FieldService;
import com.irrigation.service.IrrigationScheduleService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/api/v1/schedules")
@RequiredArgsConstructor
@CrossOrigin(origins = "*", maxAge = 3600)
public class IrrigationScheduleRestController {

    private final IrrigationScheduleService scheduleService;
    private final FieldService fieldService;

    @GetMapping
    public ResponseEntity<ApiResponse<List<IrrigationScheduleDTO>>> getAllSchedules() {
        try {
            List<IrrigationSchedule> schedules = scheduleService.getSchedulesByDateRange(
                    LocalDateTime.now().minusMonths(1),
                    LocalDateTime.now().plusMonths(1)
            );
            List<IrrigationScheduleDTO> scheduleDTOs = schedules.stream().map(this::convertToDTO).toList();
            return ResponseEntity.ok(ApiResponse.success("Schedules retrieved successfully", scheduleDTOs));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(ApiResponse.error("Failed to retrieve schedules", e.getMessage()));
        }
    }

    @GetMapping("/field/{fieldId}")
    public ResponseEntity<ApiResponse<List<IrrigationScheduleDTO>>> getSchedulesByField(@PathVariable Long fieldId) {
        try {
            Field field = fieldService.getFieldById(fieldId)
                    .orElseThrow(() -> new RuntimeException("Field not found"));
            List<IrrigationSchedule> schedules = scheduleService.getSchedulesByField(field);
            List<IrrigationScheduleDTO> scheduleDTOs = schedules.stream().map(this::convertToDTO).toList();
            return ResponseEntity.ok(ApiResponse.success("Field schedules retrieved successfully", scheduleDTOs));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(ApiResponse.error("Field not found", e.getMessage()));
        }
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<IrrigationScheduleDTO>> getScheduleById(@PathVariable Long id) {
        try {
            IrrigationSchedule schedule = scheduleService.getScheduleById(id)
                    .orElseThrow(() -> new RuntimeException("Schedule not found"));
            return ResponseEntity.ok(ApiResponse.success("Schedule retrieved successfully", convertToDTO(schedule)));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(ApiResponse.error("Schedule not found", e.getMessage()));
        }
    }

    @PostMapping
    public ResponseEntity<ApiResponse<IrrigationScheduleDTO>> createSchedule(
            @Valid @RequestBody IrrigationScheduleDTO scheduleDTO) {
        try {
            Field field = fieldService.getFieldById(scheduleDTO.getFieldId())
                    .orElseThrow(() -> new RuntimeException("Field not found"));
            IrrigationSchedule schedule = new IrrigationSchedule();
            schedule.setField(field);
            schedule.setScheduledDate(scheduleDTO.getScheduledDate());
            schedule.setDurationMinutes(scheduleDTO.getDurationMinutes());
            schedule.setWaterQuantity(scheduleDTO.getWaterQuantity());
            schedule.setNotes(scheduleDTO.getNotes());
            IrrigationSchedule createdSchedule = scheduleService.createSchedule(schedule);
            return ResponseEntity.status(HttpStatus.CREATED)
                    .body(ApiResponse.success("Schedule created successfully", convertToDTO(createdSchedule)));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(ApiResponse.error("Failed to create schedule", e.getMessage()));
        }
    }

    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<IrrigationScheduleDTO>> updateSchedule(
            @PathVariable Long id,
            @Valid @RequestBody IrrigationScheduleDTO scheduleDTO) {
        try {
            IrrigationSchedule schedule = scheduleService.getScheduleById(id)
                    .orElseThrow(() -> new RuntimeException("Schedule not found"));
            schedule.setScheduledDate(scheduleDTO.getScheduledDate());
            schedule.setDurationMinutes(scheduleDTO.getDurationMinutes());
            schedule.setWaterQuantity(scheduleDTO.getWaterQuantity());
            schedule.setNotes(scheduleDTO.getNotes());
            IrrigationSchedule updatedSchedule = scheduleService.updateSchedule(schedule);
            return ResponseEntity.ok(ApiResponse.success("Schedule updated successfully", convertToDTO(updatedSchedule)));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(ApiResponse.error("Failed to update schedule", e.getMessage()));
        }
    }

    @PostMapping("/{id}/complete")
    public ResponseEntity<ApiResponse<IrrigationScheduleDTO>> completeSchedule(@PathVariable Long id) {
        try {
            IrrigationSchedule schedule = scheduleService.completeSchedule(id);
            return ResponseEntity.ok(ApiResponse.success("Schedule completed successfully", convertToDTO(schedule)));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(ApiResponse.error("Failed to complete schedule", e.getMessage()));
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> deleteSchedule(@PathVariable Long id) {
        try {
            scheduleService.deleteSchedule(id);
            return ResponseEntity.ok(ApiResponse.success("Schedule deleted successfully", null));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(ApiResponse.error("Failed to delete schedule", e.getMessage()));
        }
    }

    private IrrigationScheduleDTO convertToDTO(IrrigationSchedule schedule) {
        return IrrigationScheduleDTO.builder()
                .id(schedule.getId())
                .fieldId(schedule.getField().getId())
                .scheduledDate(schedule.getScheduledDate())
                .durationMinutes(schedule.getDurationMinutes())
                .waterQuantity(schedule.getWaterQuantity())
                .status(schedule.getStatus().name())
                .notes(schedule.getNotes())
                .createdAt(schedule.getCreatedAt())
                .completedAt(schedule.getCompletedAt())
                .build();
    }
}
