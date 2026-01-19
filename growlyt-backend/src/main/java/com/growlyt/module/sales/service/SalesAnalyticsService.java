package com.growlyt.module.sales.service;

import com.growlyt.module.sales.dto.*;
import com.growlyt.module.sales.entity.*;
import com.growlyt.module.sales.repository.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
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
    private final EmailOutreachRepository emailRepository;
    private final SalesMeetingRepository meetingRepository;
    private final SalesAnalyticsDailyRepository analyticsRepository;
    private final VoiceAgentRepository agentRepository;
    private final SalesScriptRepository scriptRepository;

    // ==================== Dashboard Overview ====================

    @Transactional(readOnly = true)
    public SalesDashboardResponse getDashboard(Long orgId, String period) {
        log.info("Getting sales dashboard for org: {} period: {}", orgId, period);

        Instant[] dateRange = getDateRange(period);
        Instant from = dateRange[0];
        Instant to = dateRange[1];

        // Calculate metrics
        SalesDashboardResponse.LeadMetrics leadMetrics = calculateLeadMetrics(orgId, from, to);
        SalesDashboardResponse.CallMetrics callMetrics = calculateCallMetrics(orgId, from, to);
        SalesDashboardResponse.EmailMetrics emailMetrics = calculateEmailMetrics(orgId, from, to);
        SalesDashboardResponse.MeetingMetrics meetingMetrics = calculateMeetingMetrics(orgId, from, to);

        // Get trend data
        List<SalesDashboardResponse.DailyMetric> dailyTrend = getDailyTrend(orgId, from, to);

        // Get top performers
        List<SalesDashboardResponse.TopPerformer> topAgents = getTopPerformingAgents(orgId, from, to);
        List<SalesDashboardResponse.TopPerformer> topScripts = getTopPerformingScripts(orgId, from, to);

        return SalesDashboardResponse.builder()
                .period(period)
                .from(from)
                .to(to)
                .leads(leadMetrics)
                .calls(callMetrics)
                .emails(emailMetrics)
                .meetings(meetingMetrics)
                .dailyTrend(dailyTrend)
                .topAgents(topAgents)
                .topScripts(topScripts)
                .build();
    }

    private SalesDashboardResponse.LeadMetrics calculateLeadMetrics(Long orgId, Instant from, Instant to) {
        // Get leads created in period
        long totalLeads = leadRepository.countByOrganizationIdAndCreatedAtBetween(orgId, from, to);

        // Get leads by status
        List<Object[]> statusCounts = leadRepository.countByStatusInPeriod(orgId, from, to);
        Map<String, Long> byStatus = statusCounts.stream()
                .collect(Collectors.toMap(
                        arr -> (String) arr[0],
                        arr -> (Long) arr[1]
                ));

        long qualified = byStatus.getOrDefault(SalesLeadStatus.QUALIFIED.name(), 0L);
        long converted = byStatus.getOrDefault(SalesLeadStatus.CONVERTED.name(), 0L);

        // Calculate conversion rate
        BigDecimal conversionRate = totalLeads > 0 ?
                BigDecimal.valueOf(converted).divide(BigDecimal.valueOf(totalLeads), 4, RoundingMode.HALF_UP)
                        .multiply(BigDecimal.valueOf(100)) :
                BigDecimal.ZERO;

        // Get hot leads
        long hotLeads = leadRepository.countHotLeads(orgId);

        return SalesDashboardResponse.LeadMetrics.builder()
                .total(totalLeads)
                .qualified(qualified)
                .converted(converted)
                .conversionRate(conversionRate)
                .hotLeads(hotLeads)
                .byStatus(byStatus)
                .build();
    }

    private SalesDashboardResponse.CallMetrics calculateCallMetrics(Long orgId, Instant from, Instant to) {
        long totalCalls = callRepository.countByOrganizationIdAndStartedAtBetween(orgId, from, to);
        long connectedCalls = callRepository.countConnectedCalls(orgId, from, to);
        long meetingsBooked = callRepository.countByOutcome(orgId, CallOutcome.MEETING_BOOKED.name(), from, to);

        // Calculate totals
        Integer totalDuration = callRepository.sumDuration(orgId, from, to);
        Integer totalTalkTime = callRepository.sumTalkTime(orgId, from, to);

        BigDecimal connectRate = totalCalls > 0 ?
                BigDecimal.valueOf(connectedCalls).divide(BigDecimal.valueOf(totalCalls), 4, RoundingMode.HALF_UP)
                        .multiply(BigDecimal.valueOf(100)) :
                BigDecimal.ZERO;

        BigDecimal bookingRate = connectedCalls > 0 ?
                BigDecimal.valueOf(meetingsBooked).divide(BigDecimal.valueOf(connectedCalls), 4, RoundingMode.HALF_UP)
                        .multiply(BigDecimal.valueOf(100)) :
                BigDecimal.ZERO;

        int avgDuration = totalCalls > 0 && totalDuration != null ?
                totalDuration / (int) totalCalls : 0;

        return SalesDashboardResponse.CallMetrics.builder()
                .total(totalCalls)
                .connected(connectedCalls)
                .meetingsBooked(meetingsBooked)
                .connectRate(connectRate)
                .bookingRate(bookingRate)
                .totalMinutes(totalDuration != null ? totalDuration / 60 : 0)
                .avgDurationSeconds(avgDuration)
                .build();
    }

    private SalesDashboardResponse.EmailMetrics calculateEmailMetrics(Long orgId, Instant from, Instant to) {
        long totalSent = emailRepository.countByOrganizationIdAndSentAtBetween(orgId, from, to);
        long opened = emailRepository.countOpened(orgId, from, to);
        long clicked = emailRepository.countClicked(orgId, from, to);
        long replied = emailRepository.countReplied(orgId, from, to);
        long bounced = emailRepository.countBounced(orgId, from, to);

        BigDecimal openRate = totalSent > 0 ?
                BigDecimal.valueOf(opened).divide(BigDecimal.valueOf(totalSent), 4, RoundingMode.HALF_UP)
                        .multiply(BigDecimal.valueOf(100)) :
                BigDecimal.ZERO;

        BigDecimal clickRate = totalSent > 0 ?
                BigDecimal.valueOf(clicked).divide(BigDecimal.valueOf(totalSent), 4, RoundingMode.HALF_UP)
                        .multiply(BigDecimal.valueOf(100)) :
                BigDecimal.ZERO;

        BigDecimal replyRate = totalSent > 0 ?
                BigDecimal.valueOf(replied).divide(BigDecimal.valueOf(totalSent), 4, RoundingMode.HALF_UP)
                        .multiply(BigDecimal.valueOf(100)) :
                BigDecimal.ZERO;

        return SalesDashboardResponse.EmailMetrics.builder()
                .totalSent(totalSent)
                .opened(opened)
                .clicked(clicked)
                .replied(replied)
                .bounced(bounced)
                .openRate(openRate)
                .clickRate(clickRate)
                .replyRate(replyRate)
                .build();
    }

    private SalesDashboardResponse.MeetingMetrics calculateMeetingMetrics(Long orgId, Instant from, Instant to) {
        long scheduled = meetingRepository.countByOrganizationIdAndCreatedAtBetween(orgId, from, to);
        long completed = meetingRepository.countByStatus(orgId, MeetingStatus.COMPLETED.name(), from, to);
        long noShow = meetingRepository.countByStatus(orgId, MeetingStatus.NO_SHOW.name(), from, to);
        long cancelled = meetingRepository.countByStatus(orgId, MeetingStatus.CANCELLED.name(), from, to);

        BigDecimal showRate = scheduled > 0 ?
                BigDecimal.valueOf(completed).divide(BigDecimal.valueOf(scheduled), 4, RoundingMode.HALF_UP)
                        .multiply(BigDecimal.valueOf(100)) :
                BigDecimal.ZERO;

        return SalesDashboardResponse.MeetingMetrics.builder()
                .scheduled(scheduled)
                .completed(completed)
                .noShow(noShow)
                .cancelled(cancelled)
                .showRate(showRate)
                .build();
    }

    // ==================== Funnel Analytics ====================

    @Transactional(readOnly = true)
    public FunnelAnalyticsResponse getFunnelAnalytics(Long orgId, String period) {
        log.info("Getting funnel analytics for org: {} period: {}", orgId, period);

        Instant[] dateRange = getDateRange(period);
        Instant from = dateRange[0];
        Instant to = dateRange[1];

        // Get counts at each stage
        long newLeads = leadRepository.countByStatusInPeriod(orgId, SalesLeadStatus.NEW.name(), from, to);
        long validated = leadRepository.countByStatusInPeriod(orgId, SalesLeadStatus.VALIDATED.name(), from, to);
        long enriched = leadRepository.countByStatusInPeriod(orgId, SalesLeadStatus.ENRICHED.name(), from, to);
        long contacted = leadRepository.countByStatusInPeriod(orgId, SalesLeadStatus.CONTACTED.name(), from, to);
        long qualified = leadRepository.countByStatusInPeriod(orgId, SalesLeadStatus.QUALIFIED.name(), from, to);
        long meetingScheduled = leadRepository.countByStatusInPeriod(orgId, SalesLeadStatus.MEETING_SCHEDULED.name(), from, to);
        long negotiation = leadRepository.countByStatusInPeriod(orgId, SalesLeadStatus.NEGOTIATION.name(), from, to);
        long converted = leadRepository.countByStatusInPeriod(orgId, SalesLeadStatus.CONVERTED.name(), from, to);

        List<FunnelAnalyticsResponse.FunnelStage> stages = new ArrayList<>();
        long baseCount = newLeads;

        stages.add(buildFunnelStage("New Leads", newLeads, baseCount));
        stages.add(buildFunnelStage("Validated", validated, baseCount));
        stages.add(buildFunnelStage("Enriched", enriched, baseCount));
        stages.add(buildFunnelStage("Contacted", contacted, baseCount));
        stages.add(buildFunnelStage("Qualified", qualified, baseCount));
        stages.add(buildFunnelStage("Meeting Scheduled", meetingScheduled, baseCount));
        stages.add(buildFunnelStage("Negotiation", negotiation, baseCount));
        stages.add(buildFunnelStage("Converted", converted, baseCount));

        // Calculate overall conversion
        BigDecimal overallConversion = baseCount > 0 ?
                BigDecimal.valueOf(converted).divide(BigDecimal.valueOf(baseCount), 4, RoundingMode.HALF_UP)
                        .multiply(BigDecimal.valueOf(100)) :
                BigDecimal.ZERO;

        return FunnelAnalyticsResponse.builder()
                .period(period)
                .from(from)
                .to(to)
                .stages(stages)
                .overallConversionRate(overallConversion)
                .build();
    }

    private FunnelAnalyticsResponse.FunnelStage buildFunnelStage(String name, long count, long baseCount) {
        BigDecimal rate = baseCount > 0 ?
                BigDecimal.valueOf(count).divide(BigDecimal.valueOf(baseCount), 4, RoundingMode.HALF_UP)
                        .multiply(BigDecimal.valueOf(100)) :
                BigDecimal.ZERO;

        return FunnelAnalyticsResponse.FunnelStage.builder()
                .name(name)
                .count(count)
                .rate(rate)
                .build();
    }

    // ==================== Performance Analytics ====================

    @Transactional(readOnly = true)
    public SalesAnalyticsResponse getAnalytics(Long orgId, String period, String groupBy) {
        log.info("Getting sales analytics for org: {} period: {} groupBy: {}", orgId, period, groupBy);

        Instant[] dateRange = getDateRange(period);
        Instant from = dateRange[0];
        Instant to = dateRange[1];

        // Get daily analytics from pre-aggregated table
        List<SalesAnalyticsDaily> dailyData = analyticsRepository.findByOrganizationIdAndDateBetween(
                orgId, from, to);

        // Aggregate data
        SalesAnalyticsResponse.SummaryMetrics summary = aggregateSummary(dailyData);
        List<SalesAnalyticsResponse.DataPoint> dataPoints = convertToDataPoints(dailyData, groupBy);

        return SalesAnalyticsResponse.builder()
                .period(period)
                .from(from)
                .to(to)
                .groupBy(groupBy)
                .summary(summary)
                .dataPoints(dataPoints)
                .build();
    }

    private SalesAnalyticsResponse.SummaryMetrics aggregateSummary(List<SalesAnalyticsDaily> data) {
        long totalLeads = data.stream().mapToLong(d -> d.getLeadsCreated() != null ? d.getLeadsCreated() : 0).sum();
        long totalCalls = data.stream().mapToLong(d -> d.getCallsMade() != null ? d.getCallsMade() : 0).sum();
        long totalEmails = data.stream().mapToLong(d -> d.getEmailsSent() != null ? d.getEmailsSent() : 0).sum();
        long totalMeetings = data.stream().mapToLong(d -> d.getMeetingsBooked() != null ? d.getMeetingsBooked() : 0).sum();
        long totalConverted = data.stream().mapToLong(d -> d.getLeadsConverted() != null ? d.getLeadsConverted() : 0).sum();

        BigDecimal avgConnectRate = BigDecimal.ZERO;
        BigDecimal avgBookingRate = BigDecimal.ZERO;

        if (!data.isEmpty()) {
            avgConnectRate = data.stream()
                    .map(d -> d.getConnectRate() != null ? d.getConnectRate() : BigDecimal.ZERO)
                    .reduce(BigDecimal.ZERO, BigDecimal::add)
                    .divide(BigDecimal.valueOf(data.size()), 2, RoundingMode.HALF_UP);

            avgBookingRate = data.stream()
                    .map(d -> d.getMeetingBookingRate() != null ? d.getMeetingBookingRate() : BigDecimal.ZERO)
                    .reduce(BigDecimal.ZERO, BigDecimal::add)
                    .divide(BigDecimal.valueOf(data.size()), 2, RoundingMode.HALF_UP);
        }

        return SalesAnalyticsResponse.SummaryMetrics.builder()
                .totalLeads(totalLeads)
                .totalCalls(totalCalls)
                .totalEmails(totalEmails)
                .totalMeetings(totalMeetings)
                .totalConverted(totalConverted)
                .avgConnectRate(avgConnectRate)
                .avgBookingRate(avgBookingRate)
                .build();
    }

    private List<SalesAnalyticsResponse.DataPoint> convertToDataPoints(List<SalesAnalyticsDaily> data, String groupBy) {
        // Group by day by default
        return data.stream()
                .map(d -> SalesAnalyticsResponse.DataPoint.builder()
                        .date(d.getDate())
                        .leads(d.getLeadsCreated() != null ? d.getLeadsCreated().intValue() : 0)
                        .calls(d.getCallsMade() != null ? d.getCallsMade().intValue() : 0)
                        .emails(d.getEmailsSent() != null ? d.getEmailsSent().intValue() : 0)
                        .meetings(d.getMeetingsBooked() != null ? d.getMeetingsBooked().intValue() : 0)
                        .conversions(d.getLeadsConverted() != null ? d.getLeadsConverted().intValue() : 0)
                        .build())
                .collect(Collectors.toList());
    }

    // ==================== Daily Aggregation Job ====================

    @Scheduled(cron = "0 0 1 * * *") // Run at 1 AM daily
    @Transactional
    public void aggregateDailyAnalytics() {
        log.info("Running daily analytics aggregation");

        LocalDate yesterday = LocalDate.now().minusDays(1);
        Instant dayStart = yesterday.atStartOfDay(ZoneId.systemDefault()).toInstant();
        Instant dayEnd = yesterday.plusDays(1).atStartOfDay(ZoneId.systemDefault()).toInstant();

        // Get all organizations with activity
        List<Long> activeOrgs = leadRepository.findActiveOrganizations(dayStart, dayEnd);

        for (Long orgId : activeOrgs) {
            try {
                aggregateForOrganization(orgId, yesterday, dayStart, dayEnd);
            } catch (Exception e) {
                log.error("Failed to aggregate analytics for org: {}", orgId, e);
            }
        }

        log.info("Completed daily analytics aggregation for {} organizations", activeOrgs.size());
    }

    private void aggregateForOrganization(Long orgId, LocalDate date, Instant dayStart, Instant dayEnd) {
        SalesAnalyticsDaily analytics = analyticsRepository
                .findByOrganizationIdAndDate(orgId, dayStart)
                .orElse(SalesAnalyticsDaily.builder()
                        .organizationId(orgId)
                        .date(dayStart)
                        .build());

        // Aggregate leads
        analytics.setLeadsCreated((int) leadRepository.countByOrganizationIdAndCreatedAtBetween(orgId, dayStart, dayEnd));
        analytics.setLeadsValidated((int) leadRepository.countValidatedInPeriod(orgId, dayStart, dayEnd));
        analytics.setLeadsEnriched((int) leadRepository.countEnrichedInPeriod(orgId, dayStart, dayEnd));
        analytics.setLeadsQualified((int) leadRepository.countByStatusInPeriod(orgId, SalesLeadStatus.QUALIFIED.name(), dayStart, dayEnd));
        analytics.setLeadsConverted((int) leadRepository.countByStatusInPeriod(orgId, SalesLeadStatus.CONVERTED.name(), dayStart, dayEnd));

        // Aggregate calls
        analytics.setCallsMade((int) callRepository.countByOrganizationIdAndStartedAtBetween(orgId, dayStart, dayEnd));
        analytics.setCallsConnected((int) callRepository.countConnectedCalls(orgId, dayStart, dayEnd));
        analytics.setCallsDurationSeconds(callRepository.sumDuration(orgId, dayStart, dayEnd));
        analytics.setMeetingsBooked((int) callRepository.countByOutcome(orgId, CallOutcome.MEETING_BOOKED.name(), dayStart, dayEnd));

        // Calculate rates
        if (analytics.getCallsMade() > 0) {
            analytics.setConnectRate(BigDecimal.valueOf(analytics.getCallsConnected())
                    .divide(BigDecimal.valueOf(analytics.getCallsMade()), 4, RoundingMode.HALF_UP)
                    .multiply(BigDecimal.valueOf(100)));
        }

        if (analytics.getCallsConnected() > 0) {
            analytics.setMeetingBookingRate(BigDecimal.valueOf(analytics.getMeetingsBooked())
                    .divide(BigDecimal.valueOf(analytics.getCallsConnected()), 4, RoundingMode.HALF_UP)
                    .multiply(BigDecimal.valueOf(100)));
        }

        // Aggregate emails
        analytics.setEmailsSent((int) emailRepository.countByOrganizationIdAndSentAtBetween(orgId, dayStart, dayEnd));
        analytics.setEmailsOpened((int) emailRepository.countOpened(orgId, dayStart, dayEnd));
        analytics.setEmailsClicked((int) emailRepository.countClicked(orgId, dayStart, dayEnd));
        analytics.setEmailsReplied((int) emailRepository.countReplied(orgId, dayStart, dayEnd));

        if (analytics.getEmailsSent() > 0) {
            analytics.setEmailOpenRate(BigDecimal.valueOf(analytics.getEmailsOpened())
                    .divide(BigDecimal.valueOf(analytics.getEmailsSent()), 4, RoundingMode.HALF_UP)
                    .multiply(BigDecimal.valueOf(100)));
        }

        analyticsRepository.save(analytics);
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

    private List<SalesDashboardResponse.DailyMetric> getDailyTrend(Long orgId, Instant from, Instant to) {
        List<SalesAnalyticsDaily> data = analyticsRepository.findByOrganizationIdAndDateBetween(orgId, from, to);

        return data.stream()
                .map(d -> SalesDashboardResponse.DailyMetric.builder()
                        .date(d.getDate())
                        .leads(d.getLeadsCreated() != null ? d.getLeadsCreated() : 0)
                        .calls(d.getCallsMade() != null ? d.getCallsMade() : 0)
                        .meetings(d.getMeetingsBooked() != null ? d.getMeetingsBooked() : 0)
                        .conversions(d.getLeadsConverted() != null ? d.getLeadsConverted() : 0)
                        .build())
                .collect(Collectors.toList());
    }

    private List<SalesDashboardResponse.TopPerformer> getTopPerformingAgents(Long orgId, Instant from, Instant to) {
        // Get top agents by meetings booked
        List<Object[]> results = callRepository.findTopAgentsByMeetings(orgId, from, to, 5);

        return results.stream()
                .map(arr -> SalesDashboardResponse.TopPerformer.builder()
                        .id(((Number) arr[0]).longValue())
                        .name((String) arr[1])
                        .metric(((Number) arr[2]).longValue())
                        .metricName("Meetings Booked")
                        .build())
                .collect(Collectors.toList());
    }

    private List<SalesDashboardResponse.TopPerformer> getTopPerformingScripts(Long orgId, Instant from, Instant to) {
        // Get top scripts by success rate
        List<Object[]> results = scriptRepository.findTopByPerformance(orgId, 5);

        return results.stream()
                .map(arr -> SalesDashboardResponse.TopPerformer.builder()
                        .id(((Number) arr[0]).longValue())
                        .name((String) arr[1])
                        .metric(arr[2] != null ? ((BigDecimal) arr[2]).longValue() : 0)
                        .metricName("Success Rate %")
                        .build())
                .collect(Collectors.toList());
    }
}
