package com.growlyt.module.seo.mapper;

import com.growlyt.module.seo.dto.Ga4ConnectionResponse;
import com.growlyt.module.seo.entity.Ga4Connection;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.util.List;

@Mapper(componentModel = "spring")
public interface Ga4ConnectionMapper {

    @Mapping(source = "website.id", target = "websiteId")
    Ga4ConnectionResponse toResponse(Ga4Connection connection);

    List<Ga4ConnectionResponse> toResponseList(List<Ga4Connection> connections);
}
