package com.example.demo.model.request;

import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class BookingUpdateRequest {

    @Pattern(regexp = "REQUESTED|CONFIRMED|CHECKED_IN|CHECKED_OUT|COMPLETED|CANCELLED", flags = Pattern.Flag.CASE_INSENSITIVE)
    private String status;

    @Min(0)
    private Double expectedKm;
}