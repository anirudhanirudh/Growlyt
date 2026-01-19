package com.growlyt.module.video.mapper;

import com.growlyt.module.video.dto.AvatarResponse;
import com.growlyt.module.video.dto.CreateAvatarRequest;
import com.growlyt.module.video.entity.Avatar;
import org.mapstruct.*;

import java.util.List;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface AvatarMapper {

    @Mapping(target = "defaultVoiceId", source = "defaultVoice.id")
    @Mapping(target = "defaultVoiceName", source = "defaultVoice.name")
    AvatarResponse toResponse(Avatar avatar);

    List<AvatarResponse> toResponseList(List<Avatar> avatars);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "organization", ignore = true)
    @Mapping(target = "provider", ignore = true)
    @Mapping(target = "defaultVoice", ignore = true)
    @Mapping(target = "isStock", constant = "false")
    @Mapping(target = "isActive", constant = "true")
    @Mapping(target = "generationStatus", constant = "PENDING")
    @Mapping(target = "trainingProgress", constant = "0")
    @Mapping(target = "useCount", constant = "0")
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    Avatar toEntity(CreateAvatarRequest request);
}
