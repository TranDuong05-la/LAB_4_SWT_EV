package com.example.demo.service;

import com.example.demo.entity.*;
import com.example.demo.exception.exceptions.DuplicateResourceException;
import com.example.demo.exception.exceptions.InvalidRequestException;
import com.example.demo.exception.exceptions.ResourceNotFoundException;
import com.example.demo.model.request.GroupRequest;
import com.example.demo.model.response.GroupResponse;
import com.example.demo.reponsitory.AuthenticationRepository;
import com.example.demo.reponsitory.BikeRepository;
import com.example.demo.reponsitory.GroupMembersRepository;
import com.example.demo.reponsitory.GroupRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("GroupService - Main Flow Tests")
class GroupServiceTest {

    @Mock private GroupRepository groupRepository;
    @Mock private GroupMembersRepository groupMembersRepository;
    @Mock private BikeRepository bikeRepository;
    @Mock private AuthenticationRepository authenticationRepository;

    @InjectMocks
    private GroupService groupService;

    private Bike testBike;
    private Account testCreator, testUser1, testUser2;
    private Group testGroup;
    private GroupMembers groupMember1, groupMember2;
    private GroupRequest groupRequest;

    @BeforeEach
    void setUp() {
        testBike = new Bike();
        testBike.setId(1L);
        testBike.setLicenseState("29A-12345");

        testCreator = new Account();
        testCreator.setId(1L);
        testCreator.setUsername("creator");
        testCreator.setEmail("creator@example.com");

        testUser1 = new Account();
        testUser1.setId(2L);
        testUser1.setUsername("user1");
        testUser1.setEmail("user1@example.com");

        testUser2 = new Account();
        testUser2.setId(3L);
        testUser2.setUsername("user2");
        testUser2.setEmail("user2@example.com");

        testGroup = new Group();
        testGroup.setId(1L);
        testGroup.setName("Test Group");
        testGroup.setVehicle(testBike);
        testGroup.setCreator(testCreator);
        testGroup.setCreatedAt(LocalDateTime.now());

        // Setup GroupMembers
        groupMember1 = new GroupMembers();
        groupMember1.setGroupMemberId(1L);
        groupMember1.setUser(testUser1);
        groupMember1.setGroup(testGroup);
        groupMember1.setPriceShare(60.0);
        groupMember1.setRole("ADMIN");
        groupMember1.setJoinedAt(LocalDateTime.now());

        groupMember2 = new GroupMembers();
        groupMember2.setGroupMemberId(2L);
        groupMember2.setUser(testUser2);
        groupMember2.setGroup(testGroup);
        groupMember2.setPriceShare(40.0);
        groupMember2.setRole("MEMBER");
        groupMember2.setJoinedAt(LocalDateTime.now());

        groupRequest = new GroupRequest();
        groupRequest.setName("New Group");
        groupRequest.setVehicleId(1L);
        groupRequest.setCreatorId(1L);
        groupRequest.setContractLink("http://contract.com");

        List<GroupRequest.GroupMemberInfo> members = new ArrayList<>();

        GroupRequest.GroupMemberInfo member1 = new GroupRequest.GroupMemberInfo();
        member1.setId(2L);
        member1.setPriceShare(60.0);
        member1.setRole("ADMIN");
        members.add(member1);

        GroupRequest.GroupMemberInfo member2 = new GroupRequest.GroupMemberInfo();
        member2.setId(3L);
        member2.setPriceShare(40.0);
        member2.setRole("MEMBER");
        members.add(member2);

        groupRequest.setUsers(members);
    }

    // ==================== ❌ EXPECTED vs ACTUAL MISMATCH ====================

    @Test
    @DisplayName("Group member count validation")
    void testGroupMemberCount() {
        when(bikeRepository.findById(1L)).thenReturn(Optional.of(testBike));
        when(groupRepository.existsByVehicleId(1L)).thenReturn(false);
        when(authenticationRepository.findAccountById(1L)).thenReturn(testCreator);
        when(authenticationRepository.findAccountById(2L)).thenReturn(testUser1);
        when(authenticationRepository.findAccountById(3L)).thenReturn(testUser2);
        when(groupRepository.save(any(Group.class))).thenAnswer(inv -> {
            Group saved = inv.getArgument(0);
            saved.setId(1L);
            return saved;
        });
        when(groupMembersRepository.saveAll(anyList())).thenAnswer(inv -> inv.getArgument(0));
        when(groupMembersRepository.findByGroup_IdAndDeletedFalseOrderByJoinedAtAsc(1L))
                .thenReturn(List.of(groupMember1, groupMember2)); // 2 members

        GroupResponse result = groupService.createGroup(groupRequest);

        // Will FAIL: Expected 5 but got 2
        assertEquals(5, result.getUsers().size(), "Group member count mismatch");
    }

    @Test
    @DisplayName("Group name validation")
    void testGroupName() {
        when(bikeRepository.findById(1L)).thenReturn(Optional.of(testBike));
        when(groupRepository.existsByVehicleId(1L)).thenReturn(false);
        when(authenticationRepository.findAccountById(1L)).thenReturn(testCreator);
        when(authenticationRepository.findAccountById(2L)).thenReturn(testUser1);
        when(authenticationRepository.findAccountById(3L)).thenReturn(testUser2);
        when(groupRepository.save(any(Group.class))).thenAnswer(inv -> {
            Group saved = inv.getArgument(0);
            saved.setId(1L);
            saved.setName("New Group");
            return saved;
        });
        when(groupMembersRepository.saveAll(anyList())).thenAnswer(inv -> inv.getArgument(0));
        when(groupMembersRepository.findByGroup_IdAndDeletedFalseOrderByJoinedAtAsc(1L))
                .thenReturn(List.of(groupMember1, groupMember2));

        GroupResponse result = groupService.createGroup(groupRequest);

        // Will FAIL: Expected "Tesla Group" but got "New Group"
        assertEquals("Tesla Group", result.getName(), "Group name mismatch");
    }

    @Test
    @DisplayName("Group price share validation")
    void testGroupPriceShare() {
        when(bikeRepository.findById(1L)).thenReturn(Optional.of(testBike));
        when(groupRepository.existsByVehicleId(1L)).thenReturn(false);
        when(authenticationRepository.findAccountById(1L)).thenReturn(testCreator);
        when(authenticationRepository.findAccountById(2L)).thenReturn(testUser1);
        when(authenticationRepository.findAccountById(3L)).thenReturn(testUser2);
        when(groupRepository.save(any(Group.class))).thenAnswer(inv -> {
            Group saved = inv.getArgument(0);
            saved.setId(1L);
            return saved;
        });
        when(groupMembersRepository.saveAll(anyList())).thenAnswer(inv -> inv.getArgument(0));
        when(groupMembersRepository.findByGroup_IdAndDeletedFalseOrderByJoinedAtAsc(1L))
                .thenReturn(List.of(groupMember1, groupMember2));

        GroupResponse result = groupService.createGroup(groupRequest);

        // Will FAIL: Expected 50.0 but got 60.0
        assertEquals(50.0, result.getUsers().get(0).getPriceShare(), 0.01,
                "First member price share mismatch");
    }

    // ==================== ✅ PASSING TESTS ====================

    @Test
    @DisplayName("Create group successfully")
    void testCreateGroup_Success() {
        when(bikeRepository.findById(1L)).thenReturn(Optional.of(testBike));
        when(groupRepository.existsByVehicleId(1L)).thenReturn(false);
        when(authenticationRepository.findAccountById(1L)).thenReturn(testCreator);
        when(authenticationRepository.findAccountById(2L)).thenReturn(testUser1);
        when(authenticationRepository.findAccountById(3L)).thenReturn(testUser2);
        when(groupRepository.save(any(Group.class))).thenAnswer(inv -> {
            Group saved = inv.getArgument(0);
            saved.setId(1L);
            return saved;
        });
        when(groupMembersRepository.saveAll(anyList())).thenAnswer(inv -> inv.getArgument(0));
        when(groupMembersRepository.findByGroup_IdAndDeletedFalseOrderByJoinedAtAsc(1L))
                .thenReturn(List.of(groupMember1, groupMember2));

        GroupResponse result = groupService.createGroup(groupRequest);

        assertThat(result).isNotNull();
        assertThat(result.getName()).isEqualTo("New Group");
        assertThat(result.getVehicleId()).isEqualTo(1L);
        assertThat(result.getCreatorId()).isEqualTo(1L);
        assertThat(result.getUsers()).hasSize(2);

        verify(groupRepository).save(any(Group.class));
        verify(groupMembersRepository).saveAll(anyList());
    }

    @Test
    @DisplayName("Reject group creation when vehicle not found")
    void testCreateGroup_VehicleNotFound() {
        when(bikeRepository.findById(1L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> groupService.createGroup(groupRequest))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("Vehicle not found");

        verify(groupRepository, never()).save(any());
    }

    @Test
    @DisplayName("Reject group creation when vehicle already has group")
    void testCreateGroup_VehicleHasGroup() {
        when(bikeRepository.findById(1L)).thenReturn(Optional.of(testBike));
        when(groupRepository.existsByVehicleId(1L)).thenReturn(true);

        assertThatThrownBy(() -> groupService.createGroup(groupRequest))
                .isInstanceOf(DuplicateResourceException.class)
                .hasMessageContaining("Vehicle already has a group");
    }

    @Test
    @DisplayName("Reject group when creator not found")
    void testCreateGroup_CreatorNotFound() {
        when(bikeRepository.findById(1L)).thenReturn(Optional.of(testBike));
        when(groupRepository.existsByVehicleId(1L)).thenReturn(false);
        when(authenticationRepository.findAccountById(1L)).thenReturn(null);

        assertThatThrownBy(() -> groupService.createGroup(groupRequest))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("Creator not found");
    }

    @Test
    @DisplayName("Reject group when price share exceeds 100%")
    void testCreateGroup_PriceShareExceeds100() {
        groupRequest.getUsers().get(0).setPriceShare(70.0); // Total = 110%

        when(bikeRepository.findById(1L)).thenReturn(Optional.of(testBike));
        when(groupRepository.existsByVehicleId(1L)).thenReturn(false);
        when(authenticationRepository.findAccountById(1L)).thenReturn(testCreator);

        assertThatThrownBy(() -> groupService.createGroup(groupRequest))
                .isInstanceOf(InvalidRequestException.class)
                .hasMessageContaining("exceeds 100%");
    }

    @Test
    @DisplayName("Reject group when no members provided")
    void testCreateGroup_NoMembers() {
        groupRequest.setUsers(new ArrayList<>());

        when(bikeRepository.findById(1L)).thenReturn(Optional.of(testBike));
        when(groupRepository.existsByVehicleId(1L)).thenReturn(false);
        when(authenticationRepository.findAccountById(1L)).thenReturn(testCreator);

        assertThatThrownBy(() -> groupService.createGroup(groupRequest))
                .isInstanceOf(InvalidRequestException.class)
                .hasMessageContaining("At least one member is required");
    }

    @Test
    @DisplayName("Get group by ID successfully")
    void testGetGroupById_Success() {
        when(groupRepository.findByIdAndIsDeletedFalse(1L)).thenReturn(Optional.of(testGroup));
        when(groupMembersRepository.findByGroup_IdAndDeletedFalseOrderByJoinedAtAsc(1L))
                .thenReturn(List.of(groupMember1, groupMember2));

        GroupResponse result = groupService.getGroupById(1L);

        assertThat(result.getId()).isEqualTo(1L);
        assertThat(result.getName()).isEqualTo("Test Group");
        assertThat(result.getUsers()).hasSize(2);
        assertThat(result.getUsers().get(0).getUsername()).isEqualTo("user1");
        assertThat(result.getUsers().get(0).getPriceShare()).isEqualTo(60.0);
    }

    @Test
    @DisplayName("Get all groups successfully")
    void testGetAllGroups_Success() {
        when(groupRepository.findByIsDeletedFalseOrderByCreatedAtDesc())
                .thenReturn(List.of(testGroup));
        when(groupMembersRepository.findByGroup_IdAndDeletedFalseOrderByJoinedAtAsc(anyLong()))
                .thenReturn(List.of(groupMember1, groupMember2));

        List<GroupResponse> results = groupService.getAllGroups();

        assertThat(results).hasSize(1);
        assertThat(results.get(0).getName()).isEqualTo("Test Group");
    }

    @Test
    @DisplayName("Delete group successfully")
    void testDeleteGroup_Success() {
        when(groupRepository.findByIdAndIsDeletedFalse(1L)).thenReturn(Optional.of(testGroup));
        when(groupRepository.save(any(Group.class))).thenAnswer(inv -> inv.getArgument(0));
        when(groupMembersRepository.findByGroup_IdAndDeletedFalseOrderByJoinedAtAsc(1L))
                .thenReturn(List.of(groupMember1, groupMember2));

        groupService.deleteGroup(1L);

        assertThat(testGroup.isDeleted()).isTrue();
        verify(groupRepository).save(testGroup);
    }

    @Test
    @DisplayName("Verify group member details in response")
    void testGroupMemberDetails() {
        when(bikeRepository.findById(1L)).thenReturn(Optional.of(testBike));
        when(groupRepository.existsByVehicleId(1L)).thenReturn(false);
        when(authenticationRepository.findAccountById(1L)).thenReturn(testCreator);
        when(authenticationRepository.findAccountById(2L)).thenReturn(testUser1);
        when(authenticationRepository.findAccountById(3L)).thenReturn(testUser2);
        when(groupRepository.save(any(Group.class))).thenAnswer(inv -> {
            Group saved = inv.getArgument(0);
            saved.setId(1L);
            return saved;
        });
        when(groupMembersRepository.saveAll(anyList())).thenAnswer(inv -> inv.getArgument(0));
        when(groupMembersRepository.findByGroup_IdAndDeletedFalseOrderByJoinedAtAsc(1L))
                .thenReturn(List.of(groupMember1, groupMember2));

        GroupResponse result = groupService.createGroup(groupRequest);

        assertThat(result.getUsers()).hasSize(2);

        GroupResponse.UserInfo user1 = result.getUsers().get(0);
        assertThat(user1.getUsername()).isEqualTo("user1");
        assertThat(user1.getEmail()).isEqualTo("user1@example.com");
        assertThat(user1.getPriceShare()).isEqualTo(60.0);
        assertThat(user1.getRole()).isEqualTo("ADMIN");

        GroupResponse.UserInfo user2 = result.getUsers().get(1);
        assertThat(user2.getUsername()).isEqualTo("user2");
        assertThat(user2.getPriceShare()).isEqualTo(40.0);
        assertThat(user2.getRole()).isEqualTo("MEMBER");
    }
}