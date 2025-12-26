package com.growlyt.module.seo.mapper;

import com.growlyt.module.seo.dto.GscConnectionResponse;
import com.growlyt.module.seo.entity.GscConnection;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.util.List;

@Mapper(componentModel = "spring")
public interface GscConnectionMapper {

    @Mapping(source = "website.id", target = "websiteId")
    GscConnectionResponse toResponse(GscConnection connection);

    List<GscConnectionResponse> toResponseList(List<GscConnection> connections);
}
