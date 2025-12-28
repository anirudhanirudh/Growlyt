package com.growlyt.module.cro.service;

import com.growlyt.common.exception.BusinessException;
import com.growlyt.common.exception.ResourceNotFoundException;
import com.growlyt.common.exception.ValidationException;
import com.growlyt.module.cro.dto.*;
import com.growlyt.module.cro.entity.*;
import com.growlyt.module.cro.repository.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Instant;
import java.util.*;
import java.util.stream.Collectors;

/**
 * Service for managing A/B test experiments.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class ExperimentService {

    private final ExperimentRepository experimentRepository;
    private final ExperimentVariantRepository variantRepository;
    private final ExperimentEventRepository eventRepository;
    private final ExperimentResultRepository resultRepository;
    private final VisitorVariantAssignmentRepository assignmentRepository;

    /**
     * Get experiments for an organization.
     */
    @Transactional(readOnly = true)
    public Page<ExperimentResponse> getExperiments(UUID organizationId, ExperimentStatus status, Pageable pageable) {
        Page<Experiment> experiments;
        if (status != null) {
            experiments = experimentRepository.findByOrganizationIdAndStatusOrderByCreatedAtDesc(organizationId, status, pageable);
        } else {
            experiments = experimentRepository.findByOrganizationIdOrderByCreatedAtDesc(organizationId, pageable);
        }
        return experiments.map(this::mapToResponse);
    }

    /**
     * Get a single experiment by ID.
     */
    @Transactional(readOnly = true)
    public ExperimentResponse getExperiment(UUID organizationId, UUID experimentId) {
        Experiment experiment = experimentRepository.findByIdAndOrganizationId(experimentId, organizationId)
                .orElseThrow(() -> new ResourceNotFoundException("Experiment not found"));
        return mapToResponse(experiment);
    }

    /**
     * Create a new experiment.
     */
    @Transactional
    public ExperimentResponse createExperiment(UUID organizationId, UUID userId, CreateExperimentRequest request) {
        // Validate variants
        validateVariants(request.getVariants());

        Experiment experiment = Experiment.builder()
                .organizationId(organizationId)
                .websiteId(request.getWebsiteId())
                .name(request.getName())
                .description(request.getDescription())
                .hypothesis(request.getHypothesis())
                .experimentType(request.getExperimentType() != null ? request.getExperimentType() : ExperimentType.AB)
                .targetPages(request.getTargetPages() != null ? request.getTargetPages() : new ArrayList<>())
                .targetElement(request.getTargetElement())
                .trafficAllocation(request.getTrafficAllocation() != null ? request.getTrafficAllocation() : 100)
                .status(ExperimentStatus.DRAFT)
                .startDate(request.getStartDate())
                .endDate(request.getEndDate())
                .minSampleSize(request.getMinSampleSize() != null ? request.getMinSampleSize() : 1000)
                .confidenceLevel(request.getConfidenceLevel() != null ? request.getConfidenceLevel() : new BigDecimal("0.95"))
                .primaryMetric(request.getPrimaryMetric() != null ? request.getPrimaryMetric() : "conversions")
                .secondaryMetrics(request.getSecondaryMetrics() != null ? request.getSecondaryMetrics() : new ArrayList<>())
                .autoWinner(request.getAutoWinner() != null ? request.getAutoWinner() : false)
                .createdBy(userId)
                .build();

        // Add variants
        for (CreateVariantRequest variantRequest : request.getVariants()) {
            ExperimentVariant variant = ExperimentVariant.builder()
                    .name(variantRequest.getName())
                    .isControl(variantRequest.getIsControl() != null ? variantRequest.getIsControl() : false)
                    .trafficWeight(variantRequest.getTrafficWeight() != null ? variantRequest.getTrafficWeight() : 50)
                    .changes(variantRequest.getChanges() != null ? variantRequest.getChanges() : new ArrayList<>())
                    .redirectUrl(variantRequest.getRedirectUrl())
                    .description(variantRequest.getDescription())
                    .build();
            experiment.addVariant(variant);
        }

        experiment = experimentRepository.save(experiment);
        log.info("Created experiment {} for organization {}", experiment.getId(), organizationId);

        return mapToResponse(experiment);
    }

    /**
     * Update an experiment.
     */
    @Transactional
    public ExperimentResponse updateExperiment(UUID organizationId, UUID experimentId, UpdateExperimentRequest request) {
        Experiment experiment = experimentRepository.findByIdAndOrganizationId(experimentId, organizationId)
                .orElseThrow(() -> new ResourceNotFoundException("Experiment not found"));

        if (experiment.getStatus() == ExperimentStatus.RUNNING) {
            throw new BusinessException("Cannot update a running experiment. Pause it first.");
        }

        if (request.getName() != null) {
            experiment.setName(request.getName());
        }
        if (request.getDescription() != null) {
            experiment.setDescription(request.getDescription());
        }
        if (request.getHypothesis() != null) {
            experiment.setHypothesis(request.getHypothesis());
        }
        if (request.getTargetPages() != null) {
            experiment.setTargetPages(request.getTargetPages());
        }
        if (request.getTargetElement() != null) {
            experiment.setTargetElement(request.getTargetElement());
        }
        if (request.getTrafficAllocation() != null) {
            experiment.setTrafficAllocation(request.getTrafficAllocation());
        }
        if (request.getEndDate() != null) {
            experiment.setEndDate(request.getEndDate());
        }
        if (request.getMinSampleSize() != null) {
            experiment.setMinSampleSize(request.getMinSampleSize());
        }
        if (request.getConfidenceLevel() != null) {
            experiment.setConfidenceLevel(request.getConfidenceLevel());
        }
        if (request.getSecondaryMetrics() != null) {
            experiment.setSecondaryMetrics(request.getSecondaryMetrics());
        }
        if (request.getAutoWinner() != null) {
            experiment.setAutoWinner(request.getAutoWinner());
        }

        experiment = experimentRepository.save(experiment);
        log.info("Updated experiment {}", experimentId);

        return mapToResponse(experiment);
    }

    /**
     * Start an experiment.
     */
    @Transactional
    public ExperimentResponse startExperiment(UUID organizationId, UUID experimentId) {
        Experiment experiment = experimentRepository.findByIdAndOrganizationId(experimentId, organizationId)
                .orElseThrow(() -> new ResourceNotFoundException("Experiment not found"));

        if (!experiment.canStart()) {
            throw new BusinessException("Experiment cannot be started. Ensure it has at least 2 variants, one control, and weights sum to 100.");
        }

        experiment.setStatus(ExperimentStatus.RUNNING);
        experiment.setStartDate(Instant.now());
        experiment = experimentRepository.save(experiment);

        log.info("Started experiment {}", experimentId);
        return mapToResponse(experiment);
    }

    /**
     * Stop/pause an experiment.
     */
    @Transactional
    public ExperimentResponse stopExperiment(UUID organizationId, UUID experimentId) {
        Experiment experiment = experimentRepository.findByIdAndOrganizationId(experimentId, organizationId)
                .orElseThrow(() -> new ResourceNotFoundException("Experiment not found"));

        if (!experiment.canStop()) {
            throw new BusinessException("Experiment is not running");
        }

        experiment.setStatus(ExperimentStatus.PAUSED);
        experiment = experimentRepository.save(experiment);

        log.info("Stopped experiment {}", experimentId);
        return mapToResponse(experiment);
    }

    /**
     * Declare a winner for an experiment.
     */
    @Transactional
    public ExperimentResponse declareWinner(UUID organizationId, UUID experimentId, UUID variantId) {
        Experiment experiment = experimentRepository.findByIdAndOrganizationId(experimentId, organizationId)
                .orElseThrow(() -> new ResourceNotFoundException("Experiment not found"));

        if (!experiment.canDeclareWinner()) {
            throw new BusinessException("Cannot declare winner for this experiment");
        }

        // Verify variant exists
        ExperimentVariant variant = variantRepository.findByIdAndExperimentId(variantId, experimentId)
                .orElseThrow(() -> new ResourceNotFoundException("Variant not found"));

        experiment.setWinnerVariantId(variantId);
        experiment.setStatus(ExperimentStatus.COMPLETED);
        experiment.setEndDate(Instant.now());
        experiment = experimentRepository.save(experiment);

        // Update results to mark winner
        List<ExperimentResult> results = resultRepository.findLatestResultsByExperiment(experimentId);
        for (ExperimentResult result : results) {
            result.setIsWinner(result.getVariantId().equals(variantId));
            resultRepository.save(result);
        }

        log.info("Declared variant {} as winner for experiment {}", variantId, experimentId);
        return mapToResponse(experiment);
    }

    /**
     * Delete an experiment.
     */
    @Transactional
    public void deleteExperiment(UUID organizationId, UUID experimentId) {
        Experiment experiment = experimentRepository.findByIdAndOrganizationId(experimentId, organizationId)
                .orElseThrow(() -> new ResourceNotFoundException("Experiment not found"));

        if (experiment.getStatus() == ExperimentStatus.RUNNING) {
            throw new BusinessException("Cannot delete a running experiment");
        }

        experimentRepository.delete(experiment);
        log.info("Deleted experiment {}", experimentId);
    }

    /**
     * Add a variant to an experiment.
     */
    @Transactional
    public ExperimentResponse addVariant(UUID organizationId, UUID experimentId, CreateVariantRequest request) {
        Experiment experiment = experimentRepository.findByIdAndOrganizationId(experimentId, organizationId)
                .orElseThrow(() -> new ResourceNotFoundException("Experiment not found"));

        if (experiment.getStatus() == ExperimentStatus.RUNNING) {
            throw new BusinessException("Cannot add variants to a running experiment");
        }

        ExperimentVariant variant = ExperimentVariant.builder()
                .name(request.getName())
                .isControl(request.getIsControl() != null ? request.getIsControl() : false)
                .trafficWeight(request.getTrafficWeight() != null ? request.getTrafficWeight() : 50)
                .changes(request.getChanges() != null ? request.getChanges() : new ArrayList<>())
                .redirectUrl(request.getRedirectUrl())
                .description(request.getDescription())
                .build();
        experiment.addVariant(variant);

        experiment = experimentRepository.save(experiment);
        log.info("Added variant to experiment {}", experimentId);

        return mapToResponse(experiment);
    }

    /**
     * Update a variant.
     */
    @Transactional
    public ExperimentResponse updateVariant(UUID organizationId, UUID experimentId, UUID variantId, CreateVariantRequest request) {
        Experiment experiment = experimentRepository.findByIdAndOrganizationId(experimentId, organizationId)
                .orElseThrow(() -> new ResourceNotFoundException("Experiment not found"));

        if (experiment.getStatus() == ExperimentStatus.RUNNING) {
            throw new BusinessException("Cannot update variants of a running experiment");
        }

        ExperimentVariant variant = variantRepository.findByIdAndExperimentId(variantId, experimentId)
                .orElseThrow(() -> new ResourceNotFoundException("Variant not found"));

        if (request.getName() != null) {
            variant.setName(request.getName());
        }
        if (request.getIsControl() != null) {
            variant.setIsControl(request.getIsControl());
        }
        if (request.getTrafficWeight() != null) {
            variant.setTrafficWeight(request.getTrafficWeight());
        }
        if (request.getChanges() != null) {
            variant.setChanges(request.getChanges());
        }
        if (request.getRedirectUrl() != null) {
            variant.setRedirectUrl(request.getRedirectUrl());
        }
        if (request.getDescription() != null) {
            variant.setDescription(request.getDescription());
        }

        variantRepository.save(variant);
        log.info("Updated variant {} in experiment {}", variantId, experimentId);

        return mapToResponse(experimentRepository.findById(experimentId).orElseThrow());
    }

    /**
     * Delete a variant.
     */
    @Transactional
    public void deleteVariant(UUID organizationId, UUID experimentId, UUID variantId) {
        Experiment experiment = experimentRepository.findByIdAndOrganizationId(experimentId, organizationId)
                .orElseThrow(() -> new ResourceNotFoundException("Experiment not found"));

        if (experiment.getStatus() == ExperimentStatus.RUNNING) {
            throw new BusinessException("Cannot delete variants from a running experiment");
        }

        if (experiment.getVariants().size() <= 2) {
            throw new BusinessException("Experiment must have at least 2 variants");
        }

        ExperimentVariant variant = variantRepository.findByIdAndExperimentId(variantId, experimentId)
                .orElseThrow(() -> new ResourceNotFoundException("Variant not found"));

        experiment.removeVariant(variant);
        experimentRepository.save(experiment);
        log.info("Deleted variant {} from experiment {}", variantId, experimentId);
    }

    /**
     * Get experiment results.
     */
    @Transactional(readOnly = true)
    public List<ExperimentResultResponse> getExperimentResults(UUID organizationId, UUID experimentId) {
        Experiment experiment = experimentRepository.findByIdAndOrganizationId(experimentId, organizationId)
                .orElseThrow(() -> new ResourceNotFoundException("Experiment not found"));

        List<ExperimentResult> results = resultRepository.findLatestResultsByExperiment(experimentId);

        return results.stream()
                .map(result -> {
                    ExperimentVariant variant = variantRepository.findById(result.getVariantId())
                            .orElse(null);
                    return ExperimentResultResponse.builder()
                            .id(result.getId())
                            .experimentId(result.getExperimentId())
                            .variantId(result.getVariantId())
                            .variantName(variant != null ? variant.getName() : "Unknown")
                            .isControl(variant != null ? variant.getIsControl() : false)
                            .impressions(result.getImpressions())
                            .conversions(result.getConversions())
                            .conversionRate(result.getConversionRate())
                            .revenue(result.getRevenue())
                            .avgRevenuePerVisitor(result.getAvgRevenuePerVisitor())
                            .confidence(result.getConfidence())
                            .uplift(result.getUplift())
                            .isSignificant(result.getIsSignificant())
                            .isWinner(result.getIsWinner())
                            .calculatedAt(result.getCalculatedAt())
                            .build();
                })
                .collect(Collectors.toList());
    }

    /**
     * Calculate and update experiment results.
     */
    @Transactional
    public void calculateResults(UUID experimentId) {
        Experiment experiment = experimentRepository.findById(experimentId)
                .orElseThrow(() -> new ResourceNotFoundException("Experiment not found"));

        List<ExperimentVariant> variants = variantRepository.findByExperimentIdOrderByCreatedAtAsc(experimentId);
        ExperimentVariant control = variants.stream()
                .filter(ExperimentVariant::getIsControl)
                .findFirst()
                .orElseThrow(() -> new BusinessException("No control variant found"));

        // Get control stats
        long controlImpressions = eventRepository.countUniqueVisitorsByVariant(experimentId, control.getId());
        long controlConversions = eventRepository.countConversionsByVariant(experimentId, control.getId());
        BigDecimal controlRevenue = eventRepository.sumRevenueByVariant(experimentId, control.getId());
        double controlConversionRate = controlImpressions > 0 ? (double) controlConversions / controlImpressions : 0;

        for (ExperimentVariant variant : variants) {
            long impressions = eventRepository.countUniqueVisitorsByVariant(experimentId, variant.getId());
            long conversions = eventRepository.countConversionsByVariant(experimentId, variant.getId());
            BigDecimal revenue = eventRepository.sumRevenueByVariant(experimentId, variant.getId());
            if (revenue == null) revenue = BigDecimal.ZERO;

            double conversionRate = impressions > 0 ? (double) conversions / impressions : 0;
            BigDecimal avgRpv = impressions > 0 ? revenue.divide(BigDecimal.valueOf(impressions), 4, RoundingMode.HALF_UP) : BigDecimal.ZERO;

            // Calculate uplift vs control
            double uplift = controlConversionRate > 0 ? ((conversionRate - controlConversionRate) / controlConversionRate) * 100 : 0;

            // Calculate chi-squared and confidence
            double chiSquared = calculateChiSquared((int) controlImpressions, (int) controlConversions, (int) impressions, (int) conversions);
            double confidence = calculateConfidence(chiSquared);
            boolean isSignificant = confidence >= experiment.getConfidenceLevel().doubleValue();

            ExperimentResult result = ExperimentResult.builder()
                    .experimentId(experimentId)
                    .variantId(variant.getId())
                    .impressions((int) impressions)
                    .conversions((int) conversions)
                    .conversionRate(BigDecimal.valueOf(conversionRate))
                    .revenue(revenue)
                    .avgRevenuePerVisitor(avgRpv)
                    .confidence(BigDecimal.valueOf(confidence))
                    .uplift(BigDecimal.valueOf(uplift))
                    .isSignificant(isSignificant)
                    .isWinner(false)
                    .build();

            resultRepository.save(result);
        }

        // Check for auto-winner
        if (experiment.getAutoWinner()) {
            checkAutoWinner(experiment);
        }

        log.info("Calculated results for experiment {}", experimentId);
    }

    /**
     * Get running experiments for a website.
     */
    @Transactional(readOnly = true)
    public List<ExperimentResponse> getRunningExperiments(UUID websiteId) {
        return experimentRepository.findByWebsiteIdAndStatus(websiteId, ExperimentStatus.RUNNING).stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    // Private helper methods

    private void validateVariants(List<CreateVariantRequest> variants) {
        if (variants == null || variants.size() < 2) {
            throw new ValidationException("At least 2 variants are required");
        }

        long controlCount = variants.stream()
                .filter(v -> v.getIsControl() != null && v.getIsControl())
                .count();
        if (controlCount != 1) {
            throw new ValidationException("Exactly one control variant is required");
        }

        int totalWeight = variants.stream()
                .mapToInt(v -> v.getTrafficWeight() != null ? v.getTrafficWeight() : 50)
                .sum();
        if (totalWeight != 100) {
            throw new ValidationException("Traffic weights must sum to 100, got " + totalWeight);
        }
    }

    private double calculateChiSquared(int controlVisitors, int controlConversions, int variantVisitors, int variantConversions) {
        int totalVisitors = controlVisitors + variantVisitors;
        int totalConversions = controlConversions + variantConversions;

        if (totalVisitors == 0 || totalConversions == 0) {
            return 0;
        }

        double expectedControlConversions = (double) controlVisitors * totalConversions / totalVisitors;
        double expectedVariantConversions = (double) variantVisitors * totalConversions / totalVisitors;
        double expectedControlNon = controlVisitors - expectedControlConversions;
        double expectedVariantNon = variantVisitors - expectedVariantConversions;

        if (expectedControlConversions == 0 || expectedVariantConversions == 0 || expectedControlNon == 0 || expectedVariantNon == 0) {
            return 0;
        }

        return Math.pow(controlConversions - expectedControlConversions, 2) / expectedControlConversions +
               Math.pow(variantConversions - expectedVariantConversions, 2) / expectedVariantConversions +
               Math.pow((controlVisitors - controlConversions) - expectedControlNon, 2) / expectedControlNon +
               Math.pow((variantVisitors - variantConversions) - expectedVariantNon, 2) / expectedVariantNon;
    }

    private double calculateConfidence(double chiSquared) {
        if (chiSquared >= 10.83) return 0.999;
        if (chiSquared >= 6.63) return 0.99;
        if (chiSquared >= 3.84) return 0.95;
        if (chiSquared >= 2.71) return 0.90;
        if (chiSquared >= 1.64) return 0.80;
        return chiSquared / 3.84 * 0.95;
    }

    private void checkAutoWinner(Experiment experiment) {
        List<ExperimentResult> results = resultRepository.findLatestResultsByExperiment(experiment.getId());

        // Find the best performing significant variant
        ExperimentResult winner = null;
        for (ExperimentResult result : results) {
            if (result.getIsSignificant() && result.getConversions() >= experiment.getMinSampleSize() / experiment.getVariants().size()) {
                if (winner == null || result.getConversionRate().compareTo(winner.getConversionRate()) > 0) {
                    winner = result;
                }
            }
        }

        if (winner != null) {
            experiment.setWinnerVariantId(winner.getVariantId());
            experiment.setStatus(ExperimentStatus.COMPLETED);
            experiment.setEndDate(Instant.now());
            experimentRepository.save(experiment);

            winner.setIsWinner(true);
            resultRepository.save(winner);

            log.info("Auto-declared variant {} as winner for experiment {}", winner.getVariantId(), experiment.getId());
        }
    }

    private ExperimentResponse mapToResponse(Experiment experiment) {
        List<ExperimentVariantResponse> variantResponses = experiment.getVariants().stream()
                .map(this::mapVariantToResponse)
                .collect(Collectors.toList());

        return ExperimentResponse.builder()
                .id(experiment.getId())
                .organizationId(experiment.getOrganizationId())
                .websiteId(experiment.getWebsiteId())
                .name(experiment.getName())
                .description(experiment.getDescription())
                .hypothesis(experiment.getHypothesis())
                .experimentType(experiment.getExperimentType())
                .targetPages(experiment.getTargetPages())
                .targetElement(experiment.getTargetElement())
                .trafficAllocation(experiment.getTrafficAllocation())
                .status(experiment.getStatus())
                .startDate(experiment.getStartDate())
                .endDate(experiment.getEndDate())
                .minSampleSize(experiment.getMinSampleSize())
                .confidenceLevel(experiment.getConfidenceLevel())
                .primaryMetric(experiment.getPrimaryMetric())
                .secondaryMetrics(experiment.getSecondaryMetrics())
                .winnerVariantId(experiment.getWinnerVariantId())
                .autoWinner(experiment.getAutoWinner())
                .variants(variantResponses)
                .createdAt(experiment.getCreatedAt())
                .updatedAt(experiment.getUpdatedAt())
                .createdBy(experiment.getCreatedBy())
                .build();
    }

    private ExperimentVariantResponse mapVariantToResponse(ExperimentVariant variant) {
        return ExperimentVariantResponse.builder()
                .id(variant.getId())
                .name(variant.getName())
                .isControl(variant.getIsControl())
                .trafficWeight(variant.getTrafficWeight())
                .changes(variant.getChanges())
                .redirectUrl(variant.getRedirectUrl())
                .description(variant.getDescription())
                .createdAt(variant.getCreatedAt())
                .build();
    }
}
