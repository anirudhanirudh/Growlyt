package com.growlyt.module.enterprise.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
@Schema(description = "Task response")
public class TaskResponse {

    private UUID id;
    private String title;
    private String description;
    private String resourceType;
    private UUID resourceId;
    private String resourceName;
    private UserInfo assignedTo;
    private UserInfo assignedBy;
    private Instant dueDate;
    private String priority;
    private String status;
    private Instant completedAt;
    private Instant createdAt;
    private Instant updatedAt;
    private boolean isOverdue;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class UserInfo {
        private UUID id;
        private String name;
        private String email;
        private String avatarUrl;
    }
}
