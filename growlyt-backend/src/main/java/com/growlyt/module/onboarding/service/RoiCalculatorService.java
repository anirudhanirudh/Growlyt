package com.growlyt.module.onboarding.service;

import com.growlyt.common.exception.ResourceNotFoundException;
import com.growlyt.module.onboarding.dto.CalculateRoiRequest;
import com.growlyt.module.onboarding.dto.RoiProjectionResponse;
import com.growlyt.module.onboarding.entity.*;
import com.growlyt.module.onboarding.repository.*;
import com.growlyt.module.organization.entity.Organization;
import com.growlyt.module.organization.repository.OrganizationRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * Service for ROI calculations.
 */
@Service
@Slf4j
public class RoiCalculatorService {

    private final RoiProjectionRepository projectionRepository;
    private final BusinessProfileRepository profileRepository;
    private final IndustryBenchmarkRepository benchmarkRepository;
    private final IndustryRepository industryRepository;
    private final OrganizationRepository organizationRepository;

    public RoiCalculatorService(
            RoiProjectionRepository projectionRepository,
            BusinessProfileRepository profileRepository,
            @Qualifier("onboardingIndustryBenchmarkRepository") IndustryBenchmarkRepository benchmarkRepository,
            IndustryRepository industryRepository,
            OrganizationRepository organizationRepository) {
        this.projectionRepository = projectionRepository;
        this.profileRepository = profileRepository;
        this.benchmarkRepository = benchmarkRepository;
        this.industryRepository = industryRepository;
        this.organizationRepository = organizationRepository;
    }

    // Growlyt pricing by tier (monthly)
    private static final Map<String, BigDecimal> GROWLYT_PRICING = Map.of(
            "STARTER", new BigDecimal("199"),
            "GROWTH", new BigDecimal("499"),
            "SCALE", new BigDecimal("999"),
            "ENTERPRISE", new BigDecimal("2499"),
            "AGENCY", new BigDecimal("4999")
    );

    // Default growth rates if not specified
    private static final BigDecimal DEFAULT_TRAFFIC_GROWTH_3M = new BigDecimal("0.20");
    private static final BigDecimal DEFAULT_TRAFFIC_GROWTH_6M = new BigDecimal("0.45");
    private static final BigDecimal DEFAULT_TRAFFIC_GROWTH_12M = new BigDecimal("0.80");
    private static final BigDecimal DEFAULT_LEAD_GROWTH_3M = new BigDecimal("0.30");
    private static final BigDecimal DEFAULT_LEAD_GROWTH_6M = new BigDecimal("0.60");
    private static final BigDecimal DEFAULT_LEAD_GROWTH_12M = new BigDecimal("1.00");

    /**
     * Calculate ROI projection.
     */
    @Transactional
    public RoiProjectionResponse calculateRoi(CalculateRoiRequest request, UUID organizationId) {
        Organization organization = organizationRepository.findById(organizationId)
                .orElseThrow(() -> new ResourceNotFoundException("Organization not found"));

        BusinessProfile profile = profileRepository.findActiveByOrganizationId(organizationId).orElse(null);

        // Get industry benchmarks
        IndustryBenchmark benchmark = null;
        if (request.getIndustryId() != null) {
            benchmark = benchmarkRepository.findByIndustry_Id(request.getIndustryId()).orElse(null);
        } else if (profile != null && profile.getIndustry() != null) {
            benchmark = benchmarkRepository.findByIndustry_Id(profile.getIndustry().getId()).orElse(null);
        }

        // Use defaults if no benchmarks found
        if (benchmark == null) {
            benchmark = getDefaultBenchmark();
        }

        // Create projection
        RoiProjection projection = new RoiProjection();
        projection.setOrganization(organization);
        projection.setBusinessProfile(profile);

        // Set current state
        int currentTraffic = request.getCurrentMonthlyTraffic() != null ?
                request.getCurrentMonthlyTraffic() : (benchmark.getAvgMonthlyTraffic() != null ? benchmark.getAvgMonthlyTraffic() : 1000);
        int currentLeads = request.getCurrentMonthlyLeads() != null ?
                request.getCurrentMonthlyLeads() : (benchmark.getAvgMonthlyLeads() != null ? benchmark.getAvgMonthlyLeads() : 20);
        BigDecimal conversionRate = request.getCurrentConversionRate() != null ?
                request.getCurrentConversionRate() : (benchmark.getAvgConversionRate() != null ? benchmark.getAvgConversionRate() : new BigDecimal("0.02"));
        BigDecimal customerValue = request.getAverageCustomerValue() != null ?
                request.getAverageCustomerValue() : (benchmark.getAvgCustomerValue() != null ? benchmark.getAvgCustomerValue() : new BigDecimal("500"));
        BigDecimal ltv = request.getCustomerLifetimeValue() != null ?
                request.getCustomerLifetimeValue() : (benchmark.getAvgCustomerLifetimeValue() != null ? benchmark.getAvgCustomerLifetimeValue() : customerValue.multiply(new BigDecimal("3")));

        projection.setCurrentMonthlyTraffic(currentTraffic);
        projection.setCurrentMonthlyLeads(currentLeads);
        projection.setCurrentConversionRate(conversionRate);
        projection.setAverageCustomerValue(customerValue);
        projection.setCustomerLifetimeValue(ltv);
        projection.setCurrentMonthlySpend(request.getCurrentMonthlySpend());

        // Get growth rates from benchmark
        BigDecimal trafficGrowth3m = benchmark.getGrowlytAvgTrafficGrowth() != null ?
                benchmark.getGrowlytAvgTrafficGrowth().divide(new BigDecimal("4"), 4, RoundingMode.HALF_UP) : DEFAULT_TRAFFIC_GROWTH_3M;
        BigDecimal trafficGrowth6m = trafficGrowth3m.multiply(new BigDecimal("2"));
        BigDecimal trafficGrowth12m = benchmark.getGrowlytAvgTrafficGrowth() != null ?
                benchmark.getGrowlytAvgTrafficGrowth() : DEFAULT_TRAFFIC_GROWTH_12M;

        BigDecimal leadGrowth3m = benchmark.getGrowlytAvgLeadGrowth() != null ?
                benchmark.getGrowlytAvgLeadGrowth().divide(new BigDecimal("4"), 4, RoundingMode.HALF_UP) : DEFAULT_LEAD_GROWTH_3M;
        BigDecimal leadGrowth6m = leadGrowth3m.multiply(new BigDecimal("2"));
        BigDecimal leadGrowth12m = benchmark.getGrowlytAvgLeadGrowth() != null ?
                benchmark.getGrowlytAvgLeadGrowth() : DEFAULT_LEAD_GROWTH_12M;

        // Calculate projections
        Map<String, Object> projections = new HashMap<>();

        // 3 Month projection
        Map<String, Object> month3 = calculateProjection(currentTraffic, currentLeads, conversionRate,
                customerValue, trafficGrowth3m, leadGrowth3m);
        projections.put("month_3", month3);

        // 6 Month projection
        Map<String, Object> month6 = calculateProjection(currentTraffic, currentLeads, conversionRate,
                customerValue, trafficGrowth6m, leadGrowth6m);
        projections.put("month_6", month6);

        // 12 Month projection
        Map<String, Object> month12 = calculateProjection(currentTraffic, currentLeads, conversionRate,
                customerValue, trafficGrowth12m, leadGrowth12m);
        projections.put("month_12", month12);

        projection.setProjections(projections);

        // Store industry benchmarks used
        Map<String, Object> benchmarkData = new HashMap<>();
        benchmarkData.put("industryName", benchmark.getIndustryName());
        benchmarkData.put("avgMonthlyTraffic", benchmark.getAvgMonthlyTraffic());
        benchmarkData.put("avgConversionRate", benchmark.getAvgConversionRate());
        benchmarkData.put("avgMonthlyLeads", benchmark.getAvgMonthlyLeads());
        benchmarkData.put("avgTrafficGrowth", benchmark.getGrowlytAvgTrafficGrowth());
        benchmarkData.put("avgLeadGrowth", benchmark.getGrowlytAvgLeadGrowth());
        projection.setIndustryBenchmarks(benchmarkData);

        // Calculate agency costs
        Map<String, Object> agencyCosts = new HashMap<>();
        agencyCosts.put("webAgency", Map.of("low", benchmark.getWebAgencyCostLow(), "high", benchmark.getWebAgencyCostHigh()));
        agencyCosts.put("seoAgency", Map.of("low", benchmark.getSeoAgencyCostLow(), "high", benchmark.getSeoAgencyCostHigh()));
        agencyCosts.put("contentWriters", Map.of("low", benchmark.getContentCostLow(), "high", benchmark.getContentCostHigh()));
        agencyCosts.put("coordinator", Map.of("low", benchmark.getCoordinatorCostLow(), "high", benchmark.getCoordinatorCostHigh()));
        projection.setAgencyCostMonthly(agencyCosts);

        // Growlyt cost
        String tier = request.getPricingTier() != null ? request.getPricingTier() : "GROWTH";
        BigDecimal growlytCost = GROWLYT_PRICING.getOrDefault(tier, GROWLYT_PRICING.get("GROWTH"));
        projection.setGrowlytCostMonthly(growlytCost);

        // Calculate savings
        BigDecimal totalAgencyLow = benchmark.getTotalAgencyCostLow();
        BigDecimal totalAgencyHigh = benchmark.getTotalAgencyCostHigh();
        BigDecimal monthlySavingsLow = totalAgencyLow.subtract(growlytCost);
        BigDecimal monthlySavingsHigh = totalAgencyHigh.subtract(growlytCost);
        projection.setAnnualSavingsLow(monthlySavingsLow.multiply(new BigDecimal("12")));
        projection.setAnnualSavingsHigh(monthlySavingsHigh.multiply(new BigDecimal("12")));

        // Calculate ROI metrics
        BigDecimal year1Revenue = ((Number) month12.get("projectedRevenue")).doubleValue() > 0 ?
                new BigDecimal(month12.get("projectedRevenue").toString()) : BigDecimal.ZERO;
        BigDecimal year1Cost = growlytCost.multiply(new BigDecimal("12"));
        BigDecimal netGain = year1Revenue.subtract(year1Cost);

        projection.setYear1Value(year1Revenue);
        projection.setYear1Cost(year1Cost);
        projection.setNetGain(netGain);

        if (year1Cost.compareTo(BigDecimal.ZERO) > 0) {
            BigDecimal roi = netGain.divide(year1Cost, 4, RoundingMode.HALF_UP).multiply(new BigDecimal("100"));
            projection.setEstimatedRoiPercent(roi);
        }

        // Payback period
        if (netGain.compareTo(BigDecimal.ZERO) > 0) {
            double monthlyNetGain = netGain.doubleValue() / 12;
            if (monthlyNetGain > 0) {
                projection.setPaybackPeriodMonths((int) Math.ceil(year1Cost.doubleValue() / monthlyNetGain));
                projection.setBreakEvenMonth(projection.getPaybackPeriodMonths());
            }
        }

        projection = projectionRepository.save(projection);
        log.info("Created ROI projection {} for organization {}", projection.getId(), organizationId);

        return toResponse(projection);
    }

    /**
     * Get the latest ROI projection.
     */
    @Transactional(readOnly = true)
    public RoiProjectionResponse getLatestProjection(UUID organizationId) {
        RoiProjection projection = projectionRepository.findLatestByOrganizationId(organizationId)
                .orElseThrow(() -> new ResourceNotFoundException("No ROI projection found"));

        return toResponse(projection);
    }

    /**
     * Get industry benchmarks.
     */
    @Transactional(readOnly = true)
    public RoiProjectionResponse.BenchmarkDto getBenchmarks(UUID industryId) {
        IndustryBenchmark benchmark = benchmarkRepository.findByIndustry_Id(industryId)
                .orElse(getDefaultBenchmark());

        return RoiProjectionResponse.BenchmarkDto.builder()
                .industryName(benchmark.getIndustryName())
                .avgMonthlyTraffic(benchmark.getAvgMonthlyTraffic())
                .avgConversionRate(benchmark.getAvgConversionRate())
                .avgMonthlyLeads(benchmark.getAvgMonthlyLeads())
                .avgCustomerValue(benchmark.getAvgCustomerValue())
                .avgTrafficGrowth(benchmark.getGrowlytAvgTrafficGrowth())
                .avgLeadGrowth(benchmark.getGrowlytAvgLeadGrowth())
                .build();
    }

    private Map<String, Object> calculateProjection(int currentTraffic, int currentLeads,
                                                    BigDecimal conversionRate, BigDecimal customerValue,
                                                    BigDecimal trafficGrowth, BigDecimal leadGrowth) {
        int projectedTraffic = (int) (currentTraffic * (1 + trafficGrowth.doubleValue()));
        int projectedLeads = (int) (currentLeads * (1 + leadGrowth.doubleValue()));
        int projectedCustomers = (int) (projectedLeads * conversionRate.doubleValue());
        BigDecimal projectedRevenue = customerValue.multiply(new BigDecimal(projectedCustomers));

        Map<String, Object> projection = new HashMap<>();
        projection.put("projectedTraffic", projectedTraffic);
        projection.put("projectedLeads", projectedLeads);
        projection.put("projectedCustomers", projectedCustomers);
        projection.put("projectedRevenue", projectedRevenue);
        projection.put("trafficGrowthPercent", trafficGrowth.multiply(new BigDecimal("100")));
        projection.put("leadGrowthPercent", leadGrowth.multiply(new BigDecimal("100")));

        return projection;
    }

    private IndustryBenchmark getDefaultBenchmark() {
        IndustryBenchmark benchmark = new IndustryBenchmark();
        benchmark.setAvgMonthlyTraffic(5000);
        benchmark.setAvgConversionRate(new BigDecimal("0.025"));
        benchmark.setAvgMonthlyLeads(50);
        benchmark.setAvgCustomerValue(new BigDecimal("1000"));
        benchmark.setAvgCustomerLifetimeValue(new BigDecimal("3000"));
        benchmark.setGrowlytAvgTrafficGrowth(new BigDecimal("0.50"));
        benchmark.setGrowlytAvgLeadGrowth(new BigDecimal("0.65"));
        benchmark.setWebAgencyCostLow(new BigDecimal("5000"));
        benchmark.setWebAgencyCostHigh(new BigDecimal("15000"));
        benchmark.setSeoAgencyCostLow(new BigDecimal("2000"));
        benchmark.setSeoAgencyCostHigh(new BigDecimal("8000"));
        benchmark.setContentCostLow(new BigDecimal("2500"));
        benchmark.setContentCostHigh(new BigDecimal("7000"));
        benchmark.setCoordinatorCostLow(new BigDecimal("4000"));
        benchmark.setCoordinatorCostHigh(new BigDecimal("7000"));
        return benchmark;
    }

    @SuppressWarnings("unchecked")
    private RoiProjectionResponse toResponse(RoiProjection projection) {
        RoiProjectionResponse.RoiProjectionResponseBuilder builder = RoiProjectionResponse.builder()
                .id(projection.getId())
                .organizationId(projection.getOrganizationId())
                .businessProfileId(projection.getBusinessProfile() != null ? projection.getBusinessProfile().getId() : null)
                .currentState(RoiProjectionResponse.CurrentStateDto.builder()
                        .currentMonthlySpend(projection.getCurrentMonthlySpend())
                        .currentMonthlyTraffic(projection.getCurrentMonthlyTraffic())
                        .currentMonthlyLeads(projection.getCurrentMonthlyLeads())
                        .currentConversionRate(projection.getCurrentConversionRate())
                        .averageCustomerValue(projection.getAverageCustomerValue())
                        .customerLifetimeValue(projection.getCustomerLifetimeValue())
                        .build())
                .createdAt(projection.getCreatedAt())
                .updatedAt(projection.getUpdatedAt());

        // Map benchmarks
        if (projection.getIndustryBenchmarks() != null) {
            Map<String, Object> bench = projection.getIndustryBenchmarks();
            builder.industryBenchmarks(RoiProjectionResponse.BenchmarkDto.builder()
                    .industryName((String) bench.get("industryName"))
                    .avgMonthlyTraffic(getIntValue(bench.get("avgMonthlyTraffic")))
                    .avgConversionRate(getBigDecimalValue(bench.get("avgConversionRate")))
                    .avgMonthlyLeads(getIntValue(bench.get("avgMonthlyLeads")))
                    .avgTrafficGrowth(getBigDecimalValue(bench.get("avgTrafficGrowth")))
                    .avgLeadGrowth(getBigDecimalValue(bench.get("avgLeadGrowth")))
                    .build());
        }

        // Map projections
        if (projection.getProjections() != null) {
            Map<String, Object> projections = projection.getProjections();
            if (projections.get("month_3") != null) {
                builder.month3(mapProjection((Map<String, Object>) projections.get("month_3")));
            }
            if (projections.get("month_6") != null) {
                builder.month6(mapProjection((Map<String, Object>) projections.get("month_6")));
            }
            if (projections.get("month_12") != null) {
                builder.month12(mapProjection((Map<String, Object>) projections.get("month_12")));
            }
        }

        // Map cost comparison
        if (projection.getAgencyCostMonthly() != null) {
            Map<String, Object> costs = projection.getAgencyCostMonthly();
            RoiProjectionResponse.CostComparisonDto.CostComparisonDtoBuilder costBuilder = RoiProjectionResponse.CostComparisonDto.builder()
                    .growlytMonthlyCost(projection.getGrowlytCostMonthly())
                    .annualSavingsLow(projection.getAnnualSavingsLow())
                    .annualSavingsHigh(projection.getAnnualSavingsHigh());

            if (costs.get("webAgency") instanceof Map) {
                costBuilder.webAgency(mapAgencyCost((Map<String, Object>) costs.get("webAgency")));
            }
            if (costs.get("seoAgency") instanceof Map) {
                costBuilder.seoAgency(mapAgencyCost((Map<String, Object>) costs.get("seoAgency")));
            }
            if (costs.get("contentWriters") instanceof Map) {
                costBuilder.contentWriters(mapAgencyCost((Map<String, Object>) costs.get("contentWriters")));
            }
            if (costs.get("coordinator") instanceof Map) {
                costBuilder.coordinator(mapAgencyCost((Map<String, Object>) costs.get("coordinator")));
            }

            // Calculate totals
            BigDecimal totalLow = projection.getAnnualSavingsLow() != null ?
                    projection.getAnnualSavingsLow().divide(new BigDecimal("12"), 2, RoundingMode.HALF_UP).add(projection.getGrowlytCostMonthly()) :
                    BigDecimal.ZERO;
            BigDecimal totalHigh = projection.getAnnualSavingsHigh() != null ?
                    projection.getAnnualSavingsHigh().divide(new BigDecimal("12"), 2, RoundingMode.HALF_UP).add(projection.getGrowlytCostMonthly()) :
                    BigDecimal.ZERO;
            costBuilder.totalAgencyCostLow(totalLow);
            costBuilder.totalAgencyCostHigh(totalHigh);

            if (projection.getAnnualSavingsLow() != null && projection.getAnnualSavingsHigh() != null) {
                costBuilder.monthlySavingsLow(projection.getAnnualSavingsLow().divide(new BigDecimal("12"), 2, RoundingMode.HALF_UP));
                costBuilder.monthlySavingsHigh(projection.getAnnualSavingsHigh().divide(new BigDecimal("12"), 2, RoundingMode.HALF_UP));
            }

            builder.costComparison(costBuilder.build());
        }

        // Map ROI metrics
        builder.roiMetrics(RoiProjectionResponse.RoiMetricsDto.builder()
                .estimatedRoiPercent(projection.getEstimatedRoiPercent())
                .formattedRoi(projection.getFormattedRoi())
                .paybackPeriodMonths(projection.getPaybackPeriodMonths())
                .breakEvenMonth(projection.getBreakEvenMonth())
                .year1Value(projection.getYear1Value())
                .year1Cost(projection.getYear1Cost())
                .netGain(projection.getNetGain())
                .positiveRoi(projection.hasPositiveRoi())
                .build());

        return builder.build();
    }

    private RoiProjectionResponse.ProjectionDto mapProjection(Map<String, Object> data) {
        return RoiProjectionResponse.ProjectionDto.builder()
                .projectedTraffic(getIntValue(data.get("projectedTraffic")))
                .projectedLeads(getIntValue(data.get("projectedLeads")))
                .projectedCustomers(getIntValue(data.get("projectedCustomers")))
                .projectedRevenue(getBigDecimalValue(data.get("projectedRevenue")))
                .trafficGrowthPercent(getBigDecimalValue(data.get("trafficGrowthPercent")))
                .leadGrowthPercent(getBigDecimalValue(data.get("leadGrowthPercent")))
                .build();
    }

    private RoiProjectionResponse.AgencyCostDto mapAgencyCost(Map<String, Object> data) {
        return RoiProjectionResponse.AgencyCostDto.builder()
                .low(getBigDecimalValue(data.get("low")))
                .high(getBigDecimalValue(data.get("high")))
                .build();
    }

    private Integer getIntValue(Object value) {
        if (value instanceof Number) {
            return ((Number) value).intValue();
        }
        return null;
    }

    private BigDecimal getBigDecimalValue(Object value) {
        if (value instanceof BigDecimal) {
            return (BigDecimal) value;
        } else if (value instanceof Number) {
            return BigDecimal.valueOf(((Number) value).doubleValue());
        }
        return null;
    }
}
