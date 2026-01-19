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
                .meetingType(entity.getMeetingType())
                .meetingTypeDisplayName(entity.getMeetingTypeEnum() != null ?
                        entity.getMeetingTypeEnum().getDisplayName() : null)
                .title(entity.getTitle())
                .description(entity.getDescription())
                .timing(SalesMeetingResponse.TimingInfo.builder()
                        .scheduledAt(entity.getScheduledAt())
                        .durationMinutes(entity.getDurationMinutes())
                        .timezone(entity.getTimezone())
                        .build())
                .location(SalesMeetingResponse.LocationInfo.builder()
                        .type(entity.getLocationType())
                        .address(entity.getAddress())
                        .meetingUrl(entity.getMeetingUrl())
                        .phoneNumber(entity.getPhoneNumber())
                        .build())
                .status(entity.getStatus())
                .statusDisplayName(entity.getStatusEnum().getDisplayName())
                .confirmedAt(entity.getConfirmedAt())
                .cancelledAt(entity.getCancelledAt())
                .cancellationReason(entity.getCancellationReason())
                .host(SalesMeetingResponse.HostInfo.builder()
                        .userId(entity.getHostUser() != null ? entity.getHostUser().getId() : null)
                        .email(entity.getHostEmail())
                        .build())
                .attendee(SalesMeetingResponse.AttendeeInfo.builder()
                        .email(entity.getAttendeeEmail())
                        .name(entity.getAttendeeName())
                        .build())
                .calendar(SalesMeetingResponse.CalendarInfo.builder()
                        .provider(entity.getCalendarProvider())
                        .eventId(entity.getCalendarEventId())
                        .build())
                .reminders(SalesMeetingResponse.ReminderStatus.builder()
                        .sent24h(Boolean.TRUE.equals(entity.getReminderSent24h()))
                        .sent1h(Boolean.TRUE.equals(entity.getReminderSent1h()))
                        .build())
                .outcome(SalesMeetingResponse.OutcomeInfo.builder()
                        .attended(entity.getAttended())
                        .notes(entity.getNotes())
                        .outcome(entity.getOutcome())
                        .nextSteps(entity.getNextSteps())
                        .build())
                .bookedBy(entity.getBookedBy())
                .sourceCallId(entity.getSourceCall() != null ? entity.getSourceCall().getId() : null)
                .createdAt(entity.getCreatedAt())
                .updatedAt(entity.getUpdatedAt())
                .build();
    }

    public List<SalesMeetingResponse> toResponseList(List<SalesMeeting> entities) {
        return entities.stream().map(this::toResponse).collect(Collectors.toList());
    }

    public SalesMeeting toEntity(CreateMeetingRequest request) {
        SalesMeeting.SalesMeetingBuilder builder = SalesMeeting.builder()
                .meetingType(request.getMeetingType())
                .title(request.getTitle())
                .description(request.getDescription())
                .scheduledAt(request.getScheduledAt())
                .timezone(request.getTimezone())
                .durationMinutes(request.getDurationMinutes())
                .locationType(request.getLocationType())
                .address(request.getAddress())
                .meetingUrl(request.getMeetingUrl())
                .phoneNumber(request.getPhoneNumber());

        return builder.build();
    }

    public void updateEntity(SalesMeeting entity, CreateMeetingRequest request) {
        if (request.getMeetingType() != null) entity.setMeetingType(request.getMeetingType());
        if (request.getTitle() != null) entity.setTitle(request.getTitle());
        if (request.getDescription() != null) entity.setDescription(request.getDescription());
        if (request.getScheduledAt() != null) entity.setScheduledAt(request.getScheduledAt());
        if (request.getTimezone() != null) entity.setTimezone(request.getTimezone());
        if (request.getDurationMinutes() != null) entity.setDurationMinutes(request.getDurationMinutes());
        if (request.getLocationType() != null) entity.setLocationType(request.getLocationType());
        if (request.getAddress() != null) entity.setAddress(request.getAddress());
        if (request.getMeetingUrl() != null) entity.setMeetingUrl(request.getMeetingUrl());
        if (request.getPhoneNumber() != null) entity.setPhoneNumber(request.getPhoneNumber());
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
