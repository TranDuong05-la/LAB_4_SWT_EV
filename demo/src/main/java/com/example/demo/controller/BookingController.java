package com.example.demo.controller;
import com.example.demo.model.request.BookingRequest;
import com.example.demo.model.response.BookingResponse;
import com.example.demo.service.BookingService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/bookings")
@SecurityRequirement(name = "api")
@RequiredArgsConstructor
@Tag(name = "Booking", description = "Booking APIs for Frontend")
public class BookingController {

    @Autowired
    private final BookingService bookingService;

    /**
     * CREATE BOOKING - Main endpoint for FE
     * POST /api/bookings
     */
    @PostMapping
    @Operation(summary = "Create a new booking (FE endpoint)")
    public ResponseEntity<BookingResponse> createBooking(@Valid @RequestBody BookingRequest bookingRequest) {
        BookingResponse createdBooking = bookingService.createBooking(bookingRequest);
        return new ResponseEntity<>(createdBooking, HttpStatus.CREATED);
    }

    /**
     * GET ALL BOOKINGS
     * GET /api/bookings
     */
    @GetMapping
    @Operation(summary = "Get all bookings")
    public ResponseEntity<List<BookingResponse>> getAllBookings() {
        List<BookingResponse> bookings = bookingService.getAllBookings();
        return ResponseEntity.ok(bookings);
    }

    /**
     * GET VEHICLE BOOKINGS - For FE calendar
     * GET /api/bookings/vehicle/{vehicleId}
     */
    @GetMapping("/vehicle/{vehicleId}")
    @Operation(summary = "Get all bookings for a vehicle (for calendar)")
    public ResponseEntity<List<BookingResponse>> getVehicleBookings(@PathVariable Long vehicleId) {
        List<BookingResponse> bookings = bookingService.getVehicleBookings(vehicleId);
        return ResponseEntity.ok(bookings);
    }

    /**
     * GET USER BOOKINGS - For booking history
     * GET /api/bookings/user/{userId}
     */
    @GetMapping("/user/{userId}")
    @Operation(summary = "Get all bookings for a user (for booking history)")
    public ResponseEntity<List<BookingResponse>> getUserBookings(@PathVariable Long userId) {
        List<BookingResponse> bookings = bookingService.getUserBookings(userId);
        return ResponseEntity.ok(bookings);
    }

    /**
     * CANCEL/DELETE BOOKING
     * DELETE /api/bookings/{id}/user/{userId}
     */
    @DeleteMapping("/{id}/user/{userId}")
    @Operation(summary = "Cancel a booking")
    public ResponseEntity<Map<String, String>> cancelBooking(
            @PathVariable Long id,
            @PathVariable Long userId) {
        bookingService.cancelBooking(id, userId);

        Map<String, String> response = new HashMap<>();
        response.put("message", "Booking cancelled successfully");
        response.put("bookingId", id.toString());
        response.put("timestamp", LocalDateTime.now().toString());

        return ResponseEntity.ok(response);
    }

    /**
     * HEALTH CHECK
     * GET /api/bookings/health
     */
    @GetMapping("/health")
    @Operation(summary = "Health check")
    public ResponseEntity<Map<String, String>> healthCheck() {
        Map<String, String> response = new HashMap<>();
        response.put("status", "OK");
        response.put("message", "Booking API is running");
        response.put("timestamp", LocalDateTime.now().toString());
        return ResponseEntity.ok(response);
    }
}