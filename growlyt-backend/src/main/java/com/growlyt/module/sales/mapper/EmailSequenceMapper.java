package com.growlyt.module.sales.mapper;

import com.growlyt.module.sales.dto.CreateEmailSequenceRequest;
import com.growlyt.module.sales.dto.EmailSequenceResponse;
import com.growlyt.module.sales.entity.EmailSequence;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.stream.Collectors;

/**
 * Mapper for EmailSequence entity to DTOs.
 */
@Component
public class EmailSequenceMapper {

    public EmailSequenceResponse toResponse(EmailSequence entity) {
        if (entity == null) return null;

        List<EmailSequenceResponse.SequenceStep> steps = entity.getSteps().stream()
                .map(step -> EmailSequenceResponse.SequenceStep.builder()
                        .order(getInt(step, "order", 0))
                        .delayDays(getInt(step, "delayDays", 0))
                        .delayHours(getInt(step, "delayHours", 0))
                        .subject(getString(step, "subject"))
                        .body(getString(step, "body"))
                        .type(getString(step, "type"))
                        .conditions(step.containsKey("conditions") ?
                                (List<String>) step.get("conditions") : null)
                        .build())
                .collect(Collectors.toList());

        return EmailSequenceResponse.builder()
                .id(entity.getId())
                .name(entity.getName())
                .description(entity.getDescription())
                .purpose(entity.getPurpose())
                .steps(steps)
                .settings(EmailSequenceResponse.SequenceSettings.builder()
                        .sendingWindow(EmailSequenceResponse.SequenceSettings.SendingWindow.builder()
                                .startHour(entity.getSendingStartHour())
                                .endHour(entity.getSendingEndHour())
                                .timezone(entity.getSendingTimezone())
                                .excludeWeekends(Boolean.TRUE.equals(entity.getExcludeWeekends()))
                                .build())
                        .trackOpens(Boolean.TRUE.equals(entity.getTrackOpens()))
                        .trackClicks(Boolean.TRUE.equals(entity.getTrackClicks()))
                        .unsubscribeLink(Boolean.TRUE.equals(entity.getUnsubscribeLink()))
                        .build())
                .personalization(EmailSequenceResponse.PersonalizationSettings.builder()
                        .useAiPersonalization(Boolean.TRUE.equals(entity.getUseAiPersonalization()))
                        .fallbackValues(entity.getFallbackValues())
                        .build())
                .performance(EmailSequenceResponse.PerformanceMetrics.builder()
                        .totalSent(entity.getTotalSent())
                        .totalOpened(entity.getTotalOpened())
                        .totalClicked(entity.getTotalClicked())
                        .totalReplied(entity.getTotalReplied())
                        .totalUnsubscribed(entity.getTotalUnsubscribed())
                        .openRate(calculateRate(entity.getTotalOpened(), entity.getTotalSent()))
                        .clickRate(calculateRate(entity.getTotalClicked(), entity.getTotalSent()))
                        .replyRate(calculateRate(entity.getTotalReplied(), entity.getTotalSent()))
                        .build())
                .isActive(Boolean.TRUE.equals(entity.getIsActive()))
                .createdAt(entity.getCreatedAt())
                .updatedAt(entity.getUpdatedAt())
                .build();
    }

    public List<EmailSequenceResponse> toResponseList(List<EmailSequence> entities) {
        return entities.stream().map(this::toResponse).collect(Collectors.toList());
    }

    public EmailSequence toEntity(CreateEmailSequenceRequest request) {
        EmailSequence.EmailSequenceBuilder builder = EmailSequence.builder()
                .name(request.getName())
                .description(request.getDescription())
                .purpose(request.getPurpose())
                .steps(request.getSteps());

        if (request.getSettings() != null) {
            if (request.getSettings().getSendingWindow() != null) {
                builder.sendingStartHour(request.getSettings().getSendingWindow().getStartHour())
                        .sendingEndHour(request.getSettings().getSendingWindow().getEndHour())
                        .sendingTimezone(request.getSettings().getSendingWindow().getTimezone())
                        .excludeWeekends(request.getSettings().getSendingWindow().getExcludeWeekends());
            }
            builder.trackOpens(request.getSettings().getTrackOpens())
                    .trackClicks(request.getSettings().getTrackClicks())
                    .unsubscribeLink(request.getSettings().getUnsubscribeLink());
        }

        if (request.getPersonalization() != null) {
            builder.useAiPersonalization(request.getPersonalization().getUseAiPersonalization())
                    .fallbackValues(request.getPersonalization().getFallbackValues());
        }

        return builder.build();
    }

    public void updateEntity(EmailSequence entity, CreateEmailSequenceRequest request) {
        if (request.getName() != null) entity.setName(request.getName());
        if (request.getDescription() != null) entity.setDescription(request.getDescription());
        if (request.getPurpose() != null) entity.setPurpose(request.getPurpose());
        if (request.getSteps() != null) entity.setSteps(request.getSteps());

        if (request.getSettings() != null) {
            if (request.getSettings().getSendingWindow() != null) {
                if (request.getSettings().getSendingWindow().getStartHour() != null)
                    entity.setSendingStartHour(request.getSettings().getSendingWindow().getStartHour());
                if (request.getSettings().getSendingWindow().getEndHour() != null)
                    entity.setSendingEndHour(request.getSettings().getSendingWindow().getEndHour());
                if (request.getSettings().getSendingWindow().getTimezone() != null)
                    entity.setSendingTimezone(request.getSettings().getSendingWindow().getTimezone());
                if (request.getSettings().getSendingWindow().getExcludeWeekends() != null)
                    entity.setExcludeWeekends(request.getSettings().getSendingWindow().getExcludeWeekends());
            }
            if (request.getSettings().getTrackOpens() != null)
                entity.setTrackOpens(request.getSettings().getTrackOpens());
            if (request.getSettings().getTrackClicks() != null)
                entity.setTrackClicks(request.getSettings().getTrackClicks());
            if (request.getSettings().getUnsubscribeLink() != null)
                entity.setUnsubscribeLink(request.getSettings().getUnsubscribeLink());
        }

        if (request.getPersonalization() != null) {
            if (request.getPersonalization().getUseAiPersonalization() != null)
                entity.setUseAiPersonalization(request.getPersonalization().getUseAiPersonalization());
            if (request.getPersonalization().getFallbackValues() != null)
                entity.setFallbackValues(request.getPersonalization().getFallbackValues());
        }
    }

    private String getString(java.util.Map<String, Object> map, String key) {
        if (map == null || !map.containsKey(key)) return null;
        Object value = map.get(key);
        return value != null ? value.toString() : null;
    }

    private int getInt(java.util.Map<String, Object> map, String key, int defaultValue) {
        if (map == null || !map.containsKey(key)) return defaultValue;
        Object value = map.get(key);
        if (value instanceof Number) return ((Number) value).intValue();
        return defaultValue;
    }

    private java.math.BigDecimal calculateRate(Integer numerator, Integer denominator) {
        if (denominator == null || denominator == 0 || numerator == null) {
            return java.math.BigDecimal.ZERO;
        }
        return java.math.BigDecimal.valueOf(numerator)
                .divide(java.math.BigDecimal.valueOf(denominator), 4, java.math.RoundingMode.HALF_UP)
                .multiply(java.math.BigDecimal.valueOf(100));
    }
}
