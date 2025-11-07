package com.example.demo.service;
import com.example.demo.entity.Account;
import com.example.demo.entity.Group;
import com.example.demo.entity.GroupMembers;
import com.example.demo.exception.exceptions.DuplicateResourceException;
import com.example.demo.exception.exceptions.InvalidRequestException;
import com.example.demo.exception.exceptions.ResourceNotFoundException;
import com.example.demo.model.request.GroupMemberRequest;
import com.example.demo.model.response.GroupMemberResponse;
import com.example.demo.reponsitory.AuthenticationRepository;
import com.example.demo.reponsitory.GroupMembersRepository;
import com.example.demo.reponsitory.GroupRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class GroupMemberService {

    @Autowired
    private final GroupMembersRepository groupMembersRepository;
    @Autowired
    private final GroupRepository groupRepository;
    @Autowired
    private final AuthenticationRepository authenticationRepository;

    /**
     * Thêm member vào group
     */
    @Transactional
    public GroupMemberResponse addMember(GroupMemberRequest request) {
        log.info("Adding member {} to group {}", request.getUserId(), request.getGroupId());

        // Validate group exists
        Group group = groupRepository.findByIdAndIsDeletedFalse(request.getGroupId())
                .orElseThrow(() -> new ResourceNotFoundException("Group not found with id: " + request.getGroupId()));

        // Validate user exists
        Account user = authenticationRepository.findAccountById(request.getUserId());
        if (user == null) {
            throw new ResourceNotFoundException("User not found with id: " + request.getUserId());
        }

        // Check if user already in group
        if (groupMembersRepository.isUserMemberOfGroup(request.getGroupId(), request.getUserId())) {
            throw new DuplicateResourceException("User is already a member of this group");
        }

        // Validate total price share
        Double currentTotal = groupMembersRepository.sumPriceShareByGroupId(request.getGroupId());
        double newTotal = (currentTotal != null ? currentTotal : 0.0) + (request.getPriceShare() != null ? request.getPriceShare() : 0.0);

        if (newTotal > 100.0) {
            throw new InvalidRequestException("Total price share exceeds 100%! Current total: " + newTotal + "%");
        }

        // Create member
        GroupMembers member = new GroupMembers();
        member.setGroup(group);
        member.setUser(user);
        member.setPriceShare(request.getPriceShare());
        member.setRole(request.getRole() != null ? request.getRole() : "MEMBER");
        member.setContractId(request.getContractId());
        member.setContractLink(request.getContractLink());
        member.setJoinedAt(LocalDateTime.now());
        member.setDeleted(false);

        GroupMembers savedMember = groupMembersRepository.save(member);
        log.info("Member added successfully");

        return convertToResponse(savedMember);
    }

    /**
     * Cập nhật member
     */
    @Transactional
    public GroupMemberResponse updateMember(Long memberId, GroupMemberRequest request) {
        log.info("Updating member with id: {}", memberId);

        GroupMembers member = groupMembersRepository.findByGroupMemberIdAndDeletedFalse(memberId)
                .orElseThrow(() -> new ResourceNotFoundException("Member not found with id: " + memberId));

        // Validate total price share if updating
        if (request.getPriceShare() != null) {
            Double currentTotal = groupMembersRepository.sumPriceShareByGroupId(member.getGroup().getId());
            double newTotal = (currentTotal != null ? currentTotal : 0.0) - (member.getPriceShare() != null ? member.getPriceShare() : 0.0) + request.getPriceShare();

            if (newTotal > 100.0) {
                throw new InvalidRequestException("Total price share exceeds 100%! Current total: " + newTotal + "%");
            }

            member.setPriceShare(request.getPriceShare());
        }

        if (request.getRole() != null) {
            member.setRole(request.getRole());
        }

        if (request.getContractId() != null) {
            member.setContractId(request.getContractId());
        }

        if (request.getContractLink() != null) {
            member.setContractLink(request.getContractLink());
        }

        GroupMembers updatedMember = groupMembersRepository.save(member);
        log.info("Member updated successfully");

        return convertToResponse(updatedMember);
    }

    /**
     * Xóa member (soft delete)
     */
    @Transactional
    public void deleteMember(Long memberId) {
        log.info("Deleting member with id: {}", memberId);

        GroupMembers member = groupMembersRepository.findByGroupMemberIdAndDeletedFalse(memberId)
                .orElseThrow(() -> new ResourceNotFoundException("Member not found with id: " + memberId));

        member.setDeleted(true);
        groupMembersRepository.save(member);

        log.info("Member deleted successfully");
    }

    /**
     * Lấy tất cả members của group
     */
    @Transactional(readOnly = true)
    public List<GroupMemberResponse> getGroupMembers(Long groupId) {
        List<GroupMembers> members = groupMembersRepository.findByGroup_IdAndDeletedFalseOrderByJoinedAtAsc(groupId);
        return members.stream()
                .map(this::convertToResponse)
                .collect(Collectors.toList());
    }

    /**
     * Lấy tất cả groups của user
     */
    @Transactional(readOnly = true)
    public List<GroupMemberResponse> getUserGroups(Long userId) {
        List<GroupMembers> members = groupMembersRepository.findByUser_IdAndDeletedFalse(userId);
        return members.stream()
                .map(this::convertToResponse)
                .collect(Collectors.toList());
    }

    /**
     * Convert GroupMembers entity to GroupMemberResponse
     */
    private GroupMemberResponse convertToResponse(GroupMembers member) {
        return GroupMemberResponse.builder()
                .groupMemberId(member.getGroupMemberId())
                .groupId(member.getGroup().getId())
                .groupName(member.getGroup().getName())
                .userId(member.getUser().getId())
                .username(member.getUser().getUsername())
                .userEmail(member.getUser().getEmail())
                .priceShare(member.getPriceShare())
                .role(member.getRole())
                .contractId(member.getContractId())
                .contractLink(member.getContractLink())
                .joinedAt(member.getJoinedAt())
                .deleted(member.isDeleted())
                .build();
    }
}