package com.example.demo.controller;

import com.example.demo.model.request.GroupMemberRequest;
import com.example.demo.model.response.GroupMemberResponse;
import com.example.demo.service.GroupMemberService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/group-members")
@SecurityRequirement(name = "api")
@RequiredArgsConstructor
@Tag(name = "Group Member", description = "Group member management APIs")
public class GroupMemberController {

    @Autowired
    private final GroupMemberService groupMemberService;

    /**
     * ADD MEMBER
     * POST /api/group-members
     */
    @PostMapping
    @Operation(summary = "Add a member to group")
    public ResponseEntity<GroupMemberResponse> addMember(@Valid @RequestBody GroupMemberRequest request) {
        GroupMemberResponse response = groupMemberService.addMember(request);
        return new ResponseEntity<>(response, HttpStatus.CREATED);
    }

    /**
     * UPDATE MEMBER
     * PUT /api/group-members/{memberId}
     */
    @PutMapping("/{memberId}")
    @Operation(summary = "Update a group member")
    public ResponseEntity<GroupMemberResponse> updateMember(
            @PathVariable Long memberId,
            @Valid @RequestBody GroupMemberRequest request) {
        GroupMemberResponse response = groupMemberService.updateMember(memberId, request);
        return ResponseEntity.ok(response);
    }

    /**
     * DELETE MEMBER
     * DELETE /api/group-members/{memberId}
     */
    @DeleteMapping("/{memberId}")
    @Operation(summary = "Remove a member from group")
    public ResponseEntity<Map<String, String>> deleteMember(@PathVariable Long memberId) {
        groupMemberService.deleteMember(memberId);

        Map<String, String> response = new HashMap<>();
        response.put("message", "Member removed successfully");
        response.put("memberId", memberId.toString());

        return ResponseEntity.ok(response);
    }

    /**
     * GET GROUP MEMBERS
     * GET /api/group-members/group/{groupId}
     */
    @GetMapping("/group/{groupId}")
    @Operation(summary = "Get all members of a group")
    public ResponseEntity<List<GroupMemberResponse>> getGroupMembers(@PathVariable Long groupId) {
        List<GroupMemberResponse> response = groupMemberService.getGroupMembers(groupId);
        return ResponseEntity.ok(response);
    }

    /**
     * GET USER GROUPS
     * GET /api/group-members/user/{userId}
     */
    @GetMapping("/user/{userId}")
    @Operation(summary = "Get all groups of a user")
    public ResponseEntity<List<GroupMemberResponse>> getUserGroups(@PathVariable Long userId) {
        List<GroupMemberResponse> response = groupMemberService.getUserGroups(userId);
        return ResponseEntity.ok(response);
    }
}