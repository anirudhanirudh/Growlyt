package com.growlyt.module.lead.dto;

import com.growlyt.module.lead.entity.Lead;
import com.growlyt.module.lead.entity.LeadSourceType;
import com.growlyt.module.lead.entity.LeadStatus;
import com.growlyt.module.lead.entity.LeadTemperature;
import com.growlyt.module.lead.entity.NurtureStatus;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * Full lead response DTO.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Lead details response")
public class LeadResponse {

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

    @Schema(description = "Phone number")
    private String phone;

    @Schema(description = "Company name")
    private String company;

    @Schema(description = "Job title")
    private String jobTitle;

    @Schema(description = "Location information")
    private LocationDto location;

    @Schema(description = "Scoring information")
    private ScoringDto scoring;

    @Schema(description = "Source attribution")
    private SourceDto source;

    @Schema(description = "Lead status")
    private LeadStatus status;

    @Schema(description = "Assignment information")
    private AssignmentDto assignment;

    @Schema(description = "Nurturing information")
    private NurturingDto nurturing;

    @Schema(description = "CRM sync information")
    private CrmDto crm;

    @Schema(description = "Custom fields")
    private Map<String, Object> customFields;

    @Schema(description = "Tags")
    private List<String> tags;

    @Schema(description = "Lead statistics")
    private StatsDto stats;

    @Schema(description = "Last activity timestamp")
    private Instant lastActivityAt;

    @Schema(description = "Created timestamp")
    private Instant createdAt;

    @Schema(description = "Updated timestamp")
    private Instant updatedAt;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class LocationDto {
        private String city;
        private String state;
        private String country;
        private String timezone;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ScoringDto {
        private Integer score;
        private LeadTemperature temperature;
        private Integer fitScore;
        private Integer engagementScore;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class SourceDto {
        private LeadSourceType type;
        private String detail;
        private String url;
        private String firstPage;
        private UtmDto utm;
        private String referrerUrl;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class UtmDto {
        private String source;
        private String medium;
        private String campaign;
        private String content;
        private String term;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class AssignmentDto {
        private UUID assignedToId;
        private String assignedToName;
        private String assignedToEmail;
        private Instant assignedAt;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class NurturingDto {
        private UUID sequenceId;
        private String sequenceName;
        private Integer currentStep;
        private Integer totalSteps;
        private NurtureStatus status;
        private Instant enrolledAt;
        private Instant nextStepAt;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class CrmDto {
        private String id;
        private String type;
        private Instant lastSyncedAt;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class StatsDto {
        private Long pageViews;
        private Long formSubmissions;
        private Long emailsOpened;
        private Long emailsClicked;
        private Long daysAsLead;
    }

    /**
     * Create from Lead entity.
     */
    public static LeadResponse from(Lead lead) {
        return LeadResponse.builder()
                .id(lead.getId())
                .email(lead.getEmail())
                .firstName(lead.getFirstName())
                .lastName(lead.getLastName())
                .fullName(lead.getFullName())
                .phone(lead.getPhone())
                .company(lead.getCompany())
                .jobTitle(lead.getJobTitle())
                .location(LocationDto.builder()
                        .city(lead.getCity())
                        .state(lead.getState())
                        .country(lead.getCountry())
                        .timezone(lead.getTimezone())
                        .build())
                .scoring(ScoringDto.builder()
                        .score(lead.getScore())
                        .temperature(lead.getTemperature())
                        .fitScore(lead.getFitScore())
                        .engagementScore(lead.getEngagementScore())
                        .build())
                .source(SourceDto.builder()
                        .type(lead.getSourceType())
                        .detail(lead.getSourceDetail())
                        .url(lead.getSourceUrl())
                        .firstPage(lead.getFirstPageUrl())
                        .utm(UtmDto.builder()
                                .source(lead.getUtmSource())
                                .medium(lead.getUtmMedium())
                                .campaign(lead.getUtmCampaign())
                                .content(lead.getUtmContent())
                                .term(lead.getUtmTerm())
                                .build())
                        .referrerUrl(lead.getReferrerUrl())
                        .build())
                .status(lead.getStatus())
                .nurturing(lead.getNurtureSequenceId() != null ? NurturingDto.builder()
                        .sequenceId(lead.getNurtureSequenceId())
                        .currentStep(lead.getNurtureStep())
                        .status(lead.getNurtureStatus())
                        .enrolledAt(lead.getNurtureEnrolledAt())
                        .nextStepAt(lead.getNurtureNextStepAt())
                        .build() : null)
                .crm(lead.getCrmId() != null ? CrmDto.builder()
                        .id(lead.getCrmId())
                        .type(lead.getCrmType())
                        .lastSyncedAt(lead.getLastSyncedAt())
                        .build() : null)
                .customFields(lead.getCustomFields())
                .tags(lead.getTags())
                .lastActivityAt(lead.getLastActivityAt())
                .createdAt(lead.getCreatedAt())
                .updatedAt(lead.getUpdatedAt())
                .build();
    }
}
