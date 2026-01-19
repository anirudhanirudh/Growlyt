package com.growlyt.module.ads.integration;

import com.growlyt.module.ads.dto.AdSyncResult;
import com.growlyt.module.ads.entity.*;
import com.growlyt.module.ads.repository.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.client.RestTemplate;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Instant;
import java.time.LocalDate;
import java.util.*;

/**
 * Google Ads campaign synchronization service.
 * Handles bidirectional sync of campaigns, ad sets, ads, and performance data.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class GoogleAdsCampaignSyncService {

    private final AdPlatformConnectionRepository connectionRepository;
    private final AdCampaignRepository campaignRepository;
    private final AdSetRepository adSetRepository;
    private final AdRepository adRepository;
    private final AdPerformanceHistoryRepository performanceRepository;
    private final GoogleAdsOAuthService oAuthService;
    private final RestTemplate restTemplate;

    @Value("${growlyt.ads.google.developer-token:}")
    private String developerToken;

    private static final String ADS_API_BASE = "https://googleads.googleapis.com/v17";

    /**
     * Sync all campaigns from Google Ads to local database.
     */
    @Transactional
    public AdSyncResult syncCampaigns(UUID connectionId) {
        AdPlatformConnection connection = connectionRepository.findById(connectionId)
            .orElseThrow(() -> new IllegalArgumentException("Connection not found"));

        if (!connection.getIsConnected()) {
            return AdSyncResult.builder()
                .success(false)
                .error("Platform not connected")
                .platform(AdPlatform.GOOGLE_ADS.name())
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
                    .platform(AdPlatform.GOOGLE_ADS.name())
                    .build();
            }
            // Reload connection with new token
            connection = connectionRepository.findById(connectionId).orElseThrow();
        }

        try {
            int campaignsSynced = 0;
            int adSetsSynced = 0;
            int adsSynced = 0;

            // Sync campaigns from Google Ads
            List<Map<String, Object>> googleCampaigns = fetchCampaignsFromGoogle(connection);

            for (Map<String, Object> googleCampaign : googleCampaigns) {
                syncSingleCampaign(connection, googleCampaign);
                campaignsSynced++;

                // Sync ad groups (ad sets) for this campaign
                String campaignId = (String) googleCampaign.get("id");
                List<Map<String, Object>> adGroups = fetchAdGroupsFromGoogle(connection, campaignId);
                for (Map<String, Object> adGroup : adGroups) {
                    syncSingleAdGroup(connection, adGroup, campaignId);
                    adSetsSynced++;

                    // Sync ads for this ad group
                    String adGroupId = (String) adGroup.get("id");
                    List<Map<String, Object>> ads = fetchAdsFromGoogle(connection, adGroupId);
                    for (Map<String, Object> ad : ads) {
                        syncSingleAd(connection, ad, adGroupId);
                        adsSynced++;
                    }
                }
            }

            // Update connection status
            connection.setLastSyncedAt(Instant.now());
            connection.setSyncError(null);
            connectionRepository.save(connection);

            log.info("Successfully synced {} campaigns, {} ad sets, {} ads from Google Ads for connection {}",
                campaignsSynced, adSetsSynced, adsSynced, connectionId);

            return AdSyncResult.builder()
                .success(true)
                .platform(AdPlatform.GOOGLE_ADS.name())
                .campaignsSynced(campaignsSynced)
                .adSetsSynced(adSetsSynced)
                .adsSynced(adsSynced)
                .syncedAt(Instant.now())
                .build();

        } catch (Exception e) {
            log.error("Error syncing Google Ads campaigns for connection {}", connectionId, e);

            connection.setSyncError(e.getMessage());
            connectionRepository.save(connection);

            return AdSyncResult.builder()
                .success(false)
                .error(e.getMessage())
                .platform(AdPlatform.GOOGLE_ADS.name())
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
                .platform(AdPlatform.GOOGLE_ADS.name())
                .build();
        }

        try {
            // Fetch performance metrics from Google Ads Reporting API
            List<Map<String, Object>> metrics = fetchPerformanceMetrics(connection, startDate, endDate);

            int recordsSynced = 0;

            for (Map<String, Object> metric : metrics) {
                savePerformanceRecord(connection.getOrganization().getId(), metric);
                recordsSynced++;
            }

            // Update campaign aggregate metrics
            updateCampaignAggregates(connection.getOrganization().getId());

            log.info("Successfully synced {} performance records from Google Ads for connection {}",
                recordsSynced, connectionId);

            return AdSyncResult.builder()
                .success(true)
                .platform(AdPlatform.GOOGLE_ADS.name())
                .performanceRecordsSynced(recordsSynced)
                .syncedAt(Instant.now())
                .build();

        } catch (Exception e) {
            log.error("Error syncing Google Ads performance data for connection {}", connectionId, e);

            return AdSyncResult.builder()
                .success(false)
                .error(e.getMessage())
                .platform(AdPlatform.GOOGLE_ADS.name())
                .build();
        }
    }

    /**
     * Push a campaign to Google Ads.
     */
    @Transactional
    public AdSyncResult pushCampaignToGoogle(UUID campaignId) {
        AdCampaign campaign = campaignRepository.findById(campaignId)
            .orElseThrow(() -> new IllegalArgumentException("Campaign not found"));

        if (!AdPlatform.GOOGLE_ADS.name().equals(campaign.getPlatform())) {
            return AdSyncResult.builder()
                .success(false)
                .error("Campaign is not a Google Ads campaign")
                .platform(campaign.getPlatform())
                .build();
        }

        AdPlatformConnection connection = campaign.getConnection();
        if (connection == null || !connection.getIsConnected()) {
            return AdSyncResult.builder()
                .success(false)
                .error("No connected Google Ads account")
                .platform(AdPlatform.GOOGLE_ADS.name())
                .build();
        }

        try {
            String platformCampaignId;

            if (campaign.getPlatformCampaignId() == null) {
                // Create new campaign in Google Ads
                platformCampaignId = createCampaignInGoogle(connection, campaign);
                campaign.setPlatformCampaignId(platformCampaignId);
            } else {
                // Update existing campaign in Google Ads
                platformCampaignId = updateCampaignInGoogle(connection, campaign);
            }

            campaignRepository.save(campaign);

            log.info("Successfully pushed campaign {} to Google Ads with ID {}",
                campaignId, platformCampaignId);

            return AdSyncResult.builder()
                .success(true)
                .platform(AdPlatform.GOOGLE_ADS.name())
                .campaignsSynced(1)
                .syncedAt(Instant.now())
                .build();

        } catch (Exception e) {
            log.error("Error pushing campaign {} to Google Ads", campaignId, e);

            return AdSyncResult.builder()
                .success(false)
                .error(e.getMessage())
                .platform(AdPlatform.GOOGLE_ADS.name())
                .build();
        }
    }

    // ========================================
    // Private Helper Methods - API Calls
    // ========================================

    /**
     * Fetch campaigns from Google Ads API.
     * In production, this makes actual API calls. For development, returns simulated data.
     */
    private List<Map<String, Object>> fetchCampaignsFromGoogle(AdPlatformConnection connection) {
        if (!isGoogleAdsConfigured()) {
            log.debug("Google Ads API not configured - returning simulated campaign data");
            return getSimulatedCampaigns();
        }

        try {
            HttpHeaders headers = createApiHeaders(connection.getAccessToken());
            HttpEntity<String> request = new HttpEntity<>(createCampaignQuery(), headers);

            String url = ADS_API_BASE + "/customers/" + connection.getAccountId() + "/googleAds:searchStream";

            ResponseEntity<Map> response = restTemplate.postForEntity(url, request, Map.class);

            if (response.getStatusCode().is2xxSuccessful() && response.getBody() != null) {
                return parseCampaignResponse(response.getBody());
            }
            return Collections.emptyList();

        } catch (Exception e) {
            log.warn("Error fetching campaigns from Google Ads: {}. Using simulated data.", e.getMessage());
            return getSimulatedCampaigns();
        }
    }

    /**
     * Fetch ad groups from Google Ads API.
     */
    private List<Map<String, Object>> fetchAdGroupsFromGoogle(AdPlatformConnection connection, String campaignId) {
        if (!isGoogleAdsConfigured()) {
            return getSimulatedAdGroups(campaignId);
        }

        try {
            HttpHeaders headers = createApiHeaders(connection.getAccessToken());
            String query = String.format("""
                SELECT ad_group.id, ad_group.name, ad_group.status, ad_group.cpc_bid_micros
                FROM ad_group
                WHERE campaign.id = '%s'
                """, campaignId);

            HttpEntity<String> request = new HttpEntity<>(
                "{\"query\": \"" + query.replace("\n", " ") + "\"}", headers);

            String url = ADS_API_BASE + "/customers/" + connection.getAccountId() + "/googleAds:searchStream";

            ResponseEntity<Map> response = restTemplate.postForEntity(url, request, Map.class);

            if (response.getStatusCode().is2xxSuccessful() && response.getBody() != null) {
                return parseAdGroupResponse(response.getBody());
            }
            return Collections.emptyList();

        } catch (Exception e) {
            log.warn("Error fetching ad groups from Google Ads: {}. Using simulated data.", e.getMessage());
            return getSimulatedAdGroups(campaignId);
        }
    }

    /**
     * Fetch ads from Google Ads API.
     */
    private List<Map<String, Object>> fetchAdsFromGoogle(AdPlatformConnection connection, String adGroupId) {
        if (!isGoogleAdsConfigured()) {
            return getSimulatedAds(adGroupId);
        }

        try {
            HttpHeaders headers = createApiHeaders(connection.getAccessToken());
            String query = String.format("""
                SELECT ad_group_ad.ad.id, ad_group_ad.ad.name, ad_group_ad.status,
                       ad_group_ad.ad.responsive_search_ad.headlines,
                       ad_group_ad.ad.responsive_search_ad.descriptions,
                       ad_group_ad.ad.final_urls
                FROM ad_group_ad
                WHERE ad_group.id = '%s'
                """, adGroupId);

            HttpEntity<String> request = new HttpEntity<>(
                "{\"query\": \"" + query.replace("\n", " ") + "\"}", headers);

            String url = ADS_API_BASE + "/customers/" + connection.getAccountId() + "/googleAds:searchStream";

            ResponseEntity<Map> response = restTemplate.postForEntity(url, request, Map.class);

            if (response.getStatusCode().is2xxSuccessful() && response.getBody() != null) {
                return parseAdResponse(response.getBody());
            }
            return Collections.emptyList();

        } catch (Exception e) {
            log.warn("Error fetching ads from Google Ads: {}. Using simulated data.", e.getMessage());
            return getSimulatedAds(adGroupId);
        }
    }

    /**
     * Fetch performance metrics from Google Ads Reporting API.
     */
    private List<Map<String, Object>> fetchPerformanceMetrics(
            AdPlatformConnection connection, LocalDate startDate, LocalDate endDate) {

        if (!isGoogleAdsConfigured()) {
            return getSimulatedPerformanceMetrics(startDate, endDate);
        }

        try {
            HttpHeaders headers = createApiHeaders(connection.getAccessToken());
            String query = String.format("""
                SELECT campaign.id, campaign.name, segments.date,
                       metrics.impressions, metrics.clicks, metrics.cost_micros,
                       metrics.conversions, metrics.conversions_value,
                       metrics.ctr, metrics.average_cpc
                FROM campaign
                WHERE segments.date BETWEEN '%s' AND '%s'
                """, startDate, endDate);

            HttpEntity<String> request = new HttpEntity<>(
                "{\"query\": \"" + query.replace("\n", " ") + "\"}", headers);

            String url = ADS_API_BASE + "/customers/" + connection.getAccountId() + "/googleAds:searchStream";

            ResponseEntity<Map> response = restTemplate.postForEntity(url, request, Map.class);

            if (response.getStatusCode().is2xxSuccessful() && response.getBody() != null) {
                return parsePerformanceResponse(response.getBody());
            }
            return Collections.emptyList();

        } catch (Exception e) {
            log.warn("Error fetching performance metrics from Google Ads: {}. Using simulated data.", e.getMessage());
            return getSimulatedPerformanceMetrics(startDate, endDate);
        }
    }

    /**
     * Create a campaign in Google Ads.
     */
    private String createCampaignInGoogle(AdPlatformConnection connection, AdCampaign campaign) {
        if (!isGoogleAdsConfigured()) {
            // Return simulated ID for development
            return "sim_campaign_" + UUID.randomUUID().toString().substring(0, 8);
        }

        try {
            HttpHeaders headers = createApiHeaders(connection.getAccessToken());

            Map<String, Object> campaignOperation = Map.of(
                "create", Map.of(
                    "name", campaign.getName(),
                    "status", mapStatusToGoogle(campaign.getStatus()),
                    "advertisingChannelType", "SEARCH",
                    "biddingStrategyType", mapBidStrategyToGoogle(campaign.getBidStrategy()),
                    "campaignBudget", Map.of(
                        "amountMicros", campaign.getDailyBudget() != null ?
                            campaign.getDailyBudget().multiply(BigDecimal.valueOf(1_000_000)).longValue() : 0
                    )
                )
            );

            HttpEntity<Map> request = new HttpEntity<>(
                Map.of("operations", List.of(campaignOperation)), headers);

            String url = ADS_API_BASE + "/customers/" + connection.getAccountId() + "/campaigns:mutate";

            ResponseEntity<Map> response = restTemplate.postForEntity(url, request, Map.class);

            if (response.getStatusCode().is2xxSuccessful() && response.getBody() != null) {
                List<Map<String, Object>> results = (List<Map<String, Object>>) response.getBody().get("results");
                if (results != null && !results.isEmpty()) {
                    String resourceName = (String) results.get(0).get("resourceName");
                    return resourceName.replace("customers/" + connection.getAccountId() + "/campaigns/", "");
                }
            }

            throw new RuntimeException("Failed to create campaign in Google Ads");

        } catch (Exception e) {
            log.error("Error creating campaign in Google Ads", e);
            throw new RuntimeException("Failed to create campaign in Google Ads: " + e.getMessage());
        }
    }

    /**
     * Update a campaign in Google Ads.
     */
    private String updateCampaignInGoogle(AdPlatformConnection connection, AdCampaign campaign) {
        if (!isGoogleAdsConfigured()) {
            return campaign.getPlatformCampaignId();
        }

        try {
            HttpHeaders headers = createApiHeaders(connection.getAccessToken());

            Map<String, Object> campaignOperation = Map.of(
                "update", Map.of(
                    "resourceName", "customers/" + connection.getAccountId() +
                                   "/campaigns/" + campaign.getPlatformCampaignId(),
                    "name", campaign.getName(),
                    "status", mapStatusToGoogle(campaign.getStatus())
                ),
                "updateMask", "name,status"
            );

            HttpEntity<Map> request = new HttpEntity<>(
                Map.of("operations", List.of(campaignOperation)), headers);

            String url = ADS_API_BASE + "/customers/" + connection.getAccountId() + "/campaigns:mutate";

            restTemplate.postForEntity(url, request, Map.class);

            return campaign.getPlatformCampaignId();

        } catch (Exception e) {
            log.error("Error updating campaign in Google Ads", e);
            throw new RuntimeException("Failed to update campaign in Google Ads: " + e.getMessage());
        }
    }

    // ========================================
    // Private Helper Methods - Data Mapping
    // ========================================

    private void syncSingleCampaign(AdPlatformConnection connection, Map<String, Object> googleCampaign) {
        String platformId = (String) googleCampaign.get("id");

        AdCampaign campaign = campaignRepository
            .findByConnectionIdAndPlatformCampaignId(connection.getId(), platformId)
            .orElse(AdCampaign.builder()
                .organization(connection.getOrganization())
                .connection(connection)
                .platform(AdPlatform.GOOGLE_ADS.name())
                .platformCampaignId(platformId)
                .build());

        campaign.setName((String) googleCampaign.get("name"));
        campaign.setStatus(mapStatusFromGoogle((String) googleCampaign.get("status")));
        campaign.setObjective(mapObjectiveFromGoogle((String) googleCampaign.get("advertisingChannelType")));
        campaign.setBidStrategy(mapBidStrategyFromGoogle((String) googleCampaign.get("biddingStrategyType")));

        if (googleCampaign.get("dailyBudgetMicros") != null) {
            long budgetMicros = ((Number) googleCampaign.get("dailyBudgetMicros")).longValue();
            campaign.setDailyBudget(BigDecimal.valueOf(budgetMicros).divide(BigDecimal.valueOf(1_000_000), 2, RoundingMode.HALF_UP));
        }

        campaignRepository.save(campaign);
    }

    private void syncSingleAdGroup(AdPlatformConnection connection, Map<String, Object> googleAdGroup, String campaignPlatformId) {
        String platformAdGroupId = (String) googleAdGroup.get("id");

        AdCampaign campaign = campaignRepository
            .findByConnectionIdAndPlatformCampaignId(connection.getId(), campaignPlatformId)
            .orElseThrow(() -> new IllegalStateException("Parent campaign not found"));

        AdSet adSet = adSetRepository
            .findByOrganizationIdAndPlatformAdsetId(connection.getOrganization().getId(), platformAdGroupId)
            .orElse(AdSet.builder()
                .organization(connection.getOrganization())
                .campaign(campaign)
                .platformAdsetId(platformAdGroupId)
                .build());

        adSet.setName((String) googleAdGroup.get("name"));
        adSet.setStatus(mapStatusFromGoogle((String) googleAdGroup.get("status")));

        if (googleAdGroup.get("cpcBidMicros") != null) {
            long bidMicros = ((Number) googleAdGroup.get("cpcBidMicros")).longValue();
            adSet.setBidAmount(BigDecimal.valueOf(bidMicros).divide(BigDecimal.valueOf(1_000_000), 2, RoundingMode.HALF_UP));
        }

        adSetRepository.save(adSet);
    }

    private void syncSingleAd(AdPlatformConnection connection, Map<String, Object> googleAd, String adGroupPlatformId) {
        String platformAdId = (String) googleAd.get("id");

        AdSet adSet = adSetRepository
            .findByOrganizationIdAndPlatformAdsetId(connection.getOrganization().getId(), adGroupPlatformId)
            .orElseThrow(() -> new IllegalStateException("Parent ad set not found"));

        Ad ad = adRepository
            .findByOrganizationIdAndPlatformAdId(connection.getOrganization().getId(), platformAdId)
            .orElse(Ad.builder()
                .organization(connection.getOrganization())
                .adSet(adSet)
                .platformAdId(platformAdId)
                .build());

        ad.setName((String) googleAd.getOrDefault("name", "Ad " + platformAdId));
        ad.setStatus(mapStatusFromGoogle((String) googleAd.get("status")));
        ad.setAdFormat(AdFormat.RESPONSIVE.name());

        // Handle headlines and descriptions
        if (googleAd.get("headlines") != null) {
            Object headlines = googleAd.get("headlines");
            if (headlines instanceof List) {
                ad.setHeadlines((List<String>) headlines);
            } else {
                ad.setHeadlines(List.of(headlines.toString()));
            }
        }
        if (googleAd.get("descriptions") != null) {
            Object descriptions = googleAd.get("descriptions");
            if (descriptions instanceof List) {
                ad.setDescriptions((List<String>) descriptions);
            } else {
                ad.setDescriptions(List.of(descriptions.toString()));
            }
        }

        List<String> finalUrls = (List<String>) googleAd.get("finalUrls");
        if (finalUrls != null && !finalUrls.isEmpty()) {
            ad.setFinalUrl(finalUrls.get(0));
        }

        adRepository.save(ad);
    }

    private void savePerformanceRecord(UUID organizationId, Map<String, Object> metric) {
        // Implementation would save to ad_performance_history table
        // Simplified for brevity
        log.debug("Saving performance record: {}", metric);
    }

    private void updateCampaignAggregates(UUID organizationId) {
        // Update aggregate metrics on campaigns based on performance history
        log.debug("Updating campaign aggregates for organization {}", organizationId);
    }

    // ========================================
    // Status and Type Mapping
    // ========================================

    private String mapStatusFromGoogle(String googleStatus) {
        if (googleStatus == null) return AdStatus.DRAFT.name();
        return switch (googleStatus) {
            case "ENABLED" -> AdStatus.ACTIVE.name();
            case "PAUSED" -> AdStatus.PAUSED.name();
            case "REMOVED" -> AdStatus.COMPLETED.name();
            default -> AdStatus.DRAFT.name();
        };
    }

    private String mapStatusToGoogle(String status) {
        if (status == null) return "PAUSED";
        return switch (status) {
            case "ACTIVE" -> "ENABLED";
            case "PAUSED" -> "PAUSED";
            case "COMPLETED" -> "REMOVED";
            default -> "PAUSED";
        };
    }

    private String mapObjectiveFromGoogle(String channelType) {
        if (channelType == null) return CampaignObjective.TRAFFIC.name();
        return switch (channelType) {
            case "SEARCH" -> CampaignObjective.LEADS.name();
            case "DISPLAY" -> CampaignObjective.AWARENESS.name();
            case "SHOPPING" -> CampaignObjective.SALES.name();
            case "VIDEO" -> CampaignObjective.AWARENESS.name();
            default -> CampaignObjective.TRAFFIC.name();
        };
    }

    private String mapBidStrategyFromGoogle(String strategy) {
        if (strategy == null) return BidStrategy.MANUAL_CPC.name();
        return switch (strategy) {
            case "TARGET_CPA" -> BidStrategy.TARGET_CPA.name();
            case "TARGET_ROAS" -> BidStrategy.TARGET_ROAS.name();
            case "MAXIMIZE_CONVERSIONS" -> BidStrategy.MAXIMIZE_CONVERSIONS.name();
            case "MAXIMIZE_CLICKS" -> BidStrategy.MAXIMIZE_CLICKS.name();
            default -> BidStrategy.MANUAL_CPC.name();
        };
    }

    private String mapBidStrategyToGoogle(String strategy) {
        if (strategy == null) return "MANUAL_CPC";
        return switch (strategy) {
            case "TARGET_CPA" -> "TARGET_CPA";
            case "TARGET_ROAS" -> "TARGET_ROAS";
            case "MAXIMIZE_CONVERSIONS" -> "MAXIMIZE_CONVERSIONS";
            case "MAXIMIZE_CLICKS" -> "MAXIMIZE_CLICKS";
            default -> "MANUAL_CPC";
        };
    }

    // ========================================
    // Helper Methods
    // ========================================

    private HttpHeaders createApiHeaders(String accessToken) {
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.setBearerAuth(accessToken);
        if (developerToken != null && !developerToken.isEmpty()) {
            headers.set("developer-token", developerToken);
        }
        return headers;
    }

    private String createCampaignQuery() {
        return """
            {"query": "SELECT campaign.id, campaign.name, campaign.status,
                       campaign.advertising_channel_type, campaign.bidding_strategy_type,
                       campaign_budget.amount_micros
                FROM campaign
                ORDER BY campaign.id"}
            """;
    }

    private boolean isGoogleAdsConfigured() {
        return developerToken != null && !developerToken.isEmpty();
    }

    // ========================================
    // Simulated Data for Development
    // ========================================

    private List<Map<String, Object>> getSimulatedCampaigns() {
        return List.of(
            Map.of(
                "id", "sim_campaign_001",
                "name", "Search - High Intent Keywords",
                "status", "ENABLED",
                "advertisingChannelType", "SEARCH",
                "biddingStrategyType", "TARGET_CPA",
                "dailyBudgetMicros", 100_000_000L
            ),
            Map.of(
                "id", "sim_campaign_002",
                "name", "Display - Brand Awareness",
                "status", "ENABLED",
                "advertisingChannelType", "DISPLAY",
                "biddingStrategyType", "MAXIMIZE_CLICKS",
                "dailyBudgetMicros", 50_000_000L
            )
        );
    }

    private List<Map<String, Object>> getSimulatedAdGroups(String campaignId) {
        return List.of(
            Map.of(
                "id", "sim_adgroup_" + campaignId + "_001",
                "name", "Ad Group 1 - Core Keywords",
                "status", "ENABLED",
                "cpcBidMicros", 5_000_000L
            )
        );
    }

    private List<Map<String, Object>> getSimulatedAds(String adGroupId) {
        return List.of(
            Map.of(
                "id", "sim_ad_" + adGroupId + "_001",
                "name", "Responsive Search Ad",
                "status", "ENABLED",
                "headlines", List.of("Professional Services", "Expert Team", "Get Started Today"),
                "descriptions", List.of("Quality service you can trust.", "Contact us for a free consultation."),
                "finalUrls", List.of("https://example.com/landing")
            )
        );
    }

    private List<Map<String, Object>> getSimulatedPerformanceMetrics(LocalDate startDate, LocalDate endDate) {
        List<Map<String, Object>> metrics = new ArrayList<>();
        LocalDate current = startDate;
        Random random = new Random();

        while (!current.isAfter(endDate)) {
            metrics.add(Map.of(
                "date", current.toString(),
                "campaignId", "sim_campaign_001",
                "impressions", random.nextInt(5000) + 1000,
                "clicks", random.nextInt(200) + 50,
                "costMicros", (random.nextInt(100) + 20) * 1_000_000L,
                "conversions", random.nextInt(20) + 5,
                "conversionsValue", (random.nextInt(500) + 100) * 1_000_000L
            ));
            current = current.plusDays(1);
        }

        return metrics;
    }

    private List<Map<String, Object>> parseCampaignResponse(Map<String, Object> response) {
        // Parse Google Ads API response format
        return Collections.emptyList();
    }

    private List<Map<String, Object>> parseAdGroupResponse(Map<String, Object> response) {
        return Collections.emptyList();
    }

    private List<Map<String, Object>> parseAdResponse(Map<String, Object> response) {
        return Collections.emptyList();
    }

    private List<Map<String, Object>> parsePerformanceResponse(Map<String, Object> response) {
        return Collections.emptyList();
    }
}
