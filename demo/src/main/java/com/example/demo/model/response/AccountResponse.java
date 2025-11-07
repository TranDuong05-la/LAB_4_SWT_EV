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
public class AccountResponse {

    private Long id;

    private String username;

    private String email;

    private String phone;

    private String role;

    private String gender;

    @JsonProperty("birthDate")
    private String birthDate;

    private String card;

    @JsonProperty("driverLicense")
    private String driverLicense;
}