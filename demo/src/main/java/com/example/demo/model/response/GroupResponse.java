package com.example.demo.model.response;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class GroupResponse {

//    private Long id;
//
//    @JsonProperty("vehicleId")
//    private Long vehicleId;
//
//    private String name;
//
//    @JsonProperty("contractLink")
//    private String contractLink;
//
//    private Long creatorId;
//    private String creatorUsername;
//
//    private List<UserInfo> users;
//
//    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss")
//    private LocalDateTime createdAt;
//
//    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss")
//    private LocalDateTime updatedAt;
//
//    @Data
//    @NoArgsConstructor
//    @AllArgsConstructor
//    @Builder
//    public static class UserInfo {
//        private Long id;
//        private String username;
//
//        @JsonProperty("price_share")
//        private Double priceShare;
//
//        private String role;
//        private String email;
//
//        @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss")
//        private LocalDateTime joinedAt;
//    }
private Long id;
    private Long vehicleId;
    private String name;
    private String contractLink;
    private Long creatorId;
    private String creatorUsername;

    private List<UserInfo> users;  // ✅ HOẶC đổi thành "members" nếu Frontend dùng "members"

    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class UserInfo {
        private Long id;
        private String username;
        private String email;
        private Double priceShare;
        private String role;
        private LocalDateTime joinedAt;
    }
}
