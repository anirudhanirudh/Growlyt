package com.growlyt.module.lead.dto;

import com.growlyt.module.lead.entity.LeadNote;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

/**
 * Lead note response DTO.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Lead note response")
public class LeadNoteResponse {

    @Schema(description = "Note ID")
    private UUID id;

    @Schema(description = "Lead ID")
    private UUID leadId;

    @Schema(description = "Note content")
    private String content;

    @Schema(description = "Is private note")
    private Boolean isPrivate;

    @Schema(description = "Created by user ID")
    private UUID userId;

    @Schema(description = "Created by user name")
    private String userName;

    @Schema(description = "Mentioned user IDs")
    private List<UUID> mentionedUserIds;

    @Schema(description = "Created timestamp")
    private Instant createdAt;

    @Schema(description = "Updated timestamp")
    private Instant updatedAt;

    /**
     * Create from LeadNote entity.
     */
    public static LeadNoteResponse from(LeadNote note) {
        return LeadNoteResponse.builder()
                .id(note.getId())
                .leadId(note.getLeadId())
                .content(note.getContent())
                .isPrivate(note.getIsPrivate())
                .userId(note.getUserId())
                .mentionedUserIds(note.getMentionedUserIds())
                .createdAt(note.getCreatedAt())
                .updatedAt(note.getUpdatedAt())
                .build();
    }
}
