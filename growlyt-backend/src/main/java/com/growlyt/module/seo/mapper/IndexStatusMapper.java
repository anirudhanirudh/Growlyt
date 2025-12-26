package com.growlyt.module.seo.mapper;

import com.growlyt.module.seo.dto.IndexStatusResponse;
import com.growlyt.module.seo.entity.IndexStatus;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.util.List;

@Mapper(componentModel = "spring")
public interface IndexStatusMapper {

    @Mapping(source = "website.id", target = "websiteId")
    @Mapping(source = "page.id", target = "pageId")
    IndexStatusResponse toResponse(IndexStatus status);

    List<IndexStatusResponse> toResponseList(List<IndexStatus> statusList);
}
