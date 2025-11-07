package com.example.demo.reponsitory;
import com.example.demo.entity.Bike;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface BikeRepository extends JpaRepository<Bike, Long> {

    // Tìm bike theo ID và chưa bị xóa
    Optional<Bike> findByIdAndIsDeletedFalse(Long id);

    // Tìm tất cả bikes chưa bị xóa
    List<Bike> findByIsDeletedFalse();

    // Tìm bikes theo brand
    List<Bike> findByBrandContainingIgnoreCaseAndIsDeletedFalse(String brand);

    // Tìm bikes theo license plate
    @Query("SELECT b FROM Bike b WHERE LOWER(b.licenseState) LIKE LOWER(CONCAT('%', :plate, '%')) " +
            "AND b.isDeleted = false")
    List<Bike> findByLicensePlateContaining(@Param("plate") String plate);

    // Tìm bikes theo status
    List<Bike> findByStatusAndIsDeletedFalse(String status);

    // Kiểm tra license plate đã tồn tại chưa
    @Query("SELECT CASE WHEN COUNT(b) > 0 THEN true ELSE false END FROM Bike b " +
            "WHERE LOWER(b.licenseState) = LOWER(:plate) AND b.isDeleted = false")
    boolean existsByLicensePlate(@Param("plate") String plate);

    // Lấy bikes của user (thông qua groups)
    @Query("SELECT DISTINCT b FROM Bike b " +
            "JOIN b.groups g " +
            "JOIN g.members gm " +
            "WHERE gm.user.id = :userId " +
            "AND b.isDeleted = false " +
            "AND g.isDeleted = false " +
            "AND gm.deleted = false")
    List<Bike> findBikesByUserId(@Param("userId") Long userId);
}