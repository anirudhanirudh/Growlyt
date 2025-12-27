package com.growlyt.module.competitor.service;

import com.growlyt.common.exception.ResourceNotFoundException;
import com.growlyt.module.competitor.dto.*;
import com.growlyt.module.competitor.entity.*;
import com.growlyt.module.competitor.repository.*;
import com.growlyt.module.organization.entity.Organization;
import com.growlyt.module.organization.repository.OrganizationRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.*;
import java.util.stream.Collectors;

/**
 * Service for competitor alerts.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class CompetitorAlertService {

    private final CompetitorAlertRepository alertRepository;
    private final CompetitorAlertHistoryRepository historyRepository;
    private final CompetitorRepository competitorRepository;
    private final OrganizationRepository organizationRepository;

    /**
     * Get alert configurations for organization.
     */
    @Transactional(readOnly = true)
    public List<CompetitorAlertResponse> getAlertConfigs(UUID organizationId) {
        List<CompetitorAlert> alerts = alertRepository.findByOrganizationId(organizationId);
        return alerts.stream()
                .map(CompetitorAlertResponse::fromEntity)
                .collect(Collectors.toList());
    }

    /**
     * Get or create default alert configurations.
     */
    @Transactional
    public List<CompetitorAlertResponse> getOrCreateDefaultAlerts(UUID organizationId) {
        List<CompetitorAlert> alerts = alertRepository.findByOrganizationId(organizationId);

        if (alerts.isEmpty()) {
            // Create default alerts
            alerts = createDefaultAlerts(organizationId);
        }

        return alerts.stream()
                .map(CompetitorAlertResponse::fromEntity)
                .collect(Collectors.toList());
    }

    /**
     * Update alert configuration.
     */
    @Transactional
    public CompetitorAlertResponse updateAlertConfig(UUID organizationId, UUID alertId, AlertConfigRequest request) {
        CompetitorAlert alert = alertRepository.findByIdAndOrganizationId(alertId, organizationId)
                .orElseThrow(() -> new ResourceNotFoundException("CompetitorAlert", alertId));

        alert.setIsEnabled(request.getIsEnabled());
        alert.setNotifyEmail(request.getNotifyEmail());
        alert.setNotifyInApp(request.getNotifyInApp());
        alert.setNotifySlack(request.getNotifySlack());
        alert.setSlackWebhookUrl(request.getSlackWebhookUrl());

        if (request.getThresholdValue() != null) {
            alert.setThresholdValue(request.getThresholdValue());
        }
        if (request.getThresholdOperator() != null) {
            alert.setThresholdOperator(request.getThresholdOperator());
        }

        alert = alertRepository.save(alert);
        log.info("Updated alert config: {}", alertId);

        return CompetitorAlertResponse.fromEntity(alert);
    }

    /**
     * Create a new alert configuration.
     */
    @Transactional
    public CompetitorAlertResponse createAlertConfig(UUID organizationId, AlertConfigRequest request) {
        Organization org = organizationRepository.findById(organizationId)
                .orElseThrow(() -> new ResourceNotFoundException("Organization", organizationId));

        Competitor competitor = null;
        if (request.getCompetitorId() != null) {
            competitor = competitorRepository.findByIdAndOrganizationId(request.getCompetitorId(), organizationId)
                    .orElseThrow(() -> new ResourceNotFoundException("Competitor", request.getCompetitorId()));
        }

        CompetitorAlert alert = CompetitorAlert.builder()
                .organization(org)
                .competitor(competitor)
                .alertType(request.getAlertType())
                .thresholdValue(request.getThresholdValue() != null ?
                        request.getThresholdValue() : CompetitorAlert.getDefaultThreshold(request.getAlertType()))
                .thresholdOperator(request.getThresholdOperator())
                .isEnabled(request.getIsEnabled())
                .notifyEmail(request.getNotifyEmail())
                .notifyInApp(request.getNotifyInApp())
                .notifySlack(request.getNotifySlack())
                .slackWebhookUrl(request.getSlackWebhookUrl())
                .build();

        alert = alertRepository.save(alert);
        log.info("Created alert config: {} for type: {}", alert.getId(), request.getAlertType());

        return CompetitorAlertResponse.fromEntity(alert);
    }

    /**
     * Delete an alert configuration.
     */
    @Transactional
    public void deleteAlertConfig(UUID organizationId, UUID alertId) {
        CompetitorAlert alert = alertRepository.findByIdAndOrganizationId(alertId, organizationId)
                .orElseThrow(() -> new ResourceNotFoundException("CompetitorAlert", alertId));

        alertRepository.delete(alert);
        log.info("Deleted alert config: {}", alertId);
    }

    /**
     * Get alert history.
     */
    @Transactional(readOnly = true)
    public Page<AlertHistoryResponse> getAlertHistory(UUID organizationId, Pageable pageable) {
        Page<CompetitorAlertHistory> history = historyRepository.findByOrganizationIdOrderByTriggeredAtDesc(
                organizationId, pageable);
        return history.map(AlertHistoryResponse::fromEntity);
    }

    /**
     * Get recent alerts.
     */
    @Transactional(readOnly = true)
    public List<AlertHistoryResponse> getRecentAlerts(UUID organizationId, int limit) {
        Instant since = Instant.now().minusSeconds(7 * 24 * 3600); // Last 7 days
        List<CompetitorAlertHistory> history = historyRepository.findRecentAlerts(organizationId, since);
        return history.stream()
                .limit(limit)
                .map(AlertHistoryResponse::fromEntity)
                .collect(Collectors.toList());
    }

    /**
     * Get unread alerts.
     */
    @Transactional(readOnly = true)
    public List<AlertHistoryResponse> getUnreadAlerts(UUID organizationId) {
        List<CompetitorAlertHistory> alerts = historyRepository.findByOrganizationIdAndIsReadFalseOrderByTriggeredAtDesc(
                organizationId);
        return alerts.stream()
                .map(AlertHistoryResponse::fromEntity)
                .collect(Collectors.toList());
    }

    /**
     * Count unread alerts.
     */
    @Transactional(readOnly = true)
    public long countUnreadAlerts(UUID organizationId) {
        return historyRepository.countByOrganizationIdAndIsReadFalse(organizationId);
    }

    /**
     * Mark alert as read.
     */
    @Transactional
    public void markAlertAsRead(UUID organizationId, UUID alertHistoryId) {
        CompetitorAlertHistory history = historyRepository.findById(alertHistoryId)
                .filter(h -> h.getOrganization().getId().equals(organizationId))
                .orElseThrow(() -> new ResourceNotFoundException("AlertHistory", alertHistoryId));

        history.markAsRead();
        historyRepository.save(history);
    }

    /**
     * Mark all alerts as read.
     */
    @Transactional
    public void markAllAlertsAsRead(UUID organizationId) {
        List<CompetitorAlertHistory> unread = historyRepository.findByOrganizationIdAndIsReadFalseOrderByTriggeredAtDesc(organizationId);
        for (CompetitorAlertHistory alert : unread) {
            alert.markAsRead();
        }
        historyRepository.saveAll(unread);
        log.info("Marked {} alerts as read for organization: {}", unread.size(), organizationId);
    }

    /**
     * Trigger an alert (called by analysis jobs).
     */
    @Transactional
    public void triggerAlert(UUID organizationId, UUID competitorId, AlertType type, Map<String, Object> data) {
        // Check for duplicate within 24 hours
        Instant since = Instant.now().minusSeconds(24 * 3600);
        List<CompetitorAlertHistory> similar = historyRepository.findSimilarAlerts(
                organizationId, competitorId, type, since);

        if (!similar.isEmpty()) {
            log.debug("Skipping duplicate alert for competitor: {} type: {}", competitorId, type);
            return;
        }

        Organization org = organizationRepository.findById(organizationId)
                .orElseThrow(() -> new ResourceNotFoundException("Organization", organizationId));

        Competitor competitor = competitorRepository.findById(competitorId)
                .orElse(null);

        // Find applicable alerts
        List<CompetitorAlert> alerts = alertRepository.findActiveAlertsForCompetitor(organizationId, competitorId);

        for (CompetitorAlert alert : alerts) {
            if (alert.getAlertType() != type) continue;
            if (!alert.getIsEnabled()) continue;

            // Check threshold if applicable
            if (alert.getThresholdValue() != null && data.containsKey("value")) {
                BigDecimal value = new BigDecimal(data.get("value").toString());
                if (!alert.evaluateThreshold(value)) {
                    continue;
                }
            }

            // Create alert history entry
            String title = CompetitorAlertHistory.generateTitle(type,
                    competitor != null ? competitor.getName() : "Unknown", data);
            AlertSeverity severity = CompetitorAlertHistory.determineSeverity(type, data);

            CompetitorAlertHistory history = CompetitorAlertHistory.builder()
                    .alert(alert)
                    .organization(org)
                    .competitor(competitor)
                    .alertType(type)
                    .title(title)
                    .description(generateDescription(type, data))
                    .severity(severity)
                    .data(data)
                    .build();

            historyRepository.save(history);
            log.info("Triggered alert: {} for competitor: {}", type, competitorId);

            // Send notifications (async in production)
            sendNotifications(alert, history);
        }
    }

    // Helper methods

    private List<CompetitorAlert> createDefaultAlerts(UUID organizationId) {
        Organization org = organizationRepository.findById(organizationId)
                .orElseThrow(() -> new ResourceNotFoundException("Organization", organizationId));

        List<CompetitorAlert> defaults = new ArrayList<>();

        // Content published alert
        defaults.add(CompetitorAlert.builder()
                .organization(org)
                .alertType(AlertType.CONTENT_PUBLISHED)
                .isEnabled(true)
                .notifyEmail(false)
                .notifyInApp(true)
                .build());

        // Ranking change alert
        defaults.add(CompetitorAlert.builder()
                .organization(org)
                .alertType(AlertType.RANKING_CHANGE)
                .thresholdValue(BigDecimal.valueOf(5))
                .thresholdOperator(ThresholdOperator.GTE)
                .isEnabled(true)
                .notifyEmail(true)
                .notifyInApp(true)
                .build());

        // Traffic change alert
        defaults.add(CompetitorAlert.builder()
                .organization(org)
                .alertType(AlertType.TRAFFIC_CHANGE)
                .thresholdValue(BigDecimal.valueOf(20))
                .thresholdOperator(ThresholdOperator.PCT_CHANGE)
                .isEnabled(true)
                .notifyEmail(true)
                .notifyInApp(true)
                .build());

        // Backlink acquired alert
        defaults.add(CompetitorAlert.builder()
                .organization(org)
                .alertType(AlertType.BACKLINK_ACQUIRED)
                .thresholdValue(BigDecimal.valueOf(40))
                .thresholdOperator(ThresholdOperator.GTE)
                .isEnabled(true)
                .notifyEmail(false)
                .notifyInApp(true)
                .build());

        return alertRepository.saveAll(defaults);
    }

    private String generateDescription(AlertType type, Map<String, Object> data) {
        return switch (type) {
            case CONTENT_PUBLISHED -> "New content published: " + data.getOrDefault("title", "Untitled");
            case RANKING_CHANGE -> "Position changed by " + data.getOrDefault("positionChange", 0) +
                    " for keyword \"" + data.getOrDefault("keyword", "") + "\"";
            case TRAFFIC_CHANGE -> "Traffic changed by " + data.getOrDefault("changePercent", 0) + "%";
            case BACKLINK_ACQUIRED -> "New backlink from " + data.getOrDefault("sourceDomain", "unknown") +
                    " (DR: " + data.getOrDefault("domainRating", "?") + ")";
            case NEW_COMPETITOR -> "A new competitor has been detected in your market";
        };
    }

    private void sendNotifications(CompetitorAlert alert, CompetitorAlertHistory history) {
        // In production, this would be async and integrate with notification services
        if (alert.getNotifyEmail()) {
            log.info("Would send email notification for alert: {}", history.getId());
        }
        if (alert.getNotifySlack() && alert.getSlackWebhookUrl() != null) {
            log.info("Would send Slack notification for alert: {}", history.getId());
        }
    }
}
