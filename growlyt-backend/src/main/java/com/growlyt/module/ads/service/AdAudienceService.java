package com.growlyt.module.ads.service;

import com.growlyt.module.ads.dto.*;
import com.growlyt.module.ads.entity.*;
import com.growlyt.module.ads.repository.*;
import com.growlyt.module.organization.entity.Organization;
import com.growlyt.module.organization.repository.OrganizationRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class AdAudienceService {

    private final AdAudienceRepository audienceRepository;
    private final OrganizationRepository organizationRepository;

    @Transactional(readOnly = true)
    public Page<AdAudienceResponse> getAudiences(UUID organizationId, String type,
                                                  String search, Pageable pageable) {
        Page<AdAudience> audiences = audienceRepository.findWithFilters(
            organizationId, type, search, pageable);
        return audiences.map(this::mapToResponse);
    }

    @Transactional(readOnly = true)
    public AdAudienceResponse getAudience(UUID organizationId, UUID audienceId) {
        AdAudience audience = audienceRepository.findById(audienceId)
            .orElseThrow(() -> new IllegalArgumentException("Audience not found"));

        if (!audience.getOrganization().getId().equals(organizationId)) {
            throw new IllegalArgumentException("Audience not found in this organization");
        }

        return mapToResponse(audience);
    }

    @Transactional
    public AdAudienceResponse createAudience(UUID organizationId, CreateAudienceRequest request) {
        Organization org = organizationRepository.findById(organizationId)
            .orElseThrow(() -> new IllegalArgumentException("Organization not found"));

        AdAudience sourceAudience = null;
        if (request.getSourceAudienceId() != null) {
            sourceAudience = audienceRepository.findById(request.getSourceAudienceId()).orElse(null);
        }

        // Build targeting config from request
        Map<String, Object> targetingConfig = buildTargetingConfig(request);

        // Estimate audience size
        Long[] sizeEstimate = estimateAudienceSize(request);

        AdAudience audience = AdAudience.builder()
            .organization(org)
            .name(request.getName())
            .description(request.getDescription())
            .audienceType(request.getAudienceType())
            .targetingConfig(targetingConfig)
            .ageMin(request.getAgeMin())
            .ageMax(request.getAgeMax())
            .genders(request.getGenders())
            .interests(request.getInterests())
            .behaviors(request.getBehaviors())
            .jobTitles(request.getJobTitles())
            .industries(request.getIndustries())
            .sourceType(request.getSourceType())
            .sourceConfig(request.getSourceConfig())
            .sourceAudience(sourceAudience)
            .lookalikePercentage(request.getLookalikePercentage())
            .estimatedSizeMin(sizeEstimate[0])
            .estimatedSizeMax(sizeEstimate[1])
            .build();

        audience = audienceRepository.save(audience);
        log.info("Created audience {} for organization {}", audience.getId(), organizationId);

        return mapToResponse(audience);
    }

    @Transactional
    public AdAudienceResponse updateAudience(UUID organizationId, UUID audienceId,
                                              CreateAudienceRequest request) {
        AdAudience audience = audienceRepository.findById(audienceId)
            .orElseThrow(() -> new IllegalArgumentException("Audience not found"));

        if (!audience.getOrganization().getId().equals(organizationId)) {
            throw new IllegalArgumentException("Audience not found in this organization");
        }

        if (request.getName() != null) audience.setName(request.getName());
        if (request.getDescription() != null) audience.setDescription(request.getDescription());
        if (request.getAgeMin() != null) audience.setAgeMin(request.getAgeMin());
        if (request.getAgeMax() != null) audience.setAgeMax(request.getAgeMax());
        if (request.getGenders() != null) audience.setGenders(request.getGenders());
        if (request.getInterests() != null) audience.setInterests(request.getInterests());
        if (request.getBehaviors() != null) audience.setBehaviors(request.getBehaviors());
        if (request.getJobTitles() != null) audience.setJobTitles(request.getJobTitles());
        if (request.getIndustries() != null) audience.setIndustries(request.getIndustries());

        // Update targeting config
        audience.setTargetingConfig(buildTargetingConfig(request));

        // Re-estimate size
        Long[] sizeEstimate = estimateAudienceSize(request);
        audience.setEstimatedSizeMin(sizeEstimate[0]);
        audience.setEstimatedSizeMax(sizeEstimate[1]);

        audience = audienceRepository.save(audience);
        log.info("Updated audience {}", audienceId);

        return mapToResponse(audience);
    }

    @Transactional
    public void deleteAudience(UUID organizationId, UUID audienceId) {
        AdAudience audience = audienceRepository.findById(audienceId)
            .orElseThrow(() -> new IllegalArgumentException("Audience not found"));

        if (!audience.getOrganization().getId().equals(organizationId)) {
            throw new IllegalArgumentException("Audience not found in this organization");
        }

        audienceRepository.delete(audience);
        log.info("Deleted audience {}", audienceId);
    }

    @Transactional
    public AdAudienceResponse createLookalike(UUID organizationId, UUID sourceAudienceId,
                                               String name, Integer percentage) {
        AdAudience source = audienceRepository.findById(sourceAudienceId)
            .orElseThrow(() -> new IllegalArgumentException("Source audience not found"));

        if (!source.getOrganization().getId().equals(organizationId)) {
            throw new IllegalArgumentException("Source audience not found in this organization");
        }

        Organization org = source.getOrganization();

        int pct = percentage != null ? percentage : 1;

        AdAudience lookalike = AdAudience.builder()
            .organization(org)
            .name(name != null ? name : source.getName() + " - " + pct + "% Lookalike")
            .description("Lookalike audience based on " + source.getName())
            .audienceType(AudienceType.LOOKALIKE.name())
            .sourceAudience(source)
            .lookalikePercentage(pct)
            .estimatedSizeMin(calculateLookalikeSize(source, pct)[0])
            .estimatedSizeMax(calculateLookalikeSize(source, pct)[1])
            .targetingConfig(Map.of("source_audience_id", sourceAudienceId.toString(), "percentage", pct))
            .build();

        lookalike = audienceRepository.save(lookalike);
        log.info("Created lookalike audience {} from source {}", lookalike.getId(), sourceAudienceId);

        return mapToResponse(lookalike);
    }

    @Transactional(readOnly = true)
    public List<AdAudienceResponse> suggestAudiences(UUID organizationId, String businessType,
                                                      String targetMarket) {
        // AI-powered audience suggestions would go here
        // For now, return top used audiences as suggestions
        List<AdAudience> topAudiences = audienceRepository.findTop5ByOrganizationIdOrderByUseCountDesc(organizationId);
        return topAudiences.stream().map(this::mapToResponse).toList();
    }

    private Map<String, Object> buildTargetingConfig(CreateAudienceRequest request) {
        return Map.of(
            "age_min", request.getAgeMin() != null ? request.getAgeMin() : 18,
            "age_max", request.getAgeMax() != null ? request.getAgeMax() : 65,
            "genders", request.getGenders() != null ? request.getGenders() : List.of(),
            "locations", request.getLocations() != null ? request.getLocations() : List.of(),
            "interests", request.getInterests() != null ? request.getInterests() : List.of(),
            "behaviors", request.getBehaviors() != null ? request.getBehaviors() : List.of(),
            "job_titles", request.getJobTitles() != null ? request.getJobTitles() : List.of(),
            "industries", request.getIndustries() != null ? request.getIndustries() : List.of()
        );
    }

    private Long[] estimateAudienceSize(CreateAudienceRequest request) {
        // Simplified size estimation based on targeting parameters
        long baseSize = 10_000_000L; // Base US internet users

        // Reduce by age range
        if (request.getAgeMin() != null && request.getAgeMax() != null) {
            int ageRange = request.getAgeMax() - request.getAgeMin();
            baseSize = baseSize * ageRange / 50;
        }

        // Reduce by interests
        if (request.getInterests() != null && !request.getInterests().isEmpty()) {
            baseSize = baseSize / (request.getInterests().size() + 1);
        }

        // Reduce by job titles (very specific)
        if (request.getJobTitles() != null && !request.getJobTitles().isEmpty()) {
            baseSize = baseSize / 10;
        }

        long minSize = Math.max(10_000L, (long) (baseSize * 0.8));
        long maxSize = Math.max(50_000L, (long) (baseSize * 1.2));

        return new Long[]{minSize, maxSize};
    }

    private Long[] calculateLookalikeSize(AdAudience source, int percentage) {
        // Lookalike size grows with percentage
        long baseMultiplier = percentage * 500_000L;
        return new Long[]{baseMultiplier, baseMultiplier + 200_000L};
    }

    private AdAudienceResponse mapToResponse(AdAudience audience) {
        AudienceType typeEnum = audience.getAudienceTypeEnum();

        return AdAudienceResponse.builder()
            .id(audience.getId())
            .name(audience.getName())
            .description(audience.getDescription())
            .audienceType(audience.getAudienceType())
            .audienceTypeDisplayName(typeEnum != null ? typeEnum.getDisplayName() : audience.getAudienceType())
            .estimatedSizeMin(audience.getEstimatedSizeMin())
            .estimatedSizeMax(audience.getEstimatedSizeMax())
            .estimatedSizeDisplay(audience.getEstimatedSizeDisplay())
            .ageMin(audience.getAgeMin())
            .ageMax(audience.getAgeMax())
            .genders(audience.getGenders())
            .interests(audience.getInterests())
            .behaviors(audience.getBehaviors())
            .jobTitles(audience.getJobTitles())
            .industries(audience.getIndustries())
            .sourceType(audience.getSourceType())
            .sourceConfig(audience.getSourceConfig())
            .sourceAudienceId(audience.getSourceAudience() != null ? audience.getSourceAudience().getId() : null)
            .sourceAudienceName(audience.getSourceAudience() != null ? audience.getSourceAudience().getName() : null)
            .lookalikePercentage(audience.getLookalikePercentage())
            .platformAudienceIds(audience.getPlatformAudienceIds())
            .useCount(audience.getUseCount())
            .lastUsedAt(audience.getLastUsedAt())
            .createdAt(audience.getCreatedAt())
            .updatedAt(audience.getUpdatedAt())
            .build();
    }
}
