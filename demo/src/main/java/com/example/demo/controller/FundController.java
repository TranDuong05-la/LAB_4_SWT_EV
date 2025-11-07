package com.example.demo.controller;

//import com.example.demo.dto.FundRequest;
import com.example.demo.entity.Fund;
import com.example.demo.model.request.FundRequest;
import com.example.demo.service.FundService;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/funds")
@SecurityRequirement(name = "api")
@RequiredArgsConstructor
@Validated
public class FundController {

    private final FundService fundService;

    @PostMapping
    public ResponseEntity<Fund> createFund(@Valid @RequestBody FundRequest fundRequest) {
        try {
            Fund newFund = fundService.createFund(fundRequest);
            return new ResponseEntity<>(newFund, HttpStatus.CREATED);
        } catch (RuntimeException e) {
            System.err.println("Error creating fund entry: " + e.getMessage());
            if (e.getMessage().contains("Unauthorized")) {
                return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
            }
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).build();
        }
    }

    @GetMapping
    public ResponseEntity<List<Fund>> getAllActiveFunds() {
        try {
            List<Fund> funds = fundService.getAllActiveFunds();
            return ResponseEntity.ok(funds);
        } catch (RuntimeException e) {
            System.err.println("Error getting all fund entries: " + e.getMessage());
            if (e.getMessage().contains("Unauthorized")) {
                return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
            }
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    @GetMapping("/{id}")
    public ResponseEntity<Fund> getFundById(@PathVariable Long id) {
        try {
            return fundService.getFundById(id)
                    .map(ResponseEntity::ok)
                    .orElseGet(() -> ResponseEntity.notFound().build());
        } catch (RuntimeException e) {
            System.err.println("Error getting fund entry by ID: " + e.getMessage());
            if (e.getMessage().contains("Unauthorized")) {
                return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
            }
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    @PutMapping("/{id}")
    public ResponseEntity<Fund> updateFund(@PathVariable Long id, @Valid @RequestBody FundRequest fundRequest) {
        try {
            Fund updatedFund = fundService.updateFund(id, fundRequest);
            return ResponseEntity.ok(updatedFund);
        } catch (RuntimeException e) {
            System.err.println("Error updating fund entry: " + e.getMessage());
            if (e.getMessage().contains("not found")) {
                return ResponseEntity.notFound().build();
            } else if (e.getMessage().contains("Unauthorized")) {
                return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
            }
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).build();
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> softDeleteFund(@PathVariable Long id) {
        try {
            fundService.softDeleteFund(id);
            return ResponseEntity.noContent().build();
        } catch (RuntimeException e) {
            System.err.println("Error deleting fund entry: " + e.getMessage());
            if (e.getMessage().contains("not found")) {
                return ResponseEntity.notFound().build();
            } else if (e.getMessage().contains("Unauthorized")) {
                return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
            }
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).build();
        }
    }
}