package com.growlyt.module.user.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * Response DTO for user profile.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UserProfileResponse {

    private UUID id;
    private String email;
    private String firstName;
    private String lastName;
    private String avatarUrl;
    private String phone;
    private String status;
    private Instant emailVerifiedAt;
    private Instant lastLoginAt;
    private Integer loginCount;
    private Map<String, Object> preferences;
    private List<OrganizationMembershipInfo> organizations;
    private Instant createdAt;
    private Instant updatedAt;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class OrganizationMembershipInfo {
        private UUID id;
        private String name;
        private String slug;
        private String role;
        private boolean isPrimary;
        private List<String> permissions;
    }
}
