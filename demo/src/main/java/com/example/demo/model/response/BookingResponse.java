package com.example.demo.model.response;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class BookingResponse {

    private Long id;

    // Date in YYYY-MM-DD format (for FE)
    private String date;

    // Time slot info (for FE)
    private String timeSlot; // morning/afternoon/evening
    private String timeLabel; // Slot 1/Slot 2/Slot 3
    private String timeRange; // 6:00 AM - 11:00 AM

    // Vehicle info (for FE)
    private Long vehicleId;
    private String vehiclePlate;
    private String vehicleBrand;
    private String vehicleModel;

    // User info (for FE)
    private String user; // username
    private Long userId;
    private String userEmail;

    // Additional info
    private Double expectedKm;
    private String status; // REQUESTED/CONFIRMED/CANCELLED/CHECKED_IN/CHECKED_OUT/COMPLETED

    // Slot quota info
    @JsonProperty("usedSlotsThisMonth")
    private Integer usedSlotsThisMonth;

    @JsonProperty("totalSlotsAllowed")
    private Integer totalSlotsAllowed;

    @JsonProperty("remainingSlots")
    private Integer remainingSlots;

    // Timestamps
    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss.SSS'Z'", timezone = "UTC")
    private Instant createdAt;

    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss.SSS'Z'", timezone = "UTC")
    private Instant startTime;

    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss.SSS'Z'", timezone = "UTC")
    private Instant endTime;

    private Long groupId;

    @JsonProperty("isDeleted")
    private Boolean isDeleted;
}