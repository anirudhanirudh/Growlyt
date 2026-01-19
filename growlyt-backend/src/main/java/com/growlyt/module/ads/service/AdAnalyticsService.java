package com.growlyt.module.ads.service;

import com.growlyt.module.ads.dto.*;
import com.growlyt.module.ads.entity.*;
import com.growlyt.module.ads.repository.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.*;

@Slf4j
@Service
@RequiredArgsConstructor
public class AdAnalyticsService {

    private final AdCampaignRepository campaignRepository;
    private final AdPerformanceHistoryRepository performanceRepository;
    private final AdSpendDailyRepository spendDailyRepository;
    private final AdPlatformConnectionRepository connectionRepository;

    @Transactional(readOnly = true)
    public AdsDashboardResponse getDashboard(UUID organizationId, LocalDate startDate, LocalDate endDate) {
        if (startDate == null) startDate = LocalDate.now().minusDays(30);
        if (endDate == null) endDate = LocalDate.now();

        // Get campaign stats
        long activeCampaigns = campaignRepository.countByOrganizationIdAndStatus(organizationId, AdStatus.ACTIVE.name());
        long pausedCampaigns = campaignRepository.countByOrganizationIdAndStatus(organizationId, AdStatus.PAUSED.name());
        long draftCampaigns = campaignRepository.countByOrganizationIdAndStatus(organizationId, AdStatus.DRAFT.name());
        long totalCampaigns = activeCampaigns + pausedCampaigns + draftCampaigns +
            campaignRepository.countByOrganizationIdAndStatus(organizationId, AdStatus.COMPLETED.name());

        // Get aggregate metrics
        BigDecimal totalSpend = campaignRepository.sumTotalSpendByOrganizationId(organizationId);
        Long totalImpressions = campaignRepository.sumTotalImpressionsByOrganizationId(organizationId);
        Long totalClicks = campaignRepository.sumTotalClicksByOrganizationId(organizationId);
        BigDecimal totalConversions = campaignRepository.sumTotalConversionsByOrganizationId(organizationId);
        BigDecimal totalRevenue = campaignRepository.sumTotalRevenueByOrganizationId(organizationId);

        if (totalSpend == null) totalSpend = BigDecimal.ZERO;
        if (totalImpressions == null) totalImpressions = 0L;
        if (totalClicks == null) totalClicks = 0L;
        if (totalConversions == null) totalConversions = BigDecimal.ZERO;
        if (totalRevenue == null) totalRevenue = BigDecimal.ZERO;

        BigDecimal roas = totalSpend.compareTo(BigDecimal.ZERO) > 0 ?
            totalRevenue.divide(totalSpend, 2, RoundingMode.HALF_UP) : BigDecimal.ZERO;

        // Platform breakdown
        List<AdsDashboardResponse.PlatformSummary> platformBreakdown = getPlatformBreakdown(organizationId);

        // Spend timeline
        List<AdsDashboardResponse.SpendDataPoint> spendTimeline = getSpendTimeline(organizationId, startDate, endDate);

        // Top campaigns
        List<AdsDashboardResponse.CampaignSummary> topCampaigns = getTopCampaigns(organizationId);

        // AI Recommendations
        List<AdsDashboardResponse.AiRecommendation> recommendations = generateRecommendations(
            organizationId, totalSpend, roas, (int) activeCampaigns);

        return AdsDashboardResponse.builder()
            .totalSpend(totalSpend)
            .totalSpendChange(BigDecimal.ZERO) // Would calculate from previous period
            .totalImpressions(totalImpressions)
            .totalImpressionsChange(0L)
            .totalClicks(totalClicks)
            .totalClicksChange(0L)
            .totalConversions(totalConversions)
            .totalConversionsChange(BigDecimal.ZERO)
            .totalRevenue(totalRevenue)
            .totalRevenueChange(BigDecimal.ZERO)
            .roas(roas)
            .roasChange(BigDecimal.ZERO)
            .activeCampaigns((int) activeCampaigns)
            .pausedCampaigns((int) pausedCampaigns)
            .draftCampaigns((int) draftCampaigns)
            .totalCampaigns((int) totalCampaigns)
            .platformBreakdown(platformBreakdown)
            .spendTimeline(spendTimeline)
            .topCampaigns(topCampaigns)
            .recommendations(recommendations)
            .build();
    }

    @Transactional(readOnly = true)
    public AdAnalyticsResponse getAnalytics(UUID organizationId, LocalDate startDate, LocalDate endDate) {
        if (startDate == null) startDate = LocalDate.now().minusDays(30);
        if (endDate == null) endDate = LocalDate.now();

        // Get daily aggregates
        List<Object[]> dailyData = performanceRepository.getDailyAggregates(organizationId, startDate, endDate);
        List<AdAnalyticsResponse.DailyMetrics> timeline = new ArrayList<>();

        BigDecimal totalSpend = BigDecimal.ZERO;
        Long totalImpressions = 0L;
        Long totalClicks = 0L;
        BigDecimal totalConversions = BigDecimal.ZERO;
        BigDecimal totalRevenue = BigDecimal.ZERO;

        for (Object[] row : dailyData) {
            LocalDate date = (LocalDate) row[0];
            BigDecimal spend = row[1] != null ? (BigDecimal) row[1] : BigDecimal.ZERO;
            Long impressions = row[2] != null ? ((Number) row[2]).longValue() : 0L;
            Long clicks = row[3] != null ? ((Number) row[3]).longValue() : 0L;
            BigDecimal conversions = row[4] != null ? (BigDecimal) row[4] : BigDecimal.ZERO;
            BigDecimal conversionValue = row[5] != null ? (BigDecimal) row[5] : BigDecimal.ZERO;

            totalSpend = totalSpend.add(spend);
            totalImpressions += impressions;
            totalClicks += clicks;
            totalConversions = totalConversions.add(conversions);
            totalRevenue = totalRevenue.add(conversionValue);

            BigDecimal ctr = impressions > 0 ?
                BigDecimal.valueOf(clicks).divide(BigDecimal.valueOf(impressions), 6, RoundingMode.HALF_UP) :
                BigDecimal.ZERO;
            BigDecimal cpc = clicks > 0 ?
                spend.divide(BigDecimal.valueOf(clicks), 4, RoundingMode.HALF_UP) :
                BigDecimal.ZERO;

            timeline.add(AdAnalyticsResponse.DailyMetrics.builder()
                .date(date)
                .spend(spend)
                .impressions(impressions)
                .clicks(clicks)
                .conversions(conversions)
                .revenue(conversionValue)
                .ctr(ctr)
                .cpc(cpc)
                .build());
        }

        // Calculate overall metrics
        BigDecimal avgCtr = totalImpressions > 0 ?
            BigDecimal.valueOf(totalClicks).divide(BigDecimal.valueOf(totalImpressions), 6, RoundingMode.HALF_UP) :
            BigDecimal.ZERO;
        BigDecimal avgCpc = totalClicks > 0 ?
            totalSpend.divide(BigDecimal.valueOf(totalClicks), 4, RoundingMode.HALF_UP) :
            BigDecimal.ZERO;
        BigDecimal avgCpa = totalConversions.compareTo(BigDecimal.ZERO) > 0 ?
            totalSpend.divide(totalConversions, 2, RoundingMode.HALF_UP) :
            BigDecimal.ZERO;
        BigDecimal avgRoas = totalSpend.compareTo(BigDecimal.ZERO) > 0 ?
            totalRevenue.divide(totalSpend, 4, RoundingMode.HALF_UP) :
            BigDecimal.ZERO;

        // Platform breakdown
        List<AdAnalyticsResponse.PlatformMetrics> byPlatform = getPlatformAnalytics(organizationId, startDate, endDate);

        // AI Insights
        List<AdAnalyticsResponse.AiInsight> insights = generateInsights(totalSpend, avgRoas, avgCpa);

        return AdAnalyticsResponse.builder()
            .totalSpend(totalSpend)
            .totalImpressions(totalImpressions)
            .totalClicks(totalClicks)
            .totalConversions(totalConversions)
            .totalRevenue(totalRevenue)
            .avgCtr(avgCtr)
            .avgCpc(avgCpc)
            .avgCpa(avgCpa)
            .avgRoas(avgRoas)
            .byPlatform(byPlatform)
            .timeline(timeline)
            .insights(insights)
            .build();
    }

    @Transactional(readOnly = true)
    public BudgetRecommendationResponse getBudgetRecommendations(UUID organizationId) {
        // Get current spend data
        List<Object[]> platformSpend = spendDailyRepository.getSpendByPlatform(
            organizationId, LocalDate.now().minusDays(30), LocalDate.now());

        BigDecimal totalSpend = BigDecimal.ZERO;
        List<BudgetRecommendationResponse.PlatformAllocation> allocations = new ArrayList<>();

        for (Object[] row : platformSpend) {
            String platform = (String) row[0];
            BigDecimal spend = row[1] != null ? (BigDecimal) row[1] : BigDecimal.ZERO;
            totalSpend = totalSpend.add(spend);

            AdPlatform platformEnum = null;
            try {
                platformEnum = AdPlatform.valueOf(platform);
            } catch (Exception e) {
                // ignore
            }

            allocations.add(BudgetRecommendationResponse.PlatformAllocation.builder()
                .platform(platform)
                .platformDisplayName(platformEnum != null ? platformEnum.getDisplayName() : platform)
                .currentBudget(spend)
                .recommendedBudget(spend) // Would be calculated by AI
                .change(BigDecimal.ZERO)
                .shareOfBudget(0.0)
                .expectedRoas(BigDecimal.valueOf(3.0))
                .build());
        }

        // Calculate share of budget
        for (BudgetRecommendationResponse.PlatformAllocation alloc : allocations) {
            if (totalSpend.compareTo(BigDecimal.ZERO) > 0) {
                alloc.setShareOfBudget(alloc.getCurrentBudget()
                    .divide(totalSpend, 4, RoundingMode.HALF_UP)
                    .multiply(BigDecimal.valueOf(100))
                    .doubleValue());
            }
        }

        // Budget scenarios
        List<BudgetRecommendationResponse.BudgetScenario> scenarios = List.of(
            BudgetRecommendationResponse.BudgetScenario.builder()
                .name("Conservative")
                .spend(totalSpend.multiply(BigDecimal.valueOf(0.8)))
                .expectedConversions(BigDecimal.valueOf(380))
                .expectedCpa(BigDecimal.valueOf(31.58))
                .expectedRoas(BigDecimal.valueOf(3.2))
                .build(),
            BudgetRecommendationResponse.BudgetScenario.builder()
                .name("Current")
                .spend(totalSpend)
                .expectedConversions(BigDecimal.valueOf(450))
                .expectedCpa(BigDecimal.valueOf(33.33))
                .expectedRoas(BigDecimal.valueOf(3.0))
                .build(),
            BudgetRecommendationResponse.BudgetScenario.builder()
                .name("Aggressive")
                .spend(totalSpend.multiply(BigDecimal.valueOf(1.3)))
                .expectedConversions(BigDecimal.valueOf(520))
                .expectedCpa(BigDecimal.valueOf(38.46))
                .expectedRoas(BigDecimal.valueOf(2.5))
                .warning("May have diminishing returns")
                .build()
        );

        return BudgetRecommendationResponse.builder()
            .currentMonthlyBudget(totalSpend)
            .projectedSpend(totalSpend.multiply(BigDecimal.valueOf(0.99)))
            .currentRoas(BigDecimal.valueOf(3.0))
            .currentCpa(BigDecimal.valueOf(33.33))
            .platformAllocations(allocations)
            .scenarios(scenarios)
            .recommendations(List.of())
            .build();
    }

    private List<AdsDashboardResponse.PlatformSummary> getPlatformBreakdown(UUID organizationId) {
        List<Object[]> stats = campaignRepository.getStatsByPlatform(organizationId);
        List<AdPlatformConnection> connections = connectionRepository.findByOrganizationId(organizationId);

        Map<String, Boolean> connectionStatus = new HashMap<>();
        for (AdPlatformConnection conn : connections) {
            connectionStatus.put(conn.getPlatform(), conn.getIsConnected());
        }

        List<AdsDashboardResponse.PlatformSummary> result = new ArrayList<>();
        for (Object[] row : stats) {
            String platform = (String) row[0];
            Long count = ((Number) row[1]).longValue();
            BigDecimal spend = row[2] != null ? (BigDecimal) row[2] : BigDecimal.ZERO;
            BigDecimal conversions = row[3] != null ? (BigDecimal) row[3] : BigDecimal.ZERO;

            AdPlatform platformEnum = null;
            try {
                platformEnum = AdPlatform.valueOf(platform);
            } catch (Exception e) {
                // ignore
            }

            result.add(AdsDashboardResponse.PlatformSummary.builder()
                .platform(platform)
                .platformDisplayName(platformEnum != null ? platformEnum.getDisplayName() : platform)
                .spend(spend)
                .conversions(conversions)
                .campaignCount(count.intValue())
                .isConnected(connectionStatus.getOrDefault(platform, false))
                .build());
        }

        return result;
    }

    private List<AdsDashboardResponse.SpendDataPoint> getSpendTimeline(UUID organizationId,
                                                                        LocalDate startDate, LocalDate endDate) {
        List<Object[]> dailySpend = spendDailyRepository.getDailySpend(organizationId, startDate, endDate);
        List<AdsDashboardResponse.SpendDataPoint> result = new ArrayList<>();

        for (Object[] row : dailySpend) {
            result.add(AdsDashboardResponse.SpendDataPoint.builder()
                .date((LocalDate) row[0])
                .spend(row[1] != null ? (BigDecimal) row[1] : BigDecimal.ZERO)
                .revenue(row[2] != null ? (BigDecimal) row[2] : BigDecimal.ZERO)
                .build());
        }

        return result;
    }

    private List<AdsDashboardResponse.CampaignSummary> getTopCampaigns(UUID organizationId) {
        List<AdCampaign> topCampaigns = campaignRepository.findTop10ByOrganizationIdOrderByTotalSpendDesc(organizationId);
        return topCampaigns.stream().limit(5).map(c -> AdsDashboardResponse.CampaignSummary.builder()
            .id(c.getId().toString())
            .name(c.getName())
            .platform(c.getPlatform())
            .status(c.getStatus())
            .spend(c.getTotalSpend())
            .conversions(c.getTotalConversions())
            .roas(c.getRoas())
            .build()).toList();
    }

    private List<AdAnalyticsResponse.PlatformMetrics> getPlatformAnalytics(UUID organizationId,
                                                                            LocalDate startDate, LocalDate endDate) {
        List<Object[]> platformData = performanceRepository.getPlatformAggregates(organizationId, startDate, endDate);
        List<AdAnalyticsResponse.PlatformMetrics> result = new ArrayList<>();

        for (Object[] row : platformData) {
            String platform = (String) row[0];
            BigDecimal spend = row[1] != null ? (BigDecimal) row[1] : BigDecimal.ZERO;
            Long impressions = row[2] != null ? ((Number) row[2]).longValue() : 0L;
            Long clicks = row[3] != null ? ((Number) row[3]).longValue() : 0L;
            BigDecimal conversions = row[4] != null ? (BigDecimal) row[4] : BigDecimal.ZERO;
            BigDecimal revenue = row[5] != null ? (BigDecimal) row[5] : BigDecimal.ZERO;

            AdPlatform platformEnum = null;
            try {
                platformEnum = AdPlatform.valueOf(platform);
            } catch (Exception e) {
                // ignore
            }

            result.add(AdAnalyticsResponse.PlatformMetrics.builder()
                .platform(platform)
                .platformDisplayName(platformEnum != null ? platformEnum.getDisplayName() : platform)
                .spend(spend)
                .impressions(impressions)
                .clicks(clicks)
                .conversions(conversions)
                .revenue(revenue)
                .ctr(impressions > 0 ? BigDecimal.valueOf(clicks).divide(BigDecimal.valueOf(impressions), 6, RoundingMode.HALF_UP) : BigDecimal.ZERO)
                .cpc(clicks > 0 ? spend.divide(BigDecimal.valueOf(clicks), 4, RoundingMode.HALF_UP) : BigDecimal.ZERO)
                .roas(spend.compareTo(BigDecimal.ZERO) > 0 ? revenue.divide(spend, 4, RoundingMode.HALF_UP) : BigDecimal.ZERO)
                .build());
        }

        return result;
    }

    private List<AdsDashboardResponse.AiRecommendation> generateRecommendations(UUID organizationId,
                                                                                 BigDecimal totalSpend,
                                                                                 BigDecimal roas,
                                                                                 int activeCampaigns) {
        List<AdsDashboardResponse.AiRecommendation> recommendations = new ArrayList<>();

        if (activeCampaigns == 0) {
            recommendations.add(AdsDashboardResponse.AiRecommendation.builder()
                .type("action")
                .severity("info")
                .title("No active campaigns")
                .description("Create and launch your first campaign to start advertising.")
                .action("Create Campaign")
                .actionUrl("/ads/campaigns/new")
                .build());
        }

        if (roas.compareTo(BigDecimal.valueOf(2.0)) < 0 && totalSpend.compareTo(BigDecimal.valueOf(100)) > 0) {
            recommendations.add(AdsDashboardResponse.AiRecommendation.builder()
                .type("optimization")
                .severity("warning")
                .title("ROAS below target")
                .description("Your return on ad spend is below 2x. Consider optimizing your targeting or creatives.")
                .action("View Recommendations")
                .actionUrl("/ads/optimization")
                .build());
        }

        return recommendations;
    }

    private List<AdAnalyticsResponse.AiInsight> generateInsights(BigDecimal totalSpend,
                                                                  BigDecimal avgRoas,
                                                                  BigDecimal avgCpa) {
        List<AdAnalyticsResponse.AiInsight> insights = new ArrayList<>();

        if (avgRoas.compareTo(BigDecimal.valueOf(3.0)) >= 0) {
            insights.add(AdAnalyticsResponse.AiInsight.builder()
                .type("success")
                .severity("positive")
                .title("Strong ROAS Performance")
                .description("Your campaigns are generating a healthy return on ad spend.")
                .recommendation("Consider scaling successful campaigns by increasing budget.")
                .build());
        }

        if (avgCpa.compareTo(BigDecimal.valueOf(50)) > 0) {
            insights.add(AdAnalyticsResponse.AiInsight.builder()
                .type("optimization")
                .severity("warning")
                .title("High Cost Per Acquisition")
                .description("Your CPA is above industry average.")
                .recommendation("Review targeting and consider testing new audiences.")
                .build());
        }

        return insights;
    }
}
