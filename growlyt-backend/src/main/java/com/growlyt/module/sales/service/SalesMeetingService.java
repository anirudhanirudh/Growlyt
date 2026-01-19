package com.growlyt.module.sales.service;

import com.growlyt.module.sales.dto.*;
import com.growlyt.module.sales.entity.*;
import com.growlyt.module.sales.mapper.SalesMeetingMapper;
import com.growlyt.module.sales.repository.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.*;
import java.time.temporal.ChronoUnit;
import java.util.*;

/**
 * Service for Sales Meeting management including scheduling and calendar integration.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class SalesMeetingService {

    private final SalesMeetingRepository meetingRepository;
    private final SalesLeadRepository leadRepository;
    private final VoiceCallRepository callRepository;
    private final SalesMeetingMapper mapper;

    // Default working hours
    private static final int DEFAULT_START_HOUR = 9;
    private static final int DEFAULT_END_HOUR = 17;
    private static final int DEFAULT_DURATION_MINUTES = 30;

    // ==================== Meeting CRUD ====================

    @Transactional
    public SalesMeetingResponse createMeeting(CreateMeetingRequest request, Long orgId) {
        log.info("Creating meeting for lead: {}", request.getLeadId());

        SalesLead lead = leadRepository.findById(request.getLeadId())
                .filter(l -> l.getOrganizationId().equals(orgId))
                .orElseThrow(() -> new IllegalArgumentException("Lead not found: " + request.getLeadId()));

        SalesMeeting entity = mapper.toEntity(request);
        entity.setOrganizationId(orgId);
        entity.setSalesLead(lead);
        entity.setStatus(MeetingStatus.SCHEDULED.name());

        // Calculate end time if not provided
        if (entity.getEndTime() == null && entity.getStartTime() != null) {
            int duration = entity.getDurationMinutes() != null ? entity.getDurationMinutes() : DEFAULT_DURATION_MINUTES;
            entity.setEndTime(entity.getStartTime().plus(duration, ChronoUnit.MINUTES));
        }

        // Set duration if not provided
        if (entity.getDurationMinutes() == null && entity.getStartTime() != null && entity.getEndTime() != null) {
            entity.setDurationMinutes((int) Duration.between(entity.getStartTime(), entity.getEndTime()).toMinutes());
        }

        // Generate meeting URL if virtual
        if ("VIRTUAL".equals(entity.getLocationType()) && entity.getMeetingUrl() == null) {
            entity.setMeetingUrl(generateMeetingUrl(entity));
        }

        SalesMeeting saved = meetingRepository.save(entity);

        // Update lead status
        lead.setStatus(SalesLeadStatus.MEETING_SCHEDULED.name());
        lead.setStatusChangedAt(Instant.now());
        lead.setNextContactAt(entity.getStartTime());
        leadRepository.save(lead);

        log.info("Created meeting: {} for lead: {}", saved.getId(), lead.getId());
        return mapper.toResponse(saved);
    }

    @Transactional
    public SalesMeetingResponse createMeetingFromCall(Long callId, CreateMeetingRequest request, Long orgId) {
        log.info("Creating meeting from call: {}", callId);

        VoiceCall call = callRepository.findById(callId)
                .filter(c -> c.getOrganizationId().equals(orgId))
                .orElseThrow(() -> new IllegalArgumentException("Call not found: " + callId));

        if (request.getLeadId() == null) {
            request.setLeadId(call.getSalesLead().getId());
        }

        SalesMeetingResponse meeting = createMeeting(request, orgId);

        // Update meeting with call reference
        SalesMeeting entity = meetingRepository.findById(meeting.getId()).orElseThrow();
        entity.setBookedByCallId(callId);
        meetingRepository.save(entity);

        // Update call outcome
        call.setOutcome(CallOutcome.MEETING_BOOKED.name());
        callRepository.save(call);

        return mapper.toResponse(entity);
    }

    @Transactional(readOnly = true)
    public SalesMeetingResponse getMeeting(Long id, Long orgId) {
        SalesMeeting entity = meetingRepository.findById(id)
                .filter(m -> m.getOrganizationId().equals(orgId))
                .orElseThrow(() -> new IllegalArgumentException("Meeting not found: " + id));
        return mapper.toResponse(entity);
    }

    @Transactional(readOnly = true)
    public Page<SalesMeetingResponse> listMeetings(Long orgId, Long leadId, String status,
                                                    Instant from, Instant to, Pageable pageable) {
        Page<SalesMeeting> page = meetingRepository.findByFilters(orgId, leadId, status, from, to, pageable);
        return page.map(mapper::toResponse);
    }

    @Transactional
    public SalesMeetingResponse updateMeeting(Long id, CreateMeetingRequest request, Long orgId) {
        SalesMeeting entity = meetingRepository.findById(id)
                .filter(m -> m.getOrganizationId().equals(orgId))
                .orElseThrow(() -> new IllegalArgumentException("Meeting not found: " + id));

        mapper.updateEntity(entity, request);
        SalesMeeting saved = meetingRepository.save(entity);
        return mapper.toResponse(saved);
    }

    // ==================== Meeting Status Management ====================

    @Transactional
    public SalesMeetingResponse rescheduleMeeting(Long id, RescheduleMeetingRequest request, Long orgId) {
        log.info("Rescheduling meeting: {}", id);

        SalesMeeting entity = meetingRepository.findById(id)
                .filter(m -> m.getOrganizationId().equals(orgId))
                .orElseThrow(() -> new IllegalArgumentException("Meeting not found: " + id));

        entity.setStartTime(request.getNewStartTime());
        if (request.getNewEndTime() != null) {
            entity.setEndTime(request.getNewEndTime());
            entity.setDurationMinutes((int) Duration.between(request.getNewStartTime(),
                    request.getNewEndTime()).toMinutes());
        } else {
            int duration = entity.getDurationMinutes() != null ? entity.getDurationMinutes() : DEFAULT_DURATION_MINUTES;
            entity.setEndTime(request.getNewStartTime().plus(duration, ChronoUnit.MINUTES));
        }

        if (request.getReason() != null) {
            entity.setNotes((entity.getNotes() != null ? entity.getNotes() + "\n" : "") +
                    "Rescheduled: " + request.getReason());
        }

        entity.setStatus(MeetingStatus.RESCHEDULED.name());
        entity.setReminderSent(false); // Reset reminder

        SalesMeeting saved = meetingRepository.save(entity);

        // Update lead
        if (entity.getSalesLead() != null) {
            entity.getSalesLead().setNextContactAt(saved.getStartTime());
            leadRepository.save(entity.getSalesLead());
        }

        log.info("Meeting rescheduled: {} to {}", id, request.getNewStartTime());
        return mapper.toResponse(saved);
    }

    @Transactional
    public SalesMeetingResponse cancelMeeting(Long id, CancelMeetingRequest request, Long orgId) {
        log.info("Cancelling meeting: {}", id);

        SalesMeeting entity = meetingRepository.findById(id)
                .filter(m -> m.getOrganizationId().equals(orgId))
                .orElseThrow(() -> new IllegalArgumentException("Meeting not found: " + id));

        entity.setStatus(MeetingStatus.CANCELLED.name());
        if (request.getReason() != null) {
            entity.setNotes((entity.getNotes() != null ? entity.getNotes() + "\n" : "") +
                    "Cancelled: " + request.getReason());
        }

        SalesMeeting saved = meetingRepository.save(entity);

        // Update lead status
        if (entity.getSalesLead() != null) {
            SalesLead lead = entity.getSalesLead();
            lead.setStatus(SalesLeadStatus.QUALIFIED.name()); // Revert to qualified
            lead.setStatusChangedAt(Instant.now());
            lead.setNextContactAt(null);
            leadRepository.save(lead);
        }

        log.info("Meeting cancelled: {}", id);
        return mapper.toResponse(saved);
    }

    @Transactional
    public SalesMeetingResponse confirmMeeting(Long id, Long orgId) {
        SalesMeeting entity = meetingRepository.findById(id)
                .filter(m -> m.getOrganizationId().equals(orgId))
                .orElseThrow(() -> new IllegalArgumentException("Meeting not found: " + id));

        entity.setStatus(MeetingStatus.CONFIRMED.name());
        SalesMeeting saved = meetingRepository.save(entity);

        log.info("Meeting confirmed: {}", id);
        return mapper.toResponse(saved);
    }

    @Transactional
    public SalesMeetingResponse completeMeeting(Long id, String outcome, String notes, String nextSteps, Long orgId) {
        log.info("Completing meeting: {}", id);

        SalesMeeting entity = meetingRepository.findById(id)
                .filter(m -> m.getOrganizationId().equals(orgId))
                .orElseThrow(() -> new IllegalArgumentException("Meeting not found: " + id));

        entity.setStatus(MeetingStatus.COMPLETED.name());
        entity.setOutcome(outcome);
        entity.setNotes(notes);
        entity.setNextSteps(nextSteps);

        SalesMeeting saved = meetingRepository.save(entity);

        // Update lead based on outcome
        if (entity.getSalesLead() != null) {
            SalesLead lead = entity.getSalesLead();
            String newStatus = switch (outcome != null ? outcome.toUpperCase() : "") {
                case "DEAL_WON" -> SalesLeadStatus.CONVERTED.name();
                case "DEAL_LOST" -> SalesLeadStatus.CLOSED_LOST.name();
                case "FOLLOW_UP" -> SalesLeadStatus.NEGOTIATION.name();
                default -> SalesLeadStatus.QUALIFIED.name();
            };
            lead.setStatus(newStatus);
            lead.setStatusChangedAt(Instant.now());
            leadRepository.save(lead);
        }

        log.info("Meeting completed: {} with outcome: {}", id, outcome);
        return mapper.toResponse(saved);
    }

    @Transactional
    public SalesMeetingResponse markNoShow(Long id, Long orgId) {
        SalesMeeting entity = meetingRepository.findById(id)
                .filter(m -> m.getOrganizationId().equals(orgId))
                .orElseThrow(() -> new IllegalArgumentException("Meeting not found: " + id));

        entity.setStatus(MeetingStatus.NO_SHOW.name());
        SalesMeeting saved = meetingRepository.save(entity);

        // Update lead
        if (entity.getSalesLead() != null) {
            SalesLead lead = entity.getSalesLead();
            lead.setStatus(SalesLeadStatus.QUALIFIED.name());
            lead.setStatusChangedAt(Instant.now());
            leadRepository.save(lead);
        }

        log.info("Meeting marked as no-show: {}", id);
        return mapper.toResponse(saved);
    }

    // ==================== Availability ====================

    @Transactional(readOnly = true)
    public AvailabilityResponse getAvailability(Long orgId, Instant date, Integer durationMinutes, String timezone) {
        log.info("Getting availability for org: {} on date: {}", orgId, date);

        int duration = durationMinutes != null ? durationMinutes : DEFAULT_DURATION_MINUTES;
        ZoneId zone = timezone != null ? ZoneId.of(timezone) : ZoneId.systemDefault();

        // Get the date in the specified timezone
        LocalDate localDate = date.atZone(zone).toLocalDate();

        // Get existing meetings for the day
        Instant dayStart = localDate.atStartOfDay(zone).toInstant();
        Instant dayEnd = localDate.plusDays(1).atStartOfDay(zone).toInstant();

        List<SalesMeeting> existingMeetings = meetingRepository.findByOrganizationIdAndStartTimeBetween(
                orgId, dayStart, dayEnd);

        // Generate available slots
        List<AvailabilityResponse.TimeSlot> availableSlots = new ArrayList<>();

        LocalTime startTime = LocalTime.of(DEFAULT_START_HOUR, 0);
        LocalTime endTime = LocalTime.of(DEFAULT_END_HOUR, 0);

        LocalTime current = startTime;
        while (current.plusMinutes(duration).isBefore(endTime) || current.plusMinutes(duration).equals(endTime)) {
            Instant slotStart = localDate.atTime(current).atZone(zone).toInstant();
            Instant slotEnd = slotStart.plus(duration, ChronoUnit.MINUTES);

            // Check if slot conflicts with existing meetings
            boolean available = existingMeetings.stream()
                    .noneMatch(m -> overlaps(slotStart, slotEnd, m.getStartTime(), m.getEndTime()));

            if (available) {
                availableSlots.add(AvailabilityResponse.TimeSlot.builder()
                        .startTime(slotStart)
                        .endTime(slotEnd)
                        .available(true)
                        .build());
            }

            current = current.plusMinutes(30); // 30-minute intervals
        }

        return AvailabilityResponse.builder()
                .date(date)
                .timezone(zone.getId())
                .durationMinutes(duration)
                .slots(availableSlots)
                .build();
    }

    private boolean overlaps(Instant start1, Instant end1, Instant start2, Instant end2) {
        return start1.isBefore(end2) && end1.isAfter(start2);
    }

    // ==================== Reminders ====================

    @Scheduled(fixedRate = 300000) // Every 5 minutes
    @Transactional
    public void sendReminders() {
        // Find meetings that need reminders (24 hours before)
        Instant reminderWindow = Instant.now().plus(24, ChronoUnit.HOURS);
        List<SalesMeeting> needsReminder = meetingRepository.findNeedingReminder(
                Instant.now(), reminderWindow);

        for (SalesMeeting meeting : needsReminder) {
            try {
                sendReminder(meeting);
                meeting.setReminderSent(true);
                meeting.setReminderSentAt(Instant.now());
                meetingRepository.save(meeting);
                log.info("Reminder sent for meeting: {}", meeting.getId());
            } catch (Exception e) {
                log.error("Failed to send reminder for meeting: {}", meeting.getId(), e);
            }
        }
    }

    private void sendReminder(SalesMeeting meeting) {
        // In production, this would send email/SMS reminder
        log.info("Sending reminder for meeting: {} with {}", meeting.getId(),
                meeting.getSalesLead() != null ? meeting.getSalesLead().getFullName() : "unknown");
    }

    @Scheduled(fixedRate = 3600000) // Every hour
    @Transactional
    public void sendFollowUps() {
        // Find completed meetings that need follow-up (24 hours after)
        Instant followUpWindow = Instant.now().minus(24, ChronoUnit.HOURS);
        List<SalesMeeting> needsFollowUp = meetingRepository.findNeedingFollowUp(followUpWindow);

        for (SalesMeeting meeting : needsFollowUp) {
            try {
                sendFollowUp(meeting);
                meeting.setFollowUpSent(true);
                meeting.setFollowUpSentAt(Instant.now());
                meetingRepository.save(meeting);
                log.info("Follow-up sent for meeting: {}", meeting.getId());
            } catch (Exception e) {
                log.error("Failed to send follow-up for meeting: {}", meeting.getId(), e);
            }
        }
    }

    private void sendFollowUp(SalesMeeting meeting) {
        // In production, this would send follow-up email
        log.info("Sending follow-up for meeting: {}", meeting.getId());
    }

    // ==================== Upcoming Meetings ====================

    @Transactional(readOnly = true)
    public List<SalesMeetingResponse> getUpcomingMeetings(Long orgId, int days) {
        Instant now = Instant.now();
        Instant endDate = now.plus(days, ChronoUnit.DAYS);

        List<SalesMeeting> meetings = meetingRepository.findUpcoming(orgId, now, endDate);
        return mapper.toResponseList(meetings);
    }

    @Transactional(readOnly = true)
    public List<SalesMeetingResponse> getTodaysMeetings(Long orgId) {
        ZoneId zone = ZoneId.systemDefault();
        LocalDate today = LocalDate.now(zone);

        Instant dayStart = today.atStartOfDay(zone).toInstant();
        Instant dayEnd = today.plusDays(1).atStartOfDay(zone).toInstant();

        List<SalesMeeting> meetings = meetingRepository.findByOrganizationIdAndStartTimeBetween(
                orgId, dayStart, dayEnd);
        return mapper.toResponseList(meetings);
    }

    // ==================== Helper Methods ====================

    private String generateMeetingUrl(SalesMeeting meeting) {
        // Generate a unique meeting URL
        String meetingCode = UUID.randomUUID().toString().substring(0, 8);
        return "https://meet.growlyt.com/" + meetingCode;
    }
}
