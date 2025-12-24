package com.growlyt.module.onboarding.mapper;

import com.growlyt.module.onboarding.dto.CreatePersonaRequest;
import com.growlyt.module.onboarding.dto.TargetPersonaResponse;
import com.growlyt.module.onboarding.dto.UpdatePersonaRequest;
import com.growlyt.module.onboarding.entity.TargetPersona;
import org.mapstruct.*;

import java.util.List;

/**
 * Mapper for TargetPersona entity to DTO conversion.
 */
@Mapper(componentModel = "spring")
public interface TargetPersonaMapper {

    @Mapping(target = "businessProfileId", source = "businessProfile.id")
    @Mapping(target = "aiGenerated", source = "aiGenerated")
    @Mapping(target = "active", source = "isActive")
    @Mapping(target = "priorityLabel", expression = "java(persona.getPriorityLabel())")
    TargetPersonaResponse toResponse(TargetPersona persona);

    List<TargetPersonaResponse> toResponseList(List<TargetPersona> personas);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "businessProfile", ignore = true)
    @Mapping(target = "avatarUrl", source = "avatarUrl")
    @Mapping(target = "aiGenerated", constant = "false")
    @Mapping(target = "aiConfidenceScore", ignore = true)
    @Mapping(target = "isActive", constant = "true")
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    TargetPersona toEntity(CreatePersonaRequest request);

    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "businessProfile", ignore = true)
    @Mapping(target = "aiGenerated", ignore = true)
    @Mapping(target = "aiConfidenceScore", ignore = true)
    @Mapping(target = "isActive", source = "active")
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    void updateEntity(UpdatePersonaRequest request, @MappingTarget TargetPersona persona);
}
