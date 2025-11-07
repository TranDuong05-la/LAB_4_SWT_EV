package com.example.demo.reponsitory;

import com.example.demo.entity.Bike;
import com.example.demo.entity.Bill;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface BillRepository extends JpaRepository<Bill, Long> {
    List<Bill> findByIsDeletedFalse();

    Optional<Bill> findByIdAndIsDeletedFalse(Long id); // dùng 'id', đúng với entity

    List<Bill> findByVehicleAndIsDeletedFalse(Bike vehicle);

    List<Bill> findByAccount_IdOrderByCreatedAtDesc(Long userId);
}
