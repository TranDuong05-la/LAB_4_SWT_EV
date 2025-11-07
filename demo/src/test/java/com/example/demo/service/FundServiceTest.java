package com.example.demo.service;

import com.example.demo.entity.Account;
import com.example.demo.entity.Fund;
import com.example.demo.entity.Group;
import com.example.demo.entity.GroupMembers;
import com.example.demo.model.request.FundRequest;
import com.example.demo.reponsitory.FundRepository;
import com.example.demo.reponsitory.GroupMembersRepository;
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
import java.util.List;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicLong;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("FundService Unit Tests")
class FundServiceTest {

    @Mock
    private FundRepository fundRepository;

    @Mock
    private AuthenticationService authenticationService;

    @Mock
    private ModelMapper modelMapper;

    @Mock
    private GroupMembersRepository groupMembersRepository;

    @InjectMocks
    private FundService fundService;

    private Fund testFund;
    private GroupMembers testGroupMember;
    private Account testAccount;
    private Group testGroup;
    private FundRequest fundRequest;

    @BeforeEach
    void setUp() {
        // Setup test account
        testAccount = new Account();
        testAccount.setId(1L);
        testAccount.setUsername("testuser");
        testAccount.setEmail("test@example.com");
        testAccount.setRole("ADMIN");

        // Setup test group
        testGroup = new Group();
        testGroup.setId(1L);
        testGroup.setName("Test Group");

        // Setup test group member
        testGroupMember = new GroupMembers();
        testGroupMember.setGroupMemberId(1L);
        testGroupMember.setUser(testAccount);
        testGroupMember.setGroup(testGroup);
        testGroupMember.setPriceShare(40.0);
        testGroupMember.setDeleted(false);

        // Setup Fund entity
        testFund = new Fund();
        testFund.setFundId(1L);
        testFund.setAmount(new BigDecimal("5000.00"));
        testFund.setDescription("Group fund for expenses");
        testFund.setGroupMembers(testGroupMember);
        testFund.setCreatedAt(LocalDateTime.now());
        testFund.setDeleted(false);

        // Setup FundRequest
        fundRequest = new FundRequest();
        fundRequest.setAmount(new BigDecimal("5000.00"));
        fundRequest.setDescription("Group fund for expenses");
        fundRequest.setGroupMemberId(1L);
    }

    // ==================== CREATE FUND TESTS ====================

    @Test
    @DisplayName("Should create fund successfully with valid data")
    void testCreateFund_Success() {
        // Arrange
        when(groupMembersRepository.findById(1L)).thenReturn(Optional.of(testGroupMember));
        when(fundRepository.save(any(Fund.class))).thenAnswer(inv -> {
            Fund saved = inv.getArgument(0);
            saved.setFundId(1L);
            return saved;
        });

        // Act
        Fund result = fundService.createFund(fundRequest);

        // Assert
        assertThat(result).isNotNull();
        assertThat(result.getFundId()).isEqualTo(1L);
        assertThat(result.getAmount()).isEqualByComparingTo(new BigDecimal("5000.00"));
        assertThat(result.getDescription()).isEqualTo("Group fund for expenses");
        assertThat(result.getGroupMembers()).isEqualTo(testGroupMember);
        assertThat(result.isDeleted()).isFalse();
        assertThat(result.getCreatedAt()).isNotNull();
        verify(fundRepository).save(any(Fund.class));
    }

    @Test
    @DisplayName("Should throw exception when group member not found")
    void testCreateFund_GroupMemberNotFound() {
        // Arrange
        when(groupMembersRepository.findById(1L)).thenReturn(Optional.empty());

        // Act & Assert
        assertThatThrownBy(() -> fundService.createFund(fundRequest))
                .isInstanceOf(RuntimeException.class)
                .hasMessageContaining("Group member not found");

        verify(fundRepository, never()).save(any());
    }

    @Test
    @DisplayName("Should create fund with minimum valid amount (0.01)")
    void testCreateFund_MinimumAmount() {
        // Arrange
        fundRequest.setAmount(new BigDecimal("0.01"));

        when(groupMembersRepository.findById(1L)).thenReturn(Optional.of(testGroupMember));
        when(fundRepository.save(any(Fund.class))).thenAnswer(inv -> inv.getArgument(0));

        // Act
        Fund result = fundService.createFund(fundRequest);

        // Assert
        assertThat(result.getAmount()).isEqualByComparingTo(new BigDecimal("0.01"));
    }

    @Test
    @DisplayName("Should create fund without description (optional field)")
    void testCreateFund_NoDescription() {
        // Arrange
        fundRequest.setDescription(null);

        when(groupMembersRepository.findById(1L)).thenReturn(Optional.of(testGroupMember));
        when(fundRepository.save(any(Fund.class))).thenAnswer(inv -> inv.getArgument(0));

        // Act
        Fund result = fundService.createFund(fundRequest);

        // Assert
        assertThat(result.getDescription()).isNull();
        assertThat(result.getAmount()).isEqualByComparingTo(new BigDecimal("5000.00"));
    }

    @Test
    @DisplayName("Should create fund with large amount")
    void testCreateFund_LargeAmount() {
        // Arrange
        fundRequest.setAmount(new BigDecimal("999999.99"));

        when(groupMembersRepository.findById(1L)).thenReturn(Optional.of(testGroupMember));
        when(fundRepository.save(any(Fund.class))).thenAnswer(inv -> inv.getArgument(0));

        // Act
        Fund result = fundService.createFund(fundRequest);

        // Assert
        assertThat(result.getAmount()).isEqualByComparingTo(new BigDecimal("999999.99"));
    }

    // ==================== GET FUND TESTS ====================

    @Test
    @DisplayName("Should get all active funds")
    void testGetAllActiveFunds_Success() {
        // Arrange
        Fund fund2 = new Fund();
        fund2.setFundId(2L);
        fund2.setAmount(new BigDecimal("3000.00"));
        fund2.setDescription("Emergency Fund");
        fund2.setGroupMembers(testGroupMember);
        fund2.setDeleted(false);

        when(fundRepository.findByIsDeletedFalse()).thenReturn(List.of(testFund, fund2));

        // Act
        List<Fund> results = fundService.getAllActiveFunds();

        // Assert
        assertThat(results).hasSize(2);
        assertThat(results).extracting(Fund::getFundId).containsExactly(1L, 2L);
        assertThat(results).extracting(Fund::getAmount)
                .containsExactly(new BigDecimal("5000.00"), new BigDecimal("3000.00"));
    }

    @Test
    @DisplayName("Should return empty list when no active funds exist")
    void testGetAllActiveFunds_EmptyList() {
        // Arrange
        when(fundRepository.findByIsDeletedFalse()).thenReturn(List.of());

        // Act
        List<Fund> results = fundService.getAllActiveFunds();

        // Assert
        assertThat(results).isEmpty();
    }

    @Test
    @DisplayName("Should get fund by ID")
    void testGetFundById_Success() {
        // Arrange
        when(fundRepository.findByFundIdAndIsDeletedFalse(1L)).thenReturn(Optional.of(testFund));

        // Act
        Optional<Fund> result = fundService.getFundById(1L);

        // Assert
        assertThat(result).isPresent();
        assertThat(result.get().getFundId()).isEqualTo(1L);
        assertThat(result.get().getAmount()).isEqualByComparingTo(new BigDecimal("5000.00"));
        assertThat(result.get().getDescription()).isEqualTo("Group fund for expenses");
    }

    @Test
    @DisplayName("Should return empty when fund not found by ID")
    void testGetFundById_NotFound() {
        // Arrange
        when(fundRepository.findByFundIdAndIsDeletedFalse(999L)).thenReturn(Optional.empty());

        // Act
        Optional<Fund> result = fundService.getFundById(999L);

        // Assert
        assertThat(result).isEmpty();
    }

    @Test
    @DisplayName("Should not return deleted fund")
    void testGetFundById_DeletedFund() {
        // Arrange
        testFund.setDeleted(true);
        when(fundRepository.findByFundIdAndIsDeletedFalse(1L)).thenReturn(Optional.empty());

        // Act
        Optional<Fund> result = fundService.getFundById(1L);

        // Assert
        assertThat(result).isEmpty();
    }

    // ==================== UPDATE FUND TESTS ====================

    @Test
    @DisplayName("Should update fund successfully")
    void testUpdateFund_Success() {
        // Arrange
        FundRequest updateRequest = new FundRequest();
        updateRequest.setAmount(new BigDecimal("7000.00"));
        updateRequest.setDescription("Updated fund description");
        updateRequest.setGroupMemberId(1L);

        when(fundRepository.findByFundIdAndIsDeletedFalse(1L)).thenReturn(Optional.of(testFund));
        doAnswer(inv -> {
            Fund target = inv.getArgument(1);
            FundRequest source = inv.getArgument(0);
            target.setAmount(source.getAmount());
            target.setDescription(source.getDescription());
            return null;
        }).when(modelMapper).map(any(FundRequest.class), any(Fund.class));
        when(fundRepository.save(any(Fund.class))).thenAnswer(inv -> inv.getArgument(0));

        // Act
        Fund result = fundService.updateFund(1L, updateRequest);

        // Assert
        assertThat(result.getAmount()).isEqualByComparingTo(new BigDecimal("7000.00"));
        assertThat(result.getDescription()).isEqualTo("Updated fund description");
        verify(fundRepository).save(testFund);
    }

    @Test
    @DisplayName("Should throw exception when updating non-existent fund")
    void testUpdateFund_NotFound() {
        // Arrange
        when(fundRepository.findByFundIdAndIsDeletedFalse(999L)).thenReturn(Optional.empty());

        // Act & Assert
        assertThatThrownBy(() -> fundService.updateFund(999L, fundRequest))
                .isInstanceOf(RuntimeException.class)
                .hasMessageContaining("Fund entry not found");
    }

    @Test
    @DisplayName("Should update fund amount only")
    void testUpdateFund_AmountOnly() {
        // Arrange
        FundRequest updateRequest = new FundRequest();
        updateRequest.setAmount(new BigDecimal("8000.00"));
        updateRequest.setDescription("Group fund for expenses"); // Keep same
        updateRequest.setGroupMemberId(1L);

        when(fundRepository.findByFundIdAndIsDeletedFalse(1L)).thenReturn(Optional.of(testFund));
        doAnswer(inv -> {
            Fund target = inv.getArgument(1);
            FundRequest source = inv.getArgument(0);
            target.setAmount(source.getAmount());
            return null;
        }).when(modelMapper).map(any(FundRequest.class), any(Fund.class));
        when(fundRepository.save(any(Fund.class))).thenAnswer(inv -> inv.getArgument(0));

        // Act
        Fund result = fundService.updateFund(1L, updateRequest);

        // Assert
        assertThat(result.getAmount()).isEqualByComparingTo(new BigDecimal("8000.00"));
    }

    @Test
    @DisplayName("Should update fund description only")
    void testUpdateFund_DescriptionOnly() {
        // Arrange
        FundRequest updateRequest = new FundRequest();
        updateRequest.setAmount(new BigDecimal("5000.00")); // Keep same
        updateRequest.setDescription("New description");
        updateRequest.setGroupMemberId(1L);

        when(fundRepository.findByFundIdAndIsDeletedFalse(1L)).thenReturn(Optional.of(testFund));
        doAnswer(inv -> {
            Fund target = inv.getArgument(1);
            FundRequest source = inv.getArgument(0);
            target.setDescription(source.getDescription());
            return null;
        }).when(modelMapper).map(any(FundRequest.class), any(Fund.class));
        when(fundRepository.save(any(Fund.class))).thenAnswer(inv -> inv.getArgument(0));

        // Act
        Fund result = fundService.updateFund(1L, updateRequest);

        // Assert
        assertThat(result.getDescription()).isEqualTo("New description");
    }

    // ==================== DELETE FUND TESTS ====================

    @Test
    @DisplayName("Should soft delete fund successfully")
    void testSoftDeleteFund_Success() {
        // Arrange
        when(fundRepository.findByFundIdAndIsDeletedFalse(1L)).thenReturn(Optional.of(testFund));
        when(fundRepository.save(any(Fund.class))).thenAnswer(inv -> inv.getArgument(0));

        // Act
        fundService.softDeleteFund(1L);

        // Assert
        assertThat(testFund.isDeleted()).isTrue();
        verify(fundRepository).save(testFund);
    }

    @Test
    @DisplayName("Should throw exception when deleting non-existent fund")
    void testSoftDeleteFund_NotFound() {
        // Arrange
        when(fundRepository.findByFundIdAndIsDeletedFalse(999L)).thenReturn(Optional.empty());

        // Act & Assert
        assertThatThrownBy(() -> fundService.softDeleteFund(999L))
                .isInstanceOf(RuntimeException.class)
                .hasMessageContaining("Fund entry not found or already deleted");
    }

    @Test
    @DisplayName("Should throw exception when deleting already deleted fund")
    void testSoftDeleteFund_AlreadyDeleted() {
        // Arrange
        testFund.setDeleted(true);
        when(fundRepository.findByFundIdAndIsDeletedFalse(1L)).thenReturn(Optional.empty());

        // Act & Assert
        assertThatThrownBy(() -> fundService.softDeleteFund(1L))
                .isInstanceOf(RuntimeException.class)
                .hasMessageContaining("Fund entry not found or already deleted");
    }

    // ==================== EDGE CASES ====================

    @Test
    @DisplayName("Should handle fund with very long description (max 500 chars)")
    void testCreateFund_MaxDescriptionLength() {
        // Arrange
        String longDescription = "A".repeat(500); // Max allowed length
        fundRequest.setDescription(longDescription);

        when(groupMembersRepository.findById(1L)).thenReturn(Optional.of(testGroupMember));
        when(fundRepository.save(any(Fund.class))).thenAnswer(inv -> inv.getArgument(0));

        // Act
        Fund result = fundService.createFund(fundRequest);

        // Assert
        assertThat(result.getDescription()).hasSize(500);
    }

    @Test
    @DisplayName("Should create multiple funds for same group member")
    void testCreateFund_MultipleFundsForSameMember() {
        // Arrange
        when(groupMembersRepository.findById(1L)).thenReturn(Optional.of(testGroupMember));
        AtomicLong idCounter = new AtomicLong(1L);
        when(fundRepository.save(any(Fund.class))).thenAnswer(inv -> {
            Fund saved = inv.getArgument(0);
            saved.setFundId(idCounter.getAndIncrement());  // Auto-increment ID
            return saved;
        });

        // Act - Create fund 1
        Fund fund1 = fundService.createFund(fundRequest);

        // Act - Create fund 2
        FundRequest request2 = new FundRequest();
        request2.setAmount(new BigDecimal("3000.00"));
        request2.setDescription("Second fund");
        request2.setGroupMemberId(1L);

        Fund fund2 = fundService.createFund(request2);

        // Assert
        assertThat(fund1.getFundId()).isNotNull();
        assertThat(fund2.getFundId()).isNotNull();
        assertThat(fund1.getFundId()).isNotEqualTo(fund2.getFundId());
        verify(fundRepository, times(2)).save(any(Fund.class));
    }

    @Test
    @DisplayName("Should preserve fund creation timestamp after update")
    void testUpdateFund_PreserveCreatedAt() {
        // Arrange
        LocalDateTime originalCreatedAt = testFund.getCreatedAt();
        FundRequest updateRequest = new FundRequest();
        updateRequest.setAmount(new BigDecimal("6000.00"));
        updateRequest.setDescription("Updated");
        updateRequest.setGroupMemberId(1L);

        when(fundRepository.findByFundIdAndIsDeletedFalse(1L)).thenReturn(Optional.of(testFund));
        doAnswer(inv -> {
            Fund target = inv.getArgument(1);
            FundRequest source = inv.getArgument(0);
            target.setAmount(source.getAmount());
            // createdAt should NOT be changed
            return null;
        }).when(modelMapper).map(any(FundRequest.class), any(Fund.class));
        when(fundRepository.save(any(Fund.class))).thenAnswer(inv -> inv.getArgument(0));

        // Act
        Fund result = fundService.updateFund(1L, updateRequest);

        // Assert
        assertThat(result.getCreatedAt()).isEqualTo(originalCreatedAt);
    }

    @Test
    @DisplayName("Should get funds only for active (non-deleted) records")
    void testGetAllActiveFunds_OnlyNonDeleted() {
        // Arrange
        Fund activeFund = new Fund();
        activeFund.setFundId(1L);
        activeFund.setAmount(new BigDecimal("1000.00"));
        activeFund.setDeleted(false);

        Fund deletedFund = new Fund();
        deletedFund.setFundId(2L);
        deletedFund.setAmount(new BigDecimal("2000.00"));
        deletedFund.setDeleted(true);

        // Repository should only return non-deleted
        when(fundRepository.findByIsDeletedFalse()).thenReturn(List.of(activeFund));

        // Act
        List<Fund> results = fundService.getAllActiveFunds();

        // Assert
        assertThat(results).hasSize(1);
        assertThat(results).extracting(Fund::getFundId).containsExactly(1L);
        assertThat(results).noneMatch(Fund::isDeleted);
    }
}