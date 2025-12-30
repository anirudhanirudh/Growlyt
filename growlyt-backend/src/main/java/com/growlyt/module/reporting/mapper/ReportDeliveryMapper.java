package com.growlyt.module.reporting.mapper;

import com.growlyt.module.reporting.dto.ReportDeliveryResponse;
import com.growlyt.module.reporting.entity.ReportDelivery;
import org.mapstruct.*;

import java.util.List;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface ReportDeliveryMapper {

    @Mapping(target = "reportName", ignore = true)
    ReportDeliveryResponse toResponse(ReportDelivery delivery);

    List<ReportDeliveryResponse> toResponseList(List<ReportDelivery> deliveries);
}
