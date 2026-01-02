package com.growlyt.module.enterprise.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Comment creation request")
public class CommentRequest {

    @NotBlank(message = "Resource type is required")
    @Schema(description = "Type of resource being commented on", example = "article")
    private String resourceType;

    @NotNull(message = "Resource ID is required")
    @Schema(description = "ID of the resource being commented on")
    private UUID resourceId;

    @NotBlank(message = "Comment content is required")
    @Size(max = 5000, message = "Comment must be at most 5000 characters")
    @Schema(description = "Comment content")
    private String content;

    @Schema(description = "Parent comment ID for replies")
    private UUID parentId;

    @Schema(description = "List of mentioned user IDs")
    private List<UUID> mentionedUsers;
}
