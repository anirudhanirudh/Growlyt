package com.growlyt.module.seo.mapper;

import com.growlyt.module.seo.dto.CrawlResultResponse;
import com.growlyt.module.seo.entity.CrawlResult;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.util.List;

@Mapper(componentModel = "spring")
public interface CrawlResultMapper {

    @Mapping(source = "audit.id", target = "auditId")
    @Mapping(source = "page.id", target = "pageId")
    CrawlResultResponse toResponse(CrawlResult result);

    List<CrawlResultResponse> toResponseList(List<CrawlResult> results);
}
