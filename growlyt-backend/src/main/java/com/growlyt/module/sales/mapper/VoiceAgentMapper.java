package com.growlyt.module.sales.mapper;

import com.growlyt.module.sales.dto.CreateVoiceAgentRequest;
import com.growlyt.module.sales.dto.VoiceAgentResponse;
import com.growlyt.module.sales.entity.VoiceAgent;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Mapper for VoiceAgent entity to DTOs.
 */
@Component
public class VoiceAgentMapper {

    public VoiceAgentResponse toResponse(VoiceAgent entity) {
        if (entity == null) return null;

        return VoiceAgentResponse.builder()
                .id(entity.getId())
                .name(entity.getName())
                .description(entity.getDescription())
                .persona(entity.getPersona())
                .voice(VoiceAgentResponse.VoiceSettings.builder()
                        .provider(entity.getVoiceProvider())
                        .voiceId(entity.getVoiceId())
                        .name(entity.getVoiceName())
                        .gender(entity.getVoiceGender())
                        .language(entity.getVoiceLanguage())
                        .accent(entity.getVoiceAccent())
                        .build())
                .speechSettings(VoiceAgentResponse.SpeechSettings.builder()
                        .rate(entity.getSpeechRate())
                        .pitch(entity.getPitch())
                        .emotion(entity.getEmotion())
                        .build())
                .behavior(VoiceAgentResponse.BehaviorSettings.builder()
                        .interruptionSensitivity(entity.getInterruptionSensitivity())
                        .responseDelayMs(entity.getResponseDelayMs())
                        .fillerWordsEnabled(Boolean.TRUE.equals(entity.getFillerWordsEnabled()))
                        .backchannelEnabled(Boolean.TRUE.equals(entity.getBackchannelEnabled()))
                        .naturalFillersEnabled(Boolean.TRUE.equals(entity.getNaturalFillersEnabled()))
                        .emotionControlEnabled(Boolean.TRUE.equals(entity.getEmotionControlEnabled()))
                        .build())
                .performance(VoiceAgentResponse.PerformanceMetrics.builder()
                        .callsMade(entity.getCallsMade())
                        .meetingsBooked(entity.getMeetingsBooked())
                        .conversionRate(entity.getConversionRate())
                        .build())
                .defaultScriptId(entity.getDefaultScriptId())
                .isActive(Boolean.TRUE.equals(entity.getIsActive()))
                .createdAt(entity.getCreatedAt())
                .updatedAt(entity.getUpdatedAt())
                .build();
    }

    public List<VoiceAgentResponse> toResponseList(List<VoiceAgent> entities) {
        return entities.stream().map(this::toResponse).collect(Collectors.toList());
    }

    public VoiceAgent toEntity(CreateVoiceAgentRequest request) {
        VoiceAgent.VoiceAgentBuilder builder = VoiceAgent.builder()
                .name(request.getName())
                .description(request.getDescription())
                .persona(request.getPersona())
                .voiceProvider(request.getVoiceSettings().getProvider())
                .voiceId(request.getVoiceSettings().getVoiceId())
                .voiceLanguage(request.getVoiceSettings().getLanguage())
                .voiceAccent(request.getVoiceSettings().getAccent())
                .defaultScriptId(request.getDefaultScriptId());

        if (request.getSpeechSettings() != null) {
            builder.speechRate(request.getSpeechSettings().getRate())
                    .pitch(request.getSpeechSettings().getPitch())
                    .emotion(request.getSpeechSettings().getEmotion());
        }

        if (request.getBehavior() != null) {
            builder.interruptionSensitivity(request.getBehavior().getInterruptionSensitivity())
                    .responseDelayMs(request.getBehavior().getResponseDelayMs())
                    .fillerWordsEnabled(request.getBehavior().getFillerWordsEnabled())
                    .backchannelEnabled(request.getBehavior().getBackchannelEnabled())
                    .naturalFillersEnabled(request.getBehavior().getNaturalFillersEnabled())
                    .emotionControlEnabled(request.getBehavior().getEmotionControlEnabled());
        }

        return builder.build();
    }

    public void updateEntity(VoiceAgent entity, CreateVoiceAgentRequest request) {
        if (request.getName() != null) entity.setName(request.getName());
        if (request.getDescription() != null) entity.setDescription(request.getDescription());
        if (request.getPersona() != null) entity.setPersona(request.getPersona());

        if (request.getVoiceSettings() != null) {
            if (request.getVoiceSettings().getProvider() != null)
                entity.setVoiceProvider(request.getVoiceSettings().getProvider());
            if (request.getVoiceSettings().getVoiceId() != null)
                entity.setVoiceId(request.getVoiceSettings().getVoiceId());
            if (request.getVoiceSettings().getLanguage() != null)
                entity.setVoiceLanguage(request.getVoiceSettings().getLanguage());
            if (request.getVoiceSettings().getAccent() != null)
                entity.setVoiceAccent(request.getVoiceSettings().getAccent());
        }

        if (request.getSpeechSettings() != null) {
            if (request.getSpeechSettings().getRate() != null)
                entity.setSpeechRate(request.getSpeechSettings().getRate());
            if (request.getSpeechSettings().getPitch() != null)
                entity.setPitch(request.getSpeechSettings().getPitch());
            if (request.getSpeechSettings().getEmotion() != null)
                entity.setEmotion(request.getSpeechSettings().getEmotion());
        }

        if (request.getBehavior() != null) {
            if (request.getBehavior().getInterruptionSensitivity() != null)
                entity.setInterruptionSensitivity(request.getBehavior().getInterruptionSensitivity());
            if (request.getBehavior().getResponseDelayMs() != null)
                entity.setResponseDelayMs(request.getBehavior().getResponseDelayMs());
            if (request.getBehavior().getFillerWordsEnabled() != null)
                entity.setFillerWordsEnabled(request.getBehavior().getFillerWordsEnabled());
            if (request.getBehavior().getBackchannelEnabled() != null)
                entity.setBackchannelEnabled(request.getBehavior().getBackchannelEnabled());
        }

        if (request.getDefaultScriptId() != null) entity.setDefaultScriptId(request.getDefaultScriptId());
    }
}
