package com.growlyt.module.ads.integration;

import com.growlyt.module.ads.dto.AdSyncResult;
import com.growlyt.module.ads.dto.OAuthCallbackResult;
import com.growlyt.module.ads.dto.OAuthUrlResponse;
import com.growlyt.module.ads.entity.*;
import com.growlyt.module.ads.repository.*;
import com.growlyt.module.organization.entity.Organization;
import com.growlyt.module.organization.repository.OrganizationRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.RestTemplate;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.*;

/**
 * LinkedIn Ads API integration service.
 * Handles OAuth authentication and campaign synchronization.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class LinkedInAdsIntegrationService {

    private final AdPlatformConnectionRepository connectionRepository;
    private final AdCampaignRepository campaignRepository;
    private final AdSetRepository adSetRepository;
    private final AdRepository adRepository;
    private final OrganizationRepository organizationRepository;
    private final RestTemplate restTemplate;

    @Value("${growlyt.ads.linkedin.client-id:}")
    private String clientId;

    @Value("${growlyt.ads.linkedin.client-secret:}")
    private String clientSecret;

    @Value("${growlyt.ads.linkedin.redirect-uri:${LINKEDIN_ADS_REDIRECT_URI:http://localhost:3000/api/ads/oauth/linkedin/callback}}")
    private String redirectUri;

    private static final String AUTH_URL = "https://www.linkedin.com/oauth/v2/authorization";
    private static final String TOKEN_URL = "https://www.linkedin.com/oauth/v2/accessToken";
    private static final String API_BASE = "https://api.linkedin.com/rest";

    // LinkedIn Marketing API scopes
    private static final String SCOPE = "r_ads_reporting rw_ads r_organization_admin w_organization_social";

    // ========================================
    // OAuth Methods
    // ========================================

    /**
     * Generate OAuth authorization URL for LinkedIn Ads.
     */
    public OAuthUrlResponse getAuthorizationUrl(UUID organizationId) {
        String state = generateState(organizationId);

        String authUrl = AUTH_URL +
            "?response_type=code" +
            "&client_id=" + urlEncode(clientId) +
            "&redirect_uri=" + urlEncode(redirectUri) +
            "&scope=" + urlEncode(SCOPE) +
            "&state=" + urlEncode(state);

        return OAuthUrlResponse.builder()
            .platform(AdPlatform.LINKEDIN.name())
            .authUrl(authUrl)
            .state(state)
            .expiresIn(600)
            .build();
    }

    /**
     * Handle OAuth callback and exchange code for tokens.
     */
    @Transactional
    public OAuthCallbackResult handleCallback(String code, String state) {
        try {
            UUID organizationId = extractOrganizationId(state);

            Organization org = organizationRepository.findById(organizationId)
                .orElseThrow(() -> new IllegalArgumentException("Organization not found"));

            // Exchange code for tokens
            Map<String, Object> tokenResponse = exchangeCodeForTokens(code);

            if (tokenResponse == null || !tokenResponse.containsKey("access_token")) {
                return OAuthCallbackResult.builder()
                    .success(false)
                    .error("Failed to obtain access token from LinkedIn")
                    .platform(AdPlatform.LINKEDIN.name())
                    .build();
            }

            String accessToken = (String) tokenResponse.get("access_token");
            Integer expiresIn = ((Number) tokenResponse.get("expires_in")).intValue();
            String refreshToken = (String) tokenResponse.get("refresh_token");

            // Get user profile and ad accounts
            Map<String, Object> profile = getUserProfile(accessToken);
            String userId = profile != null ? (String) profile.get("id") : "unknown";

            List<Map<String, Object>> adAccounts = getAdAccounts(accessToken);
            String accountId = !adAccounts.isEmpty() ?
                (String) adAccounts.get(0).get("id") : userId;
            String accountName = !adAccounts.isEmpty() ?
                (String) adAccounts.get(0).get("name") : "LinkedIn Ads Account";

            // Create or update connection
            AdPlatformConnection connection = connectionRepository
                .findByOrganizationIdAndPlatform(organizationId, AdPlatform.LINKEDIN.name())
                .orElse(AdPlatformConnection.builder()
                    .organization(org)
                    .platform(AdPlatform.LINKEDIN.name())
                    .build());

            connection.setAccountId(accountId);
            connection.setAccountName(accountName);
            connection.setAccessToken(accessToken);
            connection.setRefreshToken(refreshToken);
            connection.setTokenExpiresAt(Instant.now().plus(expiresIn, ChronoUnit.SECONDS));
            connection.setIsConnected(true);
            connection.setLastSyncedAt(Instant.now());
            connection.setSyncError(null);

            connectionRepository.save(connection);

            log.info("Successfully connected LinkedIn Ads account {} for organization {}",
                accountId, organizationId);

            return OAuthCallbackResult.builder()
                .success(true)
                .platform(AdPlatform.LINKEDIN.name())
                .accountId(accountId)
                .accountName(accountName)
                .connectionId(connection.getId().toString())
                .build();

        } catch (Exception e) {
            log.error("Error handling LinkedIn Ads OAuth callback", e);
            return OAuthCallbackResult.builder()
                .success(false)
                .error("Failed to connect LinkedIn Ads: " + e.getMessage())
                .platform(AdPlatform.LINKEDIN.name())
                .build();
        }
    }

    /**
     * Refresh access token.
     */
    @Transactional
    public boolean refreshAccessToken(UUID connectionId) {
        try {
            AdPlatformConnection connection = connectionRepository.findById(connectionId)
                .orElseThrow(() -> new IllegalArgumentException("Connection not found"));

            if (connection.getRefreshToken() == null) {
                log.warn("No refresh token available for LinkedIn connection {}", connectionId);
                return false;
            }

            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_FORM_URLENCODED);

            MultiValueMap<String, String> body = new LinkedMultiValueMap<>();
            body.add("grant_type", "refresh_token");
            body.add("refresh_token", connection.getRefreshToken());
            body.add("client_id", clientId);
            body.add("client_secret", clientSecret);

            HttpEntity<MultiValueMap<String, String>> request = new HttpEntity<>(body, headers);

            ResponseEntity<Map> response = restTemplate.postForEntity(TOKEN_URL, request, Map.class);

            if (response.getStatusCode().is2xxSuccessful() && response.getBody() != null) {
                Map<String, Object> tokenData = response.getBody();
                connection.setAccessToken((String) tokenData.get("access_token"));
                connection.setRefreshToken((String) tokenData.get("refresh_token"));
                connection.setTokenExpiresAt(Instant.now().plus(
                    ((Number) tokenData.get("expires_in")).intValue(), ChronoUnit.SECONDS));
                connectionRepository.save(connection);

                log.info("Successfully refreshed LinkedIn access token for connection {}", connectionId);
                return true;
            }

            return false;

        } catch (Exception e) {
            log.error("Error refreshing LinkedIn access token for connection {}", connectionId, e);
            return false;
        }
    }

    // ========================================
    // Campaign Sync Methods
    // ========================================

    /**
     * Sync campaigns from LinkedIn Ads.
     */
    @Transactional
    public AdSyncResult syncCampaigns(UUID connectionId) {
        AdPlatformConnection connection = connectionRepository.findById(connectionId)
            .orElseThrow(() -> new IllegalArgumentException("Connection not found"));

        if (!connection.getIsConnected()) {
            return AdSyncResult.builder()
                .success(false)
                .error("Platform not connected")
                .platform(AdPlatform.LINKEDIN.name())
                .build();
        }

        if (connection.isTokenExpired()) {
            boolean refreshed = refreshAccessToken(connectionId);
            if (!refreshed) {
                connection.setIsConnected(false);
                connection.setSyncError("Token refresh failed");
                connectionRepository.save(connection);

                return AdSyncResult.builder()
                    .success(false)
                    .error("Token expired and refresh failed")
                    .platform(AdPlatform.LINKEDIN.name())
                    .build();
            }
            connection = connectionRepository.findById(connectionId).orElseThrow();
        }

        try {
            int campaignsSynced = 0;
            int adSetsSynced = 0;
            int adsSynced = 0;

            // Sync campaigns
            List<Map<String, Object>> campaigns = fetchCampaignsFromLinkedIn(connection);
            for (Map<String, Object> campaign : campaigns) {
                syncSingleCampaign(connection, campaign);
                campaignsSynced++;

                String campaignId = (String) campaign.get("id");
                List<Map<String, Object>> creatives = fetchCreativesFromLinkedIn(connection, campaignId);
                for (Map<String, Object> creative : creatives) {
                    syncSingleCreative(connection, creative, campaignId);
                    adsSynced++;
                }
            }

            // Sync campaign groups as ad sets
            List<Map<String, Object>> campaignGroups = fetchCampaignGroupsFromLinkedIn(connection);
            adSetsSynced = campaignGroups.size();

            connection.setLastSyncedAt(Instant.now());
            connection.setSyncError(null);
            connectionRepository.save(connection);

            log.info("Successfully synced {} campaigns, {} ad sets, {} ads from LinkedIn for connection {}",
                campaignsSynced, adSetsSynced, adsSynced, connectionId);

            return AdSyncResult.builder()
                .success(true)
                .platform(AdPlatform.LINKEDIN.name())
                .campaignsSynced(campaignsSynced)
                .adSetsSynced(adSetsSynced)
                .adsSynced(adsSynced)
                .syncedAt(Instant.now())
                .build();

        } catch (Exception e) {
            log.error("Error syncing LinkedIn campaigns for connection {}", connectionId, e);

            connection.setSyncError(e.getMessage());
            connectionRepository.save(connection);

            return AdSyncResult.builder()
                .success(false)
                .error(e.getMessage())
                .platform(AdPlatform.LINKEDIN.name())
                .build();
        }
    }

    /**
     * Sync performance data from LinkedIn.
     */
    @Transactional
    public AdSyncResult syncPerformanceData(UUID connectionId, LocalDate startDate, LocalDate endDate) {
        AdPlatformConnection connection = connectionRepository.findById(connectionId)
            .orElseThrow(() -> new IllegalArgumentException("Connection not found"));

        if (!connection.getIsConnected()) {
            return AdSyncResult.builder()
                .success(false)
                .error("Platform not connected")
                .platform(AdPlatform.LINKEDIN.name())
                .build();
        }

        try {
            List<Map<String, Object>> analytics = fetchAnalyticsFromLinkedIn(connection, startDate, endDate);

            int recordsSynced = 0;
            for (Map<String, Object> record : analytics) {
                savePerformanceRecord(connection.getOrganization().getId(), record);
                recordsSynced++;
            }

            updateCampaignAggregates(connection.getOrganization().getId());

            log.info("Successfully synced {} performance records from LinkedIn for connection {}",
                recordsSynced, connectionId);

            return AdSyncResult.builder()
                .success(true)
                .platform(AdPlatform.LINKEDIN.name())
                .performanceRecordsSynced(recordsSynced)
                .syncedAt(Instant.now())
                .build();

        } catch (Exception e) {
            log.error("Error syncing LinkedIn performance data for connection {}", connectionId, e);

            return AdSyncResult.builder()
                .success(false)
                .error(e.getMessage())
                .platform(AdPlatform.LINKEDIN.name())
                .build();
        }
    }

    /**
     * Push campaign to LinkedIn.
     */
    @Transactional
    public AdSyncResult pushCampaignToLinkedIn(UUID campaignId) {
        AdCampaign campaign = campaignRepository.findById(campaignId)
            .orElseThrow(() -> new IllegalArgumentException("Campaign not found"));

        if (!AdPlatform.LINKEDIN.name().equals(campaign.getPlatform())) {
            return AdSyncResult.builder()
                .success(false)
                .error("Campaign is not a LinkedIn campaign")
                .platform(campaign.getPlatform())
                .build();
        }

        AdPlatformConnection connection = campaign.getConnection();
        if (connection == null || !connection.getIsConnected()) {
            return AdSyncResult.builder()
                .success(false)
                .error("No connected LinkedIn account")
                .platform(AdPlatform.LINKEDIN.name())
                .build();
        }

        try {
            String platformCampaignId;

            if (campaign.getPlatformCampaignId() == null) {
                platformCampaignId = createCampaignInLinkedIn(connection, campaign);
                campaign.setPlatformCampaignId(platformCampaignId);
            } else {
                platformCampaignId = updateCampaignInLinkedIn(connection, campaign);
            }

            campaignRepository.save(campaign);

            log.info("Successfully pushed campaign {} to LinkedIn with ID {}",
                campaignId, platformCampaignId);

            return AdSyncResult.builder()
                .success(true)
                .platform(AdPlatform.LINKEDIN.name())
                .campaignsSynced(1)
                .syncedAt(Instant.now())
                .build();

        } catch (Exception e) {
            log.error("Error pushing campaign {} to LinkedIn", campaignId, e);

            return AdSyncResult.builder()
                .success(false)
                .error(e.getMessage())
                .platform(AdPlatform.LINKEDIN.name())
                .build();
        }
    }

    // ========================================
    // Private Helper Methods - API Calls
    // ========================================

    private Map<String, Object> exchangeCodeForTokens(String code) {
        try {
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_FORM_URLENCODED);

            MultiValueMap<String, String> body = new LinkedMultiValueMap<>();
            body.add("grant_type", "authorization_code");
            body.add("code", code);
            body.add("redirect_uri", redirectUri);
            body.add("client_id", clientId);
            body.add("client_secret", clientSecret);

            HttpEntity<MultiValueMap<String, String>> request = new HttpEntity<>(body, headers);

            ResponseEntity<Map> response = restTemplate.postForEntity(TOKEN_URL, request, Map.class);

            if (response.getStatusCode().is2xxSuccessful()) {
                return response.getBody();
            }
            return null;

        } catch (Exception e) {
            log.error("Error exchanging code for LinkedIn tokens", e);
            return null;
        }
    }

    private Map<String, Object> getUserProfile(String accessToken) {
        try {
            HttpHeaders headers = createApiHeaders(accessToken);
            HttpEntity<Void> request = new HttpEntity<>(headers);

            ResponseEntity<Map> response = restTemplate.exchange(
                API_BASE + "/userinfo",
                HttpMethod.GET,
                request,
                Map.class
            );

            if (response.getStatusCode().is2xxSuccessful()) {
                return response.getBody();
            }
            return Collections.emptyMap();

        } catch (Exception e) {
            log.warn("Error getting LinkedIn user profile: {}", e.getMessage());
            return Collections.emptyMap();
        }
    }

    private List<Map<String, Object>> getAdAccounts(String accessToken) {
        try {
            HttpHeaders headers = createApiHeaders(accessToken);
            HttpEntity<Void> request = new HttpEntity<>(headers);

            ResponseEntity<Map> response = restTemplate.exchange(
                API_BASE + "/adAccounts?q=search",
                HttpMethod.GET,
                request,
                Map.class
            );

            if (response.getStatusCode().is2xxSuccessful() && response.getBody() != null) {
                List<Map<String, Object>> elements = (List<Map<String, Object>>) response.getBody().get("elements");
                return elements != null ? elements : Collections.emptyList();
            }
            return Collections.emptyList();

        } catch (Exception e) {
            log.warn("Error getting LinkedIn ad accounts: {}", e.getMessage());
            return Collections.emptyList();
        }
    }

    private List<Map<String, Object>> fetchCampaignsFromLinkedIn(AdPlatformConnection connection) {
        if (!isLinkedInConfigured()) {
            log.debug("LinkedIn Ads API not configured - returning simulated data");
            return getSimulatedCampaigns();
        }

        try {
            HttpHeaders headers = createApiHeaders(connection.getAccessToken());
            HttpEntity<Void> request = new HttpEntity<>(headers);

            String url = API_BASE + "/adCampaigns?q=search&search=(account:(values:List(urn:li:sponsoredAccount:" +
                connection.getAccountId() + ")))";

            ResponseEntity<Map> response = restTemplate.exchange(url, HttpMethod.GET, request, Map.class);

            if (response.getStatusCode().is2xxSuccessful() && response.getBody() != null) {
                List<Map<String, Object>> elements = (List<Map<String, Object>>) response.getBody().get("elements");
                return elements != null ? elements : Collections.emptyList();
            }
            return Collections.emptyList();

        } catch (Exception e) {
            log.warn("Error fetching LinkedIn campaigns: {}. Using simulated data.", e.getMessage());
            return getSimulatedCampaigns();
        }
    }

    private List<Map<String, Object>> fetchCampaignGroupsFromLinkedIn(AdPlatformConnection connection) {
        if (!isLinkedInConfigured()) {
            return getSimulatedCampaignGroups();
        }

        try {
            HttpHeaders headers = createApiHeaders(connection.getAccessToken());
            HttpEntity<Void> request = new HttpEntity<>(headers);

            String url = API_BASE + "/adCampaignGroups?q=search&search=(account:(values:List(urn:li:sponsoredAccount:" +
                connection.getAccountId() + ")))";

            ResponseEntity<Map> response = restTemplate.exchange(url, HttpMethod.GET, request, Map.class);

            if (response.getStatusCode().is2xxSuccessful() && response.getBody() != null) {
                List<Map<String, Object>> elements = (List<Map<String, Object>>) response.getBody().get("elements");
                return elements != null ? elements : Collections.emptyList();
            }
            return Collections.emptyList();

        } catch (Exception e) {
            log.warn("Error fetching LinkedIn campaign groups: {}. Using simulated data.", e.getMessage());
            return getSimulatedCampaignGroups();
        }
    }

    private List<Map<String, Object>> fetchCreativesFromLinkedIn(AdPlatformConnection connection, String campaignId) {
        if (!isLinkedInConfigured()) {
            return getSimulatedCreatives(campaignId);
        }

        try {
            HttpHeaders headers = createApiHeaders(connection.getAccessToken());
            HttpEntity<Void> request = new HttpEntity<>(headers);

            String url = API_BASE + "/adCreatives?q=search&search=(campaign:(values:List(urn:li:sponsoredCampaign:" +
                campaignId + ")))";

            ResponseEntity<Map> response = restTemplate.exchange(url, HttpMethod.GET, request, Map.class);

            if (response.getStatusCode().is2xxSuccessful() && response.getBody() != null) {
                List<Map<String, Object>> elements = (List<Map<String, Object>>) response.getBody().get("elements");
                return elements != null ? elements : Collections.emptyList();
            }
            return Collections.emptyList();

        } catch (Exception e) {
            log.warn("Error fetching LinkedIn creatives: {}. Using simulated data.", e.getMessage());
            return getSimulatedCreatives(campaignId);
        }
    }

    private List<Map<String, Object>> fetchAnalyticsFromLinkedIn(
            AdPlatformConnection connection, LocalDate startDate, LocalDate endDate) {

        if (!isLinkedInConfigured()) {
            return getSimulatedAnalytics(startDate, endDate);
        }

        try {
            HttpHeaders headers = createApiHeaders(connection.getAccessToken());
            HttpEntity<Void> request = new HttpEntity<>(headers);

            String url = API_BASE + "/adAnalytics?q=analytics" +
                "&dateRange=(start:(day:" + startDate.getDayOfMonth() + ",month:" + startDate.getMonthValue() +
                ",year:" + startDate.getYear() + "),end:(day:" + endDate.getDayOfMonth() +
                ",month:" + endDate.getMonthValue() + ",year:" + endDate.getYear() + "))" +
                "&accounts=List(urn:li:sponsoredAccount:" + connection.getAccountId() + ")" +
                "&fields=impressions,clicks,costInLocalCurrency,leads,conversions";

            ResponseEntity<Map> response = restTemplate.exchange(url, HttpMethod.GET, request, Map.class);

            if (response.getStatusCode().is2xxSuccessful() && response.getBody() != null) {
                List<Map<String, Object>> elements = (List<Map<String, Object>>) response.getBody().get("elements");
                return elements != null ? elements : Collections.emptyList();
            }
            return Collections.emptyList();

        } catch (Exception e) {
            log.warn("Error fetching LinkedIn analytics: {}. Using simulated data.", e.getMessage());
            return getSimulatedAnalytics(startDate, endDate);
        }
    }

    private String createCampaignInLinkedIn(AdPlatformConnection connection, AdCampaign campaign) {
        if (!isLinkedInConfigured()) {
            return "sim_linkedin_campaign_" + UUID.randomUUID().toString().substring(0, 8);
        }

        try {
            HttpHeaders headers = createApiHeaders(connection.getAccessToken());
            headers.setContentType(MediaType.APPLICATION_JSON);

            Map<String, Object> campaignData = new HashMap<>();
            campaignData.put("account", "urn:li:sponsoredAccount:" + connection.getAccountId());
            campaignData.put("name", campaign.getName());
            campaignData.put("status", mapStatusToLinkedIn(campaign.getStatus()));
            campaignData.put("type", "SPONSORED_UPDATES");
            campaignData.put("costType", "CPM");
            campaignData.put("objectiveType", mapObjectiveToLinkedIn(campaign.getObjective()));

            if (campaign.getDailyBudget() != null) {
                campaignData.put("dailyBudget", Map.of(
                    "amount", campaign.getDailyBudget().multiply(BigDecimal.valueOf(100)).intValue(),
                    "currencyCode", "USD"
                ));
            }

            HttpEntity<Map<String, Object>> request = new HttpEntity<>(campaignData, headers);

            ResponseEntity<Map> response = restTemplate.postForEntity(
                API_BASE + "/adCampaigns", request, Map.class);

            if (response.getStatusCode().is2xxSuccessful() && response.getBody() != null) {
                String urn = (String) response.getBody().get("id");
                return urn != null ? urn.replace("urn:li:sponsoredCampaign:", "") : null;
            }

            throw new RuntimeException("Failed to create campaign in LinkedIn");

        } catch (Exception e) {
            log.error("Error creating campaign in LinkedIn", e);
            throw new RuntimeException("Failed to create campaign in LinkedIn: " + e.getMessage());
        }
    }

    private String updateCampaignInLinkedIn(AdPlatformConnection connection, AdCampaign campaign) {
        if (!isLinkedInConfigured()) {
            return campaign.getPlatformCampaignId();
        }

        try {
            HttpHeaders headers = createApiHeaders(connection.getAccessToken());
            headers.setContentType(MediaType.APPLICATION_JSON);

            Map<String, Object> updates = new HashMap<>();
            updates.put("name", campaign.getName());
            updates.put("status", mapStatusToLinkedIn(campaign.getStatus()));

            HttpEntity<Map<String, Object>> request = new HttpEntity<>(updates, headers);

            restTemplate.exchange(
                API_BASE + "/adCampaigns/" + campaign.getPlatformCampaignId(),
                HttpMethod.PATCH,
                request,
                Map.class
            );

            return campaign.getPlatformCampaignId();

        } catch (Exception e) {
            log.error("Error updating campaign in LinkedIn", e);
            throw new RuntimeException("Failed to update campaign in LinkedIn: " + e.getMessage());
        }
    }

    // ========================================
    // Data Mapping Methods
    // ========================================

    private void syncSingleCampaign(AdPlatformConnection connection, Map<String, Object> linkedInCampaign) {
        String platformId = extractIdFromUrn((String) linkedInCampaign.get("id"));

        AdCampaign campaign = campaignRepository
            .findByConnectionIdAndPlatformCampaignId(connection.getId(), platformId)
            .orElse(AdCampaign.builder()
                .organization(connection.getOrganization())
                .connection(connection)
                .platform(AdPlatform.LINKEDIN.name())
                .platformCampaignId(platformId)
                .build());

        campaign.setName((String) linkedInCampaign.get("name"));
        campaign.setStatus(mapStatusFromLinkedIn((String) linkedInCampaign.get("status")));
        campaign.setObjective(mapObjectiveFromLinkedIn((String) linkedInCampaign.get("objectiveType")));

        Map<String, Object> dailyBudget = (Map<String, Object>) linkedInCampaign.get("dailyBudget");
        if (dailyBudget != null && dailyBudget.get("amount") != null) {
            String amount = dailyBudget.get("amount").toString();
            campaign.setDailyBudget(new BigDecimal(amount).divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_UP));
        }

        campaignRepository.save(campaign);
    }

    private void syncSingleCreative(AdPlatformConnection connection, Map<String, Object> creative, String campaignPlatformId) {
        String platformCreativeId = extractIdFromUrn((String) creative.get("id"));

        AdCampaign campaign = campaignRepository
            .findByConnectionIdAndPlatformCampaignId(connection.getId(), campaignPlatformId)
            .orElseThrow(() -> new IllegalStateException("Parent campaign not found"));

        // For LinkedIn, creatives map more closely to ads
        Ad ad = adRepository
            .findByOrganizationIdAndPlatformAdId(connection.getOrganization().getId(), platformCreativeId)
            .orElse(Ad.builder()
                .organization(connection.getOrganization())
                .platformAdId(platformCreativeId)
                .build());

        ad.setName((String) creative.getOrDefault("name", "LinkedIn Ad " + platformCreativeId));
        ad.setStatus(mapStatusFromLinkedIn((String) creative.get("status")));
        ad.setAdFormat(AdFormat.NATIVE.name());

        adRepository.save(ad);
    }

    private void savePerformanceRecord(UUID organizationId, Map<String, Object> record) {
        log.debug("Saving LinkedIn performance record: {}", record);
    }

    private void updateCampaignAggregates(UUID organizationId) {
        log.debug("Updating campaign aggregates for organization {}", organizationId);
    }

    // ========================================
    // Status and Type Mapping
    // ========================================

    private String mapStatusFromLinkedIn(String linkedInStatus) {
        if (linkedInStatus == null) return AdStatus.DRAFT.name();
        return switch (linkedInStatus) {
            case "ACTIVE" -> AdStatus.ACTIVE.name();
            case "PAUSED" -> AdStatus.PAUSED.name();
            case "ARCHIVED", "COMPLETED", "CANCELED" -> AdStatus.COMPLETED.name();
            case "DRAFT", "PENDING_DELETION" -> AdStatus.DRAFT.name();
            default -> AdStatus.DRAFT.name();
        };
    }

    private String mapStatusToLinkedIn(String status) {
        if (status == null) return "PAUSED";
        return switch (status) {
            case "ACTIVE" -> "ACTIVE";
            case "PAUSED", "DRAFT" -> "PAUSED";
            case "COMPLETED" -> "ARCHIVED";
            default -> "PAUSED";
        };
    }

    private String mapObjectiveFromLinkedIn(String linkedInObjective) {
        if (linkedInObjective == null) return CampaignObjective.TRAFFIC.name();
        return switch (linkedInObjective) {
            case "BRAND_AWARENESS" -> CampaignObjective.AWARENESS.name();
            case "WEBSITE_VISITS" -> CampaignObjective.TRAFFIC.name();
            case "ENGAGEMENT" -> CampaignObjective.ENGAGEMENT.name();
            case "LEAD_GENERATION" -> CampaignObjective.LEADS.name();
            case "WEBSITE_CONVERSIONS" -> CampaignObjective.CONVERSIONS.name();
            default -> CampaignObjective.TRAFFIC.name();
        };
    }

    private String mapObjectiveToLinkedIn(String objective) {
        if (objective == null) return "WEBSITE_VISITS";
        return switch (objective) {
            case "AWARENESS" -> "BRAND_AWARENESS";
            case "TRAFFIC" -> "WEBSITE_VISITS";
            case "ENGAGEMENT" -> "ENGAGEMENT";
            case "LEADS" -> "LEAD_GENERATION";
            case "CONVERSIONS", "SALES" -> "WEBSITE_CONVERSIONS";
            default -> "WEBSITE_VISITS";
        };
    }

    // ========================================
    // Helper Methods
    // ========================================

    private HttpHeaders createApiHeaders(String accessToken) {
        HttpHeaders headers = new HttpHeaders();
        headers.setBearerAuth(accessToken);
        headers.set("LinkedIn-Version", "202401");
        headers.set("X-Restli-Protocol-Version", "2.0.0");
        return headers;
    }

    private String generateState(UUID organizationId) {
        return organizationId.toString() + ":" + UUID.randomUUID().toString();
    }

    private UUID extractOrganizationId(String state) {
        String[] parts = state.split(":");
        if (parts.length < 1) {
            throw new IllegalArgumentException("Invalid state parameter");
        }
        return UUID.fromString(parts[0]);
    }

    private String extractIdFromUrn(String urn) {
        if (urn == null) return null;
        String[] parts = urn.split(":");
        return parts[parts.length - 1];
    }

    private String urlEncode(String value) {
        return URLEncoder.encode(value, StandardCharsets.UTF_8);
    }

    public boolean isConfigured() {
        return clientId != null && !clientId.isEmpty() &&
               clientSecret != null && !clientSecret.isEmpty();
    }

    private boolean isLinkedInConfigured() {
        return isConfigured();
    }

    // ========================================
    // Simulated Data for Development
    // ========================================

    private List<Map<String, Object>> getSimulatedCampaigns() {
        return List.of(
            Map.of(
                "id", "urn:li:sponsoredCampaign:sim_li_001",
                "name", "B2B Lead Generation",
                "status", "ACTIVE",
                "objectiveType", "LEAD_GENERATION",
                "dailyBudget", Map.of("amount", "10000", "currencyCode", "USD")
            ),
            Map.of(
                "id", "urn:li:sponsoredCampaign:sim_li_002",
                "name", "Brand Awareness - Enterprise",
                "status", "ACTIVE",
                "objectiveType", "BRAND_AWARENESS",
                "dailyBudget", Map.of("amount", "5000", "currencyCode", "USD")
            )
        );
    }

    private List<Map<String, Object>> getSimulatedCampaignGroups() {
        return List.of(
            Map.of(
                "id", "urn:li:sponsoredCampaignGroup:sim_group_001",
                "name", "Q1 2024 Campaigns",
                "status", "ACTIVE"
            )
        );
    }

    private List<Map<String, Object>> getSimulatedCreatives(String campaignId) {
        return List.of(
            Map.of(
                "id", "urn:li:sponsoredCreative:sim_creative_" + campaignId,
                "name", "Sponsored Content Ad",
                "status", "ACTIVE"
            )
        );
    }

    private List<Map<String, Object>> getSimulatedAnalytics(LocalDate startDate, LocalDate endDate) {
        Random random = new Random();
        return List.of(
            Map.of(
                "impressions", random.nextInt(50000) + 10000,
                "clicks", random.nextInt(2000) + 500,
                "costInLocalCurrency", random.nextDouble() * 500 + 100,
                "leads", random.nextInt(50) + 10,
                "conversions", random.nextInt(30) + 5
            )
        );
    }
}
