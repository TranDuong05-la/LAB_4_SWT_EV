package com.example.demo.service;

import com.example.demo.entity.Group;
import com.example.demo.entity.GroupMembers;
import com.example.demo.entity.Vote;
import com.example.demo.model.request.VoteRequest;
import com.example.demo.reponsitory.GroupMembersRepository;
import com.example.demo.reponsitory.VoteRepository;
import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class VoteService {

    private final VoteRepository voteRepository;
    private final ModelMapper modelMapper;
    private final GroupMembersRepository groupMembersRepository;//    @Autowired
//    GroupMembersRepository groupMembersRepository;

    @Transactional
    public Vote createVote(VoteRequest request) {
        Vote vote = new Vote();

        vote.setVoteName(request.getVoteName());
        vote.setType(request.getType());
        vote.setProofLink(request.getProofLink());
        vote.setClosedAt(request.getClosedAt());
        vote.setDeleted(false);

        // Bắt buộc load GroupMembers từ DB
        GroupMembers groupMembers = groupMembersRepository.findById(request.getGroupId())
                .orElseThrow(() -> new RuntimeException("GroupMember not found with ID: " + request.getGroupId()));
        vote.setGroupMembers(groupMembers);

        return voteRepository.save(vote);
    }

    public List<Vote> getAllActiveVotes() {
        return voteRepository.findByIsDeletedFalse();
    }

    public Optional<Vote> getVoteById(Long id) {
        return voteRepository.findByVoteIdAndIsDeletedFalse(id);
    }

    @Transactional
    public Vote updateVote(Long id, VoteRequest voteRequest) {
        return voteRepository.findByVoteIdAndIsDeletedFalse(id)
                .map(existingVote -> {
                    // Update only specific fields that are allowed to be changed
                    existingVote.setVoteName(voteRequest.getVoteName());
                    existingVote.setType(voteRequest.getType());
                    existingVote.setProofLink(voteRequest.getProofLink());
                    existingVote.setClosedAt(voteRequest.getClosedAt());
                    // We don't change groupId after creation normally
                    return voteRepository.save(existingVote);
                })
                .orElseThrow(() -> new RuntimeException("Vote not found with ID: " + id)); // Or a custom exception
    }

    @Transactional
    public void softDeleteVote(Long id) {
        voteRepository.findByVoteIdAndIsDeletedFalse(id)
                .ifPresentOrElse(vote -> {
                    vote.setDeleted(true);
                    voteRepository.save(vote);
                }, () -> {
                    throw new RuntimeException("Vote not found or already deleted with ID: " + id); // Or a custom exception
                });
    }


}