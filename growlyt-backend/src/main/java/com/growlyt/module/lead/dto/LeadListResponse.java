package com.growlyt.module.lead.dto;

import com.growlyt.module.lead.entity.Lead;
import com.growlyt.module.lead.entity.LeadSourceType;
import com.growlyt.module.lead.entity.LeadStatus;
import com.growlyt.module.lead.entity.LeadTemperature;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

/**
 * Lead list item response DTO.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Lead list item response")
public class LeadListResponse {

    @Schema(description = "Lead ID")
    private UUID id;

    @Schema(description = "Email address")
    private String email;

    @Schema(description = "First name")
    private String firstName;

    @Schema(description = "Last name")
    private String lastName;

    @Schema(description = "Full name")
    private String fullName;

    @Schema(description = "Company name")
    private String company;

    @Schema(description = "Job title")
    private String jobTitle;

    @Schema(description = "Lead score")
    private Integer score;

    @Schema(description = "Lead temperature")
    private LeadTemperature temperature;

    @Schema(description = "Lead status")
    private LeadStatus status;

    @Schema(description = "Source type")
    private LeadSourceType sourceType;

    @Schema(description = "Source detail")
    private String sourceDetail;

    @Schema(description = "Assigned to user ID")
    private UUID assignedToId;

    @Schema(description = "Assigned to user name")
    private String assignedToName;

    @Schema(description = "Tags")
    private List<String> tags;

    @Schema(description = "Last activity timestamp")
    private Instant lastActivityAt;

    @Schema(description = "Created timestamp")
    private Instant createdAt;

    /**
     * Create from Lead entity.
     */
    public static LeadListResponse from(Lead lead) {
        return LeadListResponse.builder()
                .id(lead.getId())
                .email(lead.getEmail())
                .firstName(lead.getFirstName())
                .lastName(lead.getLastName())
                .fullName(lead.getFullName())
                .company(lead.getCompany())
                .jobTitle(lead.getJobTitle())
                .score(lead.getScore())
                .temperature(lead.getTemperature())
                .status(lead.getStatus())
                .sourceType(lead.getSourceType())
                .sourceDetail(lead.getSourceDetail())
                .assignedToId(lead.getAssignedTo())
                .tags(lead.getTags())
                .lastActivityAt(lead.getLastActivityAt())
                .createdAt(lead.getCreatedAt())
                .build();
    }
}
