package com.example.demo.reponsitory;

import com.example.demo.entity.Group;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface GroupRepository extends JpaRepository<Group, Long> {

    // Tìm group theo ID và chưa bị xóa
    Optional<Group> findByIdAndIsDeletedFalse(Long id);

    // Tìm tất cả groups chưa bị xóa
    List<Group> findByIsDeletedFalseOrderByCreatedAtDesc();

    // Tìm group theo vehicle ID
    Optional<Group> findByVehicle_IdAndIsDeletedFalse(Long vehicleId);

    // Tìm groups theo creator ID
    List<Group> findByCreator_IdAndIsDeletedFalseOrderByCreatedAtDesc(Long creatorId);

    // Tìm group theo tên
    List<Group> findByNameContainingIgnoreCaseAndIsDeletedFalse(String name);

    // Kiểm tra vehicle đã có group chưa
    @Query("SELECT CASE WHEN COUNT(g) > 0 THEN true ELSE false END FROM Group g " +
            "WHERE g.vehicle.id = :vehicleId AND g.isDeleted = false")
    boolean existsByVehicleId(@Param("vehicleId") Long vehicleId);

    // Lấy groups mà user là member
    @Query("SELECT DISTINCT g FROM Group g " +
            "JOIN g.members m " +
            "WHERE m.user.id = :userId " +
            "AND g.isDeleted = false " +
            "AND m.deleted = false " +
            "ORDER BY g.createdAt DESC")
    List<Group> findGroupsByUserId(@Param("userId") Long userId);
}
