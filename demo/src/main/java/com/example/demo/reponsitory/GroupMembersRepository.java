package com.example.demo.reponsitory;
import com.example.demo.entity.GroupMembers;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface GroupMembersRepository extends JpaRepository<GroupMembers, Long> {

    // Tìm member theo ID và chưa bị xóa
    Optional<GroupMembers> findByGroupMemberIdAndDeletedFalse(Long groupMemberId);

    // Tìm tất cả members của group
    List<GroupMembers> findByGroup_IdAndDeletedFalseOrderByJoinedAtAsc(Long groupId);

    // Tìm tất cả groups của user
    List<GroupMembers> findByUser_IdAndDeletedFalse(Long userId);

    // Tìm member cụ thể trong group
    Optional<GroupMembers> findByGroup_IdAndUser_IdAndDeletedFalse(Long groupId, Long userId);

    // Kiểm tra user có phải member của group không
    @Query("SELECT CASE WHEN COUNT(gm) > 0 THEN true ELSE false END FROM GroupMembers gm " +
            "WHERE gm.group.id = :groupId " +
            "AND gm.user.id = :userId " +
            "AND gm.deleted = false")
    boolean isUserMemberOfGroup(@Param("groupId") Long groupId, @Param("userId") Long userId);

    // Đếm số members trong group
    @Query("SELECT COUNT(gm) FROM GroupMembers gm " +
            "WHERE gm.group.id = :groupId " +
            "AND gm.deleted = false")
    long countMembersByGroupId(@Param("groupId") Long groupId);

    // Tính tổng price share trong group
    @Query("SELECT COALESCE(SUM(gm.priceShare), 0) FROM GroupMembers gm " +
            "WHERE gm.group.id = :groupId " +
            "AND gm.deleted = false")
    Double sumPriceShareByGroupId(@Param("groupId") Long groupId);

    // Xóa tất cả members của group (soft delete)
    @Query("UPDATE GroupMembers gm SET gm.deleted = true " +
            "WHERE gm.group.id = :groupId")
    void softDeleteAllByGroupId(@Param("groupId") Long groupId);
}
