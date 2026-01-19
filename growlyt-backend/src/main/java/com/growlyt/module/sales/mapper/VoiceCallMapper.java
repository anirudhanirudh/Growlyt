package com.growlyt.module.sales.mapper;

import com.growlyt.module.sales.dto.CallTranscriptResponse;
import com.growlyt.module.sales.dto.VoiceCallResponse;
import com.growlyt.module.sales.entity.VoiceCall;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Mapper for VoiceCall entity to DTOs.
 */
@Component
public class VoiceCallMapper {

    public VoiceCallResponse toResponse(VoiceCall entity) {
        if (entity == null) return null;

        return VoiceCallResponse.builder()
                .id(entity.getId())
                .lead(mapLead(entity))
                .agent(mapAgent(entity))
                .timing(VoiceCallResponse.TimingInfo.builder()
                        .scheduledAt(entity.getScheduledAt())
                        .startedAt(entity.getStartedAt())
                        .answeredAt(entity.getAnsweredAt())
                        .endedAt(entity.getEndedAt())
                        .durationSeconds(entity.getDurationSeconds())
                        .talkTimeSeconds(entity.getTalkTimeSeconds())
                        .build())
                .status(entity.getStatus())
                .statusDisplayName(entity.getStatusEnum().getDisplayName())
                .outcome(entity.getOutcome())
                .outcomeDisplayName(entity.getOutcomeEnum() != null ?
                        entity.getOutcomeEnum().getDisplayName() : null)
                .outcomeDetails(entity.getOutcomeDetails())
                .recording(entity.getRecordingUrl() != null ?
                        VoiceCallResponse.RecordingInfo.builder()
                                .url(entity.getRecordingUrl())
                                .durationSeconds(entity.getRecordingDurationSeconds())
                                .build() : null)
                .analysis(mapAnalysis(entity))
                .provider(entity.getProvider())
                .providerCallId(entity.getProviderCallId())
                .providerCost(entity.getProviderCost())
                .recordingConsentGiven(Boolean.TRUE.equals(entity.getRecordingConsentGiven()))
                .dncRequested(Boolean.TRUE.equals(entity.getDncRequested()))
                .createdAt(entity.getCreatedAt())
                .build();
    }

    public List<VoiceCallResponse> toResponseList(List<VoiceCall> entities) {
        return entities.stream().map(this::toResponse).collect(Collectors.toList());
    }

    public CallTranscriptResponse toTranscriptResponse(VoiceCall entity) {
        if (entity == null) return null;

        List<CallTranscriptResponse.Segment> segments = entity.getTranscriptSegments().stream()
                .map(seg -> CallTranscriptResponse.Segment.builder()
                        .speaker((String) seg.get("speaker"))
                        .text((String) seg.get("text"))
                        .startTime(getDouble(seg, "startTime"))
                        .endTime(getDouble(seg, "endTime"))
                        .sentiment(seg.containsKey("sentiment") ?
                                new BigDecimal(seg.get("sentiment").toString()) : null)
                        .build())
                .collect(Collectors.toList());

        return CallTranscriptResponse.builder()
                .callId(entity.getId())
                .transcript(CallTranscriptResponse.TranscriptData.builder()
                        .fullText(entity.getTranscript())
                        .segments(segments)
                        .build())
                .summary(generateSummary(entity))
                .build();
    }

    private VoiceCallResponse.LeadSummary mapLead(VoiceCall entity) {
        if (entity.getSalesLead() == null) return null;

        return VoiceCallResponse.LeadSummary.builder()
                .id(entity.getSalesLead().getId())
                .name(entity.getSalesLead().getFullName())
                .company(entity.getSalesLead().getCompany())
                .phone(entity.getSalesLead().getPhone())
                .build();
    }

    private VoiceCallResponse.AgentSummary mapAgent(VoiceCall entity) {
        if (entity.getAgent() == null) return null;

        return VoiceCallResponse.AgentSummary.builder()
                .id(entity.getAgent().getId())
                .name(entity.getAgent().getName())
                .build();
    }

    private VoiceCallResponse.AnalysisInfo mapAnalysis(VoiceCall entity) {
        List<VoiceCallResponse.AnalysisInfo.KeyMoment> keyMoments = entity.getKeyMoments().stream()
                .map(moment -> VoiceCallResponse.AnalysisInfo.KeyMoment.builder()
                        .time(moment.containsKey("time") ?
                                ((Number) moment.get("time")).intValue() : 0)
                        .type((String) moment.get("type"))
                        .text((String) moment.get("text"))
                        .build())
                .collect(Collectors.toList());

        return VoiceCallResponse.AnalysisInfo.builder()
                .sentimentOverall(entity.getSentimentScore())
                .talkRatio(entity.getTalkRatio())
                .objectionsRaised(entity.getObjectionsRaised())
                .objectionsHandled(!entity.getObjectionsRaised().isEmpty())
                .keyMoments(keyMoments)
                .qualificationScore(entity.getQualificationScore())
                .nextBestAction(determineNextAction(entity))
                .build();
    }

    private String generateSummary(VoiceCall entity) {
        if (entity.getSalesLead() == null) return null;

        String outcome = entity.getOutcomeEnum() != null ?
                entity.getOutcomeEnum().getDisplayName() : "Unknown";

        return String.format("%s from %s. Call outcome: %s. Duration: %d seconds.",
                entity.getSalesLead().getFullName(),
                entity.getSalesLead().getCompany(),
                outcome,
                entity.getDurationSeconds() != null ? entity.getDurationSeconds() : 0);
    }

    private String determineNextAction(VoiceCall entity) {
        if (entity.getOutcomeEnum() == null) return null;

        return switch (entity.getOutcomeEnum()) {
            case MEETING_BOOKED -> "Send calendar invite";
            case CALLBACK_REQUESTED -> "Schedule callback";
            case INTERESTED -> "Send follow-up email";
            case VOICEMAIL_LEFT -> "Schedule retry call";
            case DNC_REQUESTED -> "Add to DNC list";
            default -> "Review and follow up";
        };
    }

    private Double getDouble(Map<String, Object> map, String key) {
        if (!map.containsKey(key)) return null;
        Object value = map.get(key);
        if (value instanceof Number) return ((Number) value).doubleValue();
        return null;
    }
}
