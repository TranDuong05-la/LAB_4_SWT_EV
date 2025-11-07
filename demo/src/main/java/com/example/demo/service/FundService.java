package com.example.demo.service;

//import com.example.demo.dto.FundRequest;
import com.example.demo.entity.Account;
import com.example.demo.entity.Fund;
import com.example.demo.entity.GroupMembers;
import com.example.demo.model.request.FundRequest;
import com.example.demo.reponsitory.FundRepository;
import com.example.demo.reponsitory.GroupMembersRepository;
import com.example.demo.reponsitory.GroupRepository;
import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class FundService {

    private final FundRepository fundRepository;
    private final AuthenticationService authenticationService;
    private final ModelMapper modelMapper;
    private final GroupMembersRepository groupMembersRepository;
    // Helper: Only ADMIN can manage funds
//    private void checkIfAdmin() {
//        Account currentAccount = authenticationService.getCurrentAccount();
//        if (currentAccount == null || !Objects.equals(currentAccount.getRole(), "ADMIN")) {
//            throw new RuntimeException("Unauthorized: Only administrators can manage funds.");
//        }
//    }

    @Transactional
    public Fund createFund(FundRequest fundRequest) {
        GroupMembers member = groupMembersRepository.findById(fundRequest.getGroupMemberId())
                .orElseThrow(() -> new RuntimeException("Group member not found with ID: " + fundRequest.getGroupMemberId()));

        Fund fund = new Fund();
        fund.setAmount(fundRequest.getAmount());
        fund.setDescription(fundRequest.getDescription());
        fund.setCreatedAt(LocalDateTime.now());
        fund.setGroupMembers(member);
        fund.setDeleted(false);

        return fundRepository.save(fund);
    }


    public List<Fund> getAllActiveFunds() {
//        checkIfAdmin(); // Authorization
        return fundRepository.findByIsDeletedFalse();
    }

    public Optional<Fund> getFundById(Long id) {
//        checkIfAdmin(); // Authorization
        return fundRepository.findByFundIdAndIsDeletedFalse(id);
    }

    @Transactional
    public Fund updateFund(Long id, FundRequest fundRequest) {
//        checkIfAdmin(); // Authorization

        return fundRepository.findByFundIdAndIsDeletedFalse(id)
                .map(existingFund -> {
                    modelMapper.map(fundRequest, existingFund);
                    return fundRepository.save(existingFund);
                })
                .orElseThrow(() -> new RuntimeException("Fund entry not found with ID: " + id));
    }

    @Transactional
    public void softDeleteFund(Long id) {
//        checkIfAdmin(); // Authorization

        fundRepository.findByFundIdAndIsDeletedFalse(id)
                .ifPresentOrElse(fund -> {
                    fund.setDeleted(true);
                    fundRepository.save(fund);
                }, () -> {
                    throw new RuntimeException("Fund entry not found or already deleted with ID: " + id);
                });
    }

}
