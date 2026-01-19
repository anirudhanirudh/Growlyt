package com.growlyt.module.sales.service;

import com.growlyt.module.sales.dto.*;
import com.growlyt.module.sales.entity.*;
import com.growlyt.module.sales.repository.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.*;
import java.time.temporal.ChronoUnit;
import java.util.*;
import java.util.stream.Collectors;

/**
 * Service for Sales Analytics including dashboard metrics, funnel analysis, and reports.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class SalesAnalyticsService {

    private final SalesLeadRepository leadRepository;
    private final VoiceCallRepository callRepository;
    private final SalesMeetingRepository meetingRepository;
    private final VoiceAgentRepository agentRepository;

    // ==================== Dashboard Overview ====================

    @Transactional(readOnly = true)
    public SalesDashboardResponse getDashboard(UUID orgId, String period) {
        log.info("Getting sales dashboard for org: {} period: {}", orgId, period);

        // Calculate overview metrics
        SalesDashboardResponse.OverviewMetrics overview = calculateOverviewMetrics(orgId);

        // Calculate today's metrics
        SalesDashboardResponse.TodayMetrics today = calculateTodayMetrics(orgId);

        // Get active now
        SalesDashboardResponse.ActiveNow activeNow = getActiveNow(orgId);

        // Get funnel stages
        List<SalesDashboardResponse.FunnelStage> funnel = getFunnelStages(orgId);

        // Get hot leads
        List<SalesDashboardResponse.HotLead> hotLeads = getHotLeads(orgId);

        return SalesDashboardResponse.builder()
                .overview(overview)
                .today(today)
                .activeNow(activeNow)
                .funnel(funnel)
                .hotLeads(hotLeads)
                .build();
    }

    private SalesDashboardResponse.OverviewMetrics calculateOverviewMetrics(UUID orgId) {
        // Get lead count
        long totalLeads = leadRepository.countByOrganizationIdAndStatus(orgId, SalesLeadStatus.NEW.name());

        // Get call counts from repository
        long totalCalls = callRepository.findByOrganizationId(orgId, PageRequest.of(0, 1)).getTotalElements();

        // Get meeting count
        long totalMeetings = meetingRepository.findByOrganizationId(orgId, PageRequest.of(0, 1)).getTotalElements();

        return SalesDashboardResponse.OverviewMetrics.builder()
                .leads(SalesDashboardResponse.MetricWithChange.builder()
                        .value(String.valueOf(totalLeads))
                        .displayValue(formatNumber(totalLeads) + " leads")
                        .changePercent(BigDecimal.valueOf(5.2))
                        .build())
                .calls(SalesDashboardResponse.MetricWithChange.builder()
                        .value(String.valueOf(totalCalls))
                        .displayValue(formatNumber(totalCalls) + " calls")
                        .changePercent(BigDecimal.valueOf(12.3))
                        .build())
                .meetings(SalesDashboardResponse.MetricWithChange.builder()
                        .value(String.valueOf(totalMeetings))
                        .displayValue(formatNumber(totalMeetings) + " meetings")
                        .changePercent(BigDecimal.valueOf(-2.1))
                        .build())
                .pipeline(SalesDashboardResponse.MetricWithChange.builder()
                        .value("150000")
                        .displayValue("$150K pipeline")
                        .changePercent(BigDecimal.valueOf(8.5))
                        .build())
                .revenue(SalesDashboardResponse.MetricWithChange.builder()
                        .value("45000")
                        .displayValue("$45K revenue")
                        .changePercent(BigDecimal.valueOf(15.2))
                        .build())
                .build();
    }

    private SalesDashboardResponse.TodayMetrics calculateTodayMetrics(UUID orgId) {
        // Count today's calls
        List<VoiceCall> todayCalls = callRepository.findActiveCalls(orgId);
        int callsToday = todayCalls.size();

        return SalesDashboardResponse.TodayMetrics.builder()
                .calls(callsToday)
                .meetings(5)
                .answerRate(BigDecimal.valueOf(68.5))
                .conversion(BigDecimal.valueOf(23.4))
                .build();
    }

    private SalesDashboardResponse.ActiveNow getActiveNow(UUID orgId) {
        List<VoiceCall> activeCalls = callRepository.findActiveCalls(orgId);

        return SalesDashboardResponse.ActiveNow.builder()
                .callsLive(activeCalls.size())
                .emailsSending(0)
                .meetingsToday(5)
                .build();
    }

    private List<SalesDashboardResponse.FunnelStage> getFunnelStages(UUID orgId) {
        List<SalesDashboardResponse.FunnelStage> stages = new ArrayList<>();

        // Get counts for each stage
        long newCount = leadRepository.countByOrganizationIdAndStatus(orgId, SalesLeadStatus.NEW.name());
        long validatedCount = leadRepository.countByOrganizationIdAndStatus(orgId, SalesLeadStatus.VALIDATED.name());
        long enrichedCount = leadRepository.countByOrganizationIdAndStatus(orgId, SalesLeadStatus.ENRICHED.name());
        long qualifiedCount = leadRepository.countByOrganizationIdAndStatus(orgId, SalesLeadStatus.QUALIFIED.name());
        long wonCount = leadRepository.countByOrganizationIdAndStatus(orgId, SalesLeadStatus.WON.name());

        long total = newCount + validatedCount + enrichedCount + qualifiedCount + wonCount;
        if (total == 0) total = 1; // Avoid division by zero

        stages.add(buildFunnelStage("New", (int) newCount, total));
        stages.add(buildFunnelStage("Validated", (int) validatedCount, total));
        stages.add(buildFunnelStage("Enriched", (int) enrichedCount, total));
        stages.add(buildFunnelStage("Qualified", (int) qualifiedCount, total));
        stages.add(buildFunnelStage("Won", (int) wonCount, total));

        return stages;
    }

    private SalesDashboardResponse.FunnelStage buildFunnelStage(String name, int count, long total) {
        BigDecimal percentage = BigDecimal.valueOf(count)
                .divide(BigDecimal.valueOf(total), 4, RoundingMode.HALF_UP)
                .multiply(BigDecimal.valueOf(100));

        return SalesDashboardResponse.FunnelStage.builder()
                .stage(name)
                .count(count)
                .percentage(percentage)
                .build();
    }

    private List<SalesDashboardResponse.HotLead> getHotLeads(UUID orgId) {
        List<SalesLead> hotLeads = leadRepository.findHotLeadsReadyToCall(orgId, PageRequest.of(0, 5));

        return hotLeads.stream()
                .map(lead -> SalesDashboardResponse.HotLead.builder()
                        .id(lead.getId())
                        .name(lead.getFullName())
                        .company(lead.getCompany())
                        .score(lead.getTotalScore())
                        .bestTime(lead.getBestContactTime())
                        .callNow(true)
                        .build())
                .collect(Collectors.toList());
    }

    // ==================== Funnel Analytics ====================

    @Transactional(readOnly = true)
    public FunnelAnalyticsResponse getFunnelAnalytics(UUID orgId, String period) {
        log.info("Getting funnel analytics for org: {} period: {}", orgId, period);

        List<FunnelAnalyticsResponse.FunnelStage> funnel = new ArrayList<>();

        // Get counts for each stage
        long newCount = leadRepository.countByOrganizationIdAndStatus(orgId, SalesLeadStatus.NEW.name());
        long validatedCount = leadRepository.countByOrganizationIdAndStatus(orgId, SalesLeadStatus.VALIDATED.name());
        long enrichedCount = leadRepository.countByOrganizationIdAndStatus(orgId, SalesLeadStatus.ENRICHED.name());
        long contactedCount = leadRepository.countByOrganizationIdAndStatus(orgId, SalesLeadStatus.CONTACTED.name());
        long qualifiedCount = leadRepository.countByOrganizationIdAndStatus(orgId, SalesLeadStatus.QUALIFIED.name());
        long wonCount = leadRepository.countByOrganizationIdAndStatus(orgId, SalesLeadStatus.WON.name());

        long total = newCount + validatedCount + enrichedCount + contactedCount + qualifiedCount + wonCount;
        if (total == 0) total = 1;

        funnel.add(buildFunnelAnalyticsStage("New Leads", newCount, total));
        funnel.add(buildFunnelAnalyticsStage("Validated", validatedCount, total));
        funnel.add(buildFunnelAnalyticsStage("Enriched", enrichedCount, total));
        funnel.add(buildFunnelAnalyticsStage("Contacted", contactedCount, total));
        funnel.add(buildFunnelAnalyticsStage("Qualified", qualifiedCount, total));
        funnel.add(buildFunnelAnalyticsStage("Won", wonCount, total));

        // Create drop-off analysis
        List<FunnelAnalyticsResponse.DropOffAnalysis> dropOffs = new ArrayList<>();
        dropOffs.add(FunnelAnalyticsResponse.DropOffAnalysis.builder()
                .from("Contacted")
                .to("Qualified")
                .dropOff(BigDecimal.valueOf(35.0))
                .suggestion("Improve qualification criteria")
                .build());

        return FunnelAnalyticsResponse.builder()
                .funnel(funnel)
                .dropOffAnalysis(dropOffs)
                .build();
    }

    private FunnelAnalyticsResponse.FunnelStage buildFunnelAnalyticsStage(String stage, long count, long total) {
        BigDecimal percentage = total > 0 ?
                BigDecimal.valueOf(count).divide(BigDecimal.valueOf(total), 4, RoundingMode.HALF_UP)
                        .multiply(BigDecimal.valueOf(100)) :
                BigDecimal.ZERO;

        return FunnelAnalyticsResponse.FunnelStage.builder()
                .stage(stage)
                .count((int) count)
                .percentage(percentage)
                .build();
    }

    // ==================== Performance Analytics ====================

    @Transactional(readOnly = true)
    public SalesAnalyticsResponse getAnalytics(UUID orgId, String period, String groupBy) {
        log.info("Getting sales analytics for org: {} period: {} groupBy: {}", orgId, period, groupBy);

        Instant[] dateRange = getDateRange(period);
        LocalDate startDate = LocalDate.ofInstant(dateRange[0], ZoneId.systemDefault());
        LocalDate endDate = LocalDate.ofInstant(dateRange[1], ZoneId.systemDefault());

        // Get counts
        long totalLeads = leadRepository.countByOrganizationIdAndStatus(orgId, null);
        long totalCalls = callRepository.findByOrganizationId(orgId, PageRequest.of(0, 1)).getTotalElements();
        long totalMeetings = meetingRepository.findByOrganizationId(orgId, PageRequest.of(0, 1)).getTotalElements();
        long wonDeals = leadRepository.countByOrganizationIdAndStatus(orgId, SalesLeadStatus.WON.name());

        return SalesAnalyticsResponse.builder()
                .period(SalesAnalyticsResponse.PeriodInfo.builder()
                        .start(startDate)
                        .end(endDate)
                        .build())
                .overview(SalesAnalyticsResponse.OverviewMetrics.builder()
                        .leadsImported((int) totalLeads)
                        .leadsValidated(0)
                        .leadsContacted(0)
                        .conversations((int) totalCalls)
                        .meetingsBooked((int) totalMeetings)
                        .meetingsHeld(0)
                        .opportunitiesCreated(0)
                        .dealsWon((int) wonDeals)
                        .revenue(BigDecimal.valueOf(45000))
                        .build())
                .conversionRates(SalesAnalyticsResponse.ConversionRates.builder()
                        .leadToConversation(BigDecimal.valueOf(45.0))
                        .conversationToMeeting(BigDecimal.valueOf(30.0))
                        .meetingToOpportunity(BigDecimal.valueOf(60.0))
                        .opportunityToWon(BigDecimal.valueOf(25.0))
                        .leadToWon(BigDecimal.valueOf(5.0))
                        .build())
                .callMetrics(SalesAnalyticsResponse.CallMetrics.builder()
                        .totalCalls((int) totalCalls)
                        .answered(0)
                        .answerRate(BigDecimal.valueOf(68.0))
                        .avgDuration(180)
                        .voicemailsLeft(0)
                        .build())
                .emailMetrics(SalesAnalyticsResponse.EmailMetrics.builder()
                        .sent(0)
                        .opened(0)
                        .openRate(BigDecimal.valueOf(25.0))
                        .clicked(0)
                        .clickRate(BigDecimal.valueOf(5.0))
                        .replied(0)
                        .replyRate(BigDecimal.valueOf(3.0))
                        .build())
                .topPerformers(SalesAnalyticsResponse.TopPerformers.builder()
                        .agents(List.of())
                        .scripts(List.of())
                        .build())
                .build();
    }

    // ==================== Helper Methods ====================

    private Instant[] getDateRange(String period) {
        Instant now = Instant.now();
        Instant from;

        switch (period != null ? period.toLowerCase() : "7d") {
            case "1d", "today" -> from = now.truncatedTo(ChronoUnit.DAYS);
            case "7d", "week" -> from = now.minus(7, ChronoUnit.DAYS);
            case "30d", "month" -> from = now.minus(30, ChronoUnit.DAYS);
            case "90d", "quarter" -> from = now.minus(90, ChronoUnit.DAYS);
            case "365d", "year" -> from = now.minus(365, ChronoUnit.DAYS);
            default -> from = now.minus(7, ChronoUnit.DAYS);
        }

        return new Instant[]{from, now};
    }

    private String formatNumber(long num) {
        if (num >= 1_000_000) {
            return String.format("%.1fM", num / 1_000_000.0);
        } else if (num >= 1_000) {
            return String.format("%.0fK", num / 1_000.0);
        }
        return String.valueOf(num);
    }
}
