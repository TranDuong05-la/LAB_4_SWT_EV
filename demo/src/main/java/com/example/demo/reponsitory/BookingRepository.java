package com.example.demo.reponsitory;

import com.example.demo.entity.Booking;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface BookingRepository extends JpaRepository<Booking, Long> {

    // ==================== BASIC CRUD OPERATIONS ====================

    Optional<Booking> findByIdAndIsDeletedFalse(Long id);

    List<Booking> findByIsDeletedFalseOrderByStartTimeDesc();


    // ==================== USER BOOKINGS ====================

    List<Booking> findByUser_IdAndIsDeletedFalseOrderByStartTimeDesc(Long userId);

    Optional<Booking> findByIdAndUser_IdAndIsDeletedFalse(Long id, Long userId);

    @Query("SELECT COUNT(b) FROM Booking b WHERE b.user.id = :userId " +
            "AND b.status <> 'CANCELLED' " +
            "AND b.isDeleted = false")
    long countActiveBookingsByUser(@Param("userId") Long userId);


    // ==================== VEHICLE BOOKINGS ====================

    List<Booking> findByVehicle_IdAndIsDeletedFalseOrderByStartTimeDesc(Long vehicleId);

    @Query("SELECT COUNT(b) FROM Booking b WHERE b.vehicle.id = :vehicleId " +
            "AND b.status <> 'CANCELLED' " +
            "AND b.isDeleted = false")
    long countActiveBookingsByVehicle(@Param("vehicleId") Long vehicleId);


    // ==================== SLOT AVAILABILITY CHECK ====================

    @Query("SELECT b FROM Booking b WHERE b.vehicle.id = :vehicleId " +
            "AND b.timeSlot = :timeSlot " +
            "AND FUNCTION('DATE', b.startTime) = :bookingDate " +
            "AND b.status <> 'CANCELLED' " +
            "AND b.isDeleted = false")
    Optional<Booking> findActiveBookingByVehicleAndSlot(
            @Param("vehicleId") Long vehicleId,
            @Param("timeSlot") String timeSlot,
            @Param("bookingDate") LocalDate bookingDate
    );

    @Query("SELECT CASE WHEN COUNT(b) > 0 THEN true ELSE false END FROM Booking b " +
            "WHERE b.user.id = :userId " +
            "AND b.vehicle.id = :vehicleId " +
            "AND b.timeSlot = :timeSlot " +
            "AND FUNCTION('DATE', b.startTime) = :bookingDate " +
            "AND b.status <> 'CANCELLED' " +
            "AND b.isDeleted = false")
    boolean existsUserBookingForSlot(
            @Param("userId") Long userId,
            @Param("vehicleId") Long vehicleId,
            @Param("timeSlot") String timeSlot,
            @Param("bookingDate") LocalDate bookingDate
    );


    // ==================== MONTHLY QUOTA CALCULATION ====================

    @Query("SELECT COUNT(b) FROM Booking b WHERE b.user.id = :userId " +
            "AND b.vehicle.id = :vehicleId " +
            "AND FUNCTION('YEAR', b.startTime) = :year " +
            "AND FUNCTION('MONTH', b.startTime) = :month " +
            "AND b.status <> 'CANCELLED' " +
            "AND b.isDeleted = false")
    long countUserBookingsInMonth(
            @Param("userId") Long userId,
            @Param("vehicleId") Long vehicleId,
            @Param("year") int year,
            @Param("month") int month
    );

    @Query("SELECT b FROM Booking b WHERE b.user.id = :userId " +
            "AND b.vehicle.id = :vehicleId " +
            "AND FUNCTION('YEAR', b.startTime) = :year " +
            "AND FUNCTION('MONTH', b.startTime) = :month " +
            "AND b.isDeleted = false " +
            "ORDER BY b.startTime DESC")
    List<Booking> findUserBookingsInMonth(
            @Param("userId") Long userId,
            @Param("vehicleId") Long vehicleId,
            @Param("year") int year,
            @Param("month") int month
    );

    @Query("SELECT b FROM Booking b WHERE b.vehicle.id = :vehicleId " +
            "AND FUNCTION('YEAR', b.startTime) = :year " +
            "AND FUNCTION('MONTH', b.startTime) = :month " +
            "AND b.isDeleted = false " +
            "ORDER BY b.startTime ASC")
    List<Booking> findVehicleBookingsByMonth(
            @Param("vehicleId") Long vehicleId,
            @Param("year") int year,
            @Param("month") int month
    );


    // ==================== UPCOMING & PAST BOOKINGS ====================

    @Query("SELECT b FROM Booking b WHERE b.user.id = :userId " +
            "AND b.startTime >= :now " +
            "AND b.status IN ('REQUESTED', 'CONFIRMED', 'CHECKED_IN') " +
            "AND b.isDeleted = false " +
            "ORDER BY b.startTime ASC")
    List<Booking> findUserUpcomingBookings(
            @Param("userId") Long userId,
            @Param("now") Instant now
    );

    @Query("SELECT b FROM Booking b WHERE b.user.id = :userId " +
            "AND b.startTime < :now " +
            "AND b.isDeleted = false " +
            "ORDER BY b.startTime DESC")
    List<Booking> findUserPastBookings(
            @Param("userId") Long userId,
            @Param("now") Instant now
    );

    @Query("SELECT b FROM Booking b WHERE b.vehicle.id = :vehicleId " +
            "AND b.startTime >= :now " +
            "AND b.status IN ('REQUESTED', 'CONFIRMED', 'CHECKED_IN') " +
            "AND b.isDeleted = false " +
            "ORDER BY b.startTime ASC")
    List<Booking> findVehicleUpcomingBookings(
            @Param("vehicleId") Long vehicleId,
            @Param("now") Instant now
    );


    // ==================== STATUS-BASED QUERIES ====================

    List<Booking> findByStatusAndIsDeletedFalseOrderByStartTimeDesc(String status);

    @Query("SELECT b FROM Booking b WHERE b.user.id = :userId " +
            "AND b.status = :status " +
            "AND b.isDeleted = false " +
            "ORDER BY b.startTime DESC")
    List<Booking> findUserBookingsByStatus(
            @Param("userId") Long userId,
            @Param("status") String status
    );

    @Query("SELECT b FROM Booking b WHERE b.vehicle.id = :vehicleId " +
            "AND b.status = :status " +
            "AND b.isDeleted = false " +
            "ORDER BY b.startTime DESC")
    List<Booking> findVehicleBookingsByStatus(
            @Param("vehicleId") Long vehicleId,
            @Param("status") String status
    );


    // ==================== DATE RANGE QUERIES ====================

    @Query("SELECT b FROM Booking b WHERE b.startTime >= :startDate " +
            "AND b.endTime <= :endDate " +
            "AND b.isDeleted = false " +
            "ORDER BY b.startTime ASC")
    List<Booking> findBookingsInDateRange(
            @Param("startDate") Instant startDate,
            @Param("endDate") Instant endDate
    );

    @Query("SELECT b FROM Booking b WHERE b.user.id = :userId " +
            "AND b.startTime >= :startDate " +
            "AND b.endTime <= :endDate " +
            "AND b.isDeleted = false " +
            "ORDER BY b.startTime ASC")
    List<Booking> findUserBookingsInDateRange(
            @Param("userId") Long userId,
            @Param("startDate") Instant startDate,
            @Param("endDate") Instant endDate
    );

    @Query("SELECT b FROM Booking b WHERE b.vehicle.id = :vehicleId " +
            "AND b.startTime >= :startDate " +
            "AND b.endTime <= :endDate " +
            "AND b.isDeleted = false " +
            "ORDER BY b.startTime ASC")
    List<Booking> findVehicleBookingsInDateRange(
            @Param("vehicleId") Long vehicleId,
            @Param("startDate") Instant startDate,
            @Param("endDate") Instant endDate
    );


    // ==================== GROUP BOOKINGS ====================

    @Query("SELECT b FROM Booking b WHERE b.group.id = :groupId " +
            "AND b.isDeleted = false " +
            "ORDER BY b.startTime DESC")
    List<Booking> findGroupBookings(@Param("groupId") Long groupId);

    @Query("SELECT COUNT(b) FROM Booking b WHERE b.group.id = :groupId " +
            "AND b.status <> 'CANCELLED' " +
            "AND b.isDeleted = false")
    long countGroupBookings(@Param("groupId") Long groupId);


    // ==================== STATISTICS & REPORTING ====================

    /**
     * ✅ FIX: Đếm booking theo status
     */
    @Query("SELECT b.status, COUNT(b) FROM Booking b " +
            "WHERE b.isDeleted = false " +
            "GROUP BY b.status")
    List<Object[]> countBookingsByStatus();

    /**
     * ✅ FIX: Đếm booking theo vehicle
     * Sửa từ vehicle.plate → vehicle.brand và vehicle.model
     */
    @Query("SELECT b.vehicle.id, b.vehicle.brand, b.vehicle.model, COUNT(b) FROM Booking b " +
            "WHERE b.status <> 'CANCELLED' " +
            "AND b.isDeleted = false " +
            "GROUP BY b.vehicle.id, b.vehicle.brand, b.vehicle.model " +
            "ORDER BY COUNT(b) DESC")
    List<Object[]> countBookingsByVehicle();

    /**
     * ✅ FIX: Đếm booking theo user
     */
    @Query("SELECT b.user.id, b.user.username, COUNT(b) FROM Booking b " +
            "WHERE b.status <> 'CANCELLED' " +
            "AND b.isDeleted = false " +
            "GROUP BY b.user.id, b.user.username " +
            "ORDER BY COUNT(b) DESC")
    List<Object[]> countBookingsByUser();

    /**
     * ✅ FIX: Top users
     */
    @Query(value = "SELECT b.user.id, b.user.username, COUNT(b) FROM Booking b " +
            "WHERE b.status <> 'CANCELLED' " +
            "AND b.isDeleted = false " +
            "GROUP BY b.user.id, b.user.username " +
            "ORDER BY COUNT(b) DESC")
    List<Object[]> findTopUsersByBookingCount();


    // ==================== MAINTENANCE DAY CHECK ====================

    @Query("SELECT b FROM Booking b WHERE FUNCTION('DAY', b.startTime) = 15 " +
            "AND b.isDeleted = false")
    List<Booking> findBookingsOnMaintenanceDay();

    @Query("SELECT CASE WHEN COUNT(b) > 0 THEN true ELSE false END FROM Booking b " +
            "WHERE FUNCTION('DATE', b.startTime) = :date " +
            "AND b.status <> 'CANCELLED' " +
            "AND b.isDeleted = false")
    boolean existsBookingOnDate(@Param("date") LocalDate date);
}


