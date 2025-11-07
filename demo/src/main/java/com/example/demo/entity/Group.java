package com.example.demo.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "Groups")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Group {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "group_id")
    private Long id;

    @ManyToOne
    @JoinColumn(name = "vehicle_id", nullable = false)
    private Bike vehicle;

    @ManyToOne
    @JoinColumn(name = "user_id", nullable = false)
    private Account creator;

    @Column(name = "name", nullable = false)
    private String name;

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt = LocalDateTime.now();

    @Column(name = "is_deleted", nullable = false)
    private boolean isDeleted = false;

    @OneToMany(mappedBy = "group")
//    private List<GroupMembers> members;
    private List<GroupMembers> members = new ArrayList<>();
    public Long getVehicleId() {
        return vehicle != null ? vehicle.getId() : null;
    }

    public Long getCreatorId() {
        return creator != null ? creator.getId() : null;
    }

}
