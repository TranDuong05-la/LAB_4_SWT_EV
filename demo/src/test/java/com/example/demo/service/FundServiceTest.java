package com.example.demo.service;

import com.example.demo.entity.*;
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
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("FundService - Main Flow Tests")
class FundServiceTest {

    @Mock private FundRepository fundRepository;
    @Mock private AuthenticationService authenticationService;
    @Mock private ModelMapper modelMapper;
    @Mock private GroupMembersRepository groupMembersRepository;

    @InjectMocks
    private FundService fundService;

    private Fund testFund;
    private GroupMembers testGroupMember;
    private FundRequest fundRequest;

    @BeforeEach
    void setUp() {
        testGroupMember = new GroupMembers();
        testGroupMember.setGroupMemberId(1L);

        testFund = new Fund();
        testFund.setFundId(1L);
        testFund.setAmount(new BigDecimal("5000.00"));
        testFund.setDescription("Group fund");
        testFund.setGroupMembers(testGroupMember);
        testFund.setDeleted(false);

        fundRequest = new FundRequest();
        fundRequest.setAmount(new BigDecimal("5000.00"));
        fundRequest.setDescription("Group fund");
        fundRequest.setGroupMemberId(1L);
    }

    // ==================== ❌ EXPECTED vs ACTUAL ====================

    @Test
    @DisplayName("Fund amount validation")
    void testFundAmount() {
        when(groupMembersRepository.findById(1L)).thenReturn(Optional.of(testGroupMember));
        when(fundRepository.save(any(Fund.class))).thenAnswer(inv -> {
            Fund saved = inv.getArgument(0);
            saved.setFundId(1L);
            saved.setAmount(new BigDecimal("5000.00"));
            return saved;
        });

        Fund result = fundService.createFund(fundRequest);

        assertEquals(new BigDecimal("10000.00"), result.getAmount(), "Fund amount mismatch");
    }

    // ==================== ✅ PASSING TESTS ====================

    @Test
    @DisplayName("Create fund successfully")
    void testCreateFund_Success() {
        when(groupMembersRepository.findById(1L)).thenReturn(Optional.of(testGroupMember));
        when(fundRepository.save(any(Fund.class))).thenAnswer(inv -> {
            Fund saved = inv.getArgument(0);
            saved.setFundId(1L);
            return saved;
        });

        Fund result = fundService.createFund(fundRequest);

        assertThat(result).isNotNull();
        assertThat(result.getAmount()).isEqualByComparingTo(new BigDecimal("5000.00"));
    }

    @Test
    @DisplayName("Get all active funds")
    void testGetAllActiveFunds() {
        when(fundRepository.findByIsDeletedFalse()).thenReturn(List.of(testFund));

        List<Fund> results = fundService.getAllActiveFunds();

        assertThat(results).hasSize(1);
    }

    @Test
    @DisplayName("Reject fund creation when group member not found")
    void testCreateFund_GroupMemberNotFound() {
        when(groupMembersRepository.findById(1L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> fundService.createFund(fundRequest))
                .isInstanceOf(RuntimeException.class)
                .hasMessageContaining("Group member not found");
    }
}