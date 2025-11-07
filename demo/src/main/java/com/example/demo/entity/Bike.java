package com.example.demo.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

@Entity
@Getter
@Setter
public class Bike {
    @Id
        @GeneratedValue(strategy = GenerationType.IDENTITY)
    long id;

    private String brand;
    private String model;
    private String color;
    @Column(name = "license_state")
    @JsonProperty("plate")
    private String licenseState;
    private double price;
    private String status;
    private boolean isDeleted = false;

    //THÊM CÁC FIELDS CHO VEHICLE CONDITION
    @Column(name = "tires_status")
    @JsonProperty("tiresStatus")
    private Boolean tiresStatus = true;

    @Column(name = "lights_status")
    @JsonProperty("lightsStatus")
    private Boolean lightsStatus = true;

    @Column(name = "brakes_status")
    @JsonProperty("brakesStatus")
    private Boolean brakesStatus = true;

    @Column(name = "engine_status")
    @JsonProperty("engineStatus")
    private Boolean engineStatus = true;

    @Column(name = "body_status")
    @JsonProperty("bodyStatus")
    private Boolean bodyStatus = true;

    @Column(name = "battery_status")
    @JsonProperty("batteryStatus")
    private Boolean batteryStatus = true;

    @ManyToOne
    @JoinColumn(name = "account_id")
    @JsonIgnore
    private Account account;

    // --- Quan hệ với Group ---
    @OneToMany(mappedBy = "vehicle")
    @JsonIgnore
    private List<Group> groups;

    // --- Quan hệ với Booking ---
    @OneToMany(mappedBy = "vehicle")
    @JsonIgnore
    private List<Booking> bookings;
    // Helper methods để FE dễ mapping
    public String getPlate() {
        return this.licenseState;
    }

    public void setPlate(String plate) {
        this.licenseState = plate;
    }
}
