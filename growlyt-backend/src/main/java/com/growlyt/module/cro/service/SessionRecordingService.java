package com.growlyt.module.cro.service;

import com.growlyt.common.exception.ResourceNotFoundException;
import com.growlyt.module.cro.dto.SessionEventResponse;
import com.growlyt.module.cro.dto.SessionRecordingResponse;
import com.growlyt.module.cro.entity.*;
import com.growlyt.module.cro.repository.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.*;
import java.util.stream.Collectors;

/**
 * Service for session recordings.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class SessionRecordingService {

    private final SessionRecordingRepository recordingRepository;
    private final SessionEventRepository eventRepository;

    /**
     * Get session recordings for a website.
     */
    @Transactional(readOnly = true)
    public Page<SessionRecordingResponse> getRecordings(UUID organizationId, UUID websiteId,
            Boolean converted, Integer minDuration, Integer minFrustration,
            DeviceType deviceType, Instant startDate, Instant endDate, Pageable pageable) {

        Page<SessionRecording> recordings = recordingRepository.findByFilters(
                websiteId, converted, minDuration, minFrustration,
                deviceType, startDate, endDate, pageable);

        return recordings.map(this::mapToResponse);
    }

    /**
     * Get a single recording with events.
     */
    @Transactional(readOnly = true)
    public SessionRecordingResponse getRecording(UUID organizationId, UUID recordingId) {
        SessionRecording recording = recordingRepository.findByIdAndOrganizationId(recordingId, organizationId)
                .orElseThrow(() -> new ResourceNotFoundException("Recording not found"));

        return mapToResponse(recording);
    }

    /**
     * Get events for a recording.
     */
    @Transactional(readOnly = true)
    public List<SessionEventResponse> getRecordingEvents(UUID organizationId, UUID recordingId) {
        SessionRecording recording = recordingRepository.findByIdAndOrganizationId(recordingId, organizationId)
                .orElseThrow(() -> new ResourceNotFoundException("Recording not found"));

        List<SessionEvent> events = eventRepository.findByRecordingIdOrderBySequenceNumberAsc(recordingId);

        return events.stream()
                .map(this::mapEventToResponse)
                .collect(Collectors.toList());
    }

    /**
     * Start or update a session recording.
     */
    @Transactional
    public SessionRecordingResponse startOrUpdateSession(UUID organizationId, UUID websiteId,
            String visitorId, String sessionId, SessionRecordingRequest request) {

        Optional<SessionRecording> existing = recordingRepository.findBySessionId(sessionId);

        SessionRecording recording;
        if (existing.isPresent()) {
            recording = existing.get();
            // Update the recording
            if (request.getExitPage() != null) {
                recording.setExitPage(request.getExitPage());
            }
            if (request.getDurationSeconds() != null) {
                recording.setDurationSeconds(request.getDurationSeconds());
            }
            if (request.getPageCount() != null) {
                recording.setPageCount(request.getPageCount());
            }
            if (request.getConverted() != null) {
                recording.setConverted(request.getConverted());
            }
            if (request.getConversionValue() != null) {
                recording.setConversionValue(request.getConversionValue());
            }
            recording.setEndedAt(Instant.now());
        } else {
            recording = SessionRecording.builder()
                    .organizationId(organizationId)
                    .websiteId(websiteId)
                    .visitorId(visitorId)
                    .sessionId(sessionId)
                    .startedAt(Instant.now())
                    .entryPage(request.getEntryPage())
                    .exitPage(request.getEntryPage())
                    .deviceType(request.getDeviceType())
                    .browser(request.getBrowser())
                    .os(request.getOs())
                    .country(request.getCountry())
                    .city(request.getCity())
                    .pageCount(1)
                    .build();
        }

        recording = recordingRepository.save(recording);
        return mapToResponse(recording);
    }

    /**
     * Add events to a session.
     */
    @Transactional
    public void addEvents(String sessionId, List<SessionEventRequest> eventRequests) {
        SessionRecording recording = recordingRepository.findBySessionId(sessionId)
                .orElseThrow(() -> new ResourceNotFoundException("Recording not found for session: " + sessionId));

        int lastSequence = eventRepository.countByRecordingId(recording.getId()) > 0
                ? recording.getEvents().size()
                : 0;

        List<SessionEvent> events = new ArrayList<>();
        for (SessionEventRequest req : eventRequests) {
            SessionEvent event = SessionEvent.builder()
                    .recording(recording)
                    .sequenceNumber(++lastSequence)
                    .timestampOffset(req.getTimestampOffset())
                    .eventType(req.getEventType())
                    .eventData(req.getEventData() != null ? req.getEventData() : new HashMap<>())
                    .build();

            // Mask sensitive data in event
            maskSensitiveData(event);
            events.add(event);
        }

        eventRepository.saveAll(events);

        // Recalculate frustration score
        recording.getEvents().addAll(events);
        recording.calculateFrustrationScore();
        recordingRepository.save(recording);

        log.debug("Added {} events to session {}", events.size(), sessionId);
    }

    /**
     * Star or unstar a recording.
     */
    @Transactional
    public SessionRecordingResponse toggleStar(UUID organizationId, UUID recordingId) {
        SessionRecording recording = recordingRepository.findByIdAndOrganizationId(recordingId, organizationId)
                .orElseThrow(() -> new ResourceNotFoundException("Recording not found"));

        recording.setIsStarred(!recording.getIsStarred());
        recording = recordingRepository.save(recording);

        return mapToResponse(recording);
    }

    /**
     * Add a tag to a recording.
     */
    @Transactional
    public SessionRecordingResponse addTag(UUID organizationId, UUID recordingId, String tag) {
        SessionRecording recording = recordingRepository.findByIdAndOrganizationId(recordingId, organizationId)
                .orElseThrow(() -> new ResourceNotFoundException("Recording not found"));

        recording.addTag(tag);
        recording = recordingRepository.save(recording);

        return mapToResponse(recording);
    }

    /**
     * Remove a tag from a recording.
     */
    @Transactional
    public SessionRecordingResponse removeTag(UUID organizationId, UUID recordingId, String tag) {
        SessionRecording recording = recordingRepository.findByIdAndOrganizationId(recordingId, organizationId)
                .orElseThrow(() -> new ResourceNotFoundException("Recording not found"));

        recording.removeTag(tag);
        recording = recordingRepository.save(recording);

        return mapToResponse(recording);
    }

    /**
     * Delete a recording.
     */
    @Transactional
    public void deleteRecording(UUID organizationId, UUID recordingId) {
        SessionRecording recording = recordingRepository.findByIdAndOrganizationId(recordingId, organizationId)
                .orElseThrow(() -> new ResourceNotFoundException("Recording not found"));

        recordingRepository.delete(recording);
        log.info("Deleted recording {}", recordingId);
    }

    /**
     * Get starred recordings.
     */
    @Transactional(readOnly = true)
    public List<SessionRecordingResponse> getStarredRecordings(UUID websiteId) {
        return recordingRepository.findByWebsiteIdAndIsStarredTrue(websiteId).stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    /**
     * Get session statistics.
     */
    @Transactional(readOnly = true)
    public Map<String, Object> getSessionStats(UUID websiteId, Instant since) {
        Map<String, Object> stats = new HashMap<>();

        Double avgDuration = recordingRepository.avgDurationSince(websiteId, since);
        long converted = recordingRepository.countConvertedSince(websiteId, since);
        long frustrated = recordingRepository.countFrustratedSince(websiteId, 50, since);

        stats.put("avgDuration", avgDuration != null ? avgDuration : 0);
        stats.put("convertedSessions", converted);
        stats.put("frustratedSessions", frustrated);

        return stats;
    }

    /**
     * Cleanup old recordings.
     */
    @Scheduled(cron = "0 0 3 * * ?") // 3 AM daily
    @Transactional
    public void cleanupOldRecordings() {
        Instant cutoff = Instant.now().minus(30, ChronoUnit.DAYS);
        recordingRepository.deleteByStartedAtBefore(cutoff);
        log.info("Cleaned up recordings before {}", cutoff);
    }

    // Helper DTOs for internal use
    @lombok.Data
    @lombok.Builder
    @lombok.NoArgsConstructor
    @lombok.AllArgsConstructor
    public static class SessionRecordingRequest {
        private String entryPage;
        private String exitPage;
        private DeviceType deviceType;
        private String browser;
        private String os;
        private String country;
        private String city;
        private Integer durationSeconds;
        private Integer pageCount;
        private Boolean converted;
        private BigDecimal conversionValue;
    }

    @lombok.Data
    @lombok.Builder
    @lombok.NoArgsConstructor
    @lombok.AllArgsConstructor
    public static class SessionEventRequest {
        private Integer timestampOffset;
        private SessionEventType eventType;
        private Map<String, Object> eventData;
    }

    // Private helper methods

    private void maskSensitiveData(SessionEvent event) {
        Map<String, Object> data = event.getEventData();
        if (data == null) return;

        // Mask password fields
        if (data.containsKey("value")) {
            Object selector = data.get("selector");
            if (selector != null && selector.toString().contains("password")) {
                data.put("value", "********");
            }
        }

        // Mask credit card numbers
        if (data.containsKey("text")) {
            String text = data.get("text").toString();
            if (text.matches(".*\\d{13,16}.*")) {
                data.put("text", text.replaceAll("\\d{13,16}", "****-****-****-****"));
            }
        }
    }

    private SessionRecordingResponse mapToResponse(SessionRecording recording) {
        return SessionRecordingResponse.builder()
                .id(recording.getId())
                .websiteId(recording.getWebsiteId())
                .visitorId(recording.getVisitorId())
                .sessionId(recording.getSessionId())
                .startedAt(recording.getStartedAt())
                .endedAt(recording.getEndedAt())
                .durationSeconds(recording.getDurationSeconds())
                .pageCount(recording.getPageCount())
                .entryPage(recording.getEntryPage())
                .exitPage(recording.getExitPage())
                .deviceType(recording.getDeviceType())
                .browser(recording.getBrowser())
                .os(recording.getOs())
                .country(recording.getCountry())
                .city(recording.getCity())
                .converted(recording.getConverted())
                .conversionValue(recording.getConversionValue())
                .frustrationScore(recording.getFrustrationScore())
                .isStarred(recording.getIsStarred())
                .tags(recording.getTags())
                .metadata(recording.getMetadata())
                .eventCount(recording.getEvents() != null ? recording.getEvents().size() : 0)
                .build();
    }

    private SessionEventResponse mapEventToResponse(SessionEvent event) {
        return SessionEventResponse.builder()
                .id(event.getId())
                .sequenceNumber(event.getSequenceNumber())
                .timestampOffset(event.getTimestampOffset())
                .eventType(event.getEventType())
                .eventData(event.getEventData())
                .build();
    }
}
