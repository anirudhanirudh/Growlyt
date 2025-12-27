package com.growlyt.module.lead.dto;

import com.growlyt.module.lead.entity.EmailTemplate;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

/**
 * Email template response DTO.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Email template response")
public class EmailTemplateResponse {

    @Schema(description = "Template ID")
    private UUID id;

    @Schema(description = "Organization ID")
    private UUID organizationId;

    @Schema(description = "Template name")
    private String name;

    @Schema(description = "Email subject")
    private String subject;

    @Schema(description = "Preview text")
    private String previewText;

    @Schema(description = "HTML content")
    private String htmlContent;

    @Schema(description = "Plain text content")
    private String textContent;

    @Schema(description = "Template type")
    private String templateType;

    @Schema(description = "Available variables for substitution")
    private List<String> availableVariables;

    @Schema(description = "Is template active")
    private Boolean isActive;

    @Schema(description = "Template statistics")
    private TemplateStats stats;

    @Schema(description = "Last test email sent to")
    private String testEmailSentTo;

    @Schema(description = "Last test email timestamp")
    private Instant testEmailSentAt;

    @Schema(description = "Created timestamp")
    private Instant createdAt;

    @Schema(description = "Updated timestamp")
    private Instant updatedAt;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class TemplateStats {
        private Integer sendCount;
        private Integer openCount;
        private Integer clickCount;
        private BigDecimal openRate;
        private BigDecimal clickRate;
    }

    /**
     * Create from entity.
     */
    public static EmailTemplateResponse from(EmailTemplate template) {
        return EmailTemplateResponse.builder()
                .id(template.getId())
                .organizationId(template.getOrganizationId())
                .name(template.getName())
                .subject(template.getSubject())
                .previewText(template.getPreviewText())
                .htmlContent(template.getHtmlContent())
                .textContent(template.getTextContent())
                .templateType(template.getTemplateType())
                .availableVariables(template.getAvailableVariables())
                .isActive(template.getIsActive())
                .stats(TemplateStats.builder()
                        .sendCount(template.getSendCount())
                        .openCount(template.getOpenCount())
                        .clickCount(template.getClickCount())
                        .openRate(template.getOpenRate())
                        .clickRate(template.getClickRate())
                        .build())
                .testEmailSentTo(template.getTestEmailSentTo())
                .testEmailSentAt(template.getTestEmailSentAt())
                .createdAt(template.getCreatedAt())
                .updatedAt(template.getUpdatedAt())
                .build();
    }
}
