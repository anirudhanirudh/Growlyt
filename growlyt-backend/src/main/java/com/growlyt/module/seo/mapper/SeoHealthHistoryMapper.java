package com.growlyt.module.seo.mapper;

import com.growlyt.module.seo.dto.SeoHealthHistoryResponse;
import com.growlyt.module.seo.entity.SeoHealthHistory;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.util.List;

@Mapper(componentModel = "spring")
public interface SeoHealthHistoryMapper {

    @Mapping(source = "website.id", target = "websiteId")
    SeoHealthHistoryResponse toResponse(SeoHealthHistory history);

    List<SeoHealthHistoryResponse> toResponseList(List<SeoHealthHistory> historyList);
}
