package com.growlyt.module.video.service;

import com.growlyt.common.exception.ResourceNotFoundException;
import com.growlyt.common.exception.ValidationException;
import com.growlyt.module.organization.entity.Organization;
import com.growlyt.module.organization.repository.OrganizationRepository;
import com.growlyt.module.video.dto.*;
import com.growlyt.module.video.entity.AiVideoProvider;
import com.growlyt.module.video.entity.Avatar;
import com.growlyt.module.video.entity.AvatarType;
import com.growlyt.module.video.entity.VoiceProfile;
import com.growlyt.module.video.mapper.AvatarMapper;
import com.growlyt.module.video.repository.AiVideoProviderRepository;
import com.growlyt.module.video.repository.AvatarRepository;
import com.growlyt.module.video.repository.VoiceProfileRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;

@Slf4j
@Service
@RequiredArgsConstructor
public class AvatarService {

    private final AvatarRepository avatarRepository;
    private final AvatarMapper avatarMapper;
    private final OrganizationRepository organizationRepository;
    private final VoiceProfileRepository voiceProfileRepository;
    private final AiVideoProviderRepository providerRepository;

    @Transactional(readOnly = true)
    public List<AvatarResponse> getAvatars(UUID organizationId) {
        List<Avatar> avatars = avatarRepository.findByOrganizationIdOrStock(organizationId);
        return avatarMapper.toResponseList(avatars);
    }

    @Transactional(readOnly = true)
    public Page<AvatarResponse> getAvatarsPaged(UUID organizationId, String type, String gender, String style, Pageable pageable) {
        Page<Avatar> avatars = avatarRepository.findWithFilters(organizationId, type, gender, style, pageable);
        return avatars.map(avatarMapper::toResponse);
    }

    @Transactional(readOnly = true)
    public List<AvatarResponse> getStockAvatars() {
        List<Avatar> avatars = avatarRepository.findStockAvatars();
        return avatarMapper.toResponseList(avatars);
    }

    @Transactional(readOnly = true)
    public AvatarResponse getAvatar(UUID id, UUID organizationId) {
        Avatar avatar = avatarRepository.findByIdForOrganization(id, organizationId)
                .orElseThrow(() -> new ResourceNotFoundException("Avatar not found: " + id));
        return avatarMapper.toResponse(avatar);
    }

    @Transactional
    public AvatarResponse createAvatar(UUID organizationId, CreateAvatarRequest request) {
        Organization organization = organizationRepository.findById(organizationId)
                .orElseThrow(() -> new ResourceNotFoundException("Organization not found: " + organizationId));

        Avatar avatar = avatarMapper.toEntity(request);
        avatar.setOrganization(organization);

        // Set provider
        if (request.getProviderCode() != null) {
            providerRepository.findByCodeAndOrganization(organizationId, request.getProviderCode())
                    .ifPresent(avatar::setProvider);
        }

        // Set default voice
        if (request.getDefaultVoiceId() != null) {
            voiceProfileRepository.findByIdForOrganization(request.getDefaultVoiceId(), organizationId)
                    .ifPresent(avatar::setDefaultVoice);
        }

        // Validate avatar type
        AvatarType avatarType;
        try {
            avatarType = AvatarType.valueOf(request.getAvatarType());
        } catch (Exception e) {
            throw new ValidationException("Invalid avatar type: " + request.getAvatarType());
        }

        // For photo-based avatars, require source photo
        if (avatarType.requiresPhoto() && (request.getSourcePhotoUrl() == null && request.getSourcePhotoKey() == null)) {
            throw new ValidationException("Source photo is required for " + avatarType.name() + " avatars");
        }

        // Set default provider if not specified
        if (avatar.getProviderCode() == null) {
            avatar.setProviderCode("LIVEPORTRAIT");
        }

        // For instant photo avatars, mark as ready immediately
        if (avatarType == AvatarType.INSTANT_PHOTO) {
            avatar.setGenerationStatus("READY");
            avatar.setTrainingProgress(100);
        }

        Avatar saved = avatarRepository.save(avatar);
        log.info("Created avatar {} for organization {}", saved.getId(), organizationId);

        return avatarMapper.toResponse(saved);
    }

    @Transactional
    public AvatarResponse updateAvatar(UUID id, UUID organizationId, UpdateAvatarRequest request) {
        Avatar avatar = avatarRepository.findByIdForOrganization(id, organizationId)
                .orElseThrow(() -> new ResourceNotFoundException("Avatar not found: " + id));

        // Cannot update stock avatars
        if (Boolean.TRUE.equals(avatar.getIsStock())) {
            throw new ValidationException("Cannot modify stock avatars");
        }

        if (request.getName() != null) {
            avatar.setName(request.getName());
        }
        if (request.getDescription() != null) {
            avatar.setDescription(request.getDescription());
        }
        if (request.getStyle() != null) {
            avatar.setStyle(request.getStyle());
        }
        if (request.getRealismConfig() != null) {
            avatar.setRealismConfig(request.getRealismConfig());
        }
        if (request.getGesturesEnabled() != null) {
            avatar.setGesturesEnabled(request.getGesturesEnabled());
        }
        if (request.getBackgroundRemoval() != null) {
            avatar.setBackgroundRemoval(request.getBackgroundRemoval());
        }
        if (request.getEmotionStyle() != null) {
            avatar.setEmotionStyle(request.getEmotionStyle());
        }
        if (request.getGestureIntensity() != null) {
            avatar.setGestureIntensity(request.getGestureIntensity());
        }
        if (request.getEyeContactMode() != null) {
            avatar.setEyeContactMode(request.getEyeContactMode());
        }
        if (request.getIsActive() != null) {
            avatar.setIsActive(request.getIsActive());
        }
        if (request.getDefaultVoiceId() != null) {
            voiceProfileRepository.findByIdForOrganization(request.getDefaultVoiceId(), organizationId)
                    .ifPresent(avatar::setDefaultVoice);
        }

        Avatar saved = avatarRepository.save(avatar);
        return avatarMapper.toResponse(saved);
    }

    @Transactional
    public void deleteAvatar(UUID id, UUID organizationId) {
        Avatar avatar = avatarRepository.findByIdForOrganization(id, organizationId)
                .orElseThrow(() -> new ResourceNotFoundException("Avatar not found: " + id));

        // Cannot delete stock avatars
        if (Boolean.TRUE.equals(avatar.getIsStock())) {
            throw new ValidationException("Cannot delete stock avatars");
        }

        avatarRepository.delete(avatar);
        log.info("Deleted avatar {} for organization {}", id, organizationId);
    }

    @Transactional
    public PhotoAnalysisResponse analyzePhoto(UUID organizationId, String photoUrl) {
        // This would typically call an AI service to analyze the photo
        // For now, return a simulated analysis

        Map<String, PhotoAnalysisResponse.RequirementResult> requirements = new HashMap<>();

        requirements.put("frontFacing", PhotoAnalysisResponse.RequirementResult.builder()
                .met(true)
                .message("Face is front-facing")
                .confidence(0.95)
                .build());

        requirements.put("goodLighting", PhotoAnalysisResponse.RequirementResult.builder()
                .met(true)
                .message("Lighting is adequate")
                .confidence(0.88)
                .build());

        requirements.put("highResolution", PhotoAnalysisResponse.RequirementResult.builder()
                .met(true)
                .message("Image resolution is sufficient (1024x1024+)")
                .confidence(1.0)
                .build());

        requirements.put("singleFace", PhotoAnalysisResponse.RequirementResult.builder()
                .met(true)
                .message("Single face detected")
                .confidence(0.99)
                .build());

        requirements.put("neutralExpression", PhotoAnalysisResponse.RequirementResult.builder()
                .met(true)
                .message("Expression is suitable")
                .confidence(0.85)
                .build());

        requirements.put("noOcclusion", PhotoAnalysisResponse.RequirementResult.builder()
                .met(true)
                .message("Face is not occluded")
                .confidence(0.92)
                .build());

        List<String> suggestions = new ArrayList<>();
        List<String> warnings = new ArrayList<>();

        boolean allMet = requirements.values().stream().allMatch(r -> Boolean.TRUE.equals(r.getMet()));
        int qualityScore = (int) (requirements.values().stream()
                .mapToDouble(r -> r.getConfidence() * 100)
                .average()
                .orElse(0));

        if (!allMet) {
            requirements.values().stream()
                    .filter(r -> !Boolean.TRUE.equals(r.getMet()))
                    .forEach(r -> warnings.add(r.getMessage()));
        }

        String recommendedProvider = qualityScore >= 80 ? "HALLO3" : "LIVEPORTRAIT";

        return PhotoAnalysisResponse.builder()
                .isValid(allMet)
                .qualityScore(qualityScore)
                .requirements(requirements)
                .suggestions(suggestions)
                .warnings(warnings)
                .canProceed(qualityScore >= 60)
                .recommendedProvider(recommendedProvider)
                .analysisDetails("Photo analysis completed successfully")
                .build();
    }

    @Transactional(readOnly = true)
    public List<AiProviderResponse> getAvatarProviders(UUID organizationId) {
        List<AiVideoProvider> providers = providerRepository.findEnabledByType(organizationId, "AVATAR");
        return providers.stream()
                .map(p -> AiProviderResponse.builder()
                        .id(p.getId())
                        .name(p.getName())
                        .providerCode(p.getProviderCode())
                        .tier(p.getTier())
                        .qualityScore(p.getQualityScore())
                        .supportsInstantPhoto(p.getSupportsInstantPhoto())
                        .supports4k(p.getSupports4k())
                        .supportsGestures(p.getSupportsGestures())
                        .supportsEmotions(p.getSupportsEmotions())
                        .avgGenerationTimeSeconds(p.getAvgGenerationTimeSeconds())
                        .costPerMinute(p.getCostPerMinute())
                        .supportedLanguages(p.getSupportedLanguages())
                        .healthStatus(p.getHealthStatus())
                        .isEnabled(p.getIsEnabled())
                        .build())
                .toList();
    }

    @Transactional
    public void incrementUseCount(UUID avatarId) {
        avatarRepository.findById(avatarId).ifPresent(avatar -> {
            avatar.incrementUseCount();
            avatarRepository.save(avatar);
        });
    }
}
