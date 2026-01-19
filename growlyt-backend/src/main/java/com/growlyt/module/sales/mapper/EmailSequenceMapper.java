package com.growlyt.module.sales.mapper;

import com.growlyt.module.sales.dto.CreateEmailSequenceRequest;
import com.growlyt.module.sales.dto.EmailSequenceResponse;
import com.growlyt.module.sales.entity.EmailSequence;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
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
                        .stepNumber(getInt(step, "stepNumber", 0))
                        .delayDays(getInt(step, "delayDays", 0))
                        .subject(getString(step, "subject"))
                        .body(getString(step, "body"))
                        .build())
                .collect(Collectors.toList());

        return EmailSequenceResponse.builder()
                .id(entity.getId())
                .name(entity.getName())
                .description(entity.getDescription())
                .sequenceType(entity.getSequenceType())
                .steps(steps)
                .settings(EmailSequenceResponse.SequenceSettings.builder()
                        .sendWindow(entity.getSendWindow())
                        .timezone(entity.getTimezone())
                        .stopOnReply(Boolean.TRUE.equals(entity.getStopOnReply()))
                        .stopOnMeetingBooked(Boolean.TRUE.equals(entity.getStopOnMeetingBooked()))
                        .build())
                .performance(EmailSequenceResponse.PerformanceMetrics.builder()
                        .enrollmentsCount(entity.getEnrollmentsCount())
                        .emailsSent(entity.getEmailsSent())
                        .openRate(entity.getOpenRate())
                        .replyRate(entity.getReplyRate())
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
                .sequenceType(request.getSequenceType())
                .steps(convertStepsToEntityFormat(request.getSteps()));

        if (request.getSettings() != null) {
            builder.sendWindow(request.getSettings().getSendWindow())
                    .timezone(request.getSettings().getTimezone())
                    .stopOnReply(request.getSettings().getStopOnReply())
                    .stopOnMeetingBooked(request.getSettings().getStopOnMeetingBooked());
        }

        return builder.build();
    }

    public void updateEntity(EmailSequence entity, CreateEmailSequenceRequest request) {
        if (request.getName() != null) entity.setName(request.getName());
        if (request.getDescription() != null) entity.setDescription(request.getDescription());
        if (request.getSequenceType() != null) entity.setSequenceType(request.getSequenceType());
        if (request.getSteps() != null) entity.setSteps(convertStepsToEntityFormat(request.getSteps()));

        if (request.getSettings() != null) {
            if (request.getSettings().getSendWindow() != null)
                entity.setSendWindow(request.getSettings().getSendWindow());
            if (request.getSettings().getTimezone() != null)
                entity.setTimezone(request.getSettings().getTimezone());
            if (request.getSettings().getStopOnReply() != null)
                entity.setStopOnReply(request.getSettings().getStopOnReply());
            if (request.getSettings().getStopOnMeetingBooked() != null)
                entity.setStopOnMeetingBooked(request.getSettings().getStopOnMeetingBooked());
        }
    }

    private List<Map<String, Object>> convertStepsToEntityFormat(List<CreateEmailSequenceRequest.SequenceStep> steps) {
        if (steps == null) return new ArrayList<>();
        return steps.stream()
                .map(step -> Map.<String, Object>of(
                        "stepNumber", step.getStepNumber() != null ? step.getStepNumber() : 0,
                        "delayDays", step.getDelayDays() != null ? step.getDelayDays() : 0,
                        "subject", step.getSubject() != null ? step.getSubject() : "",
                        "body", step.getBody() != null ? step.getBody() : ""
                ))
                .collect(Collectors.toList());
    }

    private String getString(Map<String, Object> map, String key) {
        if (map == null || !map.containsKey(key)) return null;
        Object value = map.get(key);
        return value != null ? value.toString() : null;
    }

    private int getInt(Map<String, Object> map, String key, int defaultValue) {
        if (map == null || !map.containsKey(key)) return defaultValue;
        Object value = map.get(key);
        if (value instanceof Number) return ((Number) value).intValue();
        return defaultValue;
    }
}
