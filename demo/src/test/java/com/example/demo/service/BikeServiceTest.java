package com.example.demo.service;

import com.example.demo.entity.Bike;
import com.example.demo.exception.exceptions.DuplicateResourceException;
import com.example.demo.exception.exceptions.ResourceNotFoundException;
import com.example.demo.model.request.BikeRequest;
import com.example.demo.model.response.BikeResponse;
import com.example.demo.reponsitory.BikeRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("BikeService Unit Tests")
class BikeServiceTest {

    @Mock
    private BikeRepository bikeRepository;

    @InjectMocks
    private BikeService bikeService;

    private Bike testBike;
    private BikeRequest bikeRequest;

    @BeforeEach
    void setUp() {
        testBike = new Bike();
        testBike.setId(1L);
        testBike.setLicenseState("29A-12345");
        testBike.setBrand("Tesla");
        testBike.setModel("Model 3");
        testBike.setColor("White");
        testBike.setPrice(50000.0);
        testBike.setStatus("available");
        testBike.setDeleted(false);
        testBike.setTiresStatus(true);
        testBike.setLightsStatus(true);
        testBike.setBrakesStatus(true);
        testBike.setEngineStatus(true);
        testBike.setBodyStatus(true);
        testBike.setBatteryStatus(true);

        bikeRequest = new BikeRequest();
        bikeRequest.setPlate("29B-67890");
        bikeRequest.setBrand("VinFast");
        bikeRequest.setModel("VF 8");
        bikeRequest.setColor("Blue");
        bikeRequest.setPrice(60000.0);
        bikeRequest.setStatus("available");
    }

    // ==================== CREATE BIKE TESTS ====================

    @Test
    @DisplayName("Should create bike successfully")
    void testCreateBike_Success() {
        // Arrange
        when(bikeRepository.existsByLicensePlate(bikeRequest.getPlate())).thenReturn(false);
        when(bikeRepository.save(any(Bike.class))).thenAnswer(inv -> {
            Bike saved = inv.getArgument(0);
            saved.setId(2L);
            return saved;
        });

        // Act
        BikeResponse result = bikeService.createBike(bikeRequest);

        // Assert
        assertThat(result).isNotNull();
        assertThat(result.getId()).isEqualTo(2L);
        assertThat(result.getPlate()).isEqualTo("29B-67890");
        assertThat(result.getBrand()).isEqualTo("VinFast");
        verify(bikeRepository).save(any(Bike.class));
    }

    @Test
    @DisplayName("Should throw exception when license plate already exists")
    void testCreateBike_DuplicatePlate() {
        // Arrange
        when(bikeRepository.existsByLicensePlate(bikeRequest.getPlate())).thenReturn(true);

        // Act & Assert
        assertThatThrownBy(() -> bikeService.createBike(bikeRequest))
                .isInstanceOf(DuplicateResourceException.class)
                .hasMessageContaining("License plate already exists");

        verify(bikeRepository, never()).save(any());
    }

    // ==================== UPDATE BIKE TESTS ====================

    @Test
    @DisplayName("Should update bike successfully")
    void testUpdateBike_Success() {
        // Arrange
        BikeRequest updateRequest = new BikeRequest();
        updateRequest.setBrand("Tesla Updated");
        updateRequest.setColor("Black");

        when(bikeRepository.findByIdAndIsDeletedFalse(1L)).thenReturn(Optional.of(testBike));
        when(bikeRepository.save(any(Bike.class))).thenAnswer(inv -> inv.getArgument(0));

        // Act
        BikeResponse result = bikeService.updateBike(1L, updateRequest);

        // Assert
        assertThat(result.getBrand()).isEqualTo("Tesla Updated");
        assertThat(result.getColor()).isEqualTo("Black");
        verify(bikeRepository).save(testBike);
    }

    @Test
    @DisplayName("Should throw exception when updating non-existent bike")
    void testUpdateBike_NotFound() {
        // Arrange
        when(bikeRepository.findByIdAndIsDeletedFalse(999L)).thenReturn(Optional.empty());

        // Act & Assert
        assertThatThrownBy(() -> bikeService.updateBike(999L, bikeRequest))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("Bike not found");
    }

    @Test
    @DisplayName("Should throw exception when updating to duplicate plate")
    void testUpdateBike_DuplicatePlate() {
        // Arrange
        BikeRequest updateRequest = new BikeRequest();
        updateRequest.setPlate("29C-11111"); // Different plate

        when(bikeRepository.findByIdAndIsDeletedFalse(1L)).thenReturn(Optional.of(testBike));
        when(bikeRepository.existsByLicensePlate("29C-11111")).thenReturn(true);

        // Act & Assert
        assertThatThrownBy(() -> bikeService.updateBike(1L, updateRequest))
                .isInstanceOf(DuplicateResourceException.class)
                .hasMessageContaining("License plate already exists");
    }

    // ==================== UPDATE VEHICLE CONDITION TESTS ====================

    @Test
    @DisplayName("Should update vehicle condition")
    void testUpdateVehicleCondition_Success() {
        // Arrange
        BikeRequest conditionRequest = new BikeRequest();
        conditionRequest.setTiresStatus(false);
        conditionRequest.setBrakesStatus(false);

        when(bikeRepository.findByIdAndIsDeletedFalse(1L)).thenReturn(Optional.of(testBike));
        when(bikeRepository.save(any(Bike.class))).thenAnswer(inv -> inv.getArgument(0));

        // Act
        BikeResponse result = bikeService.updateVehicleCondition(1L, conditionRequest);

        // Assert
        assertThat(result.getTiresStatus()).isFalse();
        assertThat(result.getBrakesStatus()).isFalse();
        verify(bikeRepository).save(testBike);
    }

    // ==================== DELETE BIKE TESTS ====================

    @Test
    @DisplayName("Should delete bike (soft delete)")
    void testDeleteBike_Success() {
        // Arrange
        when(bikeRepository.findByIdAndIsDeletedFalse(1L)).thenReturn(Optional.of(testBike));
        when(bikeRepository.save(any(Bike.class))).thenAnswer(inv -> inv.getArgument(0));

        // Act
        bikeService.deleteBike(1L);

        // Assert
        assertThat(testBike.isDeleted()).isTrue();
        verify(bikeRepository).save(testBike);
    }

    // ==================== GET BIKE TESTS ====================

    @Test
    @DisplayName("Should get bike by ID")
    void testGetBikeById_Success() {
        // Arrange
        when(bikeRepository.findByIdAndIsDeletedFalse(1L)).thenReturn(Optional.of(testBike));

        // Act
        BikeResponse result = bikeService.getBikeById(1L);

        // Assert
        assertThat(result.getId()).isEqualTo(1L);
        assertThat(result.getPlate()).isEqualTo("29A-12345");
    }

    @Test
    @DisplayName("Should get all bikes")
    void testGetAllBikes_Success() {
        // Arrange
        Bike bike2 = new Bike();
        bike2.setId(2L);
        bike2.setLicenseState("30A-11111");

        when(bikeRepository.findByIsDeletedFalse()).thenReturn(List.of(testBike, bike2));

        // Act
        List<BikeResponse> results = bikeService.getAllBikes();

        // Assert
        assertThat(results).hasSize(2);
    }

    @Test
    @DisplayName("Should get bikes by user ID")
    void testGetBikesByUserId_Success() {
        // Arrange
        when(bikeRepository.findBikesByUserId(1L)).thenReturn(List.of(testBike));

        // Act
        List<BikeResponse> results = bikeService.getBikesByUserId(1L);

        // Assert
        assertThat(results).hasSize(1);
        assertThat(results.get(0).getId()).isEqualTo(1L);
    }

    @Test
    @DisplayName("Should search bikes by license plate")
    void testSearchByLicensePlate_Success() {
        // Arrange
        when(bikeRepository.findByLicensePlateContaining("29A")).thenReturn(List.of(testBike));

        // Act
        List<BikeResponse> results = bikeService.searchByLicensePlate("29A");

        // Assert
        assertThat(results).hasSize(1);
        assertThat(results.get(0).getPlate()).contains("29A");
    }
}