package com.growlyt.module.video.mapper;

import com.growlyt.module.video.dto.CreateVoiceProfileRequest;
import com.growlyt.module.video.dto.VoiceProfileResponse;
import com.growlyt.module.video.entity.VoiceProfile;
import org.mapstruct.*;

import java.util.List;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface VoiceProfileMapper {

    VoiceProfileResponse toResponse(VoiceProfile voice);

    List<VoiceProfileResponse> toResponseList(List<VoiceProfile> voices);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "organization", ignore = true)
    @Mapping(target = "provider", ignore = true)
    @Mapping(target = "isCloned", constant = "false")
    @Mapping(target = "isStock", constant = "false")
    @Mapping(target = "isActive", constant = "true")
    @Mapping(target = "useCount", constant = "0")
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    VoiceProfile toEntity(CreateVoiceProfileRequest request);
}
