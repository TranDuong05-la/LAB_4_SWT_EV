package com.example.demo.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;

@Entity
@Table(name = "GroupMembers")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class GroupMembers {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long groupMemberId;

    @ManyToOne
    @JoinColumn(name = "group_id", nullable = false)
    private Group group;

    @ManyToOne
    @JoinColumn(name = "account_id", nullable = false)
    private Account user;

    private String role;
    private Double priceShare;
    private String contractId;
    private String contractLink;
    private LocalDateTime joinedAt;
    private boolean deleted = false;

    @OneToMany(mappedBy = "groupMembers")
    private List<Vote> votes; // Nếu dùng Vote

    @OneToMany(mappedBy = "groupMembers")
    private List<Fund> funds; // Nếu dùng Vote

    public Long getUserId() {
        return user != null ? user.getId() : null;
    }

    public String getUsername() {
        return user != null ? user.getUsername() : null;
    }
}
