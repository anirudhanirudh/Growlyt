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
@Schema(description = "Comment response")
public class CommentResponse {

    private UUID id;
    private String resourceType;
    private UUID resourceId;
    private AuthorInfo author;
    private String content;
    private UUID parentId;
    private List<UUID> mentionedUsers;
    private boolean isResolved;
    private ResolverInfo resolvedBy;
    private Instant resolvedAt;
    private Instant createdAt;
    private Instant updatedAt;
    private List<CommentResponse> replies;
    private int replyCount;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class AuthorInfo {
        private UUID id;
        private String name;
        private String email;
        private String avatarUrl;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ResolverInfo {
        private UUID id;
        private String name;
    }
}
