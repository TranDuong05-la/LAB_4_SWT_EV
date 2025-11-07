package com.example.demo.model.response;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class BikeResponse {

    private Long id;

    // Mapping "plate" cho FE (thay vì licenseState)
    @JsonProperty("plate")
    private String plate;

    private String brand;
    private String model;
    private String color;
    private Double price;
    private String status;

    // ✅ Vehicle condition fields - đúng format FE
    @JsonProperty("tiresStatus")
    private Boolean tiresStatus;

    @JsonProperty("lightsStatus")
    private Boolean lightsStatus;

    @JsonProperty("brakesStatus")
    private Boolean brakesStatus;

    @JsonProperty("engineStatus")
    private Boolean engineStatus;

    @JsonProperty("bodyStatus")
    private Boolean bodyStatus;

    @JsonProperty("batteryStatus")
    private Boolean batteryStatus;

    @JsonProperty("isDeleted")
    private Boolean isDeleted;
}
