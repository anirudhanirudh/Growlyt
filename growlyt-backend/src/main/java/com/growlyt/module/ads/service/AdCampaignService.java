package com.growlyt.module.ads.service;

import com.growlyt.module.ads.dto.*;
import com.growlyt.module.ads.entity.*;
import com.growlyt.module.ads.repository.*;
import com.growlyt.module.organization.entity.Organization;
import com.growlyt.module.organization.repository.OrganizationRepository;
import com.growlyt.module.user.entity.User;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class AdCampaignService {

    private final AdCampaignRepository campaignRepository;
    private final AdPlatformConnectionRepository connectionRepository;
    private final AdSetRepository adSetRepository;
    private final AdRepository adRepository;
    private final OrganizationRepository organizationRepository;

    @Transactional(readOnly = true)
    public Page<AdCampaignResponse> getCampaigns(UUID organizationId, String status,
                                                  String platform, String search, Pageable pageable) {
        Page<AdCampaign> campaigns = campaignRepository.findWithFilters(
            organizationId, status, platform, search, pageable);
        return campaigns.map(this::mapToResponse);
    }

    @Transactional(readOnly = true)
    public AdCampaignResponse getCampaign(UUID organizationId, UUID campaignId) {
        AdCampaign campaign = campaignRepository.findById(campaignId)
            .orElseThrow(() -> new IllegalArgumentException("Campaign not found"));

        if (!campaign.getOrganization().getId().equals(organizationId)) {
            throw new IllegalArgumentException("Campaign not found in this organization");
        }

        return mapToResponse(campaign);
    }

    @Transactional
    public AdCampaignResponse createCampaign(UUID organizationId, CreateCampaignRequest request, User user) {
        Organization org = organizationRepository.findById(organizationId)
            .orElseThrow(() -> new IllegalArgumentException("Organization not found"));

        AdPlatformConnection connection = null;
        if (request.getConnectionId() != null) {
            connection = connectionRepository.findById(request.getConnectionId()).orElse(null);
        }

        AdCampaign campaign = AdCampaign.builder()
            .organization(org)
            .connection(connection)
            .platform(request.getPlatform())
            .name(request.getName())
            .objective(request.getObjective())
            .description(request.getDescription())
            .dailyBudget(request.getDailyBudget())
            .lifetimeBudget(request.getLifetimeBudget())
            .budgetType(request.getBudgetType() != null ? request.getBudgetType() : "DAILY")
            .startDate(request.getStartDate())
            .endDate(request.getEndDate())
            .scheduleConfig(request.getScheduleConfig())
            .bidStrategy(request.getBidStrategy())
            .targetCpa(request.getTargetCpa())
            .targetRoas(request.getTargetRoas())
            .bidCap(request.getBidCap())
            .locations(request.getLocations())
            .languages(request.getLanguages())
            .devices(request.getDevices())
            .tags(request.getTags())
            .createdBy(user)
            .status(AdStatus.DRAFT.name())
            .build();

        campaign = campaignRepository.save(campaign);
        log.info("Created campaign {} for organization {}", campaign.getId(), organizationId);

        return mapToResponse(campaign);
    }

    @Transactional
    public AdCampaignResponse updateCampaign(UUID organizationId, UUID campaignId,
                                              UpdateCampaignRequest request) {
        AdCampaign campaign = campaignRepository.findById(campaignId)
            .orElseThrow(() -> new IllegalArgumentException("Campaign not found"));

        if (!campaign.getOrganization().getId().equals(organizationId)) {
            throw new IllegalArgumentException("Campaign not found in this organization");
        }

        if (!campaign.canEdit()) {
            throw new IllegalStateException("Campaign cannot be edited in current status");
        }

        if (request.getName() != null) campaign.setName(request.getName());
        if (request.getDescription() != null) campaign.setDescription(request.getDescription());
        if (request.getDailyBudget() != null) campaign.setDailyBudget(request.getDailyBudget());
        if (request.getLifetimeBudget() != null) campaign.setLifetimeBudget(request.getLifetimeBudget());
        if (request.getBudgetType() != null) campaign.setBudgetType(request.getBudgetType());
        if (request.getStartDate() != null) campaign.setStartDate(request.getStartDate());
        if (request.getEndDate() != null) campaign.setEndDate(request.getEndDate());
        if (request.getScheduleConfig() != null) campaign.setScheduleConfig(request.getScheduleConfig());
        if (request.getBidStrategy() != null) campaign.setBidStrategy(request.getBidStrategy());
        if (request.getTargetCpa() != null) campaign.setTargetCpa(request.getTargetCpa());
        if (request.getTargetRoas() != null) campaign.setTargetRoas(request.getTargetRoas());
        if (request.getBidCap() != null) campaign.setBidCap(request.getBidCap());
        if (request.getLocations() != null) campaign.setLocations(request.getLocations());
        if (request.getLanguages() != null) campaign.setLanguages(request.getLanguages());
        if (request.getDevices() != null) campaign.setDevices(request.getDevices());
        if (request.getTags() != null) campaign.setTags(request.getTags());

        campaign = campaignRepository.save(campaign);
        log.info("Updated campaign {}", campaignId);

        return mapToResponse(campaign);
    }

    @Transactional
    public void deleteCampaign(UUID organizationId, UUID campaignId) {
        AdCampaign campaign = campaignRepository.findById(campaignId)
            .orElseThrow(() -> new IllegalArgumentException("Campaign not found"));

        if (!campaign.getOrganization().getId().equals(organizationId)) {
            throw new IllegalArgumentException("Campaign not found in this organization");
        }

        campaignRepository.delete(campaign);
        log.info("Deleted campaign {}", campaignId);
    }

    @Transactional
    public AdCampaignResponse launchCampaign(UUID organizationId, UUID campaignId) {
        AdCampaign campaign = campaignRepository.findById(campaignId)
            .orElseThrow(() -> new IllegalArgumentException("Campaign not found"));

        if (!campaign.getOrganization().getId().equals(organizationId)) {
            throw new IllegalArgumentException("Campaign not found in this organization");
        }

        if (!campaign.canLaunch()) {
            throw new IllegalStateException("Campaign cannot be launched from current status");
        }

        // Validate campaign has required elements
        long adSetCount = adSetRepository.countByCampaignId(campaignId);
        if (adSetCount == 0) {
            throw new IllegalStateException("Campaign must have at least one ad set");
        }

        long adCount = adRepository.countByCampaignId(campaignId);
        if (adCount == 0) {
            throw new IllegalStateException("Campaign must have at least one ad");
        }

        campaign.setStatus(AdStatus.PENDING_REVIEW.name());
        campaign = campaignRepository.save(campaign);

        log.info("Launched campaign {} - status: PENDING_REVIEW", campaignId);

        return mapToResponse(campaign);
    }

    @Transactional
    public AdCampaignResponse pauseCampaign(UUID organizationId, UUID campaignId) {
        AdCampaign campaign = campaignRepository.findById(campaignId)
            .orElseThrow(() -> new IllegalArgumentException("Campaign not found"));

        if (!campaign.getOrganization().getId().equals(organizationId)) {
            throw new IllegalArgumentException("Campaign not found in this organization");
        }

        if (!AdStatus.ACTIVE.name().equals(campaign.getStatus())) {
            throw new IllegalStateException("Only active campaigns can be paused");
        }

        campaign.setStatus(AdStatus.PAUSED.name());
        campaign = campaignRepository.save(campaign);

        log.info("Paused campaign {}", campaignId);

        return mapToResponse(campaign);
    }

    @Transactional
    public AdCampaignResponse resumeCampaign(UUID organizationId, UUID campaignId) {
        AdCampaign campaign = campaignRepository.findById(campaignId)
            .orElseThrow(() -> new IllegalArgumentException("Campaign not found"));

        if (!campaign.getOrganization().getId().equals(organizationId)) {
            throw new IllegalArgumentException("Campaign not found in this organization");
        }

        if (!AdStatus.PAUSED.name().equals(campaign.getStatus())) {
            throw new IllegalStateException("Only paused campaigns can be resumed");
        }

        campaign.setStatus(AdStatus.ACTIVE.name());
        campaign = campaignRepository.save(campaign);

        log.info("Resumed campaign {}", campaignId);

        return mapToResponse(campaign);
    }

    private AdCampaignResponse mapToResponse(AdCampaign campaign) {
        long adSetCount = adSetRepository.countByCampaignId(campaign.getId());
        long adCount = adRepository.countByCampaignId(campaign.getId());

        AdPlatform platformEnum = campaign.getPlatformEnum();
        CampaignObjective objectiveEnum = campaign.getObjectiveEnum();
        BidStrategy bidStrategyEnum = campaign.getBidStrategyEnum();
        AdStatus statusEnum = campaign.getStatusEnum();

        return AdCampaignResponse.builder()
            .id(campaign.getId())
            .platform(campaign.getPlatform())
            .platformDisplayName(platformEnum != null ? platformEnum.getDisplayName() : campaign.getPlatform())
            .platformCampaignId(campaign.getPlatformCampaignId())
            .name(campaign.getName())
            .objective(campaign.getObjective())
            .objectiveDisplayName(objectiveEnum != null ? objectiveEnum.getDisplayName() : campaign.getObjective())
            .description(campaign.getDescription())
            .dailyBudget(campaign.getDailyBudget())
            .lifetimeBudget(campaign.getLifetimeBudget())
            .budgetType(campaign.getBudgetType())
            .startDate(campaign.getStartDate())
            .endDate(campaign.getEndDate())
            .scheduleConfig(campaign.getScheduleConfig())
            .bidStrategy(campaign.getBidStrategy())
            .bidStrategyDisplayName(bidStrategyEnum != null ? bidStrategyEnum.getDisplayName() : campaign.getBidStrategy())
            .targetCpa(campaign.getTargetCpa())
            .targetRoas(campaign.getTargetRoas())
            .bidCap(campaign.getBidCap())
            .locations(campaign.getLocations())
            .languages(campaign.getLanguages())
            .devices(campaign.getDevices())
            .status(campaign.getStatus())
            .statusDisplayName(statusEnum != null ? statusEnum.getDisplayName() : campaign.getStatus())
            .approvalStatus(campaign.getApprovalStatus())
            .rejectionReason(campaign.getRejectionReason())
            .totalSpend(campaign.getTotalSpend())
            .totalImpressions(campaign.getTotalImpressions())
            .totalClicks(campaign.getTotalClicks())
            .totalConversions(campaign.getTotalConversions())
            .totalRevenue(campaign.getTotalRevenue())
            .ctr(campaign.getCtr())
            .cpc(campaign.getCpc())
            .roas(campaign.getRoas())
            .aiRecommendations(campaign.getAiRecommendations())
            .optimizationScore(campaign.getOptimizationScore())
            .lastOptimizedAt(campaign.getLastOptimizedAt())
            .tags(campaign.getTags())
            .adSetCount((int) adSetCount)
            .adCount((int) adCount)
            .createdByName(campaign.getCreatedBy() != null ?
                campaign.getCreatedBy().getFirstName() + " " + campaign.getCreatedBy().getLastName() : null)
            .createdAt(campaign.getCreatedAt())
            .updatedAt(campaign.getUpdatedAt())
            .build();
    }
}
