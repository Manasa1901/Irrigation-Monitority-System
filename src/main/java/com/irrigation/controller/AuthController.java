package com.irrigation.controller;

import com.irrigation.entity.User;
import com.irrigation.entity.Field;
import com.irrigation.entity.IrrigationSchedule;
import com.irrigation.service.UserService;
import com.irrigation.service.FieldService;
import com.irrigation.service.IrrigationScheduleService;
import com.irrigation.service.WaterLogService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

@Controller
@RequiredArgsConstructor
public class AuthController {

    private final UserService userService;
    private final FieldService fieldService;
    private final IrrigationScheduleService scheduleService;
    private final WaterLogService waterLogService;

    @GetMapping("/")
    public String home() {
        return "index";
    }

    @GetMapping("/login")
    public String loginPage() {
        return "auth/login";
    }

    @GetMapping("/register")
    public String registerPage(Model model) {
        model.addAttribute("user", new User());
        return "auth/register";
    }

    @PostMapping("/register")
    public String registerUser(@Valid @ModelAttribute User user, BindingResult result, Model model) {
        if (result.hasErrors()) {
            return "auth/register";
        }

        try {
            userService.registerUser(user);
            model.addAttribute("successMessage", "Registration successful! Please login.");
            return "redirect:/login";
        } catch (IllegalArgumentException e) {
            model.addAttribute("errorMessage", e.getMessage());
            return "auth/register";
        }
    }

    @GetMapping("/dashboard")
    public String dashboard(Authentication authentication, Model model) {
        User user = userService.findByUsername(authentication.getName())
                .orElseThrow(() -> new RuntimeException("User not found"));

        List<Field> fields = fieldService.getFieldsByUser(user);
        List<IrrigationSchedule> schedules = fields.stream()
                .flatMap(field -> scheduleService.getSchedulesByField(field).stream())
                .collect(Collectors.toList());

        long waterLogsCount = fields.stream()
                .flatMap(field -> waterLogService.getWaterLogsByField(field).stream())
                .count();

        model.addAttribute("user", user);
        model.addAttribute("fieldsCount", fields.size());
        model.addAttribute("schedulesCount", schedules.size());
        model.addAttribute("waterLogsCount", waterLogsCount);
        model.addAttribute("reportsCount", 0); // Placeholder, add later

        return "dashboard/index";
    } // ✅ added missing closing brace here

    @GetMapping("/profile")
    public String profilePage(Authentication authentication, Model model) {
        User user = userService.findByUsername(authentication.getName())
                .orElseThrow(() -> new RuntimeException("User not found"));
        model.addAttribute("user", user);
        return "profile/view";
    }

    @PostMapping("/profile/update")
    public String updateProfile(@Valid @ModelAttribute User user, BindingResult result,
            Authentication authentication, Model model) {
        if (result.hasErrors()) {
            return "profile/view";
        }

        try {
            User existingUser = userService.findByUsername(authentication.getName())
                    .orElseThrow(() -> new RuntimeException("User not found"));
            existingUser.setFullName(user.getFullName());
            existingUser.setPhoneNumber(user.getPhoneNumber());
            existingUser.setAddress(user.getAddress());
            userService.updateUser(existingUser);
            model.addAttribute("successMessage", "Profile updated successfully!");
            return "redirect:/profile";
        } catch (Exception e) {
            model.addAttribute("errorMessage", "Error updating profile: " + e.getMessage());
            return "profile/view";
        }
    }
}
