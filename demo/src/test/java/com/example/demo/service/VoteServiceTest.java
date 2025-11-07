package com.example.demo.service;

import com.example.demo.entity.Group;
import com.example.demo.entity.GroupMembers;
import com.example.demo.entity.Vote;
import com.example.demo.model.request.VoteRequest;
import com.example.demo.reponsitory.GroupMembersRepository;
import com.example.demo.reponsitory.VoteRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.modelmapper.ModelMapper;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("VoteService Unit Tests")
class VoteServiceTest {

    @Mock
    private VoteRepository voteRepository;

    @Mock
    private ModelMapper modelMapper;

    @Mock
    private GroupMembersRepository groupMembersRepository;

    @InjectMocks
    private VoteService voteService;

    private Vote testVote;
    private Group testGroup;
    private GroupMembers testGroupMember;
    private VoteRequest voteRequest;

    @BeforeEach
    void setUp() {
        // Setup test group
        testGroup = new Group();
        testGroup.setId(1L);
        testGroup.setName("Test Group");

        // Setup test group member
        testGroupMember = new GroupMembers();
        testGroupMember.setGroupMemberId(1L);
        testGroupMember.setGroup(testGroup);

        // Setup Vote entity
        testVote = new Vote();
        testVote.setVoteId(1L);
        testVote.setVoteName("Budget Approval");
        testVote.setType("YES_NO");
        testVote.setProofLink("http://proof.com");
        testVote.setCreatedAt(LocalDateTime.now());
        testVote.setClosedAt(LocalDateTime.now().plusDays(7));
        testVote.setDeleted(false);
        testVote.setGroupMembers(testGroupMember);

        // ✅ Setup VoteRequest - dùng groupId (Long) theo VoteRequest.java
        voteRequest = new VoteRequest();
        voteRequest.setGroupId(1L);  // ✅ groupId, không phải groupMemberId
        voteRequest.setVoteName("Budget Approval");
        voteRequest.setType("YES_NO");
        voteRequest.setProofLink("http://proof.com");
        voteRequest.setClosedAt(LocalDateTime.now().plusDays(7));
    }

    // ==================== CREATE VOTE TESTS ====================

    @Test
    @DisplayName("Should create vote successfully")
    void testCreateVote_Success() {
        // Arrange
        // ✅ Mock groupMembersRepository.findById() với groupId
        when(groupMembersRepository.findById(1L)).thenReturn(Optional.of(testGroupMember));
        when(voteRepository.save(any(Vote.class))).thenAnswer(inv -> {
            Vote saved = inv.getArgument(0);
            saved.setVoteId(1L);
            return saved;
        });

        // Act
        Vote result = voteService.createVote(voteRequest);

        // Assert
        assertThat(result).isNotNull();
        assertThat(result.getVoteName()).isEqualTo("Budget Approval");
        assertThat(result.getType()).isEqualTo("YES_NO");
        assertThat(result.isDeleted()).isFalse();
        assertThat(result.getGroupMembers()).isEqualTo(testGroupMember);

        verify(groupMembersRepository).findById(1L);
        verify(voteRepository).save(any(Vote.class));
    }

    @Test
    @DisplayName("Should throw exception when group member not found")
    void testCreateVote_GroupMemberNotFound() {
        // Arrange
        when(groupMembersRepository.findById(999L)).thenReturn(Optional.empty());
        voteRequest.setGroupId(999L);

        // Act & Assert
        assertThatThrownBy(() -> voteService.createVote(voteRequest))
                .isInstanceOf(RuntimeException.class)
                .hasMessageContaining("GroupMember not found");

        verify(voteRepository, never()).save(any());
    }

    @Test
    @DisplayName("Should create vote with null closedAt")
    void testCreateVote_NullClosedAt() {
        // Arrange
        voteRequest.setClosedAt(null);
        when(groupMembersRepository.findById(1L)).thenReturn(Optional.of(testGroupMember));
        when(voteRepository.save(any(Vote.class))).thenAnswer(inv -> inv.getArgument(0));

        // Act
        Vote result = voteService.createVote(voteRequest);

        // Assert
        assertThat(result.getClosedAt()).isNull();
    }

    @Test
    @DisplayName("Should create vote with null proofLink")
    void testCreateVote_NullProofLink() {
        // Arrange
        voteRequest.setProofLink(null);
        when(groupMembersRepository.findById(1L)).thenReturn(Optional.of(testGroupMember));
        when(voteRepository.save(any(Vote.class))).thenAnswer(inv -> inv.getArgument(0));

        // Act
        Vote result = voteService.createVote(voteRequest);

        // Assert
        assertThat(result.getProofLink()).isNull();
    }

    // ==================== GET VOTE TESTS ====================

    @Test
    @DisplayName("Should get all active votes")
    void testGetAllActiveVotes_Success() {
        // Arrange
        Vote vote2 = new Vote();
        vote2.setVoteId(2L);
        vote2.setVoteName("Equipment Purchase");
        vote2.setType("MULTIPLE_CHOICE");

        when(voteRepository.findByIsDeletedFalse()).thenReturn(List.of(testVote, vote2));

        // Act
        List<Vote> results = voteService.getAllActiveVotes();

        // Assert
        assertThat(results).hasSize(2);
        assertThat(results).extracting(Vote::getVoteName)
                .containsExactly("Budget Approval", "Equipment Purchase");
    }

    @Test
    @DisplayName("Should return empty list when no active votes")
    void testGetAllActiveVotes_EmptyList() {
        // Arrange
        when(voteRepository.findByIsDeletedFalse()).thenReturn(List.of());

        // Act
        List<Vote> results = voteService.getAllActiveVotes();

        // Assert
        assertThat(results).isEmpty();
    }

    @Test
    @DisplayName("Should get vote by ID")
    void testGetVoteById_Success() {
        // Arrange
        when(voteRepository.findByVoteIdAndIsDeletedFalse(1L)).thenReturn(Optional.of(testVote));

        // Act
        Optional<Vote> result = voteService.getVoteById(1L);

        // Assert
        assertThat(result).isPresent();
        assertThat(result.get().getVoteName()).isEqualTo("Budget Approval");
        assertThat(result.get().getType()).isEqualTo("YES_NO");
    }

    @Test
    @DisplayName("Should return empty when vote not found")
    void testGetVoteById_NotFound() {
        // Arrange
        when(voteRepository.findByVoteIdAndIsDeletedFalse(999L)).thenReturn(Optional.empty());

        // Act
        Optional<Vote> result = voteService.getVoteById(999L);

        // Assert
        assertThat(result).isEmpty();
    }

    // ==================== UPDATE VOTE TESTS ====================

    @Test
    @DisplayName("Should update vote successfully")
    void testUpdateVote_Success() {
        // Arrange
        VoteRequest updateRequest = new VoteRequest();
        updateRequest.setGroupId(1L);
        updateRequest.setVoteName("Updated Vote");
        updateRequest.setType("MULTIPLE_CHOICE");
        updateRequest.setProofLink("http://updated-proof.com");
        updateRequest.setClosedAt(LocalDateTime.now().plusDays(14));

        when(voteRepository.findByVoteIdAndIsDeletedFalse(1L)).thenReturn(Optional.of(testVote));
        when(voteRepository.save(any(Vote.class))).thenAnswer(inv -> inv.getArgument(0));

        // Act
        Vote result = voteService.updateVote(1L, updateRequest);

        // Assert
        assertThat(result.getVoteName()).isEqualTo("Updated Vote");
        assertThat(result.getType()).isEqualTo("MULTIPLE_CHOICE");
        assertThat(result.getProofLink()).isEqualTo("http://updated-proof.com");
        verify(voteRepository).save(testVote);
    }

    @Test
    @DisplayName("Should throw exception when updating non-existent vote")
    void testUpdateVote_NotFound() {
        // Arrange
        when(voteRepository.findByVoteIdAndIsDeletedFalse(999L)).thenReturn(Optional.empty());

        // Act & Assert
        assertThatThrownBy(() -> voteService.updateVote(999L, voteRequest))
                .isInstanceOf(RuntimeException.class)
                .hasMessageContaining("Vote not found");
    }

    @Test
    @DisplayName("Should update only specific fields")
    void testUpdateVote_PartialUpdate() {
        // Arrange
        VoteRequest updateRequest = new VoteRequest();
        updateRequest.setGroupId(1L);
        updateRequest.setVoteName("Partially Updated");
        updateRequest.setType("YES_NO");  // Keep same
        updateRequest.setProofLink("http://proof.com");  // Keep same

        when(voteRepository.findByVoteIdAndIsDeletedFalse(1L)).thenReturn(Optional.of(testVote));
        when(voteRepository.save(any(Vote.class))).thenAnswer(inv -> inv.getArgument(0));

        // Act
        Vote result = voteService.updateVote(1L, updateRequest);

        // Assert
        assertThat(result.getVoteName()).isEqualTo("Partially Updated");
        assertThat(result.getType()).isEqualTo("YES_NO");
    }

    // ==================== DELETE VOTE TESTS ====================

    @Test
    @DisplayName("Should soft delete vote successfully")
    void testSoftDeleteVote_Success() {
        // Arrange
        when(voteRepository.findByVoteIdAndIsDeletedFalse(1L)).thenReturn(Optional.of(testVote));
        when(voteRepository.save(any(Vote.class))).thenAnswer(inv -> inv.getArgument(0));

        // Act
        voteService.softDeleteVote(1L);

        // Assert
        assertThat(testVote.isDeleted()).isTrue();
        verify(voteRepository).save(testVote);
    }

    @Test
    @DisplayName("Should throw exception when deleting non-existent vote")
    void testSoftDeleteVote_NotFound() {
        // Arrange
        when(voteRepository.findByVoteIdAndIsDeletedFalse(999L)).thenReturn(Optional.empty());

        // Act & Assert
        assertThatThrownBy(() -> voteService.softDeleteVote(999L))
                .isInstanceOf(RuntimeException.class)
                .hasMessageContaining("Vote not found or already deleted");
    }

    @Test
    @DisplayName("Should throw exception when deleting already deleted vote")
    void testSoftDeleteVote_AlreadyDeleted() {
        // Arrange
        testVote.setDeleted(true);
        when(voteRepository.findByVoteIdAndIsDeletedFalse(1L)).thenReturn(Optional.empty());

        // Act & Assert
        assertThatThrownBy(() -> voteService.softDeleteVote(1L))
                .isInstanceOf(RuntimeException.class)
                .hasMessageContaining("Vote not found or already deleted");
    }
}