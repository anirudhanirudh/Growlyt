package com.growlyt.module.sales.mapper;

import com.growlyt.module.sales.dto.SendEmailRequest;
import com.growlyt.module.sales.entity.EmailOutreach;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * Mapper for EmailOutreach entity to DTOs.
 */
@Component
public class EmailOutreachMapper {

    public EmailOutreachResponse toResponse(EmailOutreach entity) {
        if (entity == null) return null;

        return EmailOutreachResponse.builder()
                .id(entity.getId())
                .leadId(entity.getSalesLead() != null ? entity.getSalesLead().getId() : null)
                .leadName(entity.getSalesLead() != null ? entity.getSalesLead().getFullName() : null)
                .sequenceId(entity.getSequence() != null ? entity.getSequence().getId() : null)
                .sequenceStep(entity.getStepNumber())
                .subject(entity.getSubject())
                .bodyHtml(entity.getBodyHtml())
                .bodyText(entity.getBodyText())
                .status(entity.getStatus())
                .statusDisplayName(entity.getStatusEnum().getDisplayName())
                .tracking(EmailOutreachResponse.TrackingInfo.builder()
                        .openedAt(entity.getOpenedAt())
                        .openCount(entity.getOpenCount())
                        .clickedAt(entity.getClickedAt())
                        .clickCount(entity.getClickCount())
                        .repliedAt(entity.getRepliedAt())
                        .replySentiment(entity.getReplySentiment())
                        .build())
                .personalization(entity.getPersonalizationData())
                .scheduledAt(entity.getScheduledAt())
                .sentAt(entity.getSentAt())
                .deliveredAt(entity.getDeliveredAt())
                .createdAt(entity.getCreatedAt())
                .build();
    }

    public List<EmailOutreachResponse> toResponseList(List<EmailOutreach> entities) {
        return entities.stream().map(this::toResponse).collect(Collectors.toList());
    }

    public EmailOutreach toEntity(SendEmailRequest request) {
        return EmailOutreach.builder()
                .subject(request.getSubject())
                .bodyHtml(request.getBodyHtml())
                .bodyText(request.getBodyText())
                .fromEmail(request.getFromEmail())
                .fromName(request.getFromName())
                .personalizationData(request.getPersonalizationData())
                .scheduledAt(request.getScheduledAt())
                .build();
    }

    /**
     * Inner response class for email outreach responses.
     */
    @lombok.Data
    @lombok.Builder
    @lombok.NoArgsConstructor
    @lombok.AllArgsConstructor
    public static class EmailOutreachResponse {
        private UUID id;
        private UUID leadId;
        private String leadName;
        private UUID sequenceId;
        private Integer sequenceStep;
        private String subject;
        private String bodyHtml;
        private String bodyText;
        private String status;
        private String statusDisplayName;
        private TrackingInfo tracking;
        private Map<String, Object> personalization;
        private java.time.Instant scheduledAt;
        private java.time.Instant sentAt;
        private java.time.Instant deliveredAt;
        private java.time.Instant createdAt;

        @lombok.Data
        @lombok.Builder
        @lombok.NoArgsConstructor
        @lombok.AllArgsConstructor
        public static class TrackingInfo {
            private java.time.Instant openedAt;
            private Integer openCount;
            private java.time.Instant clickedAt;
            private Integer clickCount;
            private java.time.Instant repliedAt;
            private String replySentiment;
        }
    }
}
