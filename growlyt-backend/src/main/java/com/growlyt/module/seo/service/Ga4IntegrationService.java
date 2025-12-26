package com.growlyt.module.seo.service;

import com.growlyt.module.organization.entity.Organization;
import com.growlyt.module.organization.repository.OrganizationRepository;
import com.growlyt.module.seo.dto.*;
import com.growlyt.module.seo.entity.*;
import com.growlyt.module.seo.mapper.Ga4ConnectionMapper;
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
 * Service for Google Analytics 4 integration.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class Ga4IntegrationService {

    private final Ga4ConnectionRepository connectionRepository;
    private final Ga4TrafficDataRepository trafficDataRepository;
    private final IntegrationOAuthStateRepository oauthStateRepository;
    private final WebsiteRepository websiteRepository;
    private final OrganizationRepository organizationRepository;
    private final UserRepository userRepository;
    private final Ga4ConnectionMapper connectionMapper;

    @Value("${google.oauth.client-id:}")
    private String googleClientId;

    private static final String GA4_SCOPES = "https://www.googleapis.com/auth/analytics.readonly";
    private static final String GOOGLE_AUTH_URL = "https://accounts.google.com/o/oauth2/v2/auth";

    /**
     * Generate OAuth URL for GA4 connection.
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
                .provider("GA4")
                .redirectUri(request.getRedirectUri())
                .expiresAt(Instant.now().plus(15, ChronoUnit.MINUTES))
                .build();

        oauthStateRepository.save(state);

        // Build OAuth URL
        String authUrl = GOOGLE_AUTH_URL +
                "?client_id=" + googleClientId +
                "&redirect_uri=" + request.getRedirectUri() +
                "&response_type=code" +
                "&scope=" + GA4_SCOPES +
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
    public Ga4ConnectionResponse handleOAuthCallback(GscOAuthCallbackRequest request) {
        // Validate state
        IntegrationOAuthState state = oauthStateRepository
                .findValidState(request.getState(), Instant.now())
                .orElseThrow(() -> new IllegalStateException("Invalid or expired OAuth state"));

        state.markUsed();
        oauthStateRepository.save(state);

        // Simulate successful connection
        String accessToken = "simulated_ga4_access_token_" + UUID.randomUUID();
        String refreshToken = "simulated_ga4_refresh_token_" + UUID.randomUUID();
        Instant expiresAt = Instant.now().plus(1, ChronoUnit.HOURS);

        // Create or update connection
        Ga4Connection connection = connectionRepository.findByWebsiteId(state.getWebsite().getId())
                .orElse(Ga4Connection.builder()
                        .organization(state.getOrganization())
                        .website(state.getWebsite())
                        .propertyId("properties/123456789")
                        .propertyName(state.getWebsite().getName() + " - GA4")
                        .measurementId("G-" + generateMeasurementId())
                        .streamId("streams/123456789")
                        .build());

        connection.connect(accessToken, refreshToken, expiresAt,
                "user@example.com", "google_user_id_123");

        connection = connectionRepository.save(connection);

        return connectionMapper.toResponse(connection);
    }

    /**
     * Select a GA4 property after OAuth.
     */
    @Transactional
    public Ga4ConnectionResponse selectProperty(UUID websiteId, String propertyId, String propertyName) {
        Ga4Connection connection = connectionRepository.findByWebsiteId(websiteId)
                .orElseThrow(() -> new EntityNotFoundException("GA4 connection not found for website: " + websiteId));

        connection.setPropertyId(propertyId);
        connection.setPropertyName(propertyName);
        connection = connectionRepository.save(connection);

        return connectionMapper.toResponse(connection);
    }

    /**
     * Get GA4 connection status.
     */
    @Transactional(readOnly = true)
    public Ga4ConnectionResponse getConnection(UUID websiteId) {
        return connectionRepository.findByWebsiteId(websiteId)
                .map(connectionMapper::toResponse)
                .orElse(null);
    }

    /**
     * Get all GA4 connections for organization.
     */
    @Transactional(readOnly = true)
    public List<Ga4ConnectionResponse> getConnections(UUID organizationId) {
        List<Ga4Connection> connections = connectionRepository.findByOrganizationId(organizationId);
        return connectionMapper.toResponseList(connections);
    }

    /**
     * Disconnect GA4.
     */
    @Transactional
    public void disconnect(UUID websiteId) {
        Ga4Connection connection = connectionRepository.findByWebsiteId(websiteId)
                .orElseThrow(() -> new EntityNotFoundException("GA4 connection not found for website: " + websiteId));

        connection.disconnect();
        connectionRepository.save(connection);
    }

    /**
     * Sync traffic data from GA4.
     */
    @Transactional
    public void syncTrafficData(UUID websiteId) {
        Ga4Connection connection = connectionRepository.findByWebsiteId(websiteId)
                .orElseThrow(() -> new EntityNotFoundException("GA4 connection not found for website: " + websiteId));

        if (!connection.getIsConnected()) {
            throw new IllegalStateException("GA4 is not connected for this website");
        }

        try {
            // In a real implementation, we would call GA4 API here
            generateSampleTrafficData(connection);
            connection.recordSyncSuccess();
        } catch (Exception e) {
            connection.recordSyncError(e.getMessage());
            throw e;
        } finally {
            connectionRepository.save(connection);
        }
    }

    /**
     * Get traffic overview.
     */
    @Transactional(readOnly = true)
    public Ga4TrafficResponse getTraffic(UUID websiteId, LocalDate startDate, LocalDate endDate) {
        // Get aggregated metrics
        List<Object[]> aggregated = trafficDataRepository.getAggregatedMetrics(websiteId, startDate, endDate);
        Long totalSessions = 0L;
        Long totalUsers = 0L;
        Long totalNewUsers = 0L;
        Long totalPageviews = 0L;
        BigDecimal avgSessionDuration = BigDecimal.ZERO;
        BigDecimal bounceRate = BigDecimal.ZERO;
        BigDecimal pagesPerSession = BigDecimal.ZERO;

        if (!aggregated.isEmpty() && aggregated.get(0)[0] != null) {
            Object[] row = aggregated.get(0);
            totalSessions = ((Number) row[0]).longValue();
            totalUsers = ((Number) row[1]).longValue();
            totalNewUsers = ((Number) row[2]).longValue();
            totalPageviews = ((Number) row[3]).longValue();
            avgSessionDuration = row[4] != null ? new BigDecimal(row[4].toString()) : BigDecimal.ZERO;
            bounceRate = row[5] != null ? new BigDecimal(row[5].toString()) : BigDecimal.ZERO;
            pagesPerSession = row[6] != null ? new BigDecimal(row[6].toString()) : BigDecimal.ZERO;
        }

        // Get daily trend
        List<Object[]> dailyData = trafficDataRepository.getDailyTrend(websiteId, startDate, endDate);
        List<Ga4TrafficResponse.DailyMetrics> dailyTrend = dailyData.stream()
                .map(row -> Ga4TrafficResponse.DailyMetrics.builder()
                        .date((LocalDate) row[0])
                        .sessions(((Number) row[1]).longValue())
                        .users(((Number) row[2]).longValue())
                        .pageviews(((Number) row[3]).longValue())
                        .build())
                .collect(Collectors.toList());

        // Get by source
        Page<Object[]> sourceData = trafficDataRepository.getTrafficBySource(
                websiteId, startDate, endDate, PageRequest.of(0, 10));
        List<Ga4TrafficResponse.SourceMetrics> bySource = sourceData.stream()
                .map(row -> Ga4TrafficResponse.SourceMetrics.builder()
                        .source((String) row[0])
                        .medium((String) row[1])
                        .sessions(((Number) row[2]).longValue())
                        .users(((Number) row[3]).longValue())
                        .build())
                .collect(Collectors.toList());

        // Get top pages
        Page<Object[]> pageData = trafficDataRepository.getTopPages(
                websiteId, startDate, endDate, PageRequest.of(0, 10));
        List<Ga4TrafficResponse.PageMetrics> topPages = pageData.stream()
                .map(row -> Ga4TrafficResponse.PageMetrics.builder()
                        .pagePath((String) row[0])
                        .pageviews(((Number) row[1]).longValue())
                        .avgSessionDuration(row[2] != null ? new BigDecimal(row[2].toString()) : null)
                        .bounceRate(row[3] != null ? new BigDecimal(row[3].toString()) : null)
                        .build())
                .collect(Collectors.toList());

        // Get by country
        List<Object[]> countryData = trafficDataRepository.getTrafficByCountry(
                websiteId, startDate, endDate, PageRequest.of(0, 10));
        List<Ga4TrafficResponse.CountryMetrics> byCountry = countryData.stream()
                .map(row -> Ga4TrafficResponse.CountryMetrics.builder()
                        .country((String) row[0])
                        .sessions(((Number) row[1]).longValue())
                        .users(((Number) row[2]).longValue())
                        .build())
                .collect(Collectors.toList());

        // Get by device
        List<Object[]> deviceData = trafficDataRepository.getTrafficByDevice(websiteId, startDate, endDate);
        List<Ga4TrafficResponse.DeviceMetrics> byDevice = deviceData.stream()
                .map(row -> Ga4TrafficResponse.DeviceMetrics.builder()
                        .device((String) row[0])
                        .sessions(((Number) row[1]).longValue())
                        .users(((Number) row[2]).longValue())
                        .build())
                .collect(Collectors.toList());

        return Ga4TrafficResponse.builder()
                .totalSessions(totalSessions)
                .totalUsers(totalUsers)
                .totalNewUsers(totalNewUsers)
                .totalPageviews(totalPageviews)
                .avgSessionDuration(avgSessionDuration.setScale(2, RoundingMode.HALF_UP))
                .bounceRate(bounceRate.setScale(4, RoundingMode.HALF_UP))
                .pagesPerSession(pagesPerSession.setScale(2, RoundingMode.HALF_UP))
                .dailyTrend(dailyTrend)
                .bySource(bySource)
                .topPages(topPages)
                .byCountry(byCountry)
                .byDevice(byDevice)
                .build();
    }

    /**
     * Get available GA4 properties.
     */
    @Transactional(readOnly = true)
    public List<Map<String, String>> getAvailableProperties(UUID websiteId) {
        Ga4Connection connection = connectionRepository.findByWebsiteId(websiteId)
                .orElseThrow(() -> new EntityNotFoundException("GA4 connection not found"));

        List<Map<String, String>> properties = new ArrayList<>();

        Map<String, String> prop = new HashMap<>();
        prop.put("propertyId", "properties/123456789");
        prop.put("displayName", connection.getWebsite().getName() + " - GA4");
        prop.put("type", "GA4");
        properties.add(prop);

        return properties;
    }

    private String generateMeasurementId() {
        String chars = "ABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789";
        Random random = new Random();
        StringBuilder sb = new StringBuilder(10);
        for (int i = 0; i < 10; i++) {
            sb.append(chars.charAt(random.nextInt(chars.length())));
        }
        return sb.toString();
    }

    private void generateSampleTrafficData(Ga4Connection connection) {
        LocalDate today = LocalDate.now();
        Random random = new Random();

        for (int i = 0; i < 30; i++) {
            LocalDate date = today.minusDays(i);

            // Overall metrics
            Ga4TrafficData overall = Ga4TrafficData.builder()
                    .organization(connection.getOrganization())
                    .website(connection.getWebsite())
                    .date(date)
                    .sessions(100 + random.nextInt(200))
                    .users(80 + random.nextInt(150))
                    .newUsers(30 + random.nextInt(80))
                    .pageviews(300 + random.nextInt(500))
                    .avgSessionDuration(new BigDecimal(60 + random.nextInt(180)))
                    .bounceRate(new BigDecimal("0." + (30 + random.nextInt(30))))
                    .pagesPerSession(new BigDecimal("2." + random.nextInt(5)))
                    .build();
            trafficDataRepository.save(overall);

            // By source
            String[][] sources = {{"google", "organic"}, {"direct", "(none)"}, {"facebook", "social"}};
            for (String[] source : sources) {
                Ga4TrafficData sourceData = Ga4TrafficData.builder()
                        .organization(connection.getOrganization())
                        .website(connection.getWebsite())
                        .date(date)
                        .source(source[0])
                        .medium(source[1])
                        .sessions(20 + random.nextInt(60))
                        .users(15 + random.nextInt(50))
                        .newUsers(5 + random.nextInt(30))
                        .pageviews(50 + random.nextInt(150))
                        .build();
                trafficDataRepository.save(sourceData);
            }

            // By page
            String[] pages = {"/", "/blog", "/pricing", "/features", "/contact"};
            for (String page : pages) {
                Ga4TrafficData pageData = Ga4TrafficData.builder()
                        .organization(connection.getOrganization())
                        .website(connection.getWebsite())
                        .date(date)
                        .pagePath(page)
                        .pageviews(30 + random.nextInt(100))
                        .avgSessionDuration(new BigDecimal(40 + random.nextInt(120)))
                        .bounceRate(new BigDecimal("0." + (25 + random.nextInt(35))))
                        .build();
                trafficDataRepository.save(pageData);
            }
        }
    }
}
