package com.growlyt.module.lead.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;
import java.util.UUID;

/**
 * Create lead note request DTO.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Create lead note request")
public class CreateLeadNoteRequest {

    @NotBlank(message = "Content is required")
    @Schema(description = "Note content", required = true)
    private String content;

    @Schema(description = "Is private note (only visible to creator)")
    private Boolean isPrivate;

    @Schema(description = "User IDs to mention/notify")
    private List<UUID> mentionedUserIds;
}
