package com.example.demo.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.time.LocalDateTime;

@Entity
@Table(name = "Booking")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Booking {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "booking_id")
    private Long id;
    // Thời gian đặt/khung thời gian
    @Column(name = "start_time", nullable = false)
    private Instant startTime;

    @Column(name = "end_time", nullable = false)
    private Instant endTime;

    // Optional: chuỗi mô tả slot (ví dụ "08:00-10:00")
    private String timeSlot;
    private String timeLabel;

    // Dự kiến km (do user nhập khi đặt)
    private double expectedKm;

    // Trạng thái booking (REQUESTED/CONFIRMED/CANCELLED/CHECKED_OUT/CHECKED_IN/COMPLETED)
    private String status;

    // Cờ xóa mềm
    private boolean isDeleted = false;

    // Thời điểm tạo bản ghi
    @Column(name = "created_at", nullable = false)
    private Instant createdAt = Instant.now();

    @ManyToOne
    @JoinColumn(name = "vehicle_id", nullable = false)
    private Bike vehicle;

    @ManyToOne
    @JoinColumn(name = "user_id", nullable = false)
    private Account user;
    // --- Nếu cần, liên kết tới Group (nhóm đồng sở hữu) ---
    @ManyToOne
    @JoinColumn(name = "group_id")
    @JsonIgnore
    private Group group;

}
