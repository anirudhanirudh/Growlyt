package com.growlyt.module.agency.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.util.UUID;

/**
 * Response DTO for impersonation session.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ImpersonationResponse {

    private UUID sessionId;
    private String impersonationToken;
    private ClientInfo client;
    private Long expiresIn;
    private Instant expiresAt;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ClientInfo {
        private UUID id;
        private UUID organizationId;
        private String name;
        private String plan;
    }
}
