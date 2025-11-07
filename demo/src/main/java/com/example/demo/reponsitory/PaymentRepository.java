package com.example.demo.reponsitory; // Adjust package

import com.example.demo.entity.Payment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface PaymentRepository extends JpaRepository<Payment, Long> {

    Optional<Payment> findByPaymentIdAndStatusIsNot(Long paymentId, String statusToExclude);

    List<Payment> findByStatusIsNot(String statusToExclude);

    // Dùng account.id thay cho userId
    List<Payment> findByAccount_IdAndStatusIsNot(Long userId, String statusToExclude);

    // Dùng bill.id thay cho billId
    List<Payment> findByBill_IdAndStatusIsNot(Long billId, String statusToExclude);
}
