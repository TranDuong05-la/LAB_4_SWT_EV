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
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("BikeService - Main Flow Tests")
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

    // ==================== ❌ TESTS WITH EXPECTED vs ACTUAL MISMATCH ====================

    @Test
    @DisplayName("Bike status validation after creation")
    void testBikeStatus_AfterCreation() {
        when(bikeRepository.existsByLicensePlate(bikeRequest.getPlate())).thenReturn(false);
        when(bikeRepository.save(any(Bike.class))).thenAnswer(inv -> {
            Bike saved = inv.getArgument(0);
            saved.setId(2L);
            saved.setStatus("available");
            return saved;
        });

        BikeResponse result = bikeService.createBike(bikeRequest);

        // Will FAIL: Expected "active" but got "available"
        assertEquals("active", result.getStatus(), "Bike status mismatch");
    }

    @Test
    @DisplayName("Bike price validation")
    void testBikePrice_Validation() {
        when(bikeRepository.existsByLicensePlate(bikeRequest.getPlate())).thenReturn(false);
        when(bikeRepository.save(any(Bike.class))).thenAnswer(inv -> {
            Bike saved = inv.getArgument(0);
            saved.setId(2L);
            saved.setPrice(60000.0);
            return saved;
        });

        BikeResponse result = bikeService.createBike(bikeRequest);

        // Will FAIL: Expected 70000.0 but got 60000.0
        assertEquals(70000.0, result.getPrice(), 0.01, "Bike price mismatch");
    }

    @Test
    @DisplayName("Bike list count validation")
    void testBikeListCount() {
        Bike bike2 = new Bike();
        bike2.setId(2L);
        bike2.setLicenseState("30A-11111");

        when(bikeRepository.findByIsDeletedFalse()).thenReturn(List.of(testBike, bike2));

        List<BikeResponse> results = bikeService.getAllBikes();

        // Will FAIL: Expected 5 but got 2
        assertEquals(5, results.size(), "Bike count mismatch");
    }

    // ==================== ✅ PASSING TESTS ====================

    @Test
    @DisplayName("Create bike successfully")
    void testCreateBike_Success() {
        when(bikeRepository.existsByLicensePlate(bikeRequest.getPlate())).thenReturn(false);
        when(bikeRepository.save(any(Bike.class))).thenAnswer(inv -> {
            Bike saved = inv.getArgument(0);
            saved.setId(2L);
            return saved;
        });

        BikeResponse result = bikeService.createBike(bikeRequest);

        assertThat(result).isNotNull();
        assertThat(result.getId()).isEqualTo(2L);
        assertThat(result.getPlate()).isEqualTo("29B-67890");
        assertThat(result.getBrand()).isEqualTo("VinFast");
        verify(bikeRepository).save(any(Bike.class));
    }

    @Test
    @DisplayName("Reject creation when license plate exists")
    void testCreateBike_DuplicatePlate() {
        when(bikeRepository.existsByLicensePlate(bikeRequest.getPlate())).thenReturn(true);

        assertThatThrownBy(() -> bikeService.createBike(bikeRequest))
                .isInstanceOf(DuplicateResourceException.class)
                .hasMessageContaining("License plate already exists");

        verify(bikeRepository, never()).save(any());
    }

    @Test
    @DisplayName("Update bike successfully")
    void testUpdateBike_Success() {
        BikeRequest updateRequest = new BikeRequest();
        updateRequest.setBrand("Tesla Updated");
        updateRequest.setColor("Black");

        when(bikeRepository.findByIdAndIsDeletedFalse(1L)).thenReturn(Optional.of(testBike));
        when(bikeRepository.save(any(Bike.class))).thenAnswer(inv -> inv.getArgument(0));

        BikeResponse result = bikeService.updateBike(1L, updateRequest);

        assertThat(result.getBrand()).isEqualTo("Tesla Updated");
        assertThat(result.getColor()).isEqualTo("Black");
        verify(bikeRepository).save(testBike);
    }

    @Test
    @DisplayName("Reject update when bike not found")
    void testUpdateBike_NotFound() {
        when(bikeRepository.findByIdAndIsDeletedFalse(999L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> bikeService.updateBike(999L, bikeRequest))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("Bike not found");
    }

    @Test
    @DisplayName("Reject update to duplicate plate")
    void testUpdateBike_DuplicatePlate() {
        BikeRequest updateRequest = new BikeRequest();
        updateRequest.setPlate("29C-11111");

        when(bikeRepository.findByIdAndIsDeletedFalse(1L)).thenReturn(Optional.of(testBike));
        when(bikeRepository.existsByLicensePlate("29C-11111")).thenReturn(true);

        assertThatThrownBy(() -> bikeService.updateBike(1L, updateRequest))
                .isInstanceOf(DuplicateResourceException.class)
                .hasMessageContaining("License plate already exists");
    }

    @Test
    @DisplayName("Update vehicle condition successfully")
    void testUpdateVehicleCondition_Success() {
        BikeRequest conditionRequest = new BikeRequest();
        conditionRequest.setTiresStatus(false);
        conditionRequest.setBrakesStatus(false);

        when(bikeRepository.findByIdAndIsDeletedFalse(1L)).thenReturn(Optional.of(testBike));
        when(bikeRepository.save(any(Bike.class))).thenAnswer(inv -> inv.getArgument(0));

        BikeResponse result = bikeService.updateVehicleCondition(1L, conditionRequest);

        assertThat(result.getTiresStatus()).isFalse();
        assertThat(result.getBrakesStatus()).isFalse();
        verify(bikeRepository).save(testBike);
    }

    @Test
    @DisplayName("Delete bike successfully (soft delete)")
    void testDeleteBike_Success() {
        when(bikeRepository.findByIdAndIsDeletedFalse(1L)).thenReturn(Optional.of(testBike));
        when(bikeRepository.save(any(Bike.class))).thenAnswer(inv -> inv.getArgument(0));

        bikeService.deleteBike(1L);

        assertThat(testBike.isDeleted()).isTrue();
        verify(bikeRepository).save(testBike);
    }

    @Test
    @DisplayName("Get bike by ID successfully")
    void testGetBikeById_Success() {
        when(bikeRepository.findByIdAndIsDeletedFalse(1L)).thenReturn(Optional.of(testBike));

        BikeResponse result = bikeService.getBikeById(1L);

        assertThat(result.getId()).isEqualTo(1L);
        assertThat(result.getPlate()).isEqualTo("29A-12345");
    }

    @Test
    @DisplayName("Get all bikes successfully")
    void testGetAllBikes_Success() {
        Bike bike2 = new Bike();
        bike2.setId(2L);
        bike2.setLicenseState("30A-11111");

        when(bikeRepository.findByIsDeletedFalse()).thenReturn(List.of(testBike, bike2));

        List<BikeResponse> results = bikeService.getAllBikes();

        assertThat(results).hasSize(2);
    }

    @Test
    @DisplayName("Get bikes by user ID successfully")
    void testGetBikesByUserId_Success() {
        when(bikeRepository.findBikesByUserId(1L)).thenReturn(List.of(testBike));

        List<BikeResponse> results = bikeService.getBikesByUserId(1L);

        assertThat(results).hasSize(1);
        assertThat(results.get(0).getId()).isEqualTo(1L);
    }

    @Test
    @DisplayName("Search bikes by license plate successfully")
    void testSearchByLicensePlate_Success() {
        when(bikeRepository.findByLicensePlateContaining("29A")).thenReturn(List.of(testBike));

        List<BikeResponse> results = bikeService.searchByLicensePlate("29A");

        assertThat(results).hasSize(1);
        assertThat(results.get(0).getPlate()).contains("29A");
    }

    @Test
    @DisplayName("Return empty list when no bikes found")
    void testGetAllBikes_EmptyList() {
        when(bikeRepository.findByIsDeletedFalse()).thenReturn(List.of());

        List<BikeResponse> results = bikeService.getAllBikes();

        assertThat(results).isEmpty();
    }
}