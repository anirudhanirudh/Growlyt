package com.growlyt.module.seo.mapper;

import com.growlyt.module.seo.dto.SeoIssueResponse;
import com.growlyt.module.seo.entity.SeoIssue;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.util.List;

@Mapper(componentModel = "spring")
public interface SeoIssueMapper {

    @Mapping(source = "website.id", target = "websiteId")
    @Mapping(source = "audit.id", target = "auditId")
    @Mapping(source = "page.id", target = "pageId")
    @Mapping(source = "fixedBy.fullName", target = "fixedByName")
    SeoIssueResponse toResponse(SeoIssue issue);

    List<SeoIssueResponse> toResponseList(List<SeoIssue> issues);
}
