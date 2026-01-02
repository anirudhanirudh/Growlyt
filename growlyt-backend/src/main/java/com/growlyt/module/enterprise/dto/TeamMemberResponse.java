package com.growlyt.module.enterprise.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
@Schema(description = "Team member information")
public class TeamMemberResponse {

    private UUID id;
    private String email;
    private String name;
    private String firstName;
    private String lastName;
    private String avatarUrl;
    private String role;
    private CustomRoleInfo customRole;
    private String status;
    private Instant lastActive;
    private boolean mfaEnabled;
    private boolean ssoConnected;
    private Instant joinedAt;
    private List<String> permissions;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class CustomRoleInfo {
        private UUID id;
        private String name;
        private String description;
    }
}
