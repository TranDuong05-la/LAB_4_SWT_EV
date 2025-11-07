package com.example.demo.reponsitory;

import com.example.demo.entity.Fund;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface FundRepository extends JpaRepository<Fund, Long> {
    List<Fund> findByIsDeletedFalse();
    Optional<Fund> findByFundIdAndIsDeletedFalse(Long fundId);
    // You might add methods to find funds by user, by group, or by date range if those relationships were in the entity.
}