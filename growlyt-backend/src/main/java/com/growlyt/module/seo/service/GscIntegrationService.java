package com.growlyt.module.seo.service;

import com.growlyt.module.organization.entity.Organization;
import com.growlyt.module.organization.repository.OrganizationRepository;
import com.growlyt.module.seo.dto.*;
import com.growlyt.module.seo.entity.*;
import com.growlyt.module.seo.mapper.GscConnectionMapper;
import com.growlyt.module.seo.repository.*;
import com.growlyt.module.user.entity.User;
import com.growlyt.module.user.repository.UserRepository;
import com.growlyt.module.website.entity.Website;
import com.growlyt.module.website.repository.WebsiteRepository;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Instant;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.*;
import java.util.stream.Collectors;

/**
 * Service for Google Search Console integration.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class GscIntegrationService {

    private final GscConnectionRepository connectionRepository;
    private final GscPerformanceDataRepository performanceDataRepository;
    private final IntegrationOAuthStateRepository oauthStateRepository;
    private final WebsiteRepository websiteRepository;
    private final OrganizationRepository organizationRepository;
    private final UserRepository userRepository;
    private final GscConnectionMapper connectionMapper;

    @Value("${google.oauth.client-id:}")
    private String googleClientId;

    @Value("${google.oauth.client-secret:}")
    private String googleClientSecret;

    private static final String GSC_SCOPES = "https://www.googleapis.com/auth/webmasters.readonly";
    private static final String GOOGLE_AUTH_URL = "https://accounts.google.com/o/oauth2/v2/auth";

    /**
     * Generate OAuth URL for GSC connection.
     */
    @Transactional
    public Map<String, String> generateOAuthUrl(UUID organizationId, UUID userId, GscOAuthRequest request) {
        Organization organization = organizationRepository.findById(organizationId)
                .orElseThrow(() -> new EntityNotFoundException("Organization not found: " + organizationId));

        Website website = websiteRepository.findById(request.getWebsiteId())
                .orElseThrow(() -> new EntityNotFoundException("Website not found: " + request.getWebsiteId()));

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new EntityNotFoundException("User not found: " + userId));

        // Generate state token
        String stateToken = UUID.randomUUID().toString();

        // Save OAuth state
        IntegrationOAuthState state = IntegrationOAuthState.builder()
                .organization(organization)
                .website(website)
                .user(user)
                .stateToken(stateToken)
                .provider("GSC")
                .redirectUri(request.getRedirectUri())
                .expiresAt(Instant.now().plus(15, ChronoUnit.MINUTES))
                .build();

        oauthStateRepository.save(state);

        // Build OAuth URL
        String authUrl = GOOGLE_AUTH_URL +
                "?client_id=" + googleClientId +
                "&redirect_uri=" + request.getRedirectUri() +
                "&response_type=code" +
                "&scope=" + GSC_SCOPES +
                "&state=" + stateToken +
                "&access_type=offline" +
                "&prompt=consent";

        Map<String, String> result = new HashMap<>();
        result.put("authUrl", authUrl);
        result.put("state", stateToken);
        return result;
    }

    /**
     * Handle OAuth callback.
     */
    @Transactional
    public GscConnectionResponse handleOAuthCallback(GscOAuthCallbackRequest request) {
        // Validate state
        IntegrationOAuthState state = oauthStateRepository
                .findValidState(request.getState(), Instant.now())
                .orElseThrow(() -> new IllegalStateException("Invalid or expired OAuth state"));

        state.markUsed();
        oauthStateRepository.save(state);

        // In a real implementation, we would:
        // 1. Exchange the code for tokens using Google OAuth API
        // 2. Get user info from Google
        // 3. Get list of GSC properties

        // For now, simulate successful connection
        String accessToken = "simulated_access_token_" + UUID.randomUUID();
        String refreshToken = "simulated_refresh_token_" + UUID.randomUUID();
        Instant expiresAt = Instant.now().plus(1, ChronoUnit.HOURS);

        // Create or update connection
        GscConnection connection = connectionRepository.findByWebsiteId(state.getWebsite().getId())
                .orElse(GscConnection.builder()
                        .organization(state.getOrganization())
                        .website(state.getWebsite())
                        .propertyUrl(buildPropertyUrl(state.getWebsite()))
                        .propertyType("URL_PREFIX")
                        .scopes(List.of(GSC_SCOPES))
                        .build());

        connection.connect(accessToken, refreshToken, expiresAt,
                "user@example.com", "google_user_id_123");

        connection = connectionRepository.save(connection);

        return connectionMapper.toResponse(connection);
    }

    /**
     * Select a GSC property after OAuth.
     */
    @Transactional
    public GscConnectionResponse selectProperty(UUID websiteId, SelectGscPropertyRequest request) {
        GscConnection connection = connectionRepository.findByWebsiteId(websiteId)
                .orElseThrow(() -> new EntityNotFoundException("GSC connection not found for website: " + websiteId));

        connection.setPropertyUrl(request.getPropertyUrl());
        connection.setPropertyType(request.getPropertyType());
        connection = connectionRepository.save(connection);

        return connectionMapper.toResponse(connection);
    }

    /**
     * Get GSC connection status.
     */
    @Transactional(readOnly = true)
    public GscConnectionResponse getConnection(UUID websiteId) {
        return connectionRepository.findByWebsiteId(websiteId)
                .map(connectionMapper::toResponse)
                .orElse(null);
    }

    /**
     * Get all GSC connections for organization.
     */
    @Transactional(readOnly = true)
    public List<GscConnectionResponse> getConnections(UUID organizationId) {
        List<GscConnection> connections = connectionRepository.findByOrganizationId(organizationId);
        return connectionMapper.toResponseList(connections);
    }

    /**
     * Disconnect GSC.
     */
    @Transactional
    public void disconnect(UUID websiteId) {
        GscConnection connection = connectionRepository.findByWebsiteId(websiteId)
                .orElseThrow(() -> new EntityNotFoundException("GSC connection not found for website: " + websiteId));

        connection.disconnect();
        connectionRepository.save(connection);
    }

    /**
     * Sync performance data from GSC.
     */
    @Transactional
    public void syncPerformanceData(UUID websiteId) {
        GscConnection connection = connectionRepository.findByWebsiteId(websiteId)
                .orElseThrow(() -> new EntityNotFoundException("GSC connection not found for website: " + websiteId));

        if (!connection.getIsConnected()) {
            throw new IllegalStateException("GSC is not connected for this website");
        }

        try {
            // In a real implementation, we would call GSC API here
            // For now, generate sample data
            generateSamplePerformanceData(connection);
            connection.recordSyncSuccess();
        } catch (Exception e) {
            connection.recordSyncError(e.getMessage());
            throw e;
        } finally {
            connectionRepository.save(connection);
        }
    }

    /**
     * Get performance overview.
     */
    @Transactional(readOnly = true)
    public GscPerformanceResponse getPerformance(UUID websiteId, LocalDate startDate, LocalDate endDate) {
        // Get aggregated metrics
        List<Object[]> aggregated = performanceDataRepository.getAggregatedMetrics(websiteId, startDate, endDate);
        Long totalClicks = 0L;
        Long totalImpressions = 0L;
        BigDecimal avgCtr = BigDecimal.ZERO;
        BigDecimal avgPosition = BigDecimal.ZERO;

        if (!aggregated.isEmpty() && aggregated.get(0)[0] != null) {
            Object[] row = aggregated.get(0);
            totalClicks = ((Number) row[0]).longValue();
            totalImpressions = ((Number) row[1]).longValue();
            avgCtr = row[2] != null ? new BigDecimal(row[2].toString()) : BigDecimal.ZERO;
            avgPosition = row[3] != null ? new BigDecimal(row[3].toString()) : BigDecimal.ZERO;
        }

        // Get daily trend
        List<Object[]> dailyData = performanceDataRepository.getDailyTrend(websiteId, startDate, endDate);
        List<GscPerformanceResponse.DailyMetrics> dailyTrend = dailyData.stream()
                .map(row -> GscPerformanceResponse.DailyMetrics.builder()
                        .date((LocalDate) row[0])
                        .clicks(((Number) row[1]).longValue())
                        .impressions(((Number) row[2]).longValue())
                        .position(row[3] != null ? new BigDecimal(row[3].toString()) : null)
                        .build())
                .collect(Collectors.toList());

        // Get top queries
        Page<GscPerformanceData> topQueriesData = performanceDataRepository.findTopQueries(
                websiteId, startDate, endDate, PageRequest.of(0, 10));
        List<GscPerformanceResponse.QueryMetrics> topQueries = topQueriesData.stream()
                .map(d -> GscPerformanceResponse.QueryMetrics.builder()
                        .query(d.getQuery())
                        .clicks(d.getClicks().longValue())
                        .impressions(d.getImpressions().longValue())
                        .ctr(d.getCtr())
                        .position(d.getPosition())
                        .build())
                .collect(Collectors.toList());

        // Get top pages
        Page<GscPerformanceData> topPagesData = performanceDataRepository.findTopPages(
                websiteId, startDate, endDate, PageRequest.of(0, 10));
        List<GscPerformanceResponse.PageMetrics> topPages = topPagesData.stream()
                .map(d -> GscPerformanceResponse.PageMetrics.builder()
                        .page(d.getPage())
                        .clicks(d.getClicks().longValue())
                        .impressions(d.getImpressions().longValue())
                        .ctr(d.getCtr())
                        .position(d.getPosition())
                        .build())
                .collect(Collectors.toList());

        // Get by country
        List<Object[]> countryData = performanceDataRepository.getPerformanceByCountry(
                websiteId, startDate, endDate, PageRequest.of(0, 10));
        List<GscPerformanceResponse.CountryMetrics> byCountry = countryData.stream()
                .map(row -> GscPerformanceResponse.CountryMetrics.builder()
                        .country((String) row[0])
                        .clicks(((Number) row[1]).longValue())
                        .impressions(((Number) row[2]).longValue())
                        .build())
                .collect(Collectors.toList());

        // Get by device
        List<Object[]> deviceData = performanceDataRepository.getPerformanceByDevice(websiteId, startDate, endDate);
        List<GscPerformanceResponse.DeviceMetrics> byDevice = deviceData.stream()
                .map(row -> GscPerformanceResponse.DeviceMetrics.builder()
                        .device((String) row[0])
                        .clicks(((Number) row[1]).longValue())
                        .impressions(((Number) row[2]).longValue())
                        .build())
                .collect(Collectors.toList());

        return GscPerformanceResponse.builder()
                .totalClicks(totalClicks)
                .totalImpressions(totalImpressions)
                .averageCtr(avgCtr.setScale(4, RoundingMode.HALF_UP))
                .averagePosition(avgPosition.setScale(2, RoundingMode.HALF_UP))
                .dailyTrend(dailyTrend)
                .topQueries(topQueries)
                .topPages(topPages)
                .byCountry(byCountry)
                .byDevice(byDevice)
                .build();
    }

    /**
     * Get available GSC properties (after OAuth).
     */
    @Transactional(readOnly = true)
    public List<Map<String, String>> getAvailableProperties(UUID websiteId) {
        // In a real implementation, this would call GSC API to list properties
        // For now, return simulated properties
        GscConnection connection = connectionRepository.findByWebsiteId(websiteId)
                .orElseThrow(() -> new EntityNotFoundException("GSC connection not found"));

        Website website = connection.getWebsite();
        List<Map<String, String>> properties = new ArrayList<>();

        String domain = website.getCustomDomain() != null
                ? website.getCustomDomain()
                : website.getSubdomain() + ".growlyt.site";

        Map<String, String> urlPrefix = new HashMap<>();
        urlPrefix.put("siteUrl", "https://" + domain + "/");
        urlPrefix.put("permissionLevel", "siteOwner");
        urlPrefix.put("type", "URL_PREFIX");
        properties.add(urlPrefix);

        return properties;
    }

    private String buildPropertyUrl(Website website) {
        String domain = website.getCustomDomain() != null
                ? website.getCustomDomain()
                : website.getSubdomain() + ".growlyt.site";
        return "https://" + domain + "/";
    }

    private void generateSamplePerformanceData(GscConnection connection) {
        // Generate sample data for the last 30 days
        LocalDate today = LocalDate.now();
        Random random = new Random();

        for (int i = 0; i < 30; i++) {
            LocalDate date = today.minusDays(i);

            // Overall metrics for the day
            GscPerformanceData overall = GscPerformanceData.builder()
                    .organization(connection.getOrganization())
                    .website(connection.getWebsite())
                    .date(date)
                    .clicks(50 + random.nextInt(100))
                    .impressions(1000 + random.nextInt(2000))
                    .ctr(new BigDecimal("0.0" + (3 + random.nextInt(5))))
                    .position(new BigDecimal(5 + random.nextInt(15)))
                    .build();
            performanceDataRepository.save(overall);

            // Some sample queries
            String[] queries = {"growth marketing", "seo tools", "content strategy", "lead generation"};
            for (String query : queries) {
                GscPerformanceData queryData = GscPerformanceData.builder()
                        .organization(connection.getOrganization())
                        .website(connection.getWebsite())
                        .date(date)
                        .query(query)
                        .clicks(10 + random.nextInt(30))
                        .impressions(200 + random.nextInt(500))
                        .ctr(new BigDecimal("0.0" + (2 + random.nextInt(6))))
                        .position(new BigDecimal(3 + random.nextInt(20)))
                        .build();
                performanceDataRepository.save(queryData);
            }

            // Some sample pages
            String[] pages = {"/", "/blog", "/pricing", "/features"};
            for (String page : pages) {
                GscPerformanceData pageData = GscPerformanceData.builder()
                        .organization(connection.getOrganization())
                        .website(connection.getWebsite())
                        .date(date)
                        .page(page)
                        .clicks(15 + random.nextInt(40))
                        .impressions(300 + random.nextInt(700))
                        .ctr(new BigDecimal("0.0" + (2 + random.nextInt(5))))
                        .position(new BigDecimal(4 + random.nextInt(15)))
                        .build();
                performanceDataRepository.save(pageData);
            }
        }
    }
}
