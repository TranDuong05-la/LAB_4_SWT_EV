package com.example.demo.service;
import com.example.demo.entity.Bike;
import com.example.demo.exception.exceptions.DuplicateResourceException;
import com.example.demo.exception.exceptions.ResourceNotFoundException;
import com.example.demo.model.request.BikeRequest;
import com.example.demo.model.response.BikeResponse;
import com.example.demo.reponsitory.BikeRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class BikeService {

//    @Autowired
    private final BikeRepository bikeRepository;

    /**
     * Tạo bike mới
     */
    @Transactional
    public BikeResponse createBike(BikeRequest request) {
        log.info("Creating bike with plate: {}", request.getPlate());

        // Check if license plate already exists
        if (bikeRepository.existsByLicensePlate(request.getPlate())) {
            throw new DuplicateResourceException("License plate already exists: " + request.getPlate());
        }

        Bike bike = new Bike();
        bike.setLicenseState(request.getPlate());
        bike.setBrand(request.getBrand());
        bike.setModel(request.getModel());
        bike.setColor(request.getColor());
        bike.setPrice(request.getPrice() != null ? request.getPrice() : 0.0);
        bike.setStatus(request.getStatus());
        bike.setDeleted(false);

        Bike savedBike = bikeRepository.save(bike);
        log.info("Bike created successfully with id: {}", savedBike.getId());

        return convertToResponse(savedBike);
    }

    /**
     * Cập nhật bike
     */
    @Transactional
    public BikeResponse updateBike(Long id, BikeRequest request) {
        log.info("Updating bike with id: {}", id);

        Bike bike = bikeRepository.findByIdAndIsDeletedFalse(id)
                .orElseThrow(() -> new ResourceNotFoundException("Bike not found with id: " + id));

        // Check if new license plate already exists (nếu thay đổi plate)
        if (request.getPlate() != null && !request.getPlate().equals(bike.getLicenseState())) {
            if (bikeRepository.existsByLicensePlate(request.getPlate())) {
                throw new DuplicateResourceException("License plate already exists: " + request.getPlate());
            }
            bike.setLicenseState(request.getPlate());
        }

        if (request.getBrand() != null) {
            bike.setBrand(request.getBrand());
        }

        if (request.getModel() != null) {
            bike.setModel(request.getModel());
        }

        if (request.getColor() != null) {
            bike.setColor(request.getColor());
        }

        if (request.getPrice() != null) {
            bike.setPrice(request.getPrice());
        }

        if (request.getStatus() != null) {
            bike.setStatus(request.getStatus());
        }

        Bike updatedBike = bikeRepository.save(bike);
        log.info("Bike updated successfully");

        return convertToResponse(updatedBike);
    }

    /**
     * Update vehicle condition (tình trạng các bộ phận)
     */
    @Transactional
    public BikeResponse updateVehicleCondition(Long id, BikeRequest request) {
        log.info("Updating vehicle condition for bike id: {}", id);

        Bike bike = bikeRepository.findByIdAndIsDeletedFalse(id)
                .orElseThrow(() -> new ResourceNotFoundException("Bike not found with id: " + id));

        // Update all condition fields (từ Switch components trong FE)
        // Note: Cần thêm các fields này vào Bike entity
        // Hiện tại entity chưa có, nên chỉ update các field có sẵn
        if (request.getTiresStatus() != null) {
            bike.setTiresStatus(request.getTiresStatus());
        }

        if (request.getLightsStatus() != null) {
            bike.setLightsStatus(request.getLightsStatus());
        }

        if (request.getBrakesStatus() != null) {
            bike.setBrakesStatus(request.getBrakesStatus());
        }

        if (request.getEngineStatus() != null) {
            bike.setEngineStatus(request.getEngineStatus());
        }

        if (request.getBodyStatus() != null) {
            bike.setBodyStatus(request.getBodyStatus());
        }

        if (request.getBatteryStatus() != null) {
            bike.setBatteryStatus(request.getBatteryStatus());
        }

        Bike updatedBike = bikeRepository.save(bike);
        log.info("Vehicle condition updated successfully");

        return convertToResponse(updatedBike);
    }

    /**
     * Xóa bike (soft delete)
     */
    @Transactional
    public void deleteBike(Long id) {
        log.info("Deleting bike with id: {}", id);

        Bike bike = bikeRepository.findByIdAndIsDeletedFalse(id)
                .orElseThrow(() -> new ResourceNotFoundException("Bike not found with id: " + id));

        bike.setDeleted(true);
        bikeRepository.save(bike);

        log.info("Bike deleted successfully");
    }

    /**
     * Lấy bike theo ID
     */
    @Transactional(readOnly = true)
    public BikeResponse getBikeById(Long id) {
        Bike bike = bikeRepository.findByIdAndIsDeletedFalse(id)
                .orElseThrow(() -> new ResourceNotFoundException("Bike not found with id: " + id));

        return convertToResponse(bike);
    }

    /**
     * Lấy tất cả bikes
     */
    @Transactional(readOnly = true)
    public List<BikeResponse> getAllBikes() {
        List<Bike> bikes = bikeRepository.findByIsDeletedFalse();
        return bikes.stream()
                .map(this::convertToResponse)
                .collect(Collectors.toList());
    }

    /**
     * Lấy bikes của user (thông qua groups)
     */
    @Transactional(readOnly = true)
    public List<BikeResponse> getBikesByUserId(Long userId) {
        List<Bike> bikes = bikeRepository.findBikesByUserId(userId);
        return bikes.stream()
                .map(this::convertToResponse)
                .collect(Collectors.toList());
    }

    /**
     * Tìm bikes theo license plate
     */
    @Transactional(readOnly = true)
    public List<BikeResponse> searchByLicensePlate(String plate) {
        List<Bike> bikes = bikeRepository.findByLicensePlateContaining(plate);
        return bikes.stream()
                .map(this::convertToResponse)
                .collect(Collectors.toList());
    }

    /**
     * Convert Bike entity to BikeResponse
     */
    private BikeResponse convertToResponse(Bike bike) {
        return BikeResponse.builder()
                .id(bike.getId())
                .plate(bike.getLicenseState()) // ✅ Mapping licenseState -> plate
                .brand(bike.getBrand())
                .model(bike.getModel())
                .color(bike.getColor())
                .price(bike.getPrice())
                .status(bike.getStatus())
                .tiresStatus(bike.getTiresStatus() != null ? bike.getTiresStatus() : true)
                .lightsStatus(bike.getLightsStatus() != null ? bike.getLightsStatus() : true)
                .brakesStatus(bike.getBrakesStatus() != null ? bike.getBrakesStatus() : true)
                .engineStatus(bike.getEngineStatus() != null ? bike.getEngineStatus() : true)
                .bodyStatus(bike.getBodyStatus() != null ? bike.getBodyStatus() : true)
                .batteryStatus(bike.getBatteryStatus() != null ? bike.getBatteryStatus() : true)
                .isDeleted(bike.isDeleted())
                .build();
    }
}