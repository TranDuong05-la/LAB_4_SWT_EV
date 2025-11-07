package com.example.demo.model.request;

import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class BookingRequest {

    @NotNull
    @Positive
    private Long vehicleId;

    @NotNull
    @Positive
    private Long userId;

    @NotBlank
    // format: YYYY-MM-DD
    private String date;

    @NotBlank
    @Pattern(regexp = "morning|afternoon|evening", flags = Pattern.Flag.CASE_INSENSITIVE)
    private String timeSlot;

    private String timeLabel;
    private String timeRange;

    @Min(0)
    private Double expectedKm;

    // Optional: group id (if booking associated with a group)
    private Long groupId;
}