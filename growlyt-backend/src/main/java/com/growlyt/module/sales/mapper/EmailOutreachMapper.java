package com.growlyt.module.sales.mapper;

import com.growlyt.module.sales.dto.SendEmailRequest;
import com.growlyt.module.sales.entity.EmailOutreach;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;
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
                .sequenceId(entity.getSequenceId())
                .sequenceStep(entity.getSequenceStep())
                .subject(entity.getSubject())
                .body(entity.getBody())
                .status(entity.getStatus())
                .statusDisplayName(entity.getStatusEnum().getDisplayName())
                .tracking(EmailOutreachResponse.TrackingInfo.builder()
                        .openedAt(entity.getOpenedAt())
                        .openCount(entity.getOpenCount())
                        .clickedAt(entity.getClickedAt())
                        .clickCount(entity.getClickCount())
                        .repliedAt(entity.getRepliedAt())
                        .bouncedAt(entity.getBouncedAt())
                        .bounceType(entity.getBounceType())
                        .unsubscribedAt(entity.getUnsubscribedAt())
                        .build())
                .personalization(entity.getPersonalizationData())
                .aiGenerated(Boolean.TRUE.equals(entity.getAiGenerated()))
                .scheduledAt(entity.getScheduledAt())
                .sentAt(entity.getSentAt())
                .createdAt(entity.getCreatedAt())
                .build();
    }

    public List<EmailOutreachResponse> toResponseList(List<EmailOutreach> entities) {
        return entities.stream().map(this::toResponse).collect(Collectors.toList());
    }

    public EmailOutreach toEntity(SendEmailRequest request, Long leadId) {
        return EmailOutreach.builder()
                .subject(request.getSubject())
                .body(request.getBody())
                .sequenceId(request.getSequenceId())
                .sequenceStep(request.getSequenceStep())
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
        private Long id;
        private Long leadId;
        private String leadName;
        private Long sequenceId;
        private Integer sequenceStep;
        private String subject;
        private String body;
        private String status;
        private String statusDisplayName;
        private TrackingInfo tracking;
        private Map<String, Object> personalization;
        private Boolean aiGenerated;
        private java.time.Instant scheduledAt;
        private java.time.Instant sentAt;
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
            private java.time.Instant bouncedAt;
            private String bounceType;
            private java.time.Instant unsubscribedAt;
        }
    }
}
