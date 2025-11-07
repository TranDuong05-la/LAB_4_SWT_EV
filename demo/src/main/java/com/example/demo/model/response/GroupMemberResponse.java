package com.example.demo.model.response;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class GroupMemberResponse {

    @JsonProperty("groupMemberId")
    private Long groupMemberId;

    @JsonProperty("groupId")
    private Long groupId;

    private String groupName;

    @JsonProperty("userId")
    private Long userId;

    private String username;
    private String userEmail;

    @JsonProperty("price_share")
    private Double priceShare;

    private String role;
    private String contractId;
    private String contractLink;

    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss")
    private LocalDateTime joinedAt;

    private Boolean deleted;
}
