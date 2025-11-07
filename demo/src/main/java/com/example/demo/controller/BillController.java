package com.example.demo.controller;

import com.example.demo.entity.Bill;
import com.example.demo.model.request.BillRequest;
import com.example.demo.model.response.BillHistoryResponse;
import com.example.demo.service.BillService;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/bills")
@SecurityRequirement(name = "api")
@RequiredArgsConstructor
@Validated
public class BillController {

    private final BillService billService;

    @PostMapping
    public ResponseEntity<Bill> createBill(@Valid @RequestBody BillRequest billRequest) {
        try {
            Bill newBill = billService.createBill(billRequest);
            return new ResponseEntity<>(newBill, HttpStatus.CREATED);
        } catch (RuntimeException e) {
            System.err.println("Error creating bill: " + e.getMessage());
            if (e.getMessage().contains("Vehicle not found")) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
            } else if (e.getMessage().contains("Unauthorized")) {
                return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
            }
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).build();
        }
    }

    @GetMapping
    public ResponseEntity<List<Bill>> getAllActiveBills() {
        try {
            List<Bill> bills = billService.getAllActiveBills();
            return ResponseEntity.ok(bills);
        } catch (RuntimeException e) {
            System.err.println("Error getting all bills: " + e.getMessage());
            if (e.getMessage().contains("Unauthorized")) {
                return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
            }
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    @GetMapping("/{id}")
    public ResponseEntity<Bill> getBillById(@PathVariable Long id) {
        try {
            return billService.getBillById(id)
                    .map(ResponseEntity::ok)
                    .orElseGet(() -> ResponseEntity.notFound().build());
        } catch (RuntimeException e) {
            System.err.println("Error getting bill by ID: " + e.getMessage());
            if (e.getMessage().contains("Unauthorized")) {
                return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
            }
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    @GetMapping("/vehicle/{vehicleId}")
    public ResponseEntity<List<Bill>> getBillsForVehicle(@PathVariable Long vehicleId) {
        try {
            List<Bill> bills = billService.getBillsForVehicle(vehicleId);
            return ResponseEntity.ok(bills);
        } catch (RuntimeException e) {
            System.err.println("Error getting bills for vehicle: " + e.getMessage());
            if (e.getMessage().contains("Vehicle not found")) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
            } else if (e.getMessage().contains("Unauthorized")) {
                return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
            }
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).build();
        }
    }

    @PutMapping("/{id}")
    public ResponseEntity<Bill> updateBill(@PathVariable Long id, @Valid @RequestBody BillRequest billRequest) {
        try {
            Bill updatedBill = billService.updateBill(id, billRequest);
            return ResponseEntity.ok(updatedBill);
        } catch (RuntimeException e) {
            System.err.println("Error updating bill: " + e.getMessage());
            if (e.getMessage().contains("not found")) {
                return ResponseEntity.notFound().build();
            } else if (e.getMessage().contains("Unauthorized")) {
                return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
            }
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).build();
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> softDeleteBill(@PathVariable Long id) {
        try {
            billService.softDeleteBill(id);
            return ResponseEntity.noContent().build();
        } catch (RuntimeException e) {
            System.err.println("Error deleting bill: " + e.getMessage());
            if (e.getMessage().contains("not found")) {
                return ResponseEntity.notFound().build();
            } else if (e.getMessage().contains("Unauthorized")) {
                return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
            }
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).build();
        }
    }
    @GetMapping("/{billId}/split")
    public ResponseEntity<Map<Long, Double>> getBillSplit(@PathVariable Long billId) {
        Map<Long, Double> result = billService.calculateBillSplit(billId);
        return ResponseEntity.ok(result);
    }

    @GetMapping("/history/{userId}")
    public ResponseEntity<List<BillHistoryResponse>> getBillHistory(@PathVariable Long userId) {
        List<BillHistoryResponse> history = billService.getBillHistoryByUser(userId);
        return ResponseEntity.ok(history);
    }
}