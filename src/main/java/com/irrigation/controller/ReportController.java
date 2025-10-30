package com.irrigation.controller;

import com.irrigation.entity.Field;
import com.irrigation.entity.Report;
import com.irrigation.entity.User;
import com.irrigation.service.FieldService;
import com.irrigation.service.ReportService;
import com.irrigation.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@Controller
@RequestMapping("/reports")
@RequiredArgsConstructor
public class ReportController {

    private final ReportService reportService;
    private final FieldService fieldService;
    private final UserService userService;

    @GetMapping
    public String listReports(Authentication authentication, Model model) {
        User user = userService.findByUsername(authentication.getName())
                .orElseThrow(() -> new RuntimeException("User not found"));
        List<Report> reports = reportService.getReportsByUser(user);
        model.addAttribute("reports", reports);
        return "reports/list";
    }

    @GetMapping("/generate")
    public String generateReportForm(Authentication authentication, Model model) {
        User user = userService.findByUsername(authentication.getName())
                .orElseThrow(() -> new RuntimeException("User not found"));
        List<Field> fields = fieldService.getFieldsByUser(user);
        model.addAttribute("fields", fields);
        return "reports/generate";
    }

    @PostMapping("/generate")
    public String generateReport(@RequestParam Long fieldId,
                                @RequestParam String startDate,
                                @RequestParam String endDate,
                                @RequestParam String reportType,
                                Authentication authentication, Model model) {
        try {
            User user = userService.findByUsername(authentication.getName())
                    .orElseThrow(() -> new RuntimeException("User not found"));
            Field field = fieldService.getFieldById(fieldId)
                    .orElseThrow(() -> new RuntimeException("Field not found"));
            
            LocalDate start = LocalDate.parse(startDate);
            LocalDate end = LocalDate.parse(endDate);
            
            Report report = reportService.generateReport(user, field, start, end, reportType);
            model.addAttribute("successMessage", "Report generated successfully!");
            return "redirect:/reports/" + report.getId();
        } catch (Exception e) {
            model.addAttribute("errorMessage", "Error generating report: " + e.getMessage());
            return "reports/generate";
        }
    }

    @GetMapping("/{id}")
    public String viewReport(@PathVariable Long id, Model model) {
        Report report = reportService.getReportById(id)
                .orElseThrow(() -> new RuntimeException("Report not found"));
        model.addAttribute("report", report);
        return "reports/view";
    }

    @PostMapping("/{id}/delete")
    public String deleteReport(@PathVariable Long id, Model model) {
        try {
            reportService.deleteReport(id);
            model.addAttribute("successMessage", "Report deleted successfully!");
            return "redirect:/reports";
        } catch (Exception e) {
            model.addAttribute("errorMessage", "Error deleting report: " + e.getMessage());
            return "redirect:/reports";
        }
    }
}
