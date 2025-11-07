package com.example.demo.entity;

import jakarta.persistence.*;
import lombok.Data;

import java.time.LocalDateTime;

@Entity
@Table(name = "Vote")
@Data
public class Vote {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "vote_id")
    private Long voteId;

    // ✅ Mỗi Vote thuộc về một GroupMember
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "group_member_id", nullable = false)
    private GroupMembers groupMembers;

    private String voteName;
    private String type; // e.g., "YES_NO", "MULTIPLE_CHOICE"
    private String result;
    private String proofLink;
    private LocalDateTime createdAt = LocalDateTime.now();
    private LocalDateTime closedAt;
    private boolean isDeleted = false;
}
