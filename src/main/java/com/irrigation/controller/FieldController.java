package com.irrigation.controller;

import com.irrigation.entity.Field;
import com.irrigation.entity.User;
import com.irrigation.service.FieldService;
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
@RequestMapping("/fields")
@RequiredArgsConstructor
public class FieldController {

    private final FieldService fieldService;
    private final UserService userService;

    @GetMapping
    public String listFields(Authentication authentication, Model model) {
        User user = userService.findByUsername(authentication.getName())
                .orElseThrow(() -> new RuntimeException("User not found"));
        List<Field> fields = fieldService.getFieldsByUser(user);
        model.addAttribute("fields", fields);
        return "fields/list";
    }

    @GetMapping("/new")
    public String newFieldForm(Model model) {
        model.addAttribute("field", new Field());
        return "fields/form";
    }

    @PostMapping
    public String createField(@Valid @ModelAttribute Field field, BindingResult result,
                             Authentication authentication, Model model) {
        if (result.hasErrors()) {
            return "fields/form";
        }

        try {
            User user = userService.findByUsername(authentication.getName())
                    .orElseThrow(() -> new RuntimeException("User not found"));
            fieldService.createField(field, user);
            model.addAttribute("successMessage", "Field created successfully!");
            return "redirect:/fields";
        } catch (Exception e) {
            model.addAttribute("errorMessage", "Error creating field: " + e.getMessage());
            return "fields/form";
        }
    }

    @GetMapping("/{id}")
    public String viewField(@PathVariable Long id, Model model) {
        Field field = fieldService.getFieldById(id)
                .orElseThrow(() -> new RuntimeException("Field not found"));
        model.addAttribute("field", field);
        return "fields/view";
    }

    @GetMapping("/{id}/edit")
    public String editFieldForm(@PathVariable Long id, Model model) {
        Field field = fieldService.getFieldById(id)
                .orElseThrow(() -> new RuntimeException("Field not found"));
        model.addAttribute("field", field);
        return "fields/form";
    }

    @PostMapping("/{id}")
    public String updateField(@PathVariable Long id, @Valid @ModelAttribute Field field,
                             BindingResult result, Model model) {
        if (result.hasErrors()) {
            return "fields/form";
        }

        try {
            Field existingField = fieldService.getFieldById(id)
                    .orElseThrow(() -> new RuntimeException("Field not found"));
            existingField.setFieldName(field.getFieldName());
            existingField.setArea(field.getArea());
            existingField.setCropType(field.getCropType());
            existingField.setSoilType(field.getSoilType());
            existingField.setLocation(field.getLocation());
            fieldService.updateField(existingField);
            model.addAttribute("successMessage", "Field updated successfully!");
            return "redirect:/fields";
        } catch (Exception e) {
            model.addAttribute("errorMessage", "Error updating field: " + e.getMessage());
            return "fields/form";
        }
    }

    @PostMapping("/{id}/delete")
    public String deleteField(@PathVariable Long id, Model model) {
        try {
            fieldService.deleteField(id);
            model.addAttribute("successMessage", "Field deleted successfully!");
            return "redirect:/fields";
        } catch (Exception e) {
            model.addAttribute("errorMessage", "Error deleting field: " + e.getMessage());
            return "redirect:/fields";
        }
    }
}
