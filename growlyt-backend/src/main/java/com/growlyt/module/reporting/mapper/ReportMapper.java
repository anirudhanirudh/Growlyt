package com.growlyt.module.reporting.mapper;

import com.growlyt.module.reporting.dto.ReportRequest;
import com.growlyt.module.reporting.dto.ReportResponse;
import com.growlyt.module.reporting.entity.Report;
import org.mapstruct.*;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface ReportMapper {

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "organizationId", ignore = true)
    @Mapping(target = "isTemplate", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    @Mapping(target = "createdBy", ignore = true)
    @Mapping(target = "sections", expression = "java(mapSections(request.getSections()))")
    @Mapping(target = "branding", expression = "java(mapBranding(request.getBranding()))")
    Report toEntity(ReportRequest request);

    ReportResponse toResponse(Report report);

    List<ReportResponse> toResponseList(List<Report> reports);

    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "organizationId", ignore = true)
    @Mapping(target = "isTemplate", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    @Mapping(target = "createdBy", ignore = true)
    void updateEntity(@MappingTarget Report report, ReportRequest request);

    default List<Map<String, Object>> mapSections(List<ReportRequest.ReportSectionConfig> sections) {
        if (sections == null) {
            return List.of();
        }
        return sections.stream()
                .map(s -> {
                    java.util.HashMap<String, Object> map = new java.util.HashMap<>();
                    map.put("type", s.getType());
                    if (s.getConfig() != null) {
                        map.put("config", s.getConfig());
                    }
                    return (Map<String, Object>) map;
                })
                .collect(Collectors.toList());
    }

    default Map<String, Object> mapBranding(ReportRequest.BrandingConfig branding) {
        if (branding == null) {
            return Map.of();
        }
        java.util.HashMap<String, Object> map = new java.util.HashMap<>();
        if (branding.getLogoUrl() != null) map.put("logoUrl", branding.getLogoUrl());
        if (branding.getPrimaryColor() != null) map.put("primaryColor", branding.getPrimaryColor());
        if (branding.getSecondaryColor() != null) map.put("secondaryColor", branding.getSecondaryColor());
        if (branding.getCompanyName() != null) map.put("companyName", branding.getCompanyName());
        if (branding.getFooterText() != null) map.put("footerText", branding.getFooterText());
        return map;
    }
}
