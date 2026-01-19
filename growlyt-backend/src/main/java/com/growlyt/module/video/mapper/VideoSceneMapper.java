package com.growlyt.module.video.mapper;

import com.growlyt.module.video.dto.CreateVideoSceneRequest;
import com.growlyt.module.video.dto.VideoSceneResponse;
import com.growlyt.module.video.entity.VideoScene;
import org.mapstruct.*;

import java.util.List;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface VideoSceneMapper {

    @Mapping(target = "projectId", source = "project.id")
    @Mapping(target = "avatarId", source = "avatar.id")
    @Mapping(target = "avatarName", source = "avatar.name")
    @Mapping(target = "voiceId", source = "voice.id")
    @Mapping(target = "voiceName", source = "voice.name")
    VideoSceneResponse toResponse(VideoScene scene);

    List<VideoSceneResponse> toResponseList(List<VideoScene> scenes);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "project", ignore = true)
    @Mapping(target = "avatar", ignore = true)
    @Mapping(target = "voice", ignore = true)
    @Mapping(target = "isGenerated", constant = "false")
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    VideoScene toEntity(CreateVideoSceneRequest request);
}
