package com.growlyt.module.seo.mapper;

import com.growlyt.module.seo.dto.SeoAuditResponse;
import com.growlyt.module.seo.entity.SeoAudit;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.util.List;

@Mapper(componentModel = "spring")
public interface SeoAuditMapper {

    @Mapping(source = "website.id", target = "websiteId")
    SeoAuditResponse toResponse(SeoAudit audit);

    List<SeoAuditResponse> toResponseList(List<SeoAudit> audits);
}
