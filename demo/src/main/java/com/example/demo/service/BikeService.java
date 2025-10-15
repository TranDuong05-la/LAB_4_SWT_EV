package com.example.demo.service;

import com.example.demo.entity.Bike;
import com.example.demo.reponsitory.BikeRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class BikeService {
    @Autowired
    BikeRepository bikeRepository;

    @Autowired
    AuthenticationService authenticationService;

    public Bike createBike(Bike bike) {
//        lấy account đã tạo xe
        bike.setAccount(authenticationService.getCurreentAccount());
       return bikeRepository.save(bike);
    }
}
