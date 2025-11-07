package com.example.demo.service;

import com.example.demo.entity.*;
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
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("VoteService - Main Flow Tests")
class VoteServiceTest {

    @Mock private VoteRepository voteRepository;
    @Mock private ModelMapper modelMapper;
    @Mock private GroupMembersRepository groupMembersRepository;

    @InjectMocks
    private VoteService voteService;

    private Vote testVote;
    private GroupMembers testGroupMember;
    private VoteRequest voteRequest;

    @BeforeEach
    void setUp() {
        Group testGroup = new Group();
        testGroup.setId(1L);
        testGroup.setName("Test Group");

        testGroupMember = new GroupMembers();
        testGroupMember.setGroupMemberId(1L);
        testGroupMember.setGroup(testGroup);

        testVote = new Vote();
        testVote.setVoteId(1L);
        testVote.setVoteName("Budget Approval");
        testVote.setType("YES_NO");
        testVote.setProofLink("http://proof.com");
        testVote.setCreatedAt(LocalDateTime.now());
        testVote.setClosedAt(LocalDateTime.now().plusDays(7));
        testVote.setDeleted(false);
        testVote.setGroupMembers(testGroupMember);

        voteRequest = new VoteRequest();
        voteRequest.setGroupId(1L);
        voteRequest.setVoteName("Budget Approval");
        voteRequest.setType("YES_NO");
        voteRequest.setProofLink("http://proof.com");
        voteRequest.setClosedAt(LocalDateTime.now().plusDays(7));
    }

    // ==================== ❌ EXPECTED vs ACTUAL ====================

    @Test
    @DisplayName("Vote type validation")
    void testVoteType() {
        when(groupMembersRepository.findById(1L)).thenReturn(Optional.of(testGroupMember));
        when(voteRepository.save(any(Vote.class))).thenAnswer(inv -> {
            Vote saved = inv.getArgument(0);
            saved.setVoteId(1L);
            saved.setType("YES_NO");
            return saved;
        });

        Vote result = voteService.createVote(voteRequest);

        assertEquals("MULTIPLE_CHOICE", result.getType(), "Vote type mismatch");
    }

    @Test
    @DisplayName("Vote count validation")
    void testVoteCount() {
        when(voteRepository.findByIsDeletedFalse()).thenReturn(List.of(testVote));

        List<Vote> results = voteService.getAllActiveVotes();

        assertEquals(3, results.size(), "Vote count mismatch");
    }

    // ==================== ✅ PASSING TESTS ====================

    @Test
    @DisplayName("Create vote successfully")
    void testCreateVote_Success() {
        when(groupMembersRepository.findById(1L)).thenReturn(Optional.of(testGroupMember));
        when(voteRepository.save(any(Vote.class))).thenAnswer(inv -> {
            Vote saved = inv.getArgument(0);
            saved.setVoteId(1L);
            return saved;
        });

        Vote result = voteService.createVote(voteRequest);

        assertThat(result).isNotNull();
        assertThat(result.getVoteName()).isEqualTo("Budget Approval");
        assertThat(result.getType()).isEqualTo("YES_NO");
    }

    @Test
    @DisplayName("Reject vote creation when group member not found")
    void testCreateVote_GroupMemberNotFound() {
        when(groupMembersRepository.findById(999L)).thenReturn(Optional.empty());
        voteRequest.setGroupId(999L);

        assertThatThrownBy(() -> voteService.createVote(voteRequest))
                .isInstanceOf(RuntimeException.class)
                .hasMessageContaining("GroupMember not found");
    }

    @Test
    @DisplayName("Get all active votes")
    void testGetAllActiveVotes() {
        when(voteRepository.findByIsDeletedFalse()).thenReturn(List.of(testVote));

        List<Vote> results = voteService.getAllActiveVotes();

        assertThat(results).hasSize(1);
    }

    @Test
    @DisplayName("Get vote by ID")
    void testGetVoteById() {
        when(voteRepository.findByVoteIdAndIsDeletedFalse(1L)).thenReturn(Optional.of(testVote));

        Optional<Vote> result = voteService.getVoteById(1L);

        assertThat(result).isPresent();
        assertThat(result.get().getVoteName()).isEqualTo("Budget Approval");
    }

    @Test
    @DisplayName("Update vote successfully")
    void testUpdateVote_Success() {
        VoteRequest updateRequest = new VoteRequest();
        updateRequest.setGroupId(1L);
        updateRequest.setVoteName("Updated Vote");
        updateRequest.setType("MULTIPLE_CHOICE");

        when(voteRepository.findByVoteIdAndIsDeletedFalse(1L)).thenReturn(Optional.of(testVote));
        when(voteRepository.save(any(Vote.class))).thenAnswer(inv -> inv.getArgument(0));

        Vote result = voteService.updateVote(1L, updateRequest);

        assertThat(result.getVoteName()).isEqualTo("Updated Vote");
    }

    @Test
    @DisplayName("Delete vote successfully")
    void testSoftDeleteVote_Success() {
        when(voteRepository.findByVoteIdAndIsDeletedFalse(1L)).thenReturn(Optional.of(testVote));
        when(voteRepository.save(any(Vote.class))).thenAnswer(inv -> inv.getArgument(0));

        voteService.softDeleteVote(1L);

        assertThat(testVote.isDeleted()).isTrue();
    }
}