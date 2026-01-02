package com.growlyt.module.enterprise.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.util.Map;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
@Schema(description = "Audit log entry response")
public class AuditLogResponse {

    private UUID id;
    private UserInfo user;
    private String action;
    private String resourceType;
    private UUID resourceId;
    private String resourceName;
    private Map<String, Object> changes;
    private String ipAddress;
    private String userAgent;
    private boolean success;
    private String failureReason;
    private Instant timestamp;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class UserInfo {
        private UUID id;
        private String email;
        private String name;
        private String avatarUrl;
    }
}
