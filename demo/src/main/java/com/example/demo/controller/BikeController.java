package com.example.demo.controller;
import com.example.demo.model.request.BikeRequest;
import com.example.demo.model.response.BikeResponse;
import com.example.demo.service.BikeService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/bikes")
@RequiredArgsConstructor
@Tag(name = "Bike", description = "Vehicle (Bike) management APIs")
public class BikeController {

    @Autowired
    private final BikeService bikeService;

    /**
     * CREATE BIKE
     * POST /api/bikes
     */
    @PostMapping
    @Operation(summary = "Create a new vehicle")
    public ResponseEntity<BikeResponse> createBike(@Valid @RequestBody BikeRequest request) {
        BikeResponse response = bikeService.createBike(request);
        return new ResponseEntity<>(response, HttpStatus.CREATED);
    }

    /**
     * UPDATE BIKE
     * PUT /api/bikes/{id}
     */
    @PutMapping("/{id}")
    @Operation(summary = "Update a vehicle")
    public ResponseEntity<BikeResponse> updateBike(
            @PathVariable Long id,
            @Valid @RequestBody BikeRequest request) {
        BikeResponse response = bikeService.updateBike(id, request);
        return ResponseEntity.ok(response);
    }

    /**
     * UPDATE VEHICLE CONDITION
     * PUT /api/bikes/{id}/condition
     */
    @PutMapping("/{id}/condition")
    @Operation(summary = "Update vehicle condition (tires, lights, brakes, etc.)")
    public ResponseEntity<BikeResponse> updateVehicleCondition(
            @PathVariable Long id,
            @RequestBody BikeRequest request) {
        BikeResponse response = bikeService.updateVehicleCondition(id, request);
        return ResponseEntity.ok(response);
    }

    /**
     * DELETE BIKE
     * DELETE /api/bikes/{id}
     */
    @DeleteMapping("/{id}")
    @Operation(summary = "Delete a vehicle")
    public ResponseEntity<Map<String, String>> deleteBike(@PathVariable Long id) {
        bikeService.deleteBike(id);

        Map<String, String> response = new HashMap<>();
        response.put("message", "Vehicle deleted successfully");
        response.put("bikeId", id.toString());

        return ResponseEntity.ok(response);
    }

    /**
     * GET BIKE BY ID
     * GET /api/bikes/{id}
     */
    @GetMapping("/{id}")
    @Operation(summary = "Get vehicle by ID")
    public ResponseEntity<BikeResponse> getBikeById(@PathVariable Long id) {
        BikeResponse response = bikeService.getBikeById(id);
        return ResponseEntity.ok(response);
    }

    /**
     * GET ALL BIKES
     * GET /api/bikes
     */
    @GetMapping
    @Operation(summary = "Get all vehicles")
    public ResponseEntity<List<BikeResponse>> getAllBikes() {
        List<BikeResponse> response = bikeService.getAllBikes();
        return ResponseEntity.ok(response);
    }

    /**
     * GET BIKES BY USER ID
     * GET /api/bikes/user/{userId}
     */
    @GetMapping("/user/{userId}")
    @Operation(summary = "Get vehicles by user ID (through groups)")
    public ResponseEntity<List<BikeResponse>> getBikesByUserId(@PathVariable Long userId) {
        List<BikeResponse> response = bikeService.getBikesByUserId(userId);
        return ResponseEntity.ok(response);
    }

    /**
     * SEARCH BIKES BY LICENSE PLATE
     * GET /api/bikes/search?plate={plate}
     */
    @GetMapping("/search")
    @Operation(summary = "Search vehicles by license plate")
    public ResponseEntity<List<BikeResponse>> searchByLicensePlate(
            @RequestParam String plate) {
        List<BikeResponse> response = bikeService.searchByLicensePlate(plate);
        return ResponseEntity.ok(response);
    }
}