package com.example.demo.model.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class BikeRequest {

    @NotBlank(message = "License plate is required")
    @Pattern(regexp = "^[A-Z0-9-]+$", message = "License plate can only contain uppercase letters, numbers, and hyphens")
    @Size(max = 10, message = "License plate cannot exceed 10 characters")
    private String plate; // Tương ứng với licenseState trong entity

    @NotBlank(message = "Brand is required")
    @Size(min = 2, message = "Brand name must be at least 2 characters long")
    private String brand;

    @NotBlank(message = "Model is required")
    @Pattern(regexp = "^[a-zA-Z\\s]+$", message = "Model can only contain letters and spaces")
    @Size(max = 50, message = "Model cannot exceed 50 characters")
    private String model;

    private String color;

    private Double price;

    @NotBlank(message = "Status is required")
    @Pattern(regexp = "Active|Pending|Cancelled", message = "Invalid status")
    private String status;

    // Vehicle condition fields
    private Boolean tiresStatus;
    private Boolean lightsStatus;
    private Boolean brakesStatus;
    private Boolean engineStatus;
    private Boolean bodyStatus;
    private Boolean batteryStatus;
}