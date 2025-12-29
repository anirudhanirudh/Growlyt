package com.growlyt.module.reporting.mapper;

import com.growlyt.module.reporting.dto.TransparencyLogRequest;
import com.growlyt.module.reporting.dto.TransparencyLogResponse;
import com.growlyt.module.reporting.entity.TransparencyLog;
import org.mapstruct.*;

import java.util.List;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface TransparencyLogMapper {

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "organizationId", ignore = true)
    @Mapping(target = "actualOutcome", ignore = true)
    @Mapping(target = "outcomeStatus", ignore = true)
    @Mapping(target = "outcomeMeasuredAt", ignore = true)
    @Mapping(target = "performedAt", ignore = true)
    @Mapping(target = "createdBy", ignore = true)
    @Mapping(target = "metadata", ignore = true)
    TransparencyLog toEntity(TransparencyLogRequest request);

    @Mapping(target = "relatedEntityName", ignore = true)
    TransparencyLogResponse toResponse(TransparencyLog log);

    List<TransparencyLogResponse> toResponseList(List<TransparencyLog> logs);
}
