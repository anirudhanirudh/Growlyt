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
    public SalesMeetingResponse createMeeting(CreateMeetingRequest request, UUID orgId) {
        log.info("Creating meeting for lead: {}", request.getLeadId());

        SalesLead lead = leadRepository.findById(request.getLeadId())
                .filter(l -> l.getOrganization().getId().equals(orgId))
                .orElseThrow(() -> new IllegalArgumentException("Lead not found: " + request.getLeadId()));

        SalesMeeting entity = mapper.toEntity(request);
        entity.setOrganization(lead.getOrganization());
        entity.setSalesLead(lead);
        entity.setStatus(MeetingStatus.SCHEDULED.name());

        SalesMeeting saved = meetingRepository.save(entity);

        // Update lead status
        lead.setStatus(SalesLeadStatus.MEETING_SCHEDULED.name());
        lead.setStatusChangedAt(Instant.now());
        lead.setNextContactAt(entity.getScheduledAt());
        leadRepository.save(lead);

        log.info("Created meeting: {} for lead: {}", saved.getId(), lead.getId());
        return mapper.toResponse(saved);
    }

    @Transactional
    public SalesMeetingResponse createMeetingFromCall(UUID callId, CreateMeetingRequest request, UUID orgId) {
        log.info("Creating meeting from call: {}", callId);

        VoiceCall call = callRepository.findById(callId)
                .filter(c -> c.getOrganization().getId().equals(orgId))
                .orElseThrow(() -> new IllegalArgumentException("Call not found: " + callId));

        if (request.getLeadId() == null) {
            request.setLeadId(call.getSalesLead().getId());
        }

        SalesMeetingResponse meeting = createMeeting(request, orgId);

        // Update meeting with call reference
        SalesMeeting entity = meetingRepository.findById(meeting.getId()).orElseThrow();
        entity.setSourceCall(call);
        meetingRepository.save(entity);

        // Update call outcome
        call.setOutcome(CallOutcome.MEETING_BOOKED.name());
        callRepository.save(call);

        return mapper.toResponse(entity);
    }

    @Transactional(readOnly = true)
    public SalesMeetingResponse getMeeting(UUID id, UUID orgId) {
        SalesMeeting entity = meetingRepository.findByIdAndOrganizationId(id, orgId)
                .orElseThrow(() -> new IllegalArgumentException("Meeting not found: " + id));
        return mapper.toResponse(entity);
    }

    @Transactional(readOnly = true)
    public Page<SalesMeetingResponse> listMeetings(UUID orgId, UUID leadId, String status,
                                                    Instant from, Instant to, Pageable pageable) {
        Page<SalesMeeting> page;
        if (leadId != null) {
            page = meetingRepository.findBySalesLeadId(leadId, pageable);
        } else {
            page = meetingRepository.findByOrganizationId(orgId, pageable);
        }
        return page.map(mapper::toResponse);
    }

    @Transactional
    public SalesMeetingResponse updateMeeting(UUID id, CreateMeetingRequest request, UUID orgId) {
        SalesMeeting entity = meetingRepository.findByIdAndOrganizationId(id, orgId)
                .orElseThrow(() -> new IllegalArgumentException("Meeting not found: " + id));

        mapper.updateEntity(entity, request);
        SalesMeeting saved = meetingRepository.save(entity);
        return mapper.toResponse(saved);
    }

    // ==================== Meeting Status Management ====================

    @Transactional
    public SalesMeetingResponse rescheduleMeeting(UUID id, RescheduleMeetingRequest request, UUID orgId) {
        log.info("Rescheduling meeting: {}", id);

        SalesMeeting entity = meetingRepository.findByIdAndOrganizationId(id, orgId)
                .orElseThrow(() -> new IllegalArgumentException("Meeting not found: " + id));

        entity.setScheduledAt(request.getScheduledAt());
        if (request.getDurationMinutes() != null) {
            entity.setDurationMinutes(request.getDurationMinutes());
        }

        if (request.getReason() != null) {
            entity.setNotes((entity.getNotes() != null ? entity.getNotes() + "\n" : "") +
                    "Rescheduled: " + request.getReason());
        }

        entity.setStatus(MeetingStatus.RESCHEDULED.name());
        entity.setReminderSent24h(false); // Reset reminder
        entity.setReminderSent1h(false);

        SalesMeeting saved = meetingRepository.save(entity);

        // Update lead
        if (entity.getSalesLead() != null) {
            entity.getSalesLead().setNextContactAt(saved.getScheduledAt());
            leadRepository.save(entity.getSalesLead());
        }

        log.info("Meeting rescheduled: {} to {}", id, request.getScheduledAt());
        return mapper.toResponse(saved);
    }

    @Transactional
    public SalesMeetingResponse cancelMeeting(UUID id, CancelMeetingRequest request, UUID orgId) {
        log.info("Cancelling meeting: {}", id);

        SalesMeeting entity = meetingRepository.findByIdAndOrganizationId(id, orgId)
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
    public SalesMeetingResponse confirmMeeting(UUID id, UUID orgId) {
        SalesMeeting entity = meetingRepository.findByIdAndOrganizationId(id, orgId)
                .orElseThrow(() -> new IllegalArgumentException("Meeting not found: " + id));

        entity.setStatus(MeetingStatus.CONFIRMED.name());
        SalesMeeting saved = meetingRepository.save(entity);

        log.info("Meeting confirmed: {}", id);
        return mapper.toResponse(saved);
    }

    @Transactional
    public SalesMeetingResponse completeMeeting(UUID id, String outcome, String notes, String nextSteps, UUID orgId) {
        log.info("Completing meeting: {}", id);

        SalesMeeting entity = meetingRepository.findByIdAndOrganizationId(id, orgId)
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
                case "DEAL_WON" -> SalesLeadStatus.WON.name();
                case "DEAL_LOST" -> SalesLeadStatus.LOST.name();
                case "FOLLOW_UP" -> SalesLeadStatus.OPPORTUNITY.name();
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
    public SalesMeetingResponse markNoShow(UUID id, UUID orgId) {
        SalesMeeting entity = meetingRepository.findByIdAndOrganizationId(id, orgId)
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
    public AvailabilityResponse getAvailability(UUID orgId, Instant date, Integer durationMinutes, String timezone) {
        log.info("Getting availability for org: {} on date: {}", orgId, date);

        int duration = durationMinutes != null ? durationMinutes : DEFAULT_DURATION_MINUTES;
        ZoneId zone = timezone != null ? ZoneId.of(timezone) : ZoneId.systemDefault();

        // Get the date in the specified timezone
        LocalDate localDate = date.atZone(zone).toLocalDate();

        // Get existing meetings for the day
        Instant dayStart = localDate.atStartOfDay(zone).toInstant();
        Instant dayEnd = localDate.plusDays(1).atStartOfDay(zone).toInstant();

        List<SalesMeeting> existingMeetings = meetingRepository.findMeetingsInDateRange(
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
                    .noneMatch(m -> overlaps(slotStart, slotEnd, m.getScheduledAt(),
                            m.getScheduledAt().plus(m.getDurationMinutes(), ChronoUnit.MINUTES)));

            if (available) {
                availableSlots.add(AvailabilityResponse.TimeSlot.builder()
                        .start(slotStart.toString())
                        .end(slotEnd.toString())
                        .build());
            }

            current = current.plusMinutes(30); // 30-minute intervals
        }

        AvailabilityResponse.DaySlots daySlots = AvailabilityResponse.DaySlots.builder()
                .date(localDate.toString())
                .slots(availableSlots)
                .build();

        return AvailabilityResponse.builder()
                .timezone(zone.getId())
                .availableSlots(List.of(daySlots))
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
        Instant now = Instant.now();
        Instant reminderWindow = now.plus(24, ChronoUnit.HOURS);
        List<SalesMeeting> needsReminder = meetingRepository.findMeetingsNeeding24hReminder(
                now, reminderWindow);

        for (SalesMeeting meeting : needsReminder) {
            try {
                sendReminder(meeting);
                meeting.setReminderSent24h(true);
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
        // Note: Follow-up tracking would need to be added to entity if required
        log.debug("Follow-up check executed");
    }

    // ==================== Upcoming Meetings ====================

    @Transactional(readOnly = true)
    public List<SalesMeetingResponse> getUpcomingMeetings(UUID orgId, int days) {
        Instant now = Instant.now();
        List<SalesMeeting> meetings = meetingRepository.findUpcomingMeetings(orgId, now);
        return mapper.toResponseList(meetings);
    }

    @Transactional(readOnly = true)
    public List<SalesMeetingResponse> getTodaysMeetings(UUID orgId) {
        ZoneId zone = ZoneId.systemDefault();
        LocalDate today = LocalDate.now(zone);

        Instant dayStart = today.atStartOfDay(zone).toInstant();
        Instant dayEnd = today.plusDays(1).atStartOfDay(zone).toInstant();

        List<SalesMeeting> meetings = meetingRepository.findMeetingsInDateRange(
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
