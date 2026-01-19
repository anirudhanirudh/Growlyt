package com.growlyt.module.sales.mapper;

import com.growlyt.module.sales.dto.CreateMeetingRequest;
import com.growlyt.module.sales.dto.SalesMeetingResponse;
import com.growlyt.module.sales.entity.SalesMeeting;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.stream.Collectors;

/**
 * Mapper for SalesMeeting entity to DTOs.
 */
@Component
public class SalesMeetingMapper {

    public SalesMeetingResponse toResponse(SalesMeeting entity) {
        if (entity == null) return null;

        return SalesMeetingResponse.builder()
                .id(entity.getId())
                .lead(mapLead(entity))
                .type(entity.getType())
                .typeDisplayName(entity.getTypeEnum().getDisplayName())
                .title(entity.getTitle())
                .description(entity.getDescription())
                .scheduling(SalesMeetingResponse.SchedulingInfo.builder()
                        .startTime(entity.getStartTime())
                        .endTime(entity.getEndTime())
                        .timezone(entity.getTimezone())
                        .durationMinutes(entity.getDurationMinutes())
                        .build())
                .location(SalesMeetingResponse.LocationInfo.builder()
                        .type(entity.getLocationType())
                        .address(entity.getLocationAddress())
                        .meetingUrl(entity.getMeetingUrl())
                        .conferenceProvider(entity.getConferenceProvider())
                        .conferenceId(entity.getConferenceId())
                        .build())
                .status(entity.getStatus())
                .statusDisplayName(entity.getStatusEnum().getDisplayName())
                .attendees(entity.getAttendees())
                .calendar(SalesMeetingResponse.CalendarInfo.builder()
                        .provider(entity.getCalendarProvider())
                        .eventId(entity.getCalendarEventId())
                        .calendarId(entity.getCalendarId())
                        .build())
                .reminders(SalesMeetingResponse.ReminderInfo.builder()
                        .reminderSent(Boolean.TRUE.equals(entity.getReminderSent()))
                        .reminderSentAt(entity.getReminderSentAt())
                        .followUpSent(Boolean.TRUE.equals(entity.getFollowUpSent()))
                        .followUpSentAt(entity.getFollowUpSentAt())
                        .build())
                .outcome(SalesMeetingResponse.OutcomeInfo.builder()
                        .notes(entity.getNotes())
                        .outcome(entity.getOutcome())
                        .nextSteps(entity.getNextSteps())
                        .build())
                .bookedByCallId(entity.getBookedByCallId())
                .createdAt(entity.getCreatedAt())
                .updatedAt(entity.getUpdatedAt())
                .build();
    }

    public List<SalesMeetingResponse> toResponseList(List<SalesMeeting> entities) {
        return entities.stream().map(this::toResponse).collect(Collectors.toList());
    }

    public SalesMeeting toEntity(CreateMeetingRequest request) {
        SalesMeeting.SalesMeetingBuilder builder = SalesMeeting.builder()
                .type(request.getType())
                .title(request.getTitle())
                .description(request.getDescription())
                .startTime(request.getStartTime())
                .endTime(request.getEndTime())
                .timezone(request.getTimezone())
                .durationMinutes(request.getDurationMinutes());

        if (request.getLocation() != null) {
            builder.locationType(request.getLocation().getType())
                    .locationAddress(request.getLocation().getAddress())
                    .meetingUrl(request.getLocation().getMeetingUrl())
                    .conferenceProvider(request.getLocation().getConferenceProvider());
        }

        if (request.getAttendees() != null) {
            builder.attendees(request.getAttendees());
        }

        return builder.build();
    }

    public void updateEntity(SalesMeeting entity, CreateMeetingRequest request) {
        if (request.getType() != null) entity.setType(request.getType());
        if (request.getTitle() != null) entity.setTitle(request.getTitle());
        if (request.getDescription() != null) entity.setDescription(request.getDescription());
        if (request.getStartTime() != null) entity.setStartTime(request.getStartTime());
        if (request.getEndTime() != null) entity.setEndTime(request.getEndTime());
        if (request.getTimezone() != null) entity.setTimezone(request.getTimezone());
        if (request.getDurationMinutes() != null) entity.setDurationMinutes(request.getDurationMinutes());

        if (request.getLocation() != null) {
            if (request.getLocation().getType() != null)
                entity.setLocationType(request.getLocation().getType());
            if (request.getLocation().getAddress() != null)
                entity.setLocationAddress(request.getLocation().getAddress());
            if (request.getLocation().getMeetingUrl() != null)
                entity.setMeetingUrl(request.getLocation().getMeetingUrl());
            if (request.getLocation().getConferenceProvider() != null)
                entity.setConferenceProvider(request.getLocation().getConferenceProvider());
        }

        if (request.getAttendees() != null) entity.setAttendees(request.getAttendees());
    }

    private SalesMeetingResponse.LeadSummary mapLead(SalesMeeting entity) {
        if (entity.getSalesLead() == null) return null;

        return SalesMeetingResponse.LeadSummary.builder()
                .id(entity.getSalesLead().getId())
                .name(entity.getSalesLead().getFullName())
                .company(entity.getSalesLead().getCompany())
                .email(entity.getSalesLead().getEmail())
                .build();
    }
}
