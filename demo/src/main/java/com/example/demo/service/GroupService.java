package com.example.demo.service;

import com.example.demo.entity.Account;
import com.example.demo.entity.Bike;
import com.example.demo.entity.Group;
import com.example.demo.entity.GroupMembers;
import com.example.demo.exception.exceptions.DuplicateResourceException;
import com.example.demo.exception.exceptions.InvalidRequestException;
import com.example.demo.exception.exceptions.ResourceNotFoundException;
import com.example.demo.model.request.GroupRequest;
import com.example.demo.model.response.GroupResponse;
import com.example.demo.reponsitory.AuthenticationRepository;
import com.example.demo.reponsitory.BikeRepository;
import com.example.demo.reponsitory.GroupMembersRepository;
import com.example.demo.reponsitory.GroupRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class GroupService {

    @Autowired
    private final GroupRepository groupRepository;
    private final GroupMembersRepository groupMembersRepository;
    @Autowired
    private final BikeRepository bikeRepository;
    @Autowired
    private final AuthenticationRepository authenticationRepository;

    /**
     * Tạo group mới với members
     */
    @Transactional
//    public GroupResponse createGroup(GroupRequest request) {
//        log.info("Creating group for vehicle: {}", request.getVehicleId());
//
//        // Validate vehicle exists
//        Bike vehicle = bikeRepository.findById(request.getVehicleId())
//                .orElseThrow(() -> new ResourceNotFoundException("Vehicle not found with id: " + request.getVehicleId()));
//
//        // Check if vehicle already has a group
//        if (groupRepository.existsByVehicleId(request.getVehicleId())) {
//            throw new DuplicateResourceException("Vehicle already has a group");
//        }
//
//        // Validate creator exists
//        Account creator = authenticationRepository.findAccountById(request.getCreatorId());
//        if (creator == null) {
//            throw new ResourceNotFoundException("Creator not found with id: " + request.getCreatorId());
//        }
//
//        // Validate first user is group admin
//        if (request.getUsers() == null || request.getUsers().isEmpty()) {
//            throw new InvalidRequestException("At least one member is required");
//        }
//
//        // Validate total price share
//        double totalPriceShare = request.getUsers().stream()
//                .mapToDouble(u -> u.getPriceShare() != null ? u.getPriceShare() : 0.0)
//                .sum();
//
//        if (totalPriceShare > 100.0) {
//            throw new InvalidRequestException("Total price share exceeds 100%! Current total: " + totalPriceShare + "%");
//        }
//
//        // Create group
//        Group group = new Group();
//        group.setVehicle(vehicle);
//        group.setName(request.getName());
//        group.setCreator(creator);
//        group.setName(request.getName());
//        group.setCreatedAt(LocalDateTime.now());
//        group.setDeleted(false);
//
//        Group savedGroup = groupRepository.save(group);
//
//        // ✅ FIX: Create group members with ACCOUNT reference
//        List<GroupMembers> members = new ArrayList<>();
//        // Add members
//        for (GroupRequest.GroupMemberInfo memberInfo : request.getUsers()) {
//            Account user = authenticationRepository.findAccountById(memberInfo.getId());
//            if (user == null) {
//                log.warn("User not found with id: {}", memberInfo.getId());
//                continue;
//            }
//
//            GroupMembers member = new GroupMembers();
//            member.setGroup(savedGroup);
//            member.setUser(user);
//            member.setPriceShare(memberInfo.getPriceShare());
//            member.setRole(memberInfo.getRole() != null ? memberInfo.getRole() : "MEMBER");
//            member.setContractLink(request.getContractLink());
//            member.setJoinedAt(LocalDateTime.now());
//            member.setDeleted(false);
//
//            groupMembersRepository.save(member);
//        }
//
//        log.info("Group created successfully with id: {}", savedGroup.getId());
//        return convertToResponse(savedGroup);
//    }

    /**
     * Cập nhật group
     */

    public GroupResponse createGroup(GroupRequest request) {
        log.info("📥 Creating group for vehicle: {}", request.getVehicleId());

        // 1. Validate vehicle exists
        Bike vehicle = bikeRepository.findById(request.getVehicleId())
                .orElseThrow(() -> new ResourceNotFoundException("Vehicle not found with id: " + request.getVehicleId()));

        // 2. Check if vehicle already has a group
        if (groupRepository.existsByVehicleId(request.getVehicleId())) {
            throw new DuplicateResourceException("Vehicle already has a group");
        }

        // 3. Validate creator exists
        Account creator = authenticationRepository.findAccountById(request.getCreatorId());
        if (creator == null) {
            throw new ResourceNotFoundException("Creator not found with id: " + request.getCreatorId());
        }

        // 4. Validate users list
        if (request.getUsers() == null || request.getUsers().isEmpty()) {
            throw new InvalidRequestException("At least one member is required");
        }

        // 5. Validate total price share
        double totalPriceShare = request.getUsers().stream()
                .mapToDouble(u -> u.getPriceShare() != null ? u.getPriceShare() : 0.0)
                .sum();

        if (totalPriceShare > 100.0) {
            throw new InvalidRequestException("Total price share exceeds 100%! Current: " + totalPriceShare + "%");
        }

        // 6. Create group
        Group group = new Group();
        group.setVehicle(vehicle);
        group.setName(request.getName());
        group.setCreator(creator);
        group.setCreatedAt(LocalDateTime.now());
        group.setDeleted(false);

        // 7. Save group first
        Group savedGroup = groupRepository.save(group);
        log.info("✅ Group saved with ID: {}", savedGroup.getId());

        // 8. Create and save members
        List<GroupMembers> members = new ArrayList<>();

        for (GroupRequest.GroupMemberInfo memberInfo : request.getUsers()) {
            // Validate user exists
            Account user = authenticationRepository.findAccountById(memberInfo.getId());
            if (user == null) {
                log.warn("⚠️ User not found with id: {}, skipping", memberInfo.getId());
                continue;
            }

            log.info("👤 Adding member: {} ({}) - {}% - {}",
                    user.getUsername(), user.getId(), memberInfo.getPriceShare(), memberInfo.getRole());

            // Create member
            GroupMembers member = new GroupMembers();
            member.setGroup(savedGroup);
            member.setUser(user);  // ✅ Set Account entity (sẽ map vào account_id)
            member.setPriceShare(memberInfo.getPriceShare());
            member.setRole(memberInfo.getRole() != null ? memberInfo.getRole() : "MEMBER");
            member.setContractLink(request.getContractLink());
            member.setJoinedAt(LocalDateTime.now());
            member.setDeleted(false);

            members.add(member);
        }

        // 9. Save all members
        if (!members.isEmpty()) {
            groupMembersRepository.saveAll(members);
            log.info("✅ Saved {} members", members.size());
        }

        // 10. Return response
        return convertToResponse(savedGroup);
    }
    public GroupResponse updateGroup(Long id, GroupRequest request) {
        log.info("Updating group with id: {}", id);

        Group group = groupRepository.findByIdAndIsDeletedFalse(id)
                .orElseThrow(() -> new ResourceNotFoundException("Group not found with id: " + id));

        // Validate vehicle exists (nếu thay đổi vehicle)
        if (request.getVehicleId() != null && !request.getVehicleId().equals(group.getVehicle().getId())) {
            Bike vehicle = bikeRepository.findById(request.getVehicleId())
                    .orElseThrow(() -> new ResourceNotFoundException("Vehicle not found with id: " + request.getVehicleId()));

            // Check if new vehicle already has a group
            if (groupRepository.existsByVehicleId(request.getVehicleId())) {
                throw new DuplicateResourceException("Vehicle already has a group");
            }

            group.setVehicle(vehicle);
        }

        // Update group info
        if (request.getName() != null) {
            group.setName(request.getName());
        }

        // Validate total price share
        if (request.getUsers() != null && !request.getUsers().isEmpty()) {
            double totalPriceShare = request.getUsers().stream()
                    .mapToDouble(u -> u.getPriceShare() != null ? u.getPriceShare() : 0.0)
                    .sum();

            if (totalPriceShare > 100.0) {
                throw new InvalidRequestException("Total price share exceeds 100%! Current total: " + totalPriceShare + "%");
            }

            // Soft delete old members
            List<GroupMembers> oldMembers = groupMembersRepository.findByGroup_IdAndDeletedFalseOrderByJoinedAtAsc(id);
            oldMembers.forEach(m -> m.setDeleted(true));
            groupMembersRepository.saveAll(oldMembers);

            // Add new members
            for (GroupRequest.GroupMemberInfo memberInfo : request.getUsers()) {
                Account user = authenticationRepository.findAccountById(memberInfo.getId());
                if (user == null) {
                    log.warn("User not found with id: {}", memberInfo.getId());
                    continue;
                }

                GroupMembers member = new GroupMembers();
                member.setGroup(group);
                member.setUser(user);
                member.setPriceShare(memberInfo.getPriceShare());
                member.setRole(memberInfo.getRole() != null ? memberInfo.getRole() : "MEMBER");
                member.setContractLink(request.getContractLink());
                member.setJoinedAt(LocalDateTime.now());
                member.setDeleted(false);

                groupMembersRepository.save(member);
            }
        }

        Group updatedGroup = groupRepository.save(group);
        log.info("Group updated successfully");

        return convertToResponse(updatedGroup);
    }

    /**
     * Xóa group (soft delete)
     */
    @Transactional
    public void deleteGroup(Long id) {
        log.info("Deleting group with id: {}", id);

        Group group = groupRepository.findByIdAndIsDeletedFalse(id)
                .orElseThrow(() -> new ResourceNotFoundException("Group not found with id: " + id));

        // Soft delete group
        group.setDeleted(true);
        groupRepository.save(group);

        // Soft delete all members
        List<GroupMembers> members = groupMembersRepository.findByGroup_IdAndDeletedFalseOrderByJoinedAtAsc(id);
        members.forEach(m -> m.setDeleted(true));
        groupMembersRepository.saveAll(members);

        log.info("Group deleted successfully");
    }

    /**
     * Lấy group theo ID
     */
    @Transactional(readOnly = true)
    public GroupResponse getGroupById(Long id) {
        Group group = groupRepository.findByIdAndIsDeletedFalse(id)
                .orElseThrow(() -> new ResourceNotFoundException("Group not found with id: " + id));

        return convertToResponse(group);
    }

    /**
     * Lấy tất cả groups
     */
    @Transactional(readOnly = true)
    public List<GroupResponse> getAllGroups() {
        List<Group> groups = groupRepository.findByIsDeletedFalseOrderByCreatedAtDesc();
        return groups.stream()
                .map(this::convertToResponse)
                .collect(Collectors.toList());
    }

    /**
     * Lấy groups theo user ID (user là member)
     */
    @Transactional(readOnly = true)
    public List<GroupResponse> getGroupsByUserId(Long userId) {
        List<Group> groups = groupRepository.findGroupsByUserId(userId);
        return groups.stream()
                .map(this::convertToResponse)
                .collect(Collectors.toList());
    }

    /**
     * Lấy group theo vehicle ID
     */
    @Transactional(readOnly = true)
    public GroupResponse getGroupByVehicleId(Long vehicleId) {
        Group group = groupRepository.findByVehicle_IdAndIsDeletedFalse(vehicleId)
                .orElseThrow(() -> new ResourceNotFoundException("Group not found for vehicle id: " + vehicleId));

        return convertToResponse(group);
    }

    /**
     * Convert Group entity to GroupResponse
     */
//    private GroupResponse convertToResponse(Group group) {
//        List<GroupMembers> members = groupMembersRepository.findByGroup_IdAndDeletedFalseOrderByJoinedAtAsc(group.getId());
//
//        List<GroupResponse.UserInfo> users = members.stream()
//                .map(m -> GroupResponse.UserInfo.builder()
//                        .id(m.getUser().getId())
//                        .username(m.getUser().getUsername())
//                        .priceShare(m.getPriceShare())
//                        .role(m.getRole())
//                        .email(m.getUser().getEmail())
//                        .joinedAt(m.getJoinedAt())
//                        .build())
//                .collect(Collectors.toList());
//
//        return GroupResponse.builder()
//                .id(group.getId())
//                .vehicleId(group.getVehicle().getId())
//                .name(group.getName())
//                .contractLink(members.isEmpty() ? null : members.get(0).getContractLink())
//                .creatorId(group.getCreator().getId())
//                .creatorUsername(group.getCreator().getUsername())
//                .users(users)
//                .createdAt(group.getCreatedAt())
//                .updatedAt(LocalDateTime.now())
//                .build();
//    }
    private GroupResponse convertToResponse(Group group) {
        // Get members
        List<GroupMembers> members = groupMembersRepository
                .findByGroup_IdAndDeletedFalseOrderByJoinedAtAsc(group.getId());

        // Convert to UserInfo
        List<GroupResponse.UserInfo> users = members.stream()
                .filter(m -> m.getUser() != null)  // ✅ Filter null users
                .map(m -> GroupResponse.UserInfo.builder()
                        .id(m.getUser().getId())
                        .username(m.getUser().getUsername())
                        .email(m.getUser().getEmail())
                        .priceShare(m.getPriceShare())
                        .role(m.getRole())
                        .joinedAt(m.getJoinedAt())
                        .build())
                .collect(Collectors.toList());

        // Build response
        return GroupResponse.builder()
                .id(group.getId())
                .vehicleId(group.getVehicle().getId())
                .name(group.getName())
                .contractLink(members.isEmpty() ? null : members.get(0).getContractLink())
                .creatorId(group.getCreator().getId())
                .creatorUsername(group.getCreator().getUsername())
                .users(users)  // ✅ Rename từ "members" → "users" nếu Frontend expect "users"
                .createdAt(group.getCreatedAt())
                .updatedAt(LocalDateTime.now())
                .build();
    }
}