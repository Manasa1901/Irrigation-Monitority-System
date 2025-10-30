package com.irrigation.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.*;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "fields")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Field {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "Field name is required")
    private String fieldName;

    @NotNull(message = "Area is required")
    @Positive(message = "Area must be positive")
    private Double area; // in hectares

    @NotBlank(message = "Crop type is required")
    private String cropType;

    @NotBlank(message = "Soil type is required")
    private String soilType;

    private String location;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private FieldStatus status = FieldStatus.ACTIVE;

    @Column(nullable = false)
    private LocalDateTime createdAt = LocalDateTime.now();

    private LocalDateTime updatedAt;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @OneToMany(mappedBy = "field", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<IrrigationSchedule> irrigationSchedules = new ArrayList<>();

    @OneToMany(mappedBy = "field", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<WaterLog> waterLogs = new ArrayList<>();

    public enum FieldStatus {
        ACTIVE, INACTIVE, ARCHIVED
    }
}
