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
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("BillService Unit Tests")
class BillServiceTest {

    @Mock
    private BillRepository billRepository;

    @Mock
    private BikeRepository bikeRepository;

    @Mock
    private AuthenticationService authenticationService;

    @Mock
    private ModelMapper modelMapper;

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
        // Setup test account
        testAccount = new Account();
        testAccount.setId(1L);
        testAccount.setUsername("testuser");
        testAccount.setEmail("test@example.com");

        // Setup test bike
        testBike = new Bike();
        testBike.setId(1L);
        testBike.setLicenseState("29A-12345");
        testBike.setBrand("Tesla");
        testBike.setModel("Model 3");

        // Setup test group
        testGroup = new Group();
        testGroup.setId(1L);
        testGroup.setName("Tesla Group A");
        testGroup.setVehicle(testBike);
        testGroup.setDeleted(false);

        // Setup group members with price shares (40%, 30%, 30%)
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

        // Setup Bill entity
        testBill = new Bill();
        testBill.setId(1L);
        testBill.setVehicle(testBike);
        testBill.setType("MAINTENANCE");
        testBill.setPrice(new BigDecimal("1000.00"));
        testBill.setStatus("PENDING");
        testBill.setCreatedAt(LocalDateTime.now());
        testBill.setDeleted(false);
        testBill.setAccount(testAccount);

        // Setup BillRequest
        billRequest = new BillRequest();
        billRequest.setUserId(1L);
        billRequest.setVehicleId(1L);
        billRequest.setType("MAINTENANCE");
        billRequest.setPrice(new BigDecimal("1000.00"));
        billRequest.setStatus("PENDING");
    }

    // ==================== CREATE BILL TESTS ====================

    @Test
    @DisplayName("Should create bill successfully with valid data")
    void testCreateBill_Success() {
        // Arrange
        when(bikeRepository.findByIdAndIsDeletedFalse(1L)).thenReturn(Optional.of(testBike));
        when(authenticationService.getCurrentAccount()).thenReturn(testAccount);
        when(billRepository.save(any(Bill.class))).thenAnswer(inv -> {
            Bill saved = inv.getArgument(0);
            saved.setId(1L);
            return saved;
        });

        // Act
        Bill result = billService.createBill(billRequest);

        // Assert
        assertThat(result).isNotNull();
        assertThat(result.getId()).isEqualTo(1L);
        assertThat(result.getVehicle()).isEqualTo(testBike);
        assertThat(result.getType()).isEqualTo("MAINTENANCE");
        assertThat(result.getPrice()).isEqualByComparingTo(new BigDecimal("1000.00"));
        assertThat(result.getStatus()).isEqualTo("PENDING");
        assertThat(result.getAccount()).isEqualTo(testAccount);
        assertThat(result.isDeleted()).isFalse();
        verify(billRepository).save(any(Bill.class));
    }

    @Test
    @DisplayName("Should throw exception when vehicle not found")
    void testCreateBill_VehicleNotFound() {
        // Arrange
        when(bikeRepository.findByIdAndIsDeletedFalse(1L)).thenReturn(Optional.empty());

        // Act & Assert
        assertThatThrownBy(() -> billService.createBill(billRequest))
                .isInstanceOf(RuntimeException.class)
                .hasMessageContaining("Vehicle not found");

        verify(billRepository, never()).save(any());
    }

    @Test
    @DisplayName("Should create bill with different types (RENTAL, FINE)")
    void testCreateBill_DifferentTypes() {
        // Arrange
        billRequest.setType("RENTAL");

        when(bikeRepository.findByIdAndIsDeletedFalse(1L)).thenReturn(Optional.of(testBike));
        when(authenticationService.getCurrentAccount()).thenReturn(testAccount);
        when(billRepository.save(any(Bill.class))).thenAnswer(inv -> inv.getArgument(0));

        // Act
        Bill result = billService.createBill(billRequest);

        // Assert
        assertThat(result.getType()).isEqualTo("RENTAL");
    }

    @Test
    @DisplayName("Should create bill with zero price")
    void testCreateBill_ZeroPrice() {
        // Arrange
        billRequest.setPrice(BigDecimal.ZERO);

        when(bikeRepository.findByIdAndIsDeletedFalse(1L)).thenReturn(Optional.of(testBike));
        when(authenticationService.getCurrentAccount()).thenReturn(testAccount);
        when(billRepository.save(any(Bill.class))).thenAnswer(inv -> inv.getArgument(0));

        // Act
        Bill result = billService.createBill(billRequest);

        // Assert
        assertThat(result.getPrice()).isEqualByComparingTo(BigDecimal.ZERO);
    }

    // ==================== GET BILL TESTS ====================

    @Test
    @DisplayName("Should get all active bills")
    void testGetAllActiveBills_Success() {
        // Arrange
        Bill bill2 = new Bill();
        bill2.setId(2L);
        bill2.setVehicle(testBike);
        bill2.setType("RENTAL");
        bill2.setPrice(new BigDecimal("2000.00"));
        bill2.setStatus("PAID");

        when(billRepository.findByIsDeletedFalse()).thenReturn(List.of(testBill, bill2));

        // Act
        List<Bill> results = billService.getAllActiveBills();

        // Assert
        assertThat(results).hasSize(2);
        assertThat(results).extracting(Bill::getType).contains("MAINTENANCE", "RENTAL");
        assertThat(results).extracting(Bill::getId).containsExactly(1L, 2L);
    }

    @Test
    @DisplayName("Should get bill by ID")
    void testGetBillById_Success() {
        // Arrange
        when(billRepository.findByIdAndIsDeletedFalse(1L)).thenReturn(Optional.of(testBill));

        // Act
        Optional<Bill> result = billService.getBillById(1L);

        // Assert
        assertThat(result).isPresent();
        assertThat(result.get().getId()).isEqualTo(1L);
        assertThat(result.get().getPrice()).isEqualByComparingTo(new BigDecimal("1000.00"));
        assertThat(result.get().getStatus()).isEqualTo("PENDING");
    }

    @Test
    @DisplayName("Should return empty when bill not found")
    void testGetBillById_NotFound() {
        // Arrange
        when(billRepository.findByIdAndIsDeletedFalse(999L)).thenReturn(Optional.empty());

        // Act
        Optional<Bill> result = billService.getBillById(999L);

        // Assert
        assertThat(result).isEmpty();
    }

    @Test
    @DisplayName("Should get bills for vehicle")
    void testGetBillsForVehicle_Success() {
        // Arrange
        when(bikeRepository.findByIdAndIsDeletedFalse(1L)).thenReturn(Optional.of(testBike));
        when(billRepository.findByVehicleAndIsDeletedFalse(testBike)).thenReturn(List.of(testBill));

        // Act
        List<Bill> results = billService.getBillsForVehicle(1L);

        // Assert
        assertThat(results).hasSize(1);
        assertThat(results.get(0).getVehicle()).isEqualTo(testBike);
        assertThat(results.get(0).getType()).isEqualTo("MAINTENANCE");
    }

    @Test
    @DisplayName("Should throw exception when getting bills for non-existent vehicle")
    void testGetBillsForVehicle_VehicleNotFound() {
        // Arrange
        when(bikeRepository.findByIdAndIsDeletedFalse(999L)).thenReturn(Optional.empty());

        // Act & Assert
        assertThatThrownBy(() -> billService.getBillsForVehicle(999L))
                .isInstanceOf(RuntimeException.class)
                .hasMessageContaining("Vehicle not found");
    }

    // ==================== UPDATE BILL TESTS ====================

    @Test
    @DisplayName("Should update bill successfully")
    void testUpdateBill_Success() {
        // Arrange
        BillRequest updateRequest = new BillRequest();
        updateRequest.setUserId(1L);
        updateRequest.setVehicleId(1L);
        updateRequest.setType("FINE");
        updateRequest.setPrice(new BigDecimal("1500.00"));
        updateRequest.setStatus("OVERDUE");

        when(billRepository.findByIdAndIsDeletedFalse(1L)).thenReturn(Optional.of(testBill));
        when(bikeRepository.findByIdAndIsDeletedFalse(1L)).thenReturn(Optional.of(testBike));
        doAnswer(inv -> {
            Bill target = inv.getArgument(1);
            BillRequest source = inv.getArgument(0);
            target.setType(source.getType());
            target.setPrice(source.getPrice());
            target.setStatus(source.getStatus());
            return null;
        }).when(modelMapper).map(any(BillRequest.class), any(Bill.class));
        when(billRepository.save(any(Bill.class))).thenAnswer(inv -> inv.getArgument(0));

        // Act
        Bill result = billService.updateBill(1L, updateRequest);

        // Assert
        assertThat(result.getType()).isEqualTo("FINE");
        assertThat(result.getPrice()).isEqualByComparingTo(new BigDecimal("1500.00"));
        assertThat(result.getStatus()).isEqualTo("OVERDUE");
        verify(billRepository).save(testBill);
    }

    @Test
    @DisplayName("Should throw exception when updating non-existent bill")
    void testUpdateBill_NotFound() {
        // Arrange
        when(billRepository.findByIdAndIsDeletedFalse(999L)).thenReturn(Optional.empty());

        // Act & Assert
        assertThatThrownBy(() -> billService.updateBill(999L, billRequest))
                .isInstanceOf(RuntimeException.class)
                .hasMessageContaining("Bill not found");
    }

    @Test
    @DisplayName("Should update bill and change vehicle")
    void testUpdateBill_ChangeVehicle() {
        // Arrange
        Bike newBike = new Bike();
        newBike.setId(2L);
        newBike.setLicenseState("30A-11111");

        billRequest.setVehicleId(2L);

        when(billRepository.findByIdAndIsDeletedFalse(1L)).thenReturn(Optional.of(testBill));
        when(bikeRepository.findByIdAndIsDeletedFalse(2L)).thenReturn(Optional.of(newBike));
        doNothing().when(modelMapper).map(any(BillRequest.class), any(Bill.class));
        when(billRepository.save(any(Bill.class))).thenAnswer(inv -> inv.getArgument(0));

        // Act
        Bill result = billService.updateBill(1L, billRequest);

        // Assert
        assertThat(result.getVehicle()).isEqualTo(newBike);
        verify(billRepository).save(testBill);
    }

    // ==================== DELETE BILL TESTS ====================

    @Test
    @DisplayName("Should soft delete bill successfully")
    void testSoftDeleteBill_Success() {
        // Arrange
        when(billRepository.findByIdAndIsDeletedFalse(1L)).thenReturn(Optional.of(testBill));
        when(billRepository.save(any(Bill.class))).thenAnswer(inv -> inv.getArgument(0));

        // Act
        billService.softDeleteBill(1L);

        // Assert
        assertThat(testBill.isDeleted()).isTrue();
        verify(billRepository).save(testBill);
    }

    @Test
    @DisplayName("Should throw exception when deleting non-existent bill")
    void testSoftDeleteBill_NotFound() {
        // Arrange
        when(billRepository.findByIdAndIsDeletedFalse(999L)).thenReturn(Optional.empty());

        // Act & Assert
        assertThatThrownBy(() -> billService.softDeleteBill(999L))
                .isInstanceOf(RuntimeException.class)
                .hasMessageContaining("Bill not found or already deleted");
    }

    // ==================== CALCULATE BILL SPLIT TESTS ====================

    @Test
    @DisplayName("Should calculate bill split correctly based on price shares (40%, 30%, 30%)")
    void testCalculateBillSplit_Success() {
        // Arrange
        when(billRepository.findById(1L)).thenReturn(Optional.of(testBill));

        // Act
        Map<Long, Double> result = billService.calculateBillSplit(1L);

        // Assert
        assertThat(result).hasSize(3);
        assertThat(result.get(1L)).isEqualTo(400.0);  // 40% of 1000
        assertThat(result.get(2L)).isEqualTo(300.0);  // 30% of 1000
        assertThat(result.get(3L)).isEqualTo(300.0);  // 30% of 1000

        // Verify total equals bill price
        double total = result.values().stream().mapToDouble(Double::doubleValue).sum();
        assertThat(total).isEqualTo(1000.0);
    }

    @Test
    @DisplayName("Should throw exception when bill not found for split calculation")
    void testCalculateBillSplit_BillNotFound() {
        // Arrange
        when(billRepository.findById(999L)).thenReturn(Optional.empty());

        // Act & Assert
        assertThatThrownBy(() -> billService.calculateBillSplit(999L))
                .isInstanceOf(RuntimeException.class)
                .hasMessageContaining("Bill not found");
    }

    @Test
    @DisplayName("Should throw exception when bike has no group")
    void testCalculateBillSplit_NoGroup() {
        // Arrange
        testBike.setGroups(List.of());
        when(billRepository.findById(1L)).thenReturn(Optional.of(testBill));

        // Act & Assert
        assertThatThrownBy(() -> billService.calculateBillSplit(1L))
                .isInstanceOf(RuntimeException.class)
                .hasMessageContaining("Không tìm thấy nhóm cho chiếc xe này");
    }

    @Test
    @DisplayName("Should throw exception when total price share is zero")
    void testCalculateBillSplit_ZeroTotalShare() {
        // Arrange
        member1.setPriceShare(0.0);
        member2.setPriceShare(0.0);
        member3.setPriceShare(0.0);

        when(billRepository.findById(1L)).thenReturn(Optional.of(testBill));

        // Act & Assert
        assertThatThrownBy(() -> billService.calculateBillSplit(1L))
                .isInstanceOf(RuntimeException.class)
                .hasMessageContaining("Tổng tỉ lệ sở hữu phải > 0");
    }

    @Test
    @DisplayName("Should normalize shares when total is not 100%")
    void testCalculateBillSplit_NormalizeShares() {
        // Arrange - Total share = 50% (will be normalized)
        member1.setPriceShare(20.0);
        member2.setPriceShare(15.0);
        member3.setPriceShare(15.0);

        when(billRepository.findById(1L)).thenReturn(Optional.of(testBill));

        // Act
        Map<Long, Double> result = billService.calculateBillSplit(1L);

        // Assert - Should normalize to 100%
        assertThat(result.get(1L)).isEqualTo(400.0);  // 20/50 * 1000 = 400
        assertThat(result.get(2L)).isEqualTo(300.0);  // 15/50 * 1000 = 300
        assertThat(result.get(3L)).isEqualTo(300.0);  // 15/50 * 1000 = 300

        double total = result.values().stream().mapToDouble(Double::doubleValue).sum();
        assertThat(total).isEqualTo(1000.0);
    }

    // ==================== GET BILL HISTORY TESTS ====================

    @Test
    @DisplayName("Should get bill history by user ID")
    void testGetBillHistoryByUser_Success() {
        // Arrange
        Bill bill2 = new Bill();
        bill2.setId(2L);
        bill2.setPrice(new BigDecimal("500.00"));
        bill2.setStatus("PAID");
        bill2.setCreatedAt(LocalDateTime.now().minusDays(1));
        bill2.setAccount(testAccount);

        when(billRepository.findByAccount_IdOrderByCreatedAtDesc(1L))
                .thenReturn(List.of(testBill, bill2));

        // Act
        List<BillHistoryResponse> results = billService.getBillHistoryByUser(1L);

        // Assert
        assertThat(results).hasSize(2);
        assertThat(results.get(0).getBillId()).isEqualTo(1L);
        assertThat(results.get(0).getAmount()).isEqualByComparingTo(new BigDecimal("1000.00"));
        assertThat(results.get(0).getStatus()).isEqualTo("PENDING");
        assertThat(results.get(1).getBillId()).isEqualTo(2L);
        assertThat(results.get(1).getStatus()).isEqualTo("PAID");
    }

    @Test
    @DisplayName("Should return empty list when user has no bills")
    void testGetBillHistoryByUser_EmptyList() {
        // Arrange
        when(billRepository.findByAccount_IdOrderByCreatedAtDesc(999L))
                .thenReturn(List.of());

        // Act
        List<BillHistoryResponse> results = billService.getBillHistoryByUser(999L);

        // Assert
        assertThat(results).isEmpty();
    }

    @Test
    @DisplayName("Should order bill history by created date descending")
    void testGetBillHistoryByUser_OrderedByDate() {
        // Arrange
        Bill oldBill = new Bill();
        oldBill.setId(10L);
        oldBill.setPrice(new BigDecimal("100.00"));
        oldBill.setStatus("PAID");
        oldBill.setCreatedAt(LocalDateTime.now().minusDays(10));

        Bill recentBill = new Bill();
        recentBill.setId(20L);
        recentBill.setPrice(new BigDecimal("200.00"));
        recentBill.setStatus("PENDING");
        recentBill.setCreatedAt(LocalDateTime.now());

        when(billRepository.findByAccount_IdOrderByCreatedAtDesc(1L))
                .thenReturn(List.of(recentBill, oldBill));  // Already sorted

        // Act
        List<BillHistoryResponse> results = billService.getBillHistoryByUser(1L);

        // Assert
        assertThat(results).hasSize(2);
        assertThat(results.get(0).getBillId()).isEqualTo(20L);  // Recent first
        assertThat(results.get(1).getBillId()).isEqualTo(10L);  // Old last
    }
}