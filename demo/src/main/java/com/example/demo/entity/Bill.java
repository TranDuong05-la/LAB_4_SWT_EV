package com.example.demo.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Entity
@Table(name = "Bill") // Matches your ERD table name
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Bill {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "bill_id") // Matches your ERD column name
    private Long id;

    @ManyToOne
    @JoinColumn(name = "vehicle_id") // Foreign key to Vehicles (Bike)
    private Bike vehicle; // The bike for which this bill is generated
    private String type; // e.g., "RENTAL", "FINE", "MAINTENANCE"
    private BigDecimal price; // Using BigDecimal for monetary values
    private LocalDateTime createdAt = LocalDateTime.now();
    private String status;
    private boolean isDeleted = false;
    @Version
    private Long version;
    @ManyToOne
    @JoinColumn(name = "user_id")
    @JsonIgnore
    private Account account;
}