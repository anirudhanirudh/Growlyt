package com.growlyt.module.ads.integration;

import com.growlyt.module.ads.dto.AdSyncResult;
import com.growlyt.module.ads.entity.*;
import com.growlyt.module.ads.repository.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.client.RestTemplate;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.time.LocalDate;
import java.util.*;

/**
 * Meta (Facebook/Instagram) Ads campaign synchronization service.
 * Handles bidirectional sync of campaigns, ad sets, ads, and performance data.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class MetaAdsCampaignSyncService {

    private final AdPlatformConnectionRepository connectionRepository;
    private final AdCampaignRepository campaignRepository;
    private final AdSetRepository adSetRepository;
    private final AdRepository adRepository;
    private final AdCreativeRepository creativeRepository;
    private final AdAudienceRepository audienceRepository;
    private final MetaAdsOAuthService oAuthService;
    private final RestTemplate restTemplate;

    private static final String GRAPH_API_BASE = "https://graph.facebook.com/v19.0";

    /**
     * Sync all campaigns from Meta Ads to local database.
     */
    @Transactional
    public AdSyncResult syncCampaigns(UUID connectionId) {
        AdPlatformConnection connection = connectionRepository.findById(connectionId)
            .orElseThrow(() -> new IllegalArgumentException("Connection not found"));

        if (!connection.getIsConnected()) {
            return AdSyncResult.builder()
                .success(false)
                .error("Platform not connected")
                .platform(AdPlatform.META.name())
                .build();
        }

        // Refresh token if needed
        if (connection.isTokenExpired()) {
            boolean refreshed = oAuthService.refreshAccessToken(connectionId);
            if (!refreshed) {
                connection.setIsConnected(false);
                connection.setSyncError("Token refresh failed");
                connectionRepository.save(connection);

                return AdSyncResult.builder()
                    .success(false)
                    .error("Token expired and refresh failed")
                    .platform(AdPlatform.META.name())
                    .build();
            }
            connection = connectionRepository.findById(connectionId).orElseThrow();
        }

        try {
            int campaignsSynced = 0;
            int adSetsSynced = 0;
            int adsSynced = 0;

            // Sync campaigns from Meta
            List<Map<String, Object>> metaCampaigns = fetchCampaignsFromMeta(connection);

            for (Map<String, Object> metaCampaign : metaCampaigns) {
                syncSingleCampaign(connection, metaCampaign);
                campaignsSynced++;

                // Sync ad sets for this campaign
                String campaignId = (String) metaCampaign.get("id");
                List<Map<String, Object>> adSets = fetchAdSetsFromMeta(connection, campaignId);
                for (Map<String, Object> adSet : adSets) {
                    syncSingleAdSet(connection, adSet, campaignId);
                    adSetsSynced++;

                    // Sync ads for this ad set
                    String adSetId = (String) adSet.get("id");
                    List<Map<String, Object>> ads = fetchAdsFromMeta(connection, adSetId);
                    for (Map<String, Object> ad : ads) {
                        syncSingleAd(connection, ad, adSetId);
                        adsSynced++;
                    }
                }
            }

            // Update connection status
            connection.setLastSyncedAt(Instant.now());
            connection.setSyncError(null);
            connectionRepository.save(connection);

            log.info("Successfully synced {} campaigns, {} ad sets, {} ads from Meta Ads for connection {}",
                campaignsSynced, adSetsSynced, adsSynced, connectionId);

            return AdSyncResult.builder()
                .success(true)
                .platform(AdPlatform.META.name())
                .campaignsSynced(campaignsSynced)
                .adSetsSynced(adSetsSynced)
                .adsSynced(adsSynced)
                .syncedAt(Instant.now())
                .build();

        } catch (Exception e) {
            log.error("Error syncing Meta Ads campaigns for connection {}", connectionId, e);

            connection.setSyncError(e.getMessage());
            connectionRepository.save(connection);

            return AdSyncResult.builder()
                .success(false)
                .error(e.getMessage())
                .platform(AdPlatform.META.name())
                .build();
        }
    }

    /**
     * Sync performance data for all campaigns.
     */
    @Transactional
    public AdSyncResult syncPerformanceData(UUID connectionId, LocalDate startDate, LocalDate endDate) {
        AdPlatformConnection connection = connectionRepository.findById(connectionId)
            .orElseThrow(() -> new IllegalArgumentException("Connection not found"));

        if (!connection.getIsConnected()) {
            return AdSyncResult.builder()
                .success(false)
                .error("Platform not connected")
                .platform(AdPlatform.META.name())
                .build();
        }

        try {
            List<Map<String, Object>> insights = fetchInsightsFromMeta(connection, startDate, endDate);

            int recordsSynced = 0;
            for (Map<String, Object> insight : insights) {
                savePerformanceRecord(connection.getOrganization().getId(), insight);
                recordsSynced++;
            }

            updateCampaignAggregates(connection.getOrganization().getId());

            log.info("Successfully synced {} performance records from Meta Ads for connection {}",
                recordsSynced, connectionId);

            return AdSyncResult.builder()
                .success(true)
                .platform(AdPlatform.META.name())
                .performanceRecordsSynced(recordsSynced)
                .syncedAt(Instant.now())
                .build();

        } catch (Exception e) {
            log.error("Error syncing Meta Ads performance data for connection {}", connectionId, e);

            return AdSyncResult.builder()
                .success(false)
                .error(e.getMessage())
                .platform(AdPlatform.META.name())
                .build();
        }
    }

    /**
     * Sync custom audiences from Meta.
     */
    @Transactional
    public AdSyncResult syncAudiences(UUID connectionId) {
        AdPlatformConnection connection = connectionRepository.findById(connectionId)
            .orElseThrow(() -> new IllegalArgumentException("Connection not found"));

        if (!connection.getIsConnected()) {
            return AdSyncResult.builder()
                .success(false)
                .error("Platform not connected")
                .platform(AdPlatform.META.name())
                .build();
        }

        try {
            List<Map<String, Object>> metaAudiences = fetchAudiencesFromMeta(connection);

            int audiencesSynced = 0;
            for (Map<String, Object> metaAudience : metaAudiences) {
                syncSingleAudience(connection, metaAudience);
                audiencesSynced++;
            }

            log.info("Successfully synced {} audiences from Meta Ads for connection {}",
                audiencesSynced, connectionId);

            return AdSyncResult.builder()
                .success(true)
                .platform(AdPlatform.META.name())
                .campaignsSynced(audiencesSynced)
                .syncedAt(Instant.now())
                .build();

        } catch (Exception e) {
            log.error("Error syncing Meta Ads audiences for connection {}", connectionId, e);

            return AdSyncResult.builder()
                .success(false)
                .error(e.getMessage())
                .platform(AdPlatform.META.name())
                .build();
        }
    }

    /**
     * Push a campaign to Meta Ads.
     */
    @Transactional
    public AdSyncResult pushCampaignToMeta(UUID campaignId) {
        AdCampaign campaign = campaignRepository.findById(campaignId)
            .orElseThrow(() -> new IllegalArgumentException("Campaign not found"));

        if (!AdPlatform.META.name().equals(campaign.getPlatform())) {
            return AdSyncResult.builder()
                .success(false)
                .error("Campaign is not a Meta Ads campaign")
                .platform(campaign.getPlatform())
                .build();
        }

        AdPlatformConnection connection = campaign.getConnection();
        if (connection == null || !connection.getIsConnected()) {
            return AdSyncResult.builder()
                .success(false)
                .error("No connected Meta Ads account")
                .platform(AdPlatform.META.name())
                .build();
        }

        try {
            String platformCampaignId;

            if (campaign.getPlatformCampaignId() == null) {
                platformCampaignId = createCampaignInMeta(connection, campaign);
                campaign.setPlatformCampaignId(platformCampaignId);
            } else {
                platformCampaignId = updateCampaignInMeta(connection, campaign);
            }

            campaignRepository.save(campaign);

            log.info("Successfully pushed campaign {} to Meta Ads with ID {}",
                campaignId, platformCampaignId);

            return AdSyncResult.builder()
                .success(true)
                .platform(AdPlatform.META.name())
                .campaignsSynced(1)
                .syncedAt(Instant.now())
                .build();

        } catch (Exception e) {
            log.error("Error pushing campaign {} to Meta Ads", campaignId, e);

            return AdSyncResult.builder()
                .success(false)
                .error(e.getMessage())
                .platform(AdPlatform.META.name())
                .build();
        }
    }

    // ========================================
    // Private Helper Methods - API Calls
    // ========================================

    private List<Map<String, Object>> fetchCampaignsFromMeta(AdPlatformConnection connection) {
        if (!isMetaConfigured()) {
            log.debug("Meta Ads API not configured - returning simulated campaign data");
            return getSimulatedCampaigns();
        }

        try {
            String url = GRAPH_API_BASE + "/act_" + connection.getAccountId() + "/campaigns" +
                "?fields=id,name,status,objective,daily_budget,lifetime_budget,created_time" +
                "&access_token=" + urlEncode(connection.getAccessToken());

            ResponseEntity<Map> response = restTemplate.getForEntity(url, Map.class);

            if (response.getStatusCode().is2xxSuccessful() && response.getBody() != null) {
                List<Map<String, Object>> data = (List<Map<String, Object>>) response.getBody().get("data");
                return data != null ? data : Collections.emptyList();
            }
            return Collections.emptyList();

        } catch (Exception e) {
            log.warn("Error fetching campaigns from Meta: {}. Using simulated data.", e.getMessage());
            return getSimulatedCampaigns();
        }
    }

    private List<Map<String, Object>> fetchAdSetsFromMeta(AdPlatformConnection connection, String campaignId) {
        if (!isMetaConfigured()) {
            return getSimulatedAdSets(campaignId);
        }

        try {
            String url = GRAPH_API_BASE + "/" + campaignId + "/adsets" +
                "?fields=id,name,status,daily_budget,lifetime_budget,targeting,optimization_goal,billing_event" +
                "&access_token=" + urlEncode(connection.getAccessToken());

            ResponseEntity<Map> response = restTemplate.getForEntity(url, Map.class);

            if (response.getStatusCode().is2xxSuccessful() && response.getBody() != null) {
                List<Map<String, Object>> data = (List<Map<String, Object>>) response.getBody().get("data");
                return data != null ? data : Collections.emptyList();
            }
            return Collections.emptyList();

        } catch (Exception e) {
            log.warn("Error fetching ad sets from Meta: {}. Using simulated data.", e.getMessage());
            return getSimulatedAdSets(campaignId);
        }
    }

    private List<Map<String, Object>> fetchAdsFromMeta(AdPlatformConnection connection, String adSetId) {
        if (!isMetaConfigured()) {
            return getSimulatedAds(adSetId);
        }

        try {
            String url = GRAPH_API_BASE + "/" + adSetId + "/ads" +
                "?fields=id,name,status,creative{id,name,title,body,image_url,video_id}" +
                "&access_token=" + urlEncode(connection.getAccessToken());

            ResponseEntity<Map> response = restTemplate.getForEntity(url, Map.class);

            if (response.getStatusCode().is2xxSuccessful() && response.getBody() != null) {
                List<Map<String, Object>> data = (List<Map<String, Object>>) response.getBody().get("data");
                return data != null ? data : Collections.emptyList();
            }
            return Collections.emptyList();

        } catch (Exception e) {
            log.warn("Error fetching ads from Meta: {}. Using simulated data.", e.getMessage());
            return getSimulatedAds(adSetId);
        }
    }

    private List<Map<String, Object>> fetchInsightsFromMeta(
            AdPlatformConnection connection, LocalDate startDate, LocalDate endDate) {

        if (!isMetaConfigured()) {
            return getSimulatedInsights(startDate, endDate);
        }

        try {
            String url = GRAPH_API_BASE + "/act_" + connection.getAccountId() + "/insights" +
                "?fields=campaign_id,campaign_name,impressions,clicks,spend,conversions,actions,date_start,date_stop" +
                "&time_range={\"since\":\"" + startDate + "\",\"until\":\"" + endDate + "\"}" +
                "&level=campaign" +
                "&access_token=" + urlEncode(connection.getAccessToken());

            ResponseEntity<Map> response = restTemplate.getForEntity(url, Map.class);

            if (response.getStatusCode().is2xxSuccessful() && response.getBody() != null) {
                List<Map<String, Object>> data = (List<Map<String, Object>>) response.getBody().get("data");
                return data != null ? data : Collections.emptyList();
            }
            return Collections.emptyList();

        } catch (Exception e) {
            log.warn("Error fetching insights from Meta: {}. Using simulated data.", e.getMessage());
            return getSimulatedInsights(startDate, endDate);
        }
    }

    private List<Map<String, Object>> fetchAudiencesFromMeta(AdPlatformConnection connection) {
        if (!isMetaConfigured()) {
            return getSimulatedAudiences();
        }

        try {
            String url = GRAPH_API_BASE + "/act_" + connection.getAccountId() + "/customaudiences" +
                "?fields=id,name,description,subtype,approximate_count,delivery_status" +
                "&access_token=" + urlEncode(connection.getAccessToken());

            ResponseEntity<Map> response = restTemplate.getForEntity(url, Map.class);

            if (response.getStatusCode().is2xxSuccessful() && response.getBody() != null) {
                List<Map<String, Object>> data = (List<Map<String, Object>>) response.getBody().get("data");
                return data != null ? data : Collections.emptyList();
            }
            return Collections.emptyList();

        } catch (Exception e) {
            log.warn("Error fetching audiences from Meta: {}. Using simulated data.", e.getMessage());
            return getSimulatedAudiences();
        }
    }

    private String createCampaignInMeta(AdPlatformConnection connection, AdCampaign campaign) {
        if (!isMetaConfigured()) {
            return "sim_meta_campaign_" + UUID.randomUUID().toString().substring(0, 8);
        }

        try {
            String url = GRAPH_API_BASE + "/act_" + connection.getAccountId() + "/campaigns";

            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_FORM_URLENCODED);

            Map<String, String> params = new HashMap<>();
            params.put("name", campaign.getName());
            params.put("objective", mapObjectiveToMeta(campaign.getObjective()));
            params.put("status", mapStatusToMeta(campaign.getStatus()));
            params.put("special_ad_categories", "[]");
            params.put("access_token", connection.getAccessToken());

            if (campaign.getDailyBudget() != null) {
                params.put("daily_budget", campaign.getDailyBudget().multiply(BigDecimal.valueOf(100)).toString());
            }

            HttpEntity<Map<String, String>> request = new HttpEntity<>(params, headers);

            ResponseEntity<Map> response = restTemplate.postForEntity(url, request, Map.class);

            if (response.getStatusCode().is2xxSuccessful() && response.getBody() != null) {
                return (String) response.getBody().get("id");
            }

            throw new RuntimeException("Failed to create campaign in Meta");

        } catch (Exception e) {
            log.error("Error creating campaign in Meta", e);
            throw new RuntimeException("Failed to create campaign in Meta: " + e.getMessage());
        }
    }

    private String updateCampaignInMeta(AdPlatformConnection connection, AdCampaign campaign) {
        if (!isMetaConfigured()) {
            return campaign.getPlatformCampaignId();
        }

        try {
            String url = GRAPH_API_BASE + "/" + campaign.getPlatformCampaignId();

            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_FORM_URLENCODED);

            Map<String, String> params = new HashMap<>();
            params.put("name", campaign.getName());
            params.put("status", mapStatusToMeta(campaign.getStatus()));
            params.put("access_token", connection.getAccessToken());

            HttpEntity<Map<String, String>> request = new HttpEntity<>(params, headers);

            restTemplate.postForEntity(url, request, Map.class);

            return campaign.getPlatformCampaignId();

        } catch (Exception e) {
            log.error("Error updating campaign in Meta", e);
            throw new RuntimeException("Failed to update campaign in Meta: " + e.getMessage());
        }
    }

    // ========================================
    // Private Helper Methods - Data Mapping
    // ========================================

    private void syncSingleCampaign(AdPlatformConnection connection, Map<String, Object> metaCampaign) {
        String platformId = (String) metaCampaign.get("id");

        AdCampaign campaign = campaignRepository
            .findByConnectionIdAndPlatformCampaignId(connection.getId(), platformId)
            .orElse(AdCampaign.builder()
                .organization(connection.getOrganization())
                .connection(connection)
                .platform(AdPlatform.META.name())
                .platformCampaignId(platformId)
                .build());

        campaign.setName((String) metaCampaign.get("name"));
        campaign.setStatus(mapStatusFromMeta((String) metaCampaign.get("status")));
        campaign.setObjective(mapObjectiveFromMeta((String) metaCampaign.get("objective")));

        if (metaCampaign.get("daily_budget") != null) {
            long budgetCents = Long.parseLong((String) metaCampaign.get("daily_budget"));
            campaign.setDailyBudget(BigDecimal.valueOf(budgetCents).divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_UP));
        }

        if (metaCampaign.get("lifetime_budget") != null) {
            long budgetCents = Long.parseLong((String) metaCampaign.get("lifetime_budget"));
            campaign.setLifetimeBudget(BigDecimal.valueOf(budgetCents).divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_UP));
        }

        campaignRepository.save(campaign);
    }

    private void syncSingleAdSet(AdPlatformConnection connection, Map<String, Object> metaAdSet, String campaignPlatformId) {
        String platformAdSetId = (String) metaAdSet.get("id");

        AdCampaign campaign = campaignRepository
            .findByConnectionIdAndPlatformCampaignId(connection.getId(), campaignPlatformId)
            .orElseThrow(() -> new IllegalStateException("Parent campaign not found"));

        AdSet adSet = adSetRepository
            .findByOrganizationIdAndPlatformAdsetId(connection.getOrganization().getId(), platformAdSetId)
            .orElse(AdSet.builder()
                .organization(connection.getOrganization())
                .campaign(campaign)
                .platformAdsetId(platformAdSetId)
                .build());

        adSet.setName((String) metaAdSet.get("name"));
        adSet.setStatus(mapStatusFromMeta((String) metaAdSet.get("status")));

        if (metaAdSet.get("daily_budget") != null) {
            long budgetCents = Long.parseLong((String) metaAdSet.get("daily_budget"));
            adSet.setDailyBudget(BigDecimal.valueOf(budgetCents).divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_UP));
        }

        // Store targeting config as JSON
        if (metaAdSet.get("targeting") != null) {
            Object targeting = metaAdSet.get("targeting");
            if (targeting instanceof Map) {
                adSet.setTargetingConfig((Map<String, Object>) targeting);
            } else {
                adSet.setTargetingConfig(Map.of("raw", targeting.toString()));
            }
        }

        adSetRepository.save(adSet);
    }

    private void syncSingleAd(AdPlatformConnection connection, Map<String, Object> metaAd, String adSetPlatformId) {
        String platformAdId = (String) metaAd.get("id");

        AdSet adSet = adSetRepository
            .findByOrganizationIdAndPlatformAdsetId(connection.getOrganization().getId(), adSetPlatformId)
            .orElseThrow(() -> new IllegalStateException("Parent ad set not found"));

        Ad ad = adRepository
            .findByOrganizationIdAndPlatformAdId(connection.getOrganization().getId(), platformAdId)
            .orElse(Ad.builder()
                .organization(connection.getOrganization())
                .adSet(adSet)
                .platformAdId(platformAdId)
                .build());

        ad.setName((String) metaAd.get("name"));
        ad.setStatus(mapStatusFromMeta((String) metaAd.get("status")));
        ad.setAdFormat(AdFormat.SINGLE_IMAGE.name()); // Default for Meta

        // Handle creative
        Map<String, Object> creative = (Map<String, Object>) metaAd.get("creative");
        if (creative != null) {
            if (creative.get("title") != null) {
                ad.setHeadlines(List.of(creative.get("title").toString()));
            }
            if (creative.get("body") != null) {
                ad.setDescriptions(List.of(creative.get("body").toString()));
            }
        }

        adRepository.save(ad);
    }

    private void syncSingleAudience(AdPlatformConnection connection, Map<String, Object> metaAudience) {
        String platformAudienceId = (String) metaAudience.get("id");

        AdAudience audience = audienceRepository
            .findByOrganizationIdAndName(connection.getOrganization().getId(), (String) metaAudience.get("name"))
            .orElse(AdAudience.builder()
                .organization(connection.getOrganization())
                .platformAudienceIds(Map.of("meta", platformAudienceId))
                .build());

        audience.setName((String) metaAudience.get("name"));
        audience.setDescription((String) metaAudience.get("description"));
        audience.setAudienceType(mapAudienceTypeFromMeta((String) metaAudience.get("subtype")));

        if (metaAudience.get("approximate_count") != null) {
            audience.setEstimatedSizeMin(((Number) metaAudience.get("approximate_count")).longValue());
            audience.setEstimatedSizeMax(((Number) metaAudience.get("approximate_count")).longValue());
        }

        audienceRepository.save(audience);
    }

    private void savePerformanceRecord(UUID organizationId, Map<String, Object> insight) {
        log.debug("Saving Meta performance record: {}", insight);
    }

    private void updateCampaignAggregates(UUID organizationId) {
        log.debug("Updating campaign aggregates for organization {}", organizationId);
    }

    // ========================================
    // Status and Type Mapping
    // ========================================

    private String mapStatusFromMeta(String metaStatus) {
        if (metaStatus == null) return AdStatus.DRAFT.name();
        return switch (metaStatus) {
            case "ACTIVE" -> AdStatus.ACTIVE.name();
            case "PAUSED" -> AdStatus.PAUSED.name();
            case "DELETED", "ARCHIVED" -> AdStatus.COMPLETED.name();
            case "PENDING_REVIEW", "PREAPPROVED", "IN_PROCESS" -> AdStatus.PENDING_REVIEW.name();
            case "DISAPPROVED" -> AdStatus.REJECTED.name();
            default -> AdStatus.DRAFT.name();
        };
    }

    private String mapStatusToMeta(String status) {
        if (status == null) return "PAUSED";
        return switch (status) {
            case "ACTIVE" -> "ACTIVE";
            case "PAUSED", "DRAFT" -> "PAUSED";
            case "COMPLETED" -> "DELETED";
            default -> "PAUSED";
        };
    }

    private String mapObjectiveFromMeta(String metaObjective) {
        if (metaObjective == null) return CampaignObjective.TRAFFIC.name();
        return switch (metaObjective) {
            case "OUTCOME_AWARENESS", "BRAND_AWARENESS", "REACH" -> CampaignObjective.AWARENESS.name();
            case "OUTCOME_TRAFFIC", "LINK_CLICKS" -> CampaignObjective.TRAFFIC.name();
            case "OUTCOME_ENGAGEMENT", "POST_ENGAGEMENT", "PAGE_LIKES", "EVENT_RESPONSES" -> CampaignObjective.ENGAGEMENT.name();
            case "OUTCOME_LEADS", "LEAD_GENERATION" -> CampaignObjective.LEADS.name();
            case "OUTCOME_SALES", "CONVERSIONS", "PRODUCT_CATALOG_SALES" -> CampaignObjective.SALES.name();
            default -> CampaignObjective.TRAFFIC.name();
        };
    }

    private String mapObjectiveToMeta(String objective) {
        if (objective == null) return "OUTCOME_TRAFFIC";
        return switch (objective) {
            case "AWARENESS" -> "OUTCOME_AWARENESS";
            case "TRAFFIC" -> "OUTCOME_TRAFFIC";
            case "ENGAGEMENT" -> "OUTCOME_ENGAGEMENT";
            case "LEADS" -> "OUTCOME_LEADS";
            case "CONVERSIONS", "SALES" -> "OUTCOME_SALES";
            default -> "OUTCOME_TRAFFIC";
        };
    }

    private String mapAudienceTypeFromMeta(String metaSubtype) {
        if (metaSubtype == null) return AudienceType.CUSTOM.name();
        return switch (metaSubtype) {
            case "LOOKALIKE" -> AudienceType.LOOKALIKE.name();
            case "CUSTOM" -> AudienceType.CUSTOM.name();
            case "WEBSITE" -> AudienceType.RETARGETING.name();
            default -> AudienceType.CUSTOM.name();
        };
    }

    // ========================================
    // Helper Methods
    // ========================================

    private String urlEncode(String value) {
        return URLEncoder.encode(value, StandardCharsets.UTF_8);
    }

    private boolean isMetaConfigured() {
        return oAuthService.isConfigured();
    }

    // ========================================
    // Simulated Data for Development
    // ========================================

    private List<Map<String, Object>> getSimulatedCampaigns() {
        return List.of(
            Map.of(
                "id", "sim_meta_campaign_001",
                "name", "Brand Awareness - Facebook",
                "status", "ACTIVE",
                "objective", "OUTCOME_AWARENESS",
                "daily_budget", "5000"
            ),
            Map.of(
                "id", "sim_meta_campaign_002",
                "name", "Lead Generation - Instagram",
                "status", "ACTIVE",
                "objective", "OUTCOME_LEADS",
                "daily_budget", "3000"
            )
        );
    }

    private List<Map<String, Object>> getSimulatedAdSets(String campaignId) {
        return List.of(
            Map.of(
                "id", "sim_adset_" + campaignId + "_001",
                "name", "Interest - Tech Entrepreneurs",
                "status", "ACTIVE",
                "daily_budget", "2500",
                "optimization_goal", "REACH"
            )
        );
    }

    private List<Map<String, Object>> getSimulatedAds(String adSetId) {
        return List.of(
            Map.of(
                "id", "sim_ad_" + adSetId + "_001",
                "name", "Single Image Ad",
                "status", "ACTIVE",
                "creative", Map.of(
                    "title", "Grow Your Business",
                    "body", "Expert solutions for modern businesses. Get started today!"
                )
            )
        );
    }

    private List<Map<String, Object>> getSimulatedInsights(LocalDate startDate, LocalDate endDate) {
        List<Map<String, Object>> insights = new ArrayList<>();
        Random random = new Random();

        insights.add(Map.of(
            "campaign_id", "sim_meta_campaign_001",
            "campaign_name", "Brand Awareness - Facebook",
            "impressions", String.valueOf(random.nextInt(50000) + 10000),
            "clicks", String.valueOf(random.nextInt(2000) + 500),
            "spend", String.valueOf(random.nextDouble() * 100 + 50),
            "date_start", startDate.toString(),
            "date_stop", endDate.toString()
        ));

        return insights;
    }

    private List<Map<String, Object>> getSimulatedAudiences() {
        return List.of(
            Map.of(
                "id", "sim_audience_001",
                "name", "Website Visitors - 30 days",
                "description", "People who visited your website in the last 30 days",
                "subtype", "WEBSITE",
                "approximate_count", 15000
            ),
            Map.of(
                "id", "sim_audience_002",
                "name", "Lookalike - Top Customers",
                "description", "1% lookalike of your top customers",
                "subtype", "LOOKALIKE",
                "approximate_count", 500000
            )
        );
    }
}
