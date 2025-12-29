package com.growlyt.module.reporting.mapper;

import com.growlyt.module.reporting.dto.RevenueAttributionResponse;
import com.growlyt.module.reporting.entity.RevenueAttribution;
import org.mapstruct.*;

import java.util.List;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface RevenueAttributionMapper {

    @Mapping(target = "leadName", ignore = true)
    @Mapping(target = "touchpoints", ignore = true)
    @Mapping(target = "firstTouchContent", ignore = true)
    @Mapping(target = "lastTouchContent", ignore = true)
    @Mapping(target = "attributedContent", ignore = true)
    RevenueAttributionResponse toResponse(RevenueAttribution attribution);

    List<RevenueAttributionResponse> toResponseList(List<RevenueAttribution> attributions);
}
