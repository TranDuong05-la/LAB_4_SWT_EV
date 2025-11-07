package com.example.demo.model.request;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.math.BigDecimal;

@Data
public class BillRequest {
    @NotNull(message = "User ID cannot be null")
    private Long userId;

    @NotNull(message = "Vehicle ID cannot be null")
    private Long vehicleId; // The ID of the Bike (Vehicle) associated with the bill

    @NotBlank(message = "Bill type cannot be empty")
    @Size(max = 50, message = "Bill type cannot exceed 50 characters")
    private String type; // e.g., "RENTAL", "FINE", "MAINTENANCE"

    @NotNull(message = "Price cannot be null")
    @DecimalMin(value = "0.0", inclusive = true, message = "Price cannot be negative") // Price can be 0 for some adjustments
    private BigDecimal price;

    @NotBlank(message = "Status cannot be empty")
    @Size(max = 50, message = "Status cannot exceed 50 characters")
    private String status; // e.g., "PENDING", "PAID", "OVERDUE"
}