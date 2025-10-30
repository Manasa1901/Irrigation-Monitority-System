package com.irrigation.controller;

import com.irrigation.entity.Field;
import com.irrigation.entity.IrrigationSchedule;
import com.irrigation.entity.User;
import com.irrigation.service.FieldService;
import com.irrigation.service.IrrigationScheduleService;
import com.irrigation.service.UserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Controller
@RequestMapping("/schedules")
@RequiredArgsConstructor
public class IrrigationScheduleController {

    private final IrrigationScheduleService scheduleService;
    private final FieldService fieldService;
    private final UserService userService;

    @GetMapping
    public String listSchedules(Authentication authentication, Model model) {
        User user = userService.findByUsername(authentication.getName())
                .orElseThrow(() -> new RuntimeException("User not found"));
        List<Field> fields = fieldService.getFieldsByUser(user);

        List<IrrigationSchedule> allSchedules = fields.stream()
                .flatMap(field -> scheduleService.getSchedulesByField(field).stream())
                .toList();

        model.addAttribute("schedules", allSchedules);
        model.addAttribute("fields", fields);
        return "schedules/list";
    }

    @GetMapping("/field/{fieldId}")
    public String listSchedulesByField(@PathVariable Long fieldId, Model model) {
        Field field = fieldService.getFieldById(fieldId)
                .orElseThrow(() -> new RuntimeException("Field not found"));
        List<IrrigationSchedule> schedules = scheduleService.getSchedulesByField(field);
        model.addAttribute("schedules", schedules);
        model.addAttribute("field", field);
        return "schedules/list";
    }

    @GetMapping("/new")
    public String newScheduleForm(@RequestParam(required = false) Long fieldId, Model model) {
        model.addAttribute("schedule", new IrrigationSchedule());
        if (fieldId != null) {
            Field field = fieldService.getFieldById(fieldId)
                    .orElseThrow(() -> new RuntimeException("Field not found"));
            model.addAttribute("field", field);
        }
        return "schedules/form";
    }

    @PostMapping
    public String createSchedule(@Valid @ModelAttribute IrrigationSchedule schedule,
            BindingResult result, @RequestParam Long fieldId, Model model) {
        if (result.hasErrors()) {
            return "schedules/form";
        }

        try {
            Field field = fieldService.getFieldById(fieldId)
                    .orElseThrow(() -> new RuntimeException("Field not found"));
            schedule.setField(field);
            scheduleService.createSchedule(schedule);
            model.addAttribute("successMessage", "Schedule created successfully!");
            return "redirect:/schedules/field/" + fieldId;
        } catch (Exception e) {
            model.addAttribute("errorMessage", "Error creating schedule: " + e.getMessage());
            return "schedules/form";
        }
    }

    @GetMapping("/{id}")
    public String viewSchedule(@PathVariable Long id, Model model) {
        IrrigationSchedule schedule = scheduleService.getScheduleById(id)
                .orElseThrow(() -> new RuntimeException("Schedule not found"));
        model.addAttribute("schedule", schedule);
        return "schedules/view";
    }

    @PostMapping("/save")
    public String saveSchedule(@ModelAttribute("schedule") IrrigationSchedule schedule,
            Authentication authentication) {

        User user = userService.findByUsername(authentication.getName())
                .orElseThrow(() -> new RuntimeException("User not found"));

        // Get the user's field (assuming one for now)
        Field field = fieldService.getFieldsByUser(user).stream()
                .findFirst()
                .orElseThrow(() -> new RuntimeException("No field found for user"));

        schedule.setField(field);
        scheduleService.saveSchedule(schedule);

        return "redirect:/schedules"; // Redirect back to list page
    }

    @GetMapping("/{id}/edit")
    public String editScheduleForm(@PathVariable Long id, Model model) {
        IrrigationSchedule schedule = scheduleService.getScheduleById(id)
                .orElseThrow(() -> new RuntimeException("Schedule not found"));
        model.addAttribute("schedule", schedule);
        return "schedules/form";
    }

    @PostMapping("/{id}")
    public String updateSchedule(@PathVariable Long id, @Valid @ModelAttribute IrrigationSchedule schedule,
            BindingResult result, Model model) {
        if (result.hasErrors()) {
            return "schedules/form";
        }

        try {
            IrrigationSchedule existingSchedule = scheduleService.getScheduleById(id)
                    .orElseThrow(() -> new RuntimeException("Schedule not found"));
            existingSchedule.setScheduledDate(schedule.getScheduledDate());
            existingSchedule.setDurationMinutes(schedule.getDurationMinutes());
            existingSchedule.setWaterQuantity(schedule.getWaterQuantity());
            existingSchedule.setNotes(schedule.getNotes());
            scheduleService.updateSchedule(existingSchedule);
            model.addAttribute("successMessage", "Schedule updated successfully!");
            return "redirect:/schedules";
        } catch (Exception e) {
            model.addAttribute("errorMessage", "Error updating schedule: " + e.getMessage());
            return "schedules/form";
        }
    }

    @PostMapping("/{id}/complete")
    public String completeSchedule(@PathVariable Long id, Model model) {
        try {
            scheduleService.completeSchedule(id);
            model.addAttribute("successMessage", "Schedule marked as completed!");
            return "redirect:/schedules";
        } catch (Exception e) {
            model.addAttribute("errorMessage", "Error completing schedule: " + e.getMessage());
            return "redirect:/schedules";
        }
    }

    @PostMapping("/{id}/delete")
    public String deleteSchedule(@PathVariable Long id, Model model) {
        try {
            scheduleService.deleteSchedule(id);
            model.addAttribute("successMessage", "Schedule deleted successfully!");
            return "redirect:/schedules";
        } catch (Exception e) {
            model.addAttribute("errorMessage", "Error deleting schedule: " + e.getMessage());
            return "redirect:/schedules";
        }
    }
}
