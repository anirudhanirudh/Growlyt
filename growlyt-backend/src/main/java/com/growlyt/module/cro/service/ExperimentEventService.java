package com.growlyt.module.cro.service;

import com.growlyt.common.exception.BusinessException;
import com.growlyt.common.exception.ResourceNotFoundException;
import com.growlyt.module.cro.dto.TrackEventRequest;
import com.growlyt.module.cro.dto.VariantAssignmentResponse;
import com.growlyt.module.cro.entity.*;
import com.growlyt.module.cro.repository.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.security.MessageDigest;
import java.util.*;

/**
 * Service for tracking experiment events.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class ExperimentEventService {

    private final ExperimentRepository experimentRepository;
    private final ExperimentVariantRepository variantRepository;
    private final ExperimentEventRepository eventRepository;
    private final VisitorVariantAssignmentRepository assignmentRepository;
    private final ExperimentService experimentService;

    /**
     * Get variant assignment for a visitor.
     */
    @Transactional
    public VariantAssignmentResponse getVariantAssignment(UUID experimentId, String visitorId) {
        Experiment experiment = experimentRepository.findById(experimentId)
                .orElseThrow(() -> new ResourceNotFoundException("Experiment not found"));

        if (experiment.getStatus() != ExperimentStatus.RUNNING) {
            throw new BusinessException("Experiment is not running");
        }

        // Check existing assignment
        Optional<VisitorVariantAssignment> existingAssignment = assignmentRepository.findByExperimentIdAndVisitorId(experimentId, visitorId);

        if (existingAssignment.isPresent()) {
            ExperimentVariant variant = variantRepository.findById(existingAssignment.get().getVariantId())
                    .orElseThrow(() -> new ResourceNotFoundException("Variant not found"));
            return buildAssignmentResponse(experiment, variant);
        }

        // Assign to a variant based on traffic allocation
        if (!shouldIncludeInExperiment(experiment, visitorId)) {
            return null; // Visitor not included in experiment
        }

        ExperimentVariant assignedVariant = assignVariant(experiment, visitorId);

        // Save assignment
        VisitorVariantAssignment assignment = VisitorVariantAssignment.builder()
                .experimentId(experimentId)
                .visitorId(visitorId)
                .variantId(assignedVariant.getId())
                .build();
        assignmentRepository.save(assignment);

        log.debug("Assigned visitor {} to variant {} in experiment {}", visitorId, assignedVariant.getName(), experimentId);

        return buildAssignmentResponse(experiment, assignedVariant);
    }

    /**
     * Track an experiment event.
     */
    @Transactional
    public void trackEvent(UUID organizationId, TrackEventRequest request) {
        Experiment experiment = experimentRepository.findById(request.getExperimentId())
                .orElseThrow(() -> new ResourceNotFoundException("Experiment not found"));

        if (experiment.getStatus() != ExperimentStatus.RUNNING) {
            log.debug("Ignoring event for non-running experiment {}", request.getExperimentId());
            return;
        }

        // Get visitor's variant assignment
        Optional<VisitorVariantAssignment> assignment = assignmentRepository.findByExperimentIdAndVisitorId(
                request.getExperimentId(), request.getVisitorId());

        if (assignment.isEmpty()) {
            log.debug("No variant assignment found for visitor {}", request.getVisitorId());
            return;
        }

        // Create event
        ExperimentEvent event = ExperimentEvent.builder()
                .experimentId(request.getExperimentId())
                .variantId(assignment.get().getVariantId())
                .visitorId(request.getVisitorId())
                .sessionId(request.getSessionId())
                .eventType(request.getEventType())
                .eventValue(request.getEventValue())
                .pageUrl(request.getPageUrl())
                .metadata(request.getMetadata() != null ? request.getMetadata() : new HashMap<>())
                .build();

        eventRepository.save(event);
        log.debug("Tracked {} event for experiment {}", request.getEventType(), request.getExperimentId());
    }

    /**
     * Track impression for a visitor (called when variant is displayed).
     */
    @Transactional
    public void trackImpression(UUID experimentId, String visitorId, String sessionId, String pageUrl) {
        Optional<VisitorVariantAssignment> assignment = assignmentRepository.findByExperimentIdAndVisitorId(experimentId, visitorId);

        if (assignment.isEmpty()) {
            return;
        }

        // Check if impression already tracked for this visitor
        if (eventRepository.existsByExperimentIdAndVisitorIdAndEventType(experimentId, visitorId, "impression")) {
            return;
        }

        ExperimentEvent event = ExperimentEvent.builder()
                .experimentId(experimentId)
                .variantId(assignment.get().getVariantId())
                .visitorId(visitorId)
                .sessionId(sessionId)
                .eventType("impression")
                .pageUrl(pageUrl)
                .build();

        eventRepository.save(event);
        log.debug("Tracked impression for experiment {} visitor {}", experimentId, visitorId);
    }

    /**
     * Track conversion for a visitor.
     */
    @Transactional
    public void trackConversion(UUID experimentId, String visitorId, String sessionId, java.math.BigDecimal value, Map<String, Object> metadata) {
        Optional<VisitorVariantAssignment> assignment = assignmentRepository.findByExperimentIdAndVisitorId(experimentId, visitorId);

        if (assignment.isEmpty()) {
            return;
        }

        ExperimentEvent event = ExperimentEvent.builder()
                .experimentId(experimentId)
                .variantId(assignment.get().getVariantId())
                .visitorId(visitorId)
                .sessionId(sessionId)
                .eventType("conversion")
                .eventValue(value)
                .metadata(metadata != null ? metadata : new HashMap<>())
                .build();

        eventRepository.save(event);
        log.info("Tracked conversion for experiment {} visitor {} value {}", experimentId, visitorId, value);
    }

    /**
     * Batch track events (high-performance endpoint).
     */
    @Transactional
    public void batchTrackEvents(UUID organizationId, List<TrackEventRequest> requests) {
        List<ExperimentEvent> events = new ArrayList<>();

        for (TrackEventRequest request : requests) {
            Optional<VisitorVariantAssignment> assignment = assignmentRepository.findByExperimentIdAndVisitorId(
                    request.getExperimentId(), request.getVisitorId());

            if (assignment.isEmpty()) {
                continue;
            }

            ExperimentEvent event = ExperimentEvent.builder()
                    .experimentId(request.getExperimentId())
                    .variantId(assignment.get().getVariantId())
                    .visitorId(request.getVisitorId())
                    .sessionId(request.getSessionId())
                    .eventType(request.getEventType())
                    .eventValue(request.getEventValue())
                    .pageUrl(request.getPageUrl())
                    .metadata(request.getMetadata() != null ? request.getMetadata() : new HashMap<>())
                    .build();

            events.add(event);
        }

        if (!events.isEmpty()) {
            eventRepository.saveAll(events);
            log.info("Batch tracked {} events", events.size());
        }
    }

    /**
     * Trigger results calculation asynchronously.
     */
    @Async
    public void triggerResultsCalculation(UUID experimentId) {
        try {
            experimentService.calculateResults(experimentId);
        } catch (Exception e) {
            log.error("Error calculating results for experiment {}", experimentId, e);
        }
    }

    /**
     * Get all active experiments for a visitor on a website.
     */
    @Transactional
    public List<VariantAssignmentResponse> getActiveExperiments(UUID websiteId, String visitorId) {
        List<Experiment> runningExperiments = experimentRepository.findByWebsiteIdAndStatus(websiteId, ExperimentStatus.RUNNING);
        List<VariantAssignmentResponse> assignments = new ArrayList<>();

        for (Experiment experiment : runningExperiments) {
            VariantAssignmentResponse assignment = getVariantAssignment(experiment.getId(), visitorId);
            if (assignment != null) {
                assignments.add(assignment);
            }
        }

        return assignments;
    }

    // Private helper methods

    private boolean shouldIncludeInExperiment(Experiment experiment, String visitorId) {
        // Use consistent hashing to determine if visitor should be included
        int hash = getConsistentHash(experiment.getId().toString() + "_traffic_" + visitorId, 100);
        return hash < experiment.getTrafficAllocation();
    }

    private ExperimentVariant assignVariant(Experiment experiment, String visitorId) {
        List<ExperimentVariant> variants = variantRepository.findByExperimentIdOrderByCreatedAtAsc(experiment.getId());

        if (variants.isEmpty()) {
            throw new BusinessException("No variants found for experiment");
        }

        // Use consistent hashing for variant assignment
        int hash = getConsistentHash(experiment.getId().toString() + "_variant_" + visitorId, 100);

        int cumulativeWeight = 0;
        for (ExperimentVariant variant : variants) {
            cumulativeWeight += variant.getTrafficWeight();
            if (hash < cumulativeWeight) {
                return variant;
            }
        }

        // Fallback to last variant
        return variants.get(variants.size() - 1);
    }

    private int getConsistentHash(String input, int max) {
        try {
            MessageDigest md = MessageDigest.getInstance("MD5");
            byte[] digest = md.digest(input.getBytes());
            int hash = Math.abs(((digest[0] & 0xFF) << 24) | ((digest[1] & 0xFF) << 16) | ((digest[2] & 0xFF) << 8) | (digest[3] & 0xFF));
            return hash % max;
        } catch (Exception e) {
            return Math.abs(input.hashCode()) % max;
        }
    }

    private VariantAssignmentResponse buildAssignmentResponse(Experiment experiment, ExperimentVariant variant) {
        return VariantAssignmentResponse.builder()
                .experimentId(experiment.getId())
                .variantId(variant.getId())
                .variantName(variant.getName())
                .isControl(variant.getIsControl())
                .changes(variant.getChanges())
                .redirectUrl(variant.getRedirectUrl())
                .build();
    }
}
