package com.irrigation.controller.api;

import com.irrigation.dto.ApiResponse;
import com.irrigation.dto.ReportDTO;
import com.irrigation.entity.Field;
import com.irrigation.entity.Report;
import com.irrigation.entity.User;
import com.irrigation.service.FieldService;
import com.irrigation.service.ReportService;
import com.irrigation.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/v1/reports")
@RequiredArgsConstructor
@CrossOrigin(origins = "*", maxAge = 3600)
public class ReportRestController {

    private final ReportService reportService;
    private final FieldService fieldService;
    private final UserService userService;

    @GetMapping
    public ResponseEntity<ApiResponse<List<ReportDTO>>> getAllReports(Authentication authentication) {
        try {
            User user = userService.findByUsername(authentication.getName())
                    .orElseThrow(() -> new RuntimeException("User not found"));
            List<Report> reports = reportService.getReportsByUser(user);
            List<ReportDTO> reportDTOs = reports.stream().map(this::convertToDTO).toList();
            return ResponseEntity.ok(ApiResponse.success("Reports retrieved successfully", reportDTOs));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(ApiResponse.error("Failed to retrieve reports", e.getMessage()));
        }
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<ReportDTO>> getReportById(@PathVariable Long id) {
        try {
            Report report = reportService.getReportById(id)
                    .orElseThrow(() -> new RuntimeException("Report not found"));
            return ResponseEntity.ok(ApiResponse.success("Report retrieved successfully", convertToDTO(report)));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(ApiResponse.error("Report not found", e.getMessage()));
        }
    }

    @PostMapping("/generate")
    public ResponseEntity<ApiResponse<ReportDTO>> generateReport(
            @RequestParam Long fieldId,
            @RequestParam String startDate,
            @RequestParam String endDate,
            @RequestParam String reportType,
            Authentication authentication) {
        try {
            User user = userService.findByUsername(authentication.getName())
                    .orElseThrow(() -> new RuntimeException("User not found"));
            Field field = fieldService.getFieldById(fieldId)
                    .orElseThrow(() -> new RuntimeException("Field not found"));
            
            LocalDate start = LocalDate.parse(startDate);
            LocalDate end = LocalDate.parse(endDate);
            
            Report report = reportService.generateReport(user, field, start, end, reportType);
            return ResponseEntity.status(HttpStatus.CREATED)
                    .body(ApiResponse.success("Report generated successfully", convertToDTO(report)));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(ApiResponse.error("Failed to generate report", e.getMessage()));
        }
    }

    @GetMapping("/type/{reportType}")
    public ResponseEntity<ApiResponse<List<ReportDTO>>> getReportsByType(
            @PathVariable String reportType,
            Authentication authentication) {
        try {
            User user = userService.findByUsername(authentication.getName())
                    .orElseThrow(() -> new RuntimeException("User not found"));
            List<Report> reports = reportService.getReportsByUserAndType(user, reportType);
            List<ReportDTO> reportDTOs = reports.stream().map(this::convertToDTO).toList();
            return ResponseEntity.ok(ApiResponse.success("Reports retrieved successfully", reportDTOs));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(ApiResponse.error("Failed to retrieve reports", e.getMessage()));
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> deleteReport(@PathVariable Long id) {
        try {
            reportService.deleteReport(id);
            return ResponseEntity.ok(ApiResponse.success("Report deleted successfully", null));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(ApiResponse.error("Failed to delete report", e.getMessage()));
        }
    }

    private ReportDTO convertToDTO(Report report) {
        return ReportDTO.builder()
                .id(report.getId())
                .userId(report.getUser().getId())
                .fieldId(report.getField() != null ? report.getField().getId() : null)
                .startDate(report.getStartDate())
                .endDate(report.getEndDate())
                .totalWaterUsed(report.getTotalWaterUsed())
                .averageDailyUsage(report.getAverageDailyUsage())
                .estimatedSavings(report.getEstimatedSavings())
                .reportType(report.getReportType())
                .reportContent(report.getReportContent())
                .createdAt(report.getCreatedAt())
                .build();
    }
}
