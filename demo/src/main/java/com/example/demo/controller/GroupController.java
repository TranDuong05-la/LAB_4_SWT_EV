package com.example.demo.controller;

import com.example.demo.model.request.GroupRequest;
import com.example.demo.model.response.GroupResponse;
import com.example.demo.service.GroupService;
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
@RequestMapping("/api/groups")
@SecurityRequirement(name = "api")
@RequiredArgsConstructor
@Tag(name = "Group", description = "Group management APIs")
public class GroupController {

    @Autowired
    private final GroupService groupService;

    /**
     * CREATE GROUP
     * POST /api/groups
     */
    @PostMapping
    @Operation(summary = "Create a new group")
    public ResponseEntity<GroupResponse> createGroup(@Valid @RequestBody GroupRequest request) {
        GroupResponse response = groupService.createGroup(request);
        return new ResponseEntity<>(response, HttpStatus.CREATED);
    }

    /**
     * UPDATE GROUP
     * PUT /api/groups/{id}
     */
    @PutMapping("/{id}")
    @Operation(summary = "Update a group")
    public ResponseEntity<GroupResponse> updateGroup(
            @PathVariable Long id,
            @Valid @RequestBody GroupRequest request) {
        GroupResponse response = groupService.updateGroup(id, request);
        return ResponseEntity.ok(response);
    }

    /**
     * DELETE GROUP
     * DELETE /api/groups/{id}
     */
    @DeleteMapping("/{id}")
    @Operation(summary = "Delete a group")
    public ResponseEntity<Map<String, String>> deleteGroup(@PathVariable Long id) {
        groupService.deleteGroup(id);

        Map<String, String> response = new HashMap<>();
        response.put("message", "Group deleted successfully");
        response.put("groupId", id.toString());

        return ResponseEntity.ok(response);
    }

    /**
     * GET GROUP BY ID
     * GET /api/groups/{id}
     */
    @GetMapping("/{id}")
    @Operation(summary = "Get group by ID")
    public ResponseEntity<GroupResponse> getGroupById(@PathVariable Long id) {
        GroupResponse response = groupService.getGroupById(id);
        return ResponseEntity.ok(response);
    }

    /**
     * GET ALL GROUPS
     * GET /api/groups
     */
    @GetMapping
    @Operation(summary = "Get all groups")
    public ResponseEntity<List<GroupResponse>> getAllGroups() {
        List<GroupResponse> response = groupService.getAllGroups();
        return ResponseEntity.ok(response);
    }

    /**
     * GET GROUPS BY USER ID
     * GET /api/groups/user/{userId}
     */
    @GetMapping("/user/{userId}")
    @Operation(summary = "Get groups by user ID")
    public ResponseEntity<List<GroupResponse>> getGroupsByUserId(@PathVariable Long userId) {
        List<GroupResponse> response = groupService.getGroupsByUserId(userId);
        return ResponseEntity.ok(response);
    }

    /**
     * GET GROUP BY VEHICLE ID
     * GET /api/groups/vehicle/{vehicleId}
     */
    @GetMapping("/vehicle/{vehicleId}")
    @Operation(summary = "Get group by vehicle ID")
    public ResponseEntity<GroupResponse> getGroupByVehicleId(@PathVariable Long vehicleId) {
        GroupResponse response = groupService.getGroupByVehicleId(vehicleId);
        return ResponseEntity.ok(response);
    }
}