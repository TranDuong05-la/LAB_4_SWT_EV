package com.example.demo.model.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.time.LocalDateTime;

@Data
public class VoteRequest {

    @NotNull(message = "Group ID cannot be null")
    private Long groupId;

    @NotBlank(message = "Vote name cannot be empty")
    @Size(max = 255, message = "Vote name cannot exceed 255 characters")
    private String voteName;

    @NotBlank(message = "Vote type cannot be empty")
    @Size(max = 50, message = "Vote type cannot exceed 50 characters")
    private String type; // e.g., "YES_NO", "MULTIPLE_CHOICE"

    // Optional fields for creation
    private String proofLink;
    private LocalDateTime closedAt;
}