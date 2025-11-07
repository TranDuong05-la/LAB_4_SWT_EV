package com.example.demo.model.request;


import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class GroupRequest {

    @NotNull(message = "Vehicle ID is required")
    private Long vehicleId;

    @NotBlank(message = "Group name is required")
    private String name;

    @NotBlank(message = "Contract link is required")
    private String contractLink;

    @NotNull(message = "Creator ID is required")
    private Long creatorId; // Group admin ID

    @NotEmpty(message = "At least one member is required")
    @Valid
    private List<GroupMemberInfo> users;

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class GroupMemberInfo {
        @NotNull(message = "User ID is required")
        private Long id;

        private String username;

        @NotNull(message = "Price share is required")
        private Double priceShare; // price_share trong FE

        private String role; // "ADMIN" hoặc "MEMBER"
    }
}