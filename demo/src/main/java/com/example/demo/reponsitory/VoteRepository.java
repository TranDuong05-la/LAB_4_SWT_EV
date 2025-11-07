package com.example.demo.reponsitory;

import com.example.demo.entity.Vote;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface VoteRepository extends JpaRepository<Vote, Long>
{
    List<Vote> findByIsDeletedFalse();
    Optional<Vote> findByVoteIdAndIsDeletedFalse(Long voteId);
}
