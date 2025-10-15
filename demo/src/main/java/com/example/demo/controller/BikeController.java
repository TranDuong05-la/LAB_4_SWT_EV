package com.example.demo.controller;

import com.example.demo.entity.Bike;
import com.example.demo.service.BikeService;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@SecurityRequirement(name = "api")
//dung chung url
@RequestMapping("/api/bike")
public class BikeController {

    @Autowired
    BikeService bikeService;

    @PostMapping
    public ResponseEntity createBike(@RequestBody Bike bike) {
        Bike newBike = bikeService.createBike(bike);
        return ResponseEntity.ok(newBike);
    }
}
