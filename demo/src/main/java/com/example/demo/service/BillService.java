package com.example.demo.service;

import com.example.demo.entity.*;
import com.example.demo.model.request.BillRequest;
import com.example.demo.model.response.BillHistoryResponse;
import com.example.demo.reponsitory.BikeRepository;
import com.example.demo.reponsitory.BillRepository;
import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.*;

@Service
@RequiredArgsConstructor
public class BillService {

    private final BillRepository billRepository;
    private final BikeRepository bikeRepository; // To find the associated Vehicle (Bike)
    private final AuthenticationService authenticationService; // For authorization checks
    private final ModelMapper modelMapper;

    // Helper for basic admin/owner check (example, implement based on your roles)
    private boolean isAdminOrBikeOwner(Bike bike) {
        // In a real app, you'd get the current user's roles/id
        // and compare with bike.getAccount().getId() or check for ADMIN role
        // For now, let's assume if current user is the owner OR is an admin, they pass.
        // This is a placeholder for actual security implementation.
        return true; // Placeholder: always allow for now, but in real app, implement specific logic
    }

    @Transactional
    public Bill createBill(BillRequest billRequest) {
        Bike vehicle = bikeRepository.findByIdAndIsDeletedFalse(billRequest.getVehicleId())
                .orElseThrow(() -> new RuntimeException("Vehicle not found with ID: " + billRequest.getVehicleId()));
        Account account = authenticationService.getCurrentAccount();
        Bill bill = new Bill();
        bill.setVehicle(vehicle);
        bill.setType(billRequest.getType());
        bill.setPrice(billRequest.getPrice());
        bill.setCreatedAt(LocalDateTime.now());
        bill.setStatus(billRequest.getStatus());
        bill.setDeleted(false);
        bill.setAccount(account);

        return billRepository.save(bill);
    }


    public List<Bill> getAllActiveBills() {
        // Authorization: Only admins or relevant parties might see all bills
//         if (!authenticationService.getCurreentAccount().getRole().equals("ADMIN")) {
//             throw new RuntimeException("Unauthorized: Only administrators can view all bills.");
//         }
        return billRepository.findByIsDeletedFalse();
    }

    public Optional<Bill> getBillById(Long id) {
        Optional<Bill> bill = billRepository.findByIdAndIsDeletedFalse(id);
        // Authorization: Check if the current user has access to this specific bill (e.g., is the bike owner/renter)
        // if (bill.isPresent() && !isAdminOrBikeOwner(bill.get().getVehicle())) {
        //     throw new RuntimeException("Unauthorized: You do not have permission to view this bill.");
        // }
        return bill;
    }

    public List<Bill> getBillsForVehicle(Long vehicleId) {
        Bike vehicle = bikeRepository.findByIdAndIsDeletedFalse(vehicleId)
                .orElseThrow(() -> new RuntimeException("Vehicle not found with ID: " + vehicleId));

        // Authorization: Only admins or the owner of the bike should see its bills
        // if (!isAdminOrBikeOwner(vehicle)) {
        //     throw new RuntimeException("Unauthorized: You do not have permission to view bills for this vehicle.");
        // }
        return billRepository.findByVehicleAndIsDeletedFalse(vehicle);
    }

    @Transactional
    public Bill updateBill(Long id, BillRequest billRequest) {
        Bill existingBill = billRepository.findByIdAndIsDeletedFalse(id)
                .orElseThrow(() -> new RuntimeException("Bill not found with ID: " + id));

        Bike vehicle = bikeRepository.findByIdAndIsDeletedFalse(billRequest.getVehicleId())
                .orElseThrow(() -> new RuntimeException("Vehicle not found with ID: " + billRequest.getVehicleId()));

        // Authorization check
        if (!isAdminOrBikeOwner(existingBill.getVehicle())) {
            throw new RuntimeException("Unauthorized: You cannot update this bill.");
        }

        // Map fields from request DTO except vehicle
        modelMapper.map(billRequest, existingBill);

        // Update vehicle reference if changed
        if (!Objects.equals(existingBill.getVehicle().getId(), billRequest.getVehicleId())) {
            existingBill.setVehicle(vehicle);
        }

        return billRepository.save(existingBill);
    }


    @Transactional
    public void softDeleteBill(Long id) {
        billRepository.findByIdAndIsDeletedFalse(id)
                .ifPresentOrElse(bill -> {
                    // Authorization check: Only admins or the owner of the bike might be able to delete bills
                    // if (!isAdminOrBikeOwner(bill.getVehicle())) {
                    //     throw new RuntimeException("Unauthorized: You do not have permission to delete bills for this vehicle.");
                    // }
                    bill.setDeleted(true);
                    billRepository.save(bill);
                }, () -> {
                    throw new RuntimeException("Bill not found or already deleted with ID: " + id);
                });
    }


    /**
     * Tính tiền hóa đơn dựa trên tỉ lệ sở hữu của các thành viên trong nhóm xe
     */
    public Map<Long, Double> calculateBillSplit(Long billId) {
        Bill bill = billRepository.findById(billId)
                .orElseThrow(() -> new RuntimeException("Bill not found"));

        Bike bike = bill.getVehicle();
        if (bike == null || bike.getGroups() == null || bike.getGroups().isEmpty()) {
            throw new RuntimeException("Không tìm thấy nhóm cho chiếc xe này");
        }

        // Chọn nhóm để tính (ví dụ nhóm đầu tiên chưa xóa)
        Group group = bike.getGroups().stream()
                .filter(g -> !g.isDeleted())
                .findFirst()
                .orElseThrow(() -> new RuntimeException("Không có nhóm hợp lệ cho xe"));

        List<GroupMembers> members = group.getMembers().stream()
                .filter(m -> !m.isDeleted())
                .toList();

        double totalShare = members.stream()
                .mapToDouble(m -> m.getPriceShare() != null ? m.getPriceShare() : 0)
                .sum();

        if (totalShare <= 0) {
            throw new RuntimeException("Tổng tỉ lệ sở hữu phải > 0");
        }

        double totalPrice = bill.getPrice().doubleValue();
        Map<Long, Double> memberPayments = new HashMap<>();

        for (GroupMembers m : members) {
            double share = m.getPriceShare() != null ? m.getPriceShare() : 0;
            double amount = totalPrice * (share / totalShare); // chuẩn hóa nếu tổng share != 1
            memberPayments.put(m.getUser().getId(), amount);
        }

        return memberPayments; // key=userId, value=số tiền
    }

    public List<BillHistoryResponse> getBillHistoryByUser(Long userId) {
        List<Bill> bills = billRepository.findByAccount_IdOrderByCreatedAtDesc(userId);

        return bills.stream().map(bill -> {
            BillHistoryResponse response = new BillHistoryResponse();
            response.setBillId(bill.getId());
            response.setAmount(bill.getPrice());
            response.setStatus(bill.getStatus());
            response.setCreatedAt(bill.getCreatedAt());
            return response;
        }).toList();
    }
}