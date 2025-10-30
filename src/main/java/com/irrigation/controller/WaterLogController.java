package com.irrigation.controller;

import com.irrigation.entity.Field;
import com.irrigation.entity.User;
import com.irrigation.entity.WaterLog;
import com.irrigation.service.FieldService;
import com.irrigation.service.UserService;
import com.irrigation.service.WaterLogService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@Controller
@RequestMapping("/water-logs")
@RequiredArgsConstructor
public class WaterLogController {

    private final WaterLogService waterLogService;
    private final FieldService fieldService;
    private final UserService userService;

    @GetMapping
    public String listWaterLogs(Authentication authentication, Model model) {
        User user = userService.findByUsername(authentication.getName())
                .orElseThrow(() -> new RuntimeException("User not found"));
        List<Field> fields = fieldService.getFieldsByUser(user);

        List<WaterLog> allLogs = fields.stream()
                .flatMap(field -> waterLogService.getWaterLogsByField(field).stream())
                .toList();

        model.addAttribute("waterLogs", allLogs);
        model.addAttribute("fields", fields);
        return "water-logs/list";
    }

    @GetMapping("/field/{fieldId}")
    public String listWaterLogsByField(@PathVariable Long fieldId, Model model) {
        Field field = fieldService.getFieldById(fieldId)
                .orElseThrow(() -> new RuntimeException("Field not found"));
        List<WaterLog> logs = waterLogService.getWaterLogsByField(field);
        Double totalUsage = logs.stream()
                .mapToDouble(WaterLog::getWaterUsed)
                .sum();

        model.addAttribute("waterLogs", logs);
        model.addAttribute("field", field);
        model.addAttribute("totalUsage", totalUsage);
        return "water-logs/list";
    }

    @GetMapping("/new")
    public String newWaterLogForm(@RequestParam(required = false) Long fieldId, Model model) {
        model.addAttribute("waterLog", new WaterLog());
        if (fieldId != null) {
            Field field = fieldService.getFieldById(fieldId)
                    .orElseThrow(() -> new RuntimeException("Field not found"));
            model.addAttribute("field", field);
        }
        return "water-logs/form";
    }

    @PostMapping
    public String createWaterLog(@Valid @ModelAttribute WaterLog waterLog,
            BindingResult result, @RequestParam Long fieldId, Model model) {
        if (result.hasErrors()) {
            return "water-logs/form";
        }

        try {
            Field field = fieldService.getFieldById(fieldId)
                    .orElseThrow(() -> new RuntimeException("Field not found"));
            waterLog.setField(field);
            waterLogService.createWaterLog(waterLog);
            model.addAttribute("successMessage", "Water log created successfully!");
            return "redirect:/water-logs/field/" + fieldId;
        } catch (Exception e) {
            model.addAttribute("errorMessage", "Error creating water log: " + e.getMessage());
            return "water-logs/form";
        }
    }

    @GetMapping("/{id}")
    public String viewWaterLog(@PathVariable Long id, Model model) {
        WaterLog waterLog = waterLogService.getWaterLogById(id)
                .orElseThrow(() -> new RuntimeException("Water log not found"));
        model.addAttribute("waterLog", waterLog);
        return "water-logs/view";
    }

    @GetMapping("/{id}/edit")
    public String editWaterLogForm(@PathVariable Long id, Model model) {
        WaterLog waterLog = waterLogService.getWaterLogById(id)
                .orElseThrow(() -> new RuntimeException("Water log not found"));
        model.addAttribute("waterLog", waterLog);
        return "water-logs/form";
    }

    @PostMapping("/{id}")
    public String updateWaterLog(@PathVariable Long id, @Valid @ModelAttribute WaterLog waterLog,
            BindingResult result, Model model) {
        if (result.hasErrors()) {
            return "water-logs/form";
        }

        try {
            WaterLog existingLog = waterLogService.getWaterLogById(id)
                    .orElseThrow(() -> new RuntimeException("Water log not found"));
            existingLog.setLogDate(waterLog.getLogDate());
            existingLog.setWaterUsed(waterLog.getWaterUsed());
            existingLog.setLogType(waterLog.getLogType());
            existingLog.setNotes(waterLog.getNotes());
            waterLogService.updateWaterLog(existingLog);
            model.addAttribute("successMessage", "Water log updated successfully!");
            return "redirect:/water-logs";
        } catch (Exception e) {
            model.addAttribute("errorMessage", "Error updating water log: " + e.getMessage());
            return "water-logs/form";
        }
    }

    @PostMapping("/{id}/delete")
    public String deleteWaterLog(@PathVariable Long id, Model model) {
        try {
            waterLogService.deleteWaterLog(id);
            model.addAttribute("successMessage", "Water log deleted successfully!");
            return "redirect:/water-logs";
        } catch (Exception e) {
            model.addAttribute("errorMessage", "Error deleting water log: " + e.getMessage());
            return "redirect:/water-logs";
        }
    }

    @GetMapping("/report")
    public String waterUsageReport(@RequestParam(required = false) Long fieldId,
            @RequestParam(required = false) String startDate,
            @RequestParam(required = false) String endDate,
            Authentication authentication, Model model) {
        User user = userService.findByUsername(authentication.getName())
                .orElseThrow(() -> new RuntimeException("User not found"));
        List<Field> fields = fieldService.getFieldsByUser(user);
        model.addAttribute("fields", fields);

        if (fieldId != null && startDate != null && endDate != null) {
            Field field = fieldService.getFieldById(fieldId)
                    .orElseThrow(() -> new RuntimeException("Field not found"));
            LocalDate start = LocalDate.parse(startDate);
            LocalDate end = LocalDate.parse(endDate);

            List<WaterLog> logs = waterLogService.getWaterLogsByFieldAndDateRange(field, start, end);
            Double totalUsage = waterLogService.getTotalWaterUsage(field, start, end);

            model.addAttribute("selectedField", field);
            model.addAttribute("waterLogs", logs);
            model.addAttribute("totalUsage", totalUsage);
            model.addAttribute("startDate", startDate);
            model.addAttribute("endDate", endDate);
        }

        return "water-logs/report";
    }
}
