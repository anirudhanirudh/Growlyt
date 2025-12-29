package com.growlyt.module.reporting.service;

import com.growlyt.module.reporting.dto.*;
import com.growlyt.module.reporting.entity.*;
import com.growlyt.module.reporting.mapper.ReportDeliveryMapper;
import com.growlyt.module.reporting.mapper.ReportMapper;
import com.growlyt.module.reporting.repository.ReportDeliveryRepository;
import com.growlyt.module.reporting.repository.ReportRepository;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.*;

/**
 * Service for creating and generating reports.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class ReportGenerationService {

    private final ReportRepository reportRepository;
    private final ReportDeliveryRepository deliveryRepository;
    private final ReportMapper reportMapper;
    private final ReportDeliveryMapper deliveryMapper;
    private final AnalyticsAggregationService analyticsService;

    /**
     * Create a new report definition.
     */
    @Transactional
    public ReportResponse createReport(UUID organizationId, ReportRequest request, UUID userId) {
        Report report = reportMapper.toEntity(request);
        report.setOrganizationId(organizationId);
        report.setCreatedBy(userId);
        report.setIsTemplate(false);

        Report saved = reportRepository.save(report);
        log.info("Created report {} for organization {}", saved.getId(), organizationId);

        return reportMapper.toResponse(saved);
    }

    /**
     * Get a report by ID.
     */
    @Transactional(readOnly = true)
    public ReportResponse getReport(UUID reportId) {
        Report report = reportRepository.findById(reportId)
                .orElseThrow(() -> new EntityNotFoundException("Report not found: " + reportId));
        return reportMapper.toResponse(report);
    }

    /**
     * Get all reports for an organization.
     */
    @Transactional(readOnly = true)
    public Page<ReportResponse> getReports(UUID organizationId, Pageable pageable) {
        Page<Report> reports = reportRepository.findByOrganizationId(organizationId, pageable);
        return reports.map(reportMapper::toResponse);
    }

    /**
     * Get available report templates.
     */
    @Transactional(readOnly = true)
    public List<ReportResponse> getTemplates() {
        List<Report> templates = reportRepository.findAllTemplates();
        return reportMapper.toResponseList(templates);
    }

    /**
     * Update a report.
     */
    @Transactional
    public ReportResponse updateReport(UUID reportId, ReportRequest request) {
        Report report = reportRepository.findById(reportId)
                .orElseThrow(() -> new EntityNotFoundException("Report not found: " + reportId));

        reportMapper.updateEntity(report, request);
        Report saved = reportRepository.save(report);

        log.info("Updated report {}", reportId);
        return reportMapper.toResponse(saved);
    }

    /**
     * Delete a report.
     */
    @Transactional
    public void deleteReport(UUID reportId) {
        Report report = reportRepository.findById(reportId)
                .orElseThrow(() -> new EntityNotFoundException("Report not found: " + reportId));

        reportRepository.delete(report);
        log.info("Deleted report {}", reportId);
    }

    /**
     * Generate a report on demand.
     */
    @Transactional
    public ReportDeliveryResponse generateReport(UUID organizationId, GenerateReportRequest request) {
        Report report = reportRepository.findById(request.getReportId())
                .orElseThrow(() -> new EntityNotFoundException("Report not found: " + request.getReportId()));

        // Determine date range
        LocalDate startDate = request.getStartDate();
        LocalDate endDate = request.getEndDate();

        if (startDate == null || endDate == null) {
            // Use report's default date range
            LocalDate today = LocalDate.now();
            switch (report.getDateRangeType()) {
                case LAST_7_DAYS:
                    startDate = today.minusDays(7);
                    endDate = today.minusDays(1);
                    break;
                case LAST_30_DAYS:
                    startDate = today.minusDays(30);
                    endDate = today.minusDays(1);
                    break;
                case LAST_90_DAYS:
                    startDate = today.minusDays(90);
                    endDate = today.minusDays(1);
                    break;
                case LAST_QUARTER:
                    endDate = today.minusDays(1);
                    startDate = endDate.minusMonths(3);
                    break;
                case CUSTOM:
                    startDate = report.getCustomStartDate();
                    endDate = report.getCustomEndDate();
                    break;
                default:
                    startDate = today.minusDays(30);
                    endDate = today.minusDays(1);
            }
        }

        // Generate report content
        Map<String, Object> reportData = generateReportContent(organizationId, report, startDate, endDate);

        // Generate PDF (in production, would use Puppeteer or similar)
        String pdfUrl = generatePdf(reportData, report);

        // Create delivery record
        ReportDelivery delivery = ReportDelivery.builder()
                .reportId(report.getId())
                .organizationId(organizationId)
                .dateRangeStart(startDate)
                .dateRangeEnd(endDate)
                .fileUrl(pdfUrl)
                .fileSize(estimatePdfSize(reportData))
                .deliveryStatus(DeliveryStatus.GENERATED)
                .metadata(Map.of(
                        "includeComparison", request.getIncludeComparison(),
                        "generatedAt", Instant.now().toString()
                ))
                .build();

        ReportDelivery saved = deliveryRepository.save(delivery);
        log.info("Generated report {} for organization {}", report.getId(), organizationId);

        ReportDeliveryResponse response = deliveryMapper.toResponse(saved);
        response.setReportName(report.getName());

        // Send emails if requested
        if (request.getSendToEmails() != null && !request.getSendToEmails().isEmpty()) {
            sendReportEmails(saved, request.getSendToEmails());
        }

        return response;
    }

    /**
     * Get delivery history for an organization.
     */
    @Transactional(readOnly = true)
    public Page<ReportDeliveryResponse> getDeliveries(UUID organizationId, Pageable pageable) {
        Page<ReportDelivery> deliveries = deliveryRepository.findByOrganizationId(organizationId, pageable);
        return deliveries.map(d -> {
            ReportDeliveryResponse response = deliveryMapper.toResponse(d);
            reportRepository.findById(d.getReportId())
                    .ifPresent(r -> response.setReportName(r.getName()));
            return response;
        });
    }

    /**
     * Get a specific delivery.
     */
    @Transactional(readOnly = true)
    public ReportDeliveryResponse getDelivery(UUID deliveryId) {
        ReportDelivery delivery = deliveryRepository.findById(deliveryId)
                .orElseThrow(() -> new EntityNotFoundException("Report delivery not found: " + deliveryId));

        ReportDeliveryResponse response = deliveryMapper.toResponse(delivery);
        reportRepository.findById(delivery.getReportId())
                .ifPresent(r -> response.setReportName(r.getName()));

        return response;
    }

    /**
     * Generate report content from sections.
     */
    private Map<String, Object> generateReportContent(UUID organizationId, Report report,
                                                       LocalDate startDate, LocalDate endDate) {
        Map<String, Object> content = new HashMap<>();

        content.put("reportName", report.getName());
        content.put("reportDescription", report.getDescription());
        content.put("periodStart", startDate.toString());
        content.put("periodEnd", endDate.toString());
        content.put("generatedAt", Instant.now().toString());
        content.put("branding", report.getBranding());

        // Get dashboard data for the period
        DashboardResponse dashboard = analyticsService.getDashboard(organizationId, startDate, endDate);
        content.put("healthScore", dashboard.getHealthScore());
        content.put("trafficSummary", dashboard.getTrafficSummary());
        content.put("seoSummary", dashboard.getSeoSummary());
        content.put("contentSummary", dashboard.getContentSummary());
        content.put("leadSummary", dashboard.getLeadSummary());
        content.put("goalSummary", dashboard.getGoalSummary());

        // Process each section
        List<Map<String, Object>> sectionData = new ArrayList<>();
        for (Map<String, Object> section : report.getSections()) {
            String sectionType = (String) section.get("type");
            Map<String, Object> config = (Map<String, Object>) section.getOrDefault("config", Map.of());

            Map<String, Object> sectionContent = generateSectionContent(
                    organizationId, sectionType, config, startDate, endDate, dashboard);
            sectionContent.put("type", sectionType);
            sectionData.add(sectionContent);
        }
        content.put("sections", sectionData);

        // Add AI insights if enabled
        if (Boolean.TRUE.equals(report.getIncludeAiInsights())) {
            content.put("insights", dashboard.getInsights());
        }

        // Add recommendations if enabled
        if (Boolean.TRUE.equals(report.getIncludeRecommendations())) {
            content.put("recommendations", generateRecommendations(dashboard));
        }

        return content;
    }

    /**
     * Generate content for a specific section type.
     */
    private Map<String, Object> generateSectionContent(UUID organizationId, String sectionType,
                                                        Map<String, Object> config,
                                                        LocalDate startDate, LocalDate endDate,
                                                        DashboardResponse dashboard) {
        Map<String, Object> content = new HashMap<>();

        switch (sectionType) {
            case "executive_summary":
                content.put("healthScore", dashboard.getHealthScore());
                content.put("healthScoreChange", dashboard.getHealthScoreChange());
                content.put("keyHighlights", generateKeyHighlights(dashboard));
                break;

            case "traffic_overview":
                content.put("data", dashboard.getTrafficSummary());
                content.put("bySource", dashboard.getTrafficBySource());
                content.put("timeline", dashboard.getTimeSeriesData());
                break;

            case "seo_performance":
            case "seo_highlights":
                content.put("data", dashboard.getSeoSummary());
                break;

            case "content_performance":
            case "content_highlights":
                content.put("data", dashboard.getContentSummary());
                content.put("topContent", dashboard.getTopContent());
                break;

            case "lead_analysis":
            case "lead_summary":
                content.put("data", dashboard.getLeadSummary());
                break;

            case "goal_progress":
                content.put("data", dashboard.getGoalSummary());
                break;

            case "ai_recommendations":
                content.put("insights", dashboard.getInsights());
                break;

            default:
                log.warn("Unknown section type: {}", sectionType);
        }

        return content;
    }

    /**
     * Generate key highlights for executive summary.
     */
    private List<String> generateKeyHighlights(DashboardResponse dashboard) {
        List<String> highlights = new ArrayList<>();

        if (dashboard.getTrafficSummary() != null) {
            String trend = "up".equals(dashboard.getTrafficSummary().getVisitorTrend())
                    ? "increased" : "decreased";
            highlights.add(String.format("Website traffic %s to %d visitors",
                    trend, dashboard.getTrafficSummary().getTotalVisitors()));
        }

        if (dashboard.getSeoSummary() != null && dashboard.getSeoSummary().getTop10Keywords() != null) {
            highlights.add(String.format("%d keywords ranking in top 10",
                    dashboard.getSeoSummary().getTop10Keywords()));
        }

        if (dashboard.getLeadSummary() != null && dashboard.getLeadSummary().getNewLeadsThisPeriod() != null) {
            highlights.add(String.format("%d new leads captured",
                    dashboard.getLeadSummary().getNewLeadsThisPeriod()));
        }

        if (dashboard.getGoalSummary() != null && dashboard.getGoalSummary().getOnTrackGoals() != null) {
            highlights.add(String.format("%d of %d goals on track",
                    dashboard.getGoalSummary().getOnTrackGoals(),
                    dashboard.getGoalSummary().getActiveGoals()));
        }

        return highlights;
    }

    /**
     * Generate AI recommendations.
     */
    private List<Map<String, String>> generateRecommendations(DashboardResponse dashboard) {
        List<Map<String, String>> recommendations = new ArrayList<>();

        // Traffic recommendations
        if (dashboard.getTrafficSummary() != null &&
            dashboard.getTrafficSummary().getBounceRate() != null &&
            dashboard.getTrafficSummary().getBounceRate().doubleValue() > 0.6) {
            recommendations.add(Map.of(
                    "category", "Traffic",
                    "recommendation", "High bounce rate detected. Consider improving page load speed and content relevance.",
                    "priority", "HIGH"
            ));
        }

        // SEO recommendations
        if (dashboard.getSeoSummary() != null &&
            dashboard.getSeoSummary().getTop3Keywords() != null &&
            dashboard.getSeoSummary().getTop3Keywords() < 5) {
            recommendations.add(Map.of(
                    "category", "SEO",
                    "recommendation", "Focus on improving rankings for high-value keywords to drive more organic traffic.",
                    "priority", "MEDIUM"
            ));
        }

        // Content recommendations
        if (dashboard.getContentSummary() != null &&
            dashboard.getContentSummary().getPublishedThisPeriod() != null &&
            dashboard.getContentSummary().getPublishedThisPeriod() < 2) {
            recommendations.add(Map.of(
                    "category", "Content",
                    "recommendation", "Increase content publishing frequency to maintain audience engagement.",
                    "priority", "MEDIUM"
            ));
        }

        // Goal recommendations
        if (dashboard.getGoalSummary() != null &&
            dashboard.getGoalSummary().getAtRiskGoals() != null &&
            dashboard.getGoalSummary().getAtRiskGoals() > 0) {
            recommendations.add(Map.of(
                    "category", "Goals",
                    "recommendation", String.format("Review %d at-risk goals and adjust strategies to get back on track.",
                            dashboard.getGoalSummary().getAtRiskGoals()),
                    "priority", "HIGH"
            ));
        }

        return recommendations;
    }

    /**
     * Generate PDF from report data.
     * In production, would use Puppeteer via a microservice.
     */
    private String generatePdf(Map<String, Object> reportData, Report report) {
        // Placeholder: In production, this would:
        // 1. Render HTML template with report data
        // 2. Use Puppeteer to convert to PDF
        // 3. Upload to S3/cloud storage
        // 4. Return the URL

        String filename = String.format("report_%s_%s.pdf",
                report.getId(),
                Instant.now().getEpochSecond());

        return "/api/v1/reports/download/" + filename;
    }

    /**
     * Estimate PDF file size based on content.
     */
    private int estimatePdfSize(Map<String, Object> reportData) {
        // Rough estimate: 50KB base + 10KB per section
        int sections = 0;
        if (reportData.get("sections") instanceof List) {
            sections = ((List<?>) reportData.get("sections")).size();
        }
        return 50000 + (sections * 10000);
    }

    /**
     * Send report to email recipients.
     */
    private void sendReportEmails(ReportDelivery delivery, List<String> emails) {
        // In production, would use email service
        log.info("Sending report {} to {} recipients", delivery.getId(), emails.size());

        delivery.setDeliveryStatus(DeliveryStatus.SENDING);
        deliveryRepository.save(delivery);

        try {
            // Simulate email sending
            Thread.sleep(100);

            delivery.setDeliveryStatus(DeliveryStatus.SENT);
            delivery.setSentAt(Instant.now());
            deliveryRepository.save(delivery);

            log.info("Successfully sent report {} to recipients", delivery.getId());
        } catch (Exception e) {
            delivery.setDeliveryStatus(DeliveryStatus.FAILED);
            delivery.setErrorMessage(e.getMessage());
            deliveryRepository.save(delivery);

            log.error("Failed to send report {}: {}", delivery.getId(), e.getMessage());
        }
    }
}
