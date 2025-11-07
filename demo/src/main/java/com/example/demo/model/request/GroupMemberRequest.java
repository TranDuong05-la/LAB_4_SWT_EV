package com.example.demo.model.request;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class GroupMemberRequest {

    @NotNull(message = "Group ID is required")
    private Long groupId;

    @NotNull(message = "User ID is required")
    private Long userId;

    @NotNull(message = "Price share is required")
    @Min(value = 0, message = "Price share must be at least 0")
    @Max(value = 100, message = "Price share cannot exceed 100")
    private Double priceShare;

    private String role; // "ADMIN" hoặc "MEMBER"

    private String contractId;
    private String contractLink;
}