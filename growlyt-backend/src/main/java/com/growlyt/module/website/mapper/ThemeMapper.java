package com.growlyt.module.website.mapper;

import com.growlyt.module.website.dto.ThemeResponse;
import com.growlyt.module.website.entity.WebsiteTheme;
import org.mapstruct.Mapper;
import org.mapstruct.ReportingPolicy;

import java.util.List;

/**
 * MapStruct mapper for Theme entities and DTOs.
 */
@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface ThemeMapper {

    /**
     * Map WebsiteTheme entity to response DTO.
     */
    ThemeResponse toResponse(WebsiteTheme theme);

    /**
     * Map list of WebsiteTheme entities to response DTOs.
     */
    List<ThemeResponse> toResponses(List<WebsiteTheme> themes);
}
