package com.growlyt.module.reporting.mapper;

import com.growlyt.module.reporting.dto.AnalyticsSnapshotResponse;
import com.growlyt.module.reporting.entity.AnalyticsSnapshot;
import org.mapstruct.*;

import java.util.List;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface AnalyticsSnapshotMapper {

    AnalyticsSnapshotResponse toResponse(AnalyticsSnapshot snapshot);

    List<AnalyticsSnapshotResponse> toResponseList(List<AnalyticsSnapshot> snapshots);
}
