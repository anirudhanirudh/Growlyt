package com.growlyt.module.ads.service;

import com.growlyt.module.ads.dto.*;
import com.growlyt.module.ads.entity.*;
import com.growlyt.module.ads.provider.AdCreativeGenerationService;
import com.growlyt.module.ads.repository.*;
import com.growlyt.module.content.entity.Article;
import com.growlyt.module.content.repository.ArticleRepository;
import com.growlyt.module.organization.entity.Organization;
import com.growlyt.module.organization.repository.OrganizationRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Map;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class AdCreativeService {

    private final AdCreativeRepository creativeRepository;
    private final OrganizationRepository organizationRepository;
    private final ArticleRepository articleRepository;
    private final AdCreativeGenerationService generationService;

    @Transactional(readOnly = true)
    public Page<AdCreativeResponse> getCreatives(UUID organizationId, String type,
                                                  String search, Pageable pageable) {
        Page<AdCreative> creatives = creativeRepository.findWithFilters(
            organizationId, type, search, pageable);
        return creatives.map(this::mapToResponse);
    }

    @Transactional(readOnly = true)
    public AdCreativeResponse getCreative(UUID organizationId, UUID creativeId) {
        AdCreative creative = creativeRepository.findById(creativeId)
            .orElseThrow(() -> new IllegalArgumentException("Creative not found"));

        if (!creative.getOrganization().getId().equals(organizationId)) {
            throw new IllegalArgumentException("Creative not found in this organization");
        }

        return mapToResponse(creative);
    }

    @Transactional
    public AdCreativeResponse createCreative(UUID organizationId, CreateCreativeRequest request) {
        Organization org = organizationRepository.findById(organizationId)
            .orElseThrow(() -> new IllegalArgumentException("Organization not found"));

        Article sourceArticle = null;
        if (request.getSourceArticleId() != null) {
            sourceArticle = articleRepository.findById(request.getSourceArticleId()).orElse(null);
        }

        AdCreative creative = AdCreative.builder()
            .organization(org)
            .name(request.getName())
            .creativeType(request.getCreativeType())
            .primaryText(request.getPrimaryText())
            .headline(request.getHeadline())
            .description(request.getDescription())
            .imageUrl(request.getImageUrl())
            .videoUrl(request.getVideoUrl())
            .thumbnailUrl(request.getThumbnailUrl())
            .carouselCards(request.getCarouselCards())
            .dimensions(request.getDimensions())
            .aspectRatio(request.getAspectRatio())
            .sourceArticle(sourceArticle)
            .aiGenerated(false)
            .build();

        creative = creativeRepository.save(creative);
        log.info("Created creative {} for organization {}", creative.getId(), organizationId);

        return mapToResponse(creative);
    }

    @Transactional
    public AdCreativeResponse updateCreative(UUID organizationId, UUID creativeId,
                                              CreateCreativeRequest request) {
        AdCreative creative = creativeRepository.findById(creativeId)
            .orElseThrow(() -> new IllegalArgumentException("Creative not found"));

        if (!creative.getOrganization().getId().equals(organizationId)) {
            throw new IllegalArgumentException("Creative not found in this organization");
        }

        if (request.getName() != null) creative.setName(request.getName());
        if (request.getCreativeType() != null) creative.setCreativeType(request.getCreativeType());
        if (request.getPrimaryText() != null) creative.setPrimaryText(request.getPrimaryText());
        if (request.getHeadline() != null) creative.setHeadline(request.getHeadline());
        if (request.getDescription() != null) creative.setDescription(request.getDescription());
        if (request.getImageUrl() != null) creative.setImageUrl(request.getImageUrl());
        if (request.getVideoUrl() != null) creative.setVideoUrl(request.getVideoUrl());
        if (request.getThumbnailUrl() != null) creative.setThumbnailUrl(request.getThumbnailUrl());
        if (request.getCarouselCards() != null) creative.setCarouselCards(request.getCarouselCards());
        if (request.getDimensions() != null) creative.setDimensions(request.getDimensions());
        if (request.getAspectRatio() != null) creative.setAspectRatio(request.getAspectRatio());

        creative = creativeRepository.save(creative);
        log.info("Updated creative {}", creativeId);

        return mapToResponse(creative);
    }

    @Transactional
    public void deleteCreative(UUID organizationId, UUID creativeId) {
        AdCreative creative = creativeRepository.findById(creativeId)
            .orElseThrow(() -> new IllegalArgumentException("Creative not found"));

        if (!creative.getOrganization().getId().equals(organizationId)) {
            throw new IllegalArgumentException("Creative not found in this organization");
        }

        creativeRepository.delete(creative);
        log.info("Deleted creative {}", creativeId);
    }

    @Transactional
    public GeneratedCreativeResponse generateCreative(UUID organizationId,
                                                       GenerateCreativeRequest request) {
        log.info("Generating creative for organization {}", organizationId);

        String creativeType = request.getCreativeType();

        if ("AD_COPY".equalsIgnoreCase(creativeType) || "COPY".equalsIgnoreCase(creativeType)) {
            return generationService.generateAdCopy(request, organizationId);
        } else if ("AD_IMAGE".equalsIgnoreCase(creativeType) || "IMAGE".equalsIgnoreCase(creativeType)) {
            return generationService.generateAdImage(request, organizationId);
        } else if ("COMPLETE".equalsIgnoreCase(creativeType) || "FULL".equalsIgnoreCase(creativeType)) {
            return generationService.generateCompleteCreative(request, organizationId);
        } else {
            throw new IllegalArgumentException("Invalid creative type: " + creativeType);
        }
    }

    @Transactional
    public AdCreativeResponse saveGeneratedCreative(UUID organizationId,
                                                     GeneratedCreativeResponse generated,
                                                     String name) {
        Organization org = organizationRepository.findById(organizationId)
            .orElseThrow(() -> new IllegalArgumentException("Organization not found"));

        String headline = null;
        String description = null;
        String primaryText = null;

        if (generated.getHeadlines() != null && !generated.getHeadlines().isEmpty()) {
            headline = generated.getHeadlines().get(0).getText();
        }
        if (generated.getDescriptions() != null && !generated.getDescriptions().isEmpty()) {
            description = generated.getDescriptions().get(0).getText();
        }
        if (generated.getPrimaryTexts() != null && !generated.getPrimaryTexts().isEmpty()) {
            primaryText = generated.getPrimaryTexts().get(0).getText();
        }

        String creativeType = "IMAGE";
        if (generated.getImageUrl() != null) {
            creativeType = "IMAGE";
        } else if (headline != null) {
            creativeType = "RESPONSIVE";
        }

        AdCreative creative = AdCreative.builder()
            .organization(org)
            .name(name != null ? name : "AI Generated Creative")
            .creativeType(creativeType)
            .headline(headline)
            .description(description)
            .primaryText(primaryText)
            .imageUrl(generated.getImageUrl())
            .thumbnailUrl(generated.getThumbnailUrl())
            .aspectRatio(generated.getAspectRatio())
            .aiGenerated(true)
            .generationPrompt(generated.getPrompt())
            .generationConfig(Map.of(
                "providerCode", generated.getProviderCode(),
                "modelUsed", generated.getModelUsed(),
                "generationTimeMs", generated.getGenerationTimeMs()
            ))
            .build();

        creative = creativeRepository.save(creative);
        log.info("Saved AI generated creative {} for organization {}", creative.getId(), organizationId);

        return mapToResponse(creative);
    }

    private AdCreativeResponse mapToResponse(AdCreative creative) {
        CreativeType typeEnum = creative.getCreativeTypeEnum();

        return AdCreativeResponse.builder()
            .id(creative.getId())
            .name(creative.getName())
            .creativeType(creative.getCreativeType())
            .creativeTypeDisplayName(typeEnum != null ? typeEnum.getDisplayName() : creative.getCreativeType())
            .primaryText(creative.getPrimaryText())
            .headline(creative.getHeadline())
            .description(creative.getDescription())
            .imageUrl(creative.getImageUrl())
            .videoUrl(creative.getVideoUrl())
            .thumbnailUrl(creative.getThumbnailUrl())
            .carouselCards(creative.getCarouselCards())
            .dimensions(creative.getDimensions())
            .aspectRatio(creative.getAspectRatio())
            .fileSizeBytes(creative.getFileSizeBytes())
            .durationSeconds(creative.getDurationSeconds())
            .aiGenerated(creative.getAiGenerated())
            .generationPrompt(creative.getGenerationPrompt())
            .generationConfig(creative.getGenerationConfig())
            .sourceArticleId(creative.getSourceArticle() != null ? creative.getSourceArticle().getId() : null)
            .sourceArticleTitle(creative.getSourceArticle() != null ? creative.getSourceArticle().getTitle() : null)
            .testGroup(creative.getTestGroup())
            .performanceScore(creative.getPerformanceScore())
            .useCount(creative.getUseCount())
            .platformsUsed(creative.getPlatformsUsed())
            .createdAt(creative.getCreatedAt())
            .updatedAt(creative.getUpdatedAt())
            .build();
    }
}
