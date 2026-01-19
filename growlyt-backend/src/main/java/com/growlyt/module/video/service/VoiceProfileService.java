package com.growlyt.module.video.service;

import com.growlyt.common.exception.ResourceNotFoundException;
import com.growlyt.common.exception.ValidationException;
import com.growlyt.module.organization.entity.Organization;
import com.growlyt.module.organization.repository.OrganizationRepository;
import com.growlyt.module.video.dto.*;
import com.growlyt.module.video.entity.VoiceProfile;
import com.growlyt.module.video.mapper.VoiceProfileMapper;
import com.growlyt.module.video.repository.AiVideoProviderRepository;
import com.growlyt.module.video.repository.VoiceProfileRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class VoiceProfileService {

    private final VoiceProfileRepository voiceProfileRepository;
    private final VoiceProfileMapper voiceProfileMapper;
    private final OrganizationRepository organizationRepository;
    private final AiVideoProviderRepository providerRepository;

    @Transactional(readOnly = true)
    public List<VoiceProfileResponse> getVoices(UUID organizationId) {
        List<VoiceProfile> voices = voiceProfileRepository.findByOrganizationIdOrStock(organizationId);
        return voiceProfileMapper.toResponseList(voices);
    }

    @Transactional(readOnly = true)
    public Page<VoiceProfileResponse> getVoicesPaged(UUID organizationId, String language, String gender, String providerCode, Pageable pageable) {
        Page<VoiceProfile> voices = voiceProfileRepository.findWithFilters(organizationId, language, gender, providerCode, pageable);
        return voices.map(voiceProfileMapper::toResponse);
    }

    @Transactional(readOnly = true)
    public List<VoiceProfileResponse> getStockVoices() {
        List<VoiceProfile> voices = voiceProfileRepository.findStockVoices();
        return voiceProfileMapper.toResponseList(voices);
    }

    @Transactional(readOnly = true)
    public VoiceProfileResponse getVoice(UUID id, UUID organizationId) {
        VoiceProfile voice = voiceProfileRepository.findByIdForOrganization(id, organizationId)
                .orElseThrow(() -> new ResourceNotFoundException("Voice profile not found: " + id));
        return voiceProfileMapper.toResponse(voice);
    }

    @Transactional
    public VoiceProfileResponse createVoice(UUID organizationId, CreateVoiceProfileRequest request) {
        Organization organization = organizationRepository.findById(organizationId)
                .orElseThrow(() -> new ResourceNotFoundException("Organization not found: " + organizationId));

        VoiceProfile voice = voiceProfileMapper.toEntity(request);
        voice.setOrganization(organization);

        // Set provider
        if (request.getProviderCode() != null) {
            providerRepository.findByCodeAndOrganization(organizationId, request.getProviderCode())
                    .ifPresent(voice::setProvider);
        }

        // Set default provider if not specified
        if (voice.getProviderCode() == null) {
            voice.setProviderCode("CHATTERBOX");
        }

        VoiceProfile saved = voiceProfileRepository.save(voice);
        log.info("Created voice profile {} for organization {}", saved.getId(), organizationId);

        return voiceProfileMapper.toResponse(saved);
    }

    @Transactional
    public VoiceProfileResponse cloneVoice(UUID organizationId, VoiceCloneRequest request) {
        Organization organization = organizationRepository.findById(organizationId)
                .orElseThrow(() -> new ResourceNotFoundException("Organization not found: " + organizationId));

        if (request.getReferenceAudioUrl() == null || request.getReferenceAudioUrl().isBlank()) {
            throw new ValidationException("Reference audio URL is required for voice cloning");
        }

        VoiceProfile voice = VoiceProfile.builder()
                .organization(organization)
                .name(request.getName())
                .description(request.getDescription())
                .language(request.getLanguage() != null ? request.getLanguage() : "en-US")
                .providerCode(request.getProviderCode() != null ? request.getProviderCode() : "ELEVENLABS")
                .referenceAudioUrl(request.getReferenceAudioUrl())
                .isCloned(true)
                .cloneStatus("PENDING")
                .isStock(false)
                .isActive(true)
                .useCount(0)
                .build();

        // Set provider
        if (request.getProviderCode() != null) {
            providerRepository.findByCodeAndOrganization(organizationId, request.getProviderCode())
                    .ifPresent(voice::setProvider);
        }

        VoiceProfile saved = voiceProfileRepository.save(voice);
        log.info("Created cloned voice profile {} for organization {}", saved.getId(), organizationId);

        // TODO: Trigger async voice cloning job
        // For now, mark as ready immediately
        saved.setCloneStatus("READY");
        saved = voiceProfileRepository.save(saved);

        return voiceProfileMapper.toResponse(saved);
    }

    @Transactional
    public VoiceProfileResponse updateVoice(UUID id, UUID organizationId, CreateVoiceProfileRequest request) {
        VoiceProfile voice = voiceProfileRepository.findByIdForOrganization(id, organizationId)
                .orElseThrow(() -> new ResourceNotFoundException("Voice profile not found: " + id));

        // Cannot update stock voices
        if (Boolean.TRUE.equals(voice.getIsStock())) {
            throw new ValidationException("Cannot modify stock voices");
        }

        if (request.getName() != null) {
            voice.setName(request.getName());
        }
        if (request.getDescription() != null) {
            voice.setDescription(request.getDescription());
        }
        if (request.getDefaultSpeed() != null) {
            voice.setDefaultSpeed(request.getDefaultSpeed());
        }
        if (request.getDefaultPitch() != null) {
            voice.setDefaultPitch(request.getDefaultPitch());
        }
        if (request.getDefaultStability() != null) {
            voice.setDefaultStability(request.getDefaultStability());
        }
        if (request.getDefaultSimilarityBoost() != null) {
            voice.setDefaultSimilarityBoost(request.getDefaultSimilarityBoost());
        }
        if (request.getEmotionExaggeration() != null) {
            voice.setEmotionExaggeration(request.getEmotionExaggeration());
        }

        VoiceProfile saved = voiceProfileRepository.save(voice);
        return voiceProfileMapper.toResponse(saved);
    }

    @Transactional
    public void deleteVoice(UUID id, UUID organizationId) {
        VoiceProfile voice = voiceProfileRepository.findByIdForOrganization(id, organizationId)
                .orElseThrow(() -> new ResourceNotFoundException("Voice profile not found: " + id));

        // Cannot delete stock voices
        if (Boolean.TRUE.equals(voice.getIsStock())) {
            throw new ValidationException("Cannot delete stock voices");
        }

        voiceProfileRepository.delete(voice);
        log.info("Deleted voice profile {} for organization {}", id, organizationId);
    }

    @Transactional
    public SynthesizeResponse synthesize(UUID voiceId, UUID organizationId, SynthesizeVoiceRequest request) {
        VoiceProfile voice = voiceProfileRepository.findByIdForOrganization(voiceId, organizationId)
                .orElseThrow(() -> new ResourceNotFoundException("Voice profile not found: " + voiceId));

        if (!voice.isReadyForUse()) {
            throw new ValidationException("Voice profile is not ready for use");
        }

        // Increment use count
        voice.incrementUseCount();
        voiceProfileRepository.save(voice);

        // TODO: Call actual TTS provider
        // For now, return a mock response

        int characterCount = request.getText().length();
        double estimatedDuration = characterCount / 15.0; // ~15 chars per second

        return SynthesizeResponse.builder()
                .audioUrl("https://cdn.growlyt.com/audio/synthesized/" + UUID.randomUUID() + ".mp3")
                .format(request.getOutputFormat() != null ? request.getOutputFormat() : "mp3")
                .durationSeconds(estimatedDuration)
                .characterCount(characterCount)
                .voiceId(voiceId.toString())
                .providerCode(voice.getProviderCode())
                .build();
    }

    @Transactional
    public void incrementUseCount(UUID voiceId) {
        voiceProfileRepository.findById(voiceId).ifPresent(voice -> {
            voice.incrementUseCount();
            voiceProfileRepository.save(voice);
        });
    }

    @lombok.Data
    @lombok.Builder
    public static class SynthesizeResponse {
        private String audioUrl;
        private String format;
        private Double durationSeconds;
        private Integer characterCount;
        private String voiceId;
        private String providerCode;
    }
}
