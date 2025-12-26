package com.growlyt.module.seo.mapper;

import com.growlyt.module.seo.dto.CoreWebVitalsResponse;
import com.growlyt.module.seo.entity.CoreWebVitals;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.util.List;

@Mapper(componentModel = "spring")
public interface CoreWebVitalsMapper {

    @Mapping(source = "website.id", target = "websiteId")
    @Mapping(source = "page.id", target = "pageId")
    CoreWebVitalsResponse toResponse(CoreWebVitals vitals);

    List<CoreWebVitalsResponse> toResponseList(List<CoreWebVitals> vitalsList);
}
