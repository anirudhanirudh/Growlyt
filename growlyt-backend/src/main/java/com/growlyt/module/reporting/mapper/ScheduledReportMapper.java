package com.growlyt.module.reporting.mapper;

import com.growlyt.module.reporting.dto.ScheduledReportRequest;
import com.growlyt.module.reporting.dto.ScheduledReportResponse;
import com.growlyt.module.reporting.entity.ScheduledReport;
import org.mapstruct.*;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface ScheduledReportMapper {

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "organizationId", ignore = true)
    @Mapping(target = "isActive", ignore = true)
    @Mapping(target = "lastSentAt", ignore = true)
    @Mapping(target = "nextSendAt", ignore = true)
    @Mapping(target = "retryCount", ignore = true)
    @Mapping(target = "maxRetries", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    @Mapping(target = "recipients", expression = "java(mapRecipients(request.getRecipients()))")
    ScheduledReport toEntity(ScheduledReportRequest request);

    @Mapping(target = "reportName", ignore = true)
    ScheduledReportResponse toResponse(ScheduledReport scheduledReport);

    List<ScheduledReportResponse> toResponseList(List<ScheduledReport> scheduledReports);

    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "organizationId", ignore = true)
    @Mapping(target = "isActive", ignore = true)
    @Mapping(target = "lastSentAt", ignore = true)
    @Mapping(target = "nextSendAt", ignore = true)
    @Mapping(target = "retryCount", ignore = true)
    @Mapping(target = "maxRetries", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    void updateEntity(@MappingTarget ScheduledReport scheduledReport, ScheduledReportRequest request);

    default List<Map<String, String>> mapRecipients(List<ScheduledReportRequest.Recipient> recipients) {
        if (recipients == null) {
            return List.of();
        }
        return recipients.stream()
                .map(r -> {
                    java.util.HashMap<String, String> map = new java.util.HashMap<>();
                    if (r.getEmail() != null) map.put("email", r.getEmail());
                    if (r.getName() != null) map.put("name", r.getName());
                    return (Map<String, String>) map;
                })
                .collect(Collectors.toList());
    }
}
