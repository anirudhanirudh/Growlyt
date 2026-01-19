package com.growlyt.module.sales.service;

import com.growlyt.module.organization.entity.Organization;
import com.growlyt.module.organization.repository.OrganizationRepository;
import com.growlyt.module.sales.dto.*;
import com.growlyt.module.sales.entity.VoiceAgent;
import com.growlyt.module.sales.mapper.VoiceAgentMapper;
import com.growlyt.module.sales.provider.TTSProvider;
import com.growlyt.module.sales.repository.VoiceAgentRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * Service for Voice Agent management including voice configuration and previews.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class VoiceAgentService {

    private final VoiceAgentRepository voiceAgentRepository;
    private final VoiceAgentMapper mapper;
    private final List<TTSProvider> ttsProviders;
    private final OrganizationRepository organizationRepository;

    // ==================== CRUD Operations ====================

    @Transactional
    public VoiceAgentResponse createAgent(CreateVoiceAgentRequest request, UUID orgId) {
        log.info("Creating voice agent for org: {}", orgId);

        Organization org = organizationRepository.findById(orgId)
                .orElseThrow(() -> new IllegalArgumentException("Organization not found: " + orgId));

        VoiceAgent entity = mapper.toEntity(request);
        entity.setOrganization(org);
        entity.setIsActive(true);
        entity.setCallsMade(0);
        entity.setMeetingsBooked(0);

        VoiceAgent saved = voiceAgentRepository.save(entity);
        log.info("Created voice agent: {} for org: {}", saved.getId(), orgId);

        return mapper.toResponse(saved);
    }

    @Transactional(readOnly = true)
    public VoiceAgentResponse getAgent(UUID id, UUID orgId) {
        VoiceAgent entity = voiceAgentRepository.findById(id)
                .filter(a -> a.getOrganization().getId().equals(orgId))
                .orElseThrow(() -> new IllegalArgumentException("Agent not found: " + id));
        return mapper.toResponse(entity);
    }

    @Transactional(readOnly = true)
    public Page<VoiceAgentResponse> listAgents(UUID orgId, Boolean activeOnly, Pageable pageable) {
        Page<VoiceAgent> page;
        if (Boolean.TRUE.equals(activeOnly)) {
            List<VoiceAgent> activeAgents = voiceAgentRepository.findByOrganizationIdAndIsActiveTrue(orgId);
            // Convert to Page manually (simplified)
            page = voiceAgentRepository.findByOrganizationId(orgId, pageable);
        } else {
            page = voiceAgentRepository.findByOrganizationId(orgId, pageable);
        }
        return page.map(mapper::toResponse);
    }

    @Transactional
    public VoiceAgentResponse updateAgent(UUID id, CreateVoiceAgentRequest request, UUID orgId) {
        VoiceAgent entity = voiceAgentRepository.findById(id)
                .filter(a -> a.getOrganization().getId().equals(orgId))
                .orElseThrow(() -> new IllegalArgumentException("Agent not found: " + id));

        mapper.updateEntity(entity, request);
        VoiceAgent saved = voiceAgentRepository.save(entity);
        return mapper.toResponse(saved);
    }

    @Transactional
    public void deleteAgent(UUID id, UUID orgId) {
        VoiceAgent entity = voiceAgentRepository.findById(id)
                .filter(a -> a.getOrganization().getId().equals(orgId))
                .orElseThrow(() -> new IllegalArgumentException("Agent not found: " + id));

        // Soft delete by deactivating
        entity.setIsActive(false);
        voiceAgentRepository.save(entity);
        log.info("Deactivated agent: {} for org: {}", id, orgId);
    }

    // ==================== Voice Preview ====================

    @Transactional(readOnly = true)
    public VoicePreviewResponse previewVoice(VoicePreviewRequest request, UUID orgId) {
        log.info("Generating voice preview for org: {}", orgId);

        // Find the appropriate TTS provider
        TTSProvider provider = findTTSProvider(request.getProvider());

        if (provider == null) {
            throw new IllegalStateException("No TTS provider available");
        }

        // Generate preview audio
        TTSProvider.TTSResult result = provider.synthesize(
                new TTSProvider.TTSRequest(
                        request.getText(),
                        request.getVoiceId(),
                        request.getEmotion(),
                        request.getRate(),
                        request.getPitch(),
                        request.getOutputFormat() != null ? request.getOutputFormat() : "mp3",
                        Map.of()
                )
        );

        return VoicePreviewResponse.builder()
                .audioUrl(result.audioUrl())
                .audioDurationSeconds(result.durationSeconds())
                .voiceProvider(provider.getProviderCode())
                .voiceId(request.getVoiceId())
                .qualityScore(provider.getQualityScore())
                .format(result.format())
                .build();
    }

    @Transactional(readOnly = true)
    public List<TTSProvider.VoiceOption> listAvailableVoices(String providerCode, String language) {
        TTSProvider ttsProvider = findTTSProvider(providerCode);

        if (ttsProvider == null) {
            return List.of();
        }

        List<TTSProvider.VoiceInfo> voiceInfos = ttsProvider.listVoices();

        // Convert VoiceInfo to VoiceOption
        List<TTSProvider.VoiceOption> voices = voiceInfos.stream()
                .map(v -> new TTSProvider.VoiceOption(
                        v.voiceId(),
                        v.name(),
                        v.gender(),
                        v.language(),
                        v.accent(),
                        ttsProvider.getProviderCode(),
                        v.previewUrl(),
                        ttsProvider.getQualityScore(),
                        ttsProvider.supportsStreaming(),
                        ttsProvider.supportsEmotionControl()
                ))
                .collect(Collectors.toList());

        if (language != null) {
            voices = voices.stream()
                    .filter(v -> v.language().equalsIgnoreCase(language))
                    .toList();
        }

        return voices;
    }

    // ==================== Voice Cloning ====================

    @Transactional
    public VoiceAgentResponse cloneVoice(UUID agentId, String audioUrl, UUID orgId) {
        log.info("Cloning voice for agent: {} from audio: {}", agentId, audioUrl);

        VoiceAgent entity = voiceAgentRepository.findById(agentId)
                .filter(a -> a.getOrganization().getId().equals(orgId))
                .orElseThrow(() -> new IllegalArgumentException("Agent not found: " + agentId));

        // Find a provider that supports cloning
        TTSProvider provider = ttsProviders.stream()
                .filter(TTSProvider::supportsVoiceCloning)
                .findFirst()
                .orElseThrow(() -> new IllegalStateException("No TTS provider supports voice cloning"));

        // Clone the voice using the proper request
        TTSProvider.VoiceCloneRequest cloneRequest = new TTSProvider.VoiceCloneRequest(
                entity.getName(),
                audioUrl,
                null,
                Map.of()
        );
        TTSProvider.VoiceCloneResult cloneResult = provider.cloneVoice(cloneRequest);

        // Update agent with cloned voice
        entity.setVoiceProvider(provider.getProviderCode());
        entity.setVoiceId(cloneResult.voiceId());
        entity.setVoiceName(entity.getName() + " (Cloned)");

        VoiceAgent saved = voiceAgentRepository.save(entity);
        log.info("Voice cloned successfully for agent: {}", agentId);

        return mapper.toResponse(saved);
    }

    // ==================== Agent Performance ====================

    @Transactional
    public void updateAgentPerformance(UUID agentId, boolean meetingBooked) {
        voiceAgentRepository.findById(agentId).ifPresent(agent -> {
            agent.setCallsMade(agent.getCallsMade() + 1);
            if (meetingBooked) {
                agent.setMeetingsBooked(agent.getMeetingsBooked() + 1);
            }
            // Recalculate conversion rate
            if (agent.getCallsMade() > 0) {
                agent.setConversionRate(
                        java.math.BigDecimal.valueOf(agent.getMeetingsBooked())
                                .divide(java.math.BigDecimal.valueOf(agent.getCallsMade()),
                                        4, java.math.RoundingMode.HALF_UP)
                );
            }
            voiceAgentRepository.save(agent);
        });
    }

    @Transactional(readOnly = true)
    public List<VoiceAgentResponse> getTopPerformingAgents(UUID orgId, int limit) {
        List<VoiceAgent> topAgents = voiceAgentRepository.findByOrganizationIdAndIsActiveTrue(orgId);
        // Sort by conversion rate and limit
        return topAgents.stream()
                .sorted((a, b) -> b.getConversionRate().compareTo(a.getConversionRate()))
                .limit(limit)
                .map(mapper::toResponse)
                .collect(Collectors.toList());
    }

    // ==================== Agent Configuration ====================

    @Transactional
    public VoiceAgentResponse configureAgentBehavior(UUID agentId, Map<String, Object> behaviorSettings, UUID orgId) {
        VoiceAgent entity = voiceAgentRepository.findById(agentId)
                .filter(a -> a.getOrganization().getId().equals(orgId))
                .orElseThrow(() -> new IllegalArgumentException("Agent not found: " + agentId));

        if (behaviorSettings.containsKey("interruptionSensitivity")) {
            entity.setInterruptionSensitivity(
                    java.math.BigDecimal.valueOf(((Number) behaviorSettings.get("interruptionSensitivity")).doubleValue()));
        }
        if (behaviorSettings.containsKey("responseDelayMs")) {
            entity.setResponseDelayMs(((Number) behaviorSettings.get("responseDelayMs")).intValue());
        }
        if (behaviorSettings.containsKey("fillerWordsEnabled")) {
            entity.setFillerWordsEnabled((Boolean) behaviorSettings.get("fillerWordsEnabled"));
        }
        if (behaviorSettings.containsKey("backchannelEnabled")) {
            entity.setBackchannelEnabled((Boolean) behaviorSettings.get("backchannelEnabled"));
        }
        if (behaviorSettings.containsKey("naturalFillersEnabled")) {
            entity.setNaturalFillersEnabled((Boolean) behaviorSettings.get("naturalFillersEnabled"));
        }
        if (behaviorSettings.containsKey("emotionControlEnabled")) {
            entity.setEmotionControlEnabled((Boolean) behaviorSettings.get("emotionControlEnabled"));
        }

        VoiceAgent saved = voiceAgentRepository.save(entity);
        return mapper.toResponse(saved);
    }

    @Transactional
    public VoiceAgentResponse setDefaultScript(UUID agentId, UUID scriptId, UUID orgId) {
        VoiceAgent entity = voiceAgentRepository.findById(agentId)
                .filter(a -> a.getOrganization().getId().equals(orgId))
                .orElseThrow(() -> new IllegalArgumentException("Agent not found: " + agentId));

        entity.setDefaultScriptId(scriptId);
        VoiceAgent saved = voiceAgentRepository.save(entity);
        return mapper.toResponse(saved);
    }

    // ==================== Helper Methods ====================

    private TTSProvider findTTSProvider(String providerCode) {
        if (ttsProviders.isEmpty()) {
            return null;
        }

        if (providerCode == null || providerCode.isEmpty()) {
            // Return default provider (Chatterbox for quality, Orpheus for latency)
            return ttsProviders.stream()
                    .filter(p -> "CHATTERBOX".equals(p.getProviderCode()))
                    .findFirst()
                    .orElse(ttsProviders.get(0));
        }

        return ttsProviders.stream()
                .filter(p -> p.getProviderCode().equalsIgnoreCase(providerCode))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Unknown TTS provider: " + providerCode));
    }

    @Transactional(readOnly = true)
    public VoiceAgent getAgentEntity(UUID agentId) {
        return voiceAgentRepository.findById(agentId)
                .orElseThrow(() -> new IllegalArgumentException("Agent not found: " + agentId));
    }
}
