package com.growlyt.module.website.mapper;

import com.growlyt.module.website.dto.SectionResponse;
import com.growlyt.module.website.dto.SectionTypeResponse;
import com.growlyt.module.website.entity.PageSection;
import com.growlyt.module.website.entity.SectionType;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.ReportingPolicy;

import java.util.List;

/**
 * MapStruct mapper for Section entities and DTOs.
 */
@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface SectionMapper {

    /**
     * Map SectionType entity to response DTO.
     */
    SectionTypeResponse toSectionTypeResponse(SectionType sectionType);

    /**
     * Map list of SectionType entities to response DTOs.
     */
    List<SectionTypeResponse> toSectionTypeResponses(List<SectionType> sectionTypes);

    /**
     * Map PageSection entity to response DTO.
     */
    @Mapping(target = "pageId", expression = "java(section.getPageId())")
    SectionResponse toSectionResponse(PageSection section);

    /**
     * Map list of PageSection entities to response DTOs.
     */
    List<SectionResponse> toSectionResponses(List<PageSection> sections);
}
