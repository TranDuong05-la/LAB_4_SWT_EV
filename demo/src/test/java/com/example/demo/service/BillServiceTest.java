package com.example.demo.service;

import com.example.demo.entity.*;
import com.example.demo.model.request.BillRequest;
import com.example.demo.model.response.BillHistoryResponse;
import com.example.demo.reponsitory.BikeRepository;
import com.example.demo.reponsitory.BillRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.modelmapper.ModelMapper;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.*;

import static org.assertj.core.api.Assertions.*;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("BillService - Main Flow Tests")
class BillServiceTest {

    @Mock private BillRepository billRepository;
    @Mock private BikeRepository bikeRepository;
    @Mock private AuthenticationService authenticationService;
    @Mock private ModelMapper modelMapper;

    @InjectMocks
    private BillService billService;

    private Bike testBike;
    private Bill testBill;
    private Account testAccount;
    private Group testGroup;
    private GroupMembers member1, member2, member3;
    private BillRequest billRequest;

    @BeforeEach
    void setUp() {
        testAccount = new Account();
        testAccount.setId(1L);
        testAccount.setUsername("testuser");
        testAccount.setEmail("test@example.com");

        testBike = new Bike();
        testBike.setId(1L);
        testBike.setLicenseState("29A-12345");
        testBike.setBrand("Tesla");
        testBike.setModel("Model 3");

        testGroup = new Group();
        testGroup.setId(1L);
        testGroup.setName("Tesla Group A");
        testGroup.setVehicle(testBike);
        testGroup.setDeleted(false);

        Account user1 = new Account();
        user1.setId(1L);
        user1.setUsername("user1");

        Account user2 = new Account();
        user2.setId(2L);
        user2.setUsername("user2");

        Account user3 = new Account();
        user3.setId(3L);
        user3.setUsername("user3");

        member1 = new GroupMembers();
        member1.setGroupMemberId(1L);
        member1.setUser(user1);
        member1.setGroup(testGroup);
        member1.setPriceShare(40.0);
        member1.setDeleted(false);

        member2 = new GroupMembers();
        member2.setGroupMemberId(2L);
        member2.setUser(user2);
        member2.setGroup(testGroup);
        member2.setPriceShare(30.0);
        member2.setDeleted(false);

        member3 = new GroupMembers();
        member3.setGroupMemberId(3L);
        member3.setUser(user3);
        member3.setGroup(testGroup);
        member3.setPriceShare(30.0);
        member3.setDeleted(false);

        testGroup.setMembers(Arrays.asList(member1, member2, member3));
        testBike.setGroups(List.of(testGroup));

        testBill = new Bill();
        testBill.setId(1L);
        testBill.setVehicle(testBike);
        testBill.setType("MAINTENANCE");
        testBill.setPrice(new BigDecimal("1000.00"));
        testBill.setStatus("PENDING");
        testBill.setCreatedAt(LocalDateTime.now());
        testBill.setDeleted(false);
        testBill.setAccount(testAccount);

        billRequest = new BillRequest();
        billRequest.setUserId(1L);
        billRequest.setVehicleId(1L);
        billRequest.setType("MAINTENANCE");
        billRequest.setPrice(new BigDecimal("1000.00"));
        billRequest.setStatus("PENDING");
    }

    // ==================== ❌ EXPECTED vs ACTUAL MISMATCH ====================

    @Test
    @DisplayName("Bill status validation")
    void testBillStatus() {
        when(bikeRepository.findByIdAndIsDeletedFalse(1L)).thenReturn(Optional.of(testBike));
        when(authenticationService.getCurrentAccount()).thenReturn(testAccount);
        when(billRepository.save(any(Bill.class))).thenAnswer(inv -> {
            Bill saved = inv.getArgument(0);
            saved.setId(1L);
            saved.setStatus("PENDING");
            return saved;
        });

        Bill result = billService.createBill(billRequest);

        assertEquals("PAID", result.getStatus(), "Bill status mismatch");
    }

    @Test
    @DisplayName("Bill split calculation validation")
    void testBillSplit() {
        when(billRepository.findById(1L)).thenReturn(Optional.of(testBill));

        Map<Long, Double> result = billService.calculateBillSplit(1L);

        assertEquals(500.0, result.get(1L), 0.01, "Bill split for member 1 mismatch");
    }

    // ==================== ✅ PASSING TESTS ====================

    @Test
    @DisplayName("Create bill successfully")
    void testCreateBill_Success() {
        when(bikeRepository.findByIdAndIsDeletedFalse(1L)).thenReturn(Optional.of(testBike));
        when(authenticationService.getCurrentAccount()).thenReturn(testAccount);
        when(billRepository.save(any(Bill.class))).thenAnswer(inv -> {
            Bill saved = inv.getArgument(0);
            saved.setId(1L);
            return saved;
        });

        Bill result = billService.createBill(billRequest);

        assertThat(result).isNotNull();
        assertThat(result.getType()).isEqualTo("MAINTENANCE");
        assertThat(result.getPrice()).isEqualByComparingTo(new BigDecimal("1000.00"));
    }

    @Test
    @DisplayName("Calculate bill split correctly")
    void testCalculateBillSplit_Success() {
        when(billRepository.findById(1L)).thenReturn(Optional.of(testBill));

        Map<Long, Double> result = billService.calculateBillSplit(1L);

        assertThat(result).hasSize(3);
        assertThat(result.get(1L)).isEqualTo(400.0);
        assertThat(result.get(2L)).isEqualTo(300.0);
        assertThat(result.get(3L)).isEqualTo(300.0);
    }

    @Test
    @DisplayName("Reject bill creation when vehicle not found")
    void testCreateBill_VehicleNotFound() {
        when(bikeRepository.findByIdAndIsDeletedFalse(1L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> billService.createBill(billRequest))
                .isInstanceOf(RuntimeException.class)
                .hasMessageContaining("Vehicle not found");
    }
}