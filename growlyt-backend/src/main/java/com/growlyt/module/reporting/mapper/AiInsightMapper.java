package com.growlyt.module.reporting.mapper;

import com.growlyt.module.reporting.dto.AiInsightResponse;
import com.growlyt.module.reporting.entity.AiInsight;
import org.mapstruct.*;

import java.util.List;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface AiInsightMapper {

    AiInsightResponse toResponse(AiInsight insight);

    List<AiInsightResponse> toResponseList(List<AiInsight> insights);
}
