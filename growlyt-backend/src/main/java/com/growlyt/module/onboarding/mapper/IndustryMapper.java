package com.growlyt.module.onboarding.mapper;

import com.growlyt.module.onboarding.dto.IndustryResponse;
import com.growlyt.module.onboarding.entity.Industry;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Named;

import java.util.ArrayList;
import java.util.List;

/**
 * Mapper for Industry entity to DTO conversion.
 */
@Mapper(componentModel = "spring")
public interface IndustryMapper {

    @Named("toResponseWithChildren")
    @Mapping(target = "parentId", source = "parent.id")
    @Mapping(target = "parentName", source = "parent.name")
    @Mapping(target = "children", expression = "java(mapChildrenList(industry.getChildren()))")
    IndustryResponse toResponse(Industry industry);

    @Named("toResponseFlat")
    @Mapping(target = "parentId", source = "parent.id")
    @Mapping(target = "parentName", source = "parent.name")
    @Mapping(target = "children", ignore = true)
    IndustryResponse toResponseWithoutChildren(Industry industry);

    default List<IndustryResponse> toResponseList(List<Industry> industries) {
        if (industries == null) {
            return new ArrayList<>();
        }
        return industries.stream().map(this::toResponse).toList();
    }

    default List<IndustryResponse> mapChildrenList(List<Industry> children) {
        if (children == null || children.isEmpty()) {
            return null;
        }
        return children.stream().map(this::toResponseWithoutChildren).toList();
    }
}
