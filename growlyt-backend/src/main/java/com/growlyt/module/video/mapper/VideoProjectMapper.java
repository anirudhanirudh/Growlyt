package com.growlyt.module.video.mapper;

import com.growlyt.module.video.dto.CreateVideoProjectRequest;
import com.growlyt.module.video.dto.VideoProjectResponse;
import com.growlyt.module.video.entity.VideoProject;
import org.mapstruct.*;

import java.util.List;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface VideoProjectMapper {

    @Mapping(target = "sourceArticleTitle", source = "sourceArticle.title")
    @Mapping(target = "avatarName", source = "avatar.name")
    @Mapping(target = "avatarThumbnailUrl", source = "avatar.thumbnailUrl")
    @Mapping(target = "voiceName", source = "voice.name")
    @Mapping(target = "templateName", source = "template.name")
    @Mapping(target = "createdById", source = "createdBy.id")
    @Mapping(target = "createdByName", expression = "java(project.getCreatedBy() != null ? project.getCreatedBy().getFirstName() + \" \" + project.getCreatedBy().getLastName() : null)")
    @Mapping(target = "sceneCount", expression = "java(project.getScenes() != null ? project.getScenes().size() : 0)")
    @Mapping(target = "avatarId", source = "avatar.id")
    @Mapping(target = "voiceId", source = "voice.id")
    @Mapping(target = "templateId", source = "template.id")
    @Mapping(target = "sourceArticleId", source = "sourceArticle.id")
    VideoProjectResponse toResponse(VideoProject project);

    List<VideoProjectResponse> toResponseList(List<VideoProject> projects);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "organization", ignore = true)
    @Mapping(target = "sourceArticle", ignore = true)
    @Mapping(target = "avatar", ignore = true)
    @Mapping(target = "voice", ignore = true)
    @Mapping(target = "template", ignore = true)
    @Mapping(target = "provider", ignore = true)
    @Mapping(target = "createdBy", ignore = true)
    @Mapping(target = "scenes", ignore = true)
    @Mapping(target = "status", constant = "DRAFT")
    @Mapping(target = "progress", constant = "0")
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    VideoProject toEntity(CreateVideoProjectRequest request);
}
