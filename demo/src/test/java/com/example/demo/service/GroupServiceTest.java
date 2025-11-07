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
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("GroupService Unit Tests")
class GroupServiceTest {

    @Mock
    private GroupRepository groupRepository;

    @Mock
    private GroupMembersRepository groupMembersRepository;

    @Mock
    private BikeRepository bikeRepository;

    @Mock
    private AuthenticationRepository authenticationRepository;

    @InjectMocks
    private GroupService groupService;

    private Bike testBike;
    private Account testCreator, testUser1, testUser2;
    private Group testGroup;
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

        testUser2 = new Account();
        testUser2.setId(3L);
        testUser2.setUsername("user2");

        testGroup = new Group();
        testGroup.setId(1L);
        testGroup.setName("Test Group");
        testGroup.setVehicle(testBike);
        testGroup.setCreator(testCreator);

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

    // ==================== CREATE GROUP TESTS ====================

    @Test
    @DisplayName("Should create group successfully with valid members")
    void testCreateGroup_Success() {
        // Arrange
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

        // Act
        GroupResponse result = groupService.createGroup(groupRequest);

        // Assert
        assertThat(result).isNotNull();
        assertThat(result.getName()).isEqualTo("New Group");
        verify(groupRepository).save(any(Group.class));
        verify(groupMembersRepository).saveAll(anyList());
    }

    @Test
    @DisplayName("Should throw exception when vehicle not found")
    void testCreateGroup_VehicleNotFound() {
        // Arrange
        when(bikeRepository.findById(1L)).thenReturn(Optional.empty());

        // Act & Assert
        assertThatThrownBy(() -> groupService.createGroup(groupRequest))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("Vehicle not found");

        verify(groupRepository, never()).save(any());
    }

    @Test
    @DisplayName("Should throw exception when vehicle already has group")
    void testCreateGroup_VehicleHasGroup() {
        // Arrange
        when(bikeRepository.findById(1L)).thenReturn(Optional.of(testBike));
        when(groupRepository.existsByVehicleId(1L)).thenReturn(true);

        // Act & Assert
        assertThatThrownBy(() -> groupService.createGroup(groupRequest))
                .isInstanceOf(DuplicateResourceException.class)
                .hasMessageContaining("Vehicle already has a group");
    }

    @Test
    @DisplayName("Should throw exception when creator not found")
    void testCreateGroup_CreatorNotFound() {
        // Arrange
        when(bikeRepository.findById(1L)).thenReturn(Optional.of(testBike));
        when(groupRepository.existsByVehicleId(1L)).thenReturn(false);
        when(authenticationRepository.findAccountById(1L)).thenReturn(null);

        // Act & Assert
        assertThatThrownBy(() -> groupService.createGroup(groupRequest))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("Creator not found");
    }

    @Test
    @DisplayName("Should throw exception when total price share exceeds 100%")
    void testCreateGroup_PriceShareExceeds100() {
        // Arrange
        groupRequest.getUsers().get(0).setPriceShare(70.0); // Total = 70 + 40 = 110%

        when(bikeRepository.findById(1L)).thenReturn(Optional.of(testBike));
        when(groupRepository.existsByVehicleId(1L)).thenReturn(false);
        when(authenticationRepository.findAccountById(1L)).thenReturn(testCreator);

        // Act & Assert
        assertThatThrownBy(() -> groupService.createGroup(groupRequest))
                .isInstanceOf(InvalidRequestException.class)
                .hasMessageContaining("exceeds 100%");
    }

    @Test
    @DisplayName("Should throw exception when no members provided")
    void testCreateGroup_NoMembers() {
        // Arrange
        groupRequest.setUsers(new ArrayList<>());

        when(bikeRepository.findById(1L)).thenReturn(Optional.of(testBike));
        when(groupRepository.existsByVehicleId(1L)).thenReturn(false);
        when(authenticationRepository.findAccountById(1L)).thenReturn(testCreator);

        // Act & Assert
        assertThatThrownBy(() -> groupService.createGroup(groupRequest))
                .isInstanceOf(InvalidRequestException.class)
                .hasMessageContaining("At least one member is required");
    }

    // ==================== GET GROUP TESTS ====================

    @Test
    @DisplayName("Should get group by ID")
    void testGetGroupById_Success() {
        // Arrange
        when(groupRepository.findByIdAndIsDeletedFalse(1L)).thenReturn(Optional.of(testGroup));
        when(groupMembersRepository.findByGroup_IdAndDeletedFalseOrderByJoinedAtAsc(1L))
                .thenReturn(new ArrayList<>());

        // Act
        GroupResponse result = groupService.getGroupById(1L);

        // Assert
        assertThat(result.getId()).isEqualTo(1L);
        assertThat(result.getName()).isEqualTo("Test Group");
    }

    @Test
    @DisplayName("Should get all groups")
    void testGetAllGroups_Success() {
        // Arrange
        when(groupRepository.findByIsDeletedFalseOrderByCreatedAtDesc())
                .thenReturn(List.of(testGroup));
        when(groupMembersRepository.findByGroup_IdAndDeletedFalseOrderByJoinedAtAsc(anyLong()))
                .thenReturn(new ArrayList<>());

        // Act
        List<GroupResponse> results = groupService.getAllGroups();

        // Assert
        assertThat(results).hasSize(1);
    }

    // ==================== DELETE GROUP TESTS ====================

    @Test
    @DisplayName("Should delete group (soft delete)")
    void testDeleteGroup_Success() {
        // Arrange
        when(groupRepository.findByIdAndIsDeletedFalse(1L)).thenReturn(Optional.of(testGroup));
        when(groupRepository.save(any(Group.class))).thenAnswer(inv -> inv.getArgument(0));
        when(groupMembersRepository.findByGroup_IdAndDeletedFalseOrderByJoinedAtAsc(1L))
                .thenReturn(new ArrayList<>());

        // Act
        groupService.deleteGroup(1L);

        // Assert
        assertThat(testGroup.isDeleted()).isTrue();
        verify(groupRepository).save(testGroup);
    }
}