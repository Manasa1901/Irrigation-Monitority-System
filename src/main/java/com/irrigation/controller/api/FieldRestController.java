package com.irrigation.controller.api;

import com.irrigation.dto.ApiResponse;
import com.irrigation.dto.FieldDTO;
import com.irrigation.entity.Field;
import com.irrigation.entity.User;
import com.irrigation.service.FieldService;
import com.irrigation.service.UserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/fields")
@RequiredArgsConstructor
@CrossOrigin(origins = "*", maxAge = 3600)
public class FieldRestController {

    private final FieldService fieldService;
    private final UserService userService;

    @GetMapping
    public ResponseEntity<ApiResponse<List<FieldDTO>>> getAllFields(Authentication authentication) {
        try {
            User user = userService.findByUsername(authentication.getName())
                    .orElseThrow(() -> new RuntimeException("User not found"));
            List<Field> fields = fieldService.getFieldsByUser(user);
            List<FieldDTO> fieldDTOs = fields.stream().map(this::convertToDTO).toList();
            return ResponseEntity.ok(ApiResponse.success("Fields retrieved successfully", fieldDTOs));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(ApiResponse.error("Failed to retrieve fields", e.getMessage()));
        }
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<FieldDTO>> getFieldById(@PathVariable Long id) {
        try {
            Field field = fieldService.getFieldById(id)
                    .orElseThrow(() -> new RuntimeException("Field not found"));
            return ResponseEntity.ok(ApiResponse.success("Field retrieved successfully", convertToDTO(field)));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(ApiResponse.error("Field not found", e.getMessage()));
        }
    }

    @PostMapping
    public ResponseEntity<ApiResponse<FieldDTO>> createField(
            @Valid @RequestBody FieldDTO fieldDTO,
            Authentication authentication) {
        try {
            User user = userService.findByUsername(authentication.getName())
                    .orElseThrow(() -> new RuntimeException("User not found"));
            Field field = new Field();
            field.setFieldName(fieldDTO.getFieldName());
            field.setArea(fieldDTO.getArea());
            field.setCropType(fieldDTO.getCropType());
            field.setSoilType(fieldDTO.getSoilType());
            field.setLocation(fieldDTO.getLocation());
            Field createdField = fieldService.createField(field, user);
            return ResponseEntity.status(HttpStatus.CREATED)
                    .body(ApiResponse.success("Field created successfully", convertToDTO(createdField)));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(ApiResponse.error("Failed to create field", e.getMessage()));
        }
    }

    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<FieldDTO>> updateField(
            @PathVariable Long id,
            @Valid @RequestBody FieldDTO fieldDTO) {
        try {
            Field field = fieldService.getFieldById(id)
                    .orElseThrow(() -> new RuntimeException("Field not found"));
            field.setFieldName(fieldDTO.getFieldName());
            field.setArea(fieldDTO.getArea());
            field.setCropType(fieldDTO.getCropType());
            field.setSoilType(fieldDTO.getSoilType());
            field.setLocation(fieldDTO.getLocation());
            Field updatedField = fieldService.updateField(field);
            return ResponseEntity.ok(ApiResponse.success("Field updated successfully", convertToDTO(updatedField)));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(ApiResponse.error("Failed to update field", e.getMessage()));
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> deleteField(@PathVariable Long id) {
        try {
            fieldService.deleteField(id);
            return ResponseEntity.ok(ApiResponse.success("Field deleted successfully", null));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(ApiResponse.error("Failed to delete field", e.getMessage()));
        }
    }

    private FieldDTO convertToDTO(Field field) {
        return FieldDTO.builder()
                .id(field.getId())
                .fieldName(field.getFieldName())
                .area(field.getArea())
                .cropType(field.getCropType())
                .soilType(field.getSoilType())
                .location(field.getLocation())
                .status(field.getStatus().name())
                .userId(field.getUser().getId())
                .createdAt(field.getCreatedAt())
                .updatedAt(field.getUpdatedAt())
                .build();
    }
}
