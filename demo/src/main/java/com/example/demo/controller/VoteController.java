package com.example.demo.controller;

import com.example.demo.entity.Vote;
import com.example.demo.model.request.VoteRequest;
import com.example.demo.service.VoteService;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/votes")
@SecurityRequirement(name = "api")
@RequiredArgsConstructor
@Validated // Enable validation on path variables if needed, for @Valid on request body
public class VoteController {

    private final VoteService voteService;

    @PostMapping
    public ResponseEntity<Vote> createVote(@Valid @RequestBody VoteRequest voteRequest) {
        Vote newVote = voteService.createVote(voteRequest);
        return new ResponseEntity<>(newVote, HttpStatus.CREATED);
    }

    @GetMapping
    public ResponseEntity<List<Vote>> getAllActiveVotes() {
        List<Vote> votes = voteService.getAllActiveVotes();
        return ResponseEntity.ok(votes);
    }

    @GetMapping("/{id}")
    public ResponseEntity<Vote> getVoteById(@PathVariable Long id) {
        return voteService.getVoteById(id)
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @PutMapping("/{id}")
    public ResponseEntity<Vote> updateVote(@PathVariable Long id, @Valid @RequestBody VoteRequest voteRequest) {
        try {
            Vote updatedVote = voteService.updateVote(id, voteRequest);
            return ResponseEntity.ok(updatedVote);
        } catch (RuntimeException e) {
            return ResponseEntity.notFound().build(); // Or a more specific error response
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> softDeleteVote(@PathVariable Long id) {
        try {
            voteService.softDeleteVote(id);
            return ResponseEntity.noContent().build(); // 204 No Content
        } catch (RuntimeException e) {
            return ResponseEntity.notFound().build(); // Or a more specific error response
        }
    }
}