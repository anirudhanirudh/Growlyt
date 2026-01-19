package com.growlyt.module.video.mapper;

import com.growlyt.module.video.dto.CreateShortFormRequest;
import com.growlyt.module.video.dto.ShortFormResponse;
import com.growlyt.module.video.entity.ShortFormQueue;
import org.mapstruct.*;

import java.util.List;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface ShortFormMapper {

    @Mapping(target = "projectId", source = "project.id")
    @Mapping(target = "sourceArticleTitle", source = "sourceArticle.title")
    @Mapping(target = "avatarName", source = "avatar.name")
    @Mapping(target = "voiceName", source = "voice.name")
    @Mapping(target = "sourceArticleId", source = "sourceArticle.id")
    @Mapping(target = "avatarId", source = "avatar.id")
    @Mapping(target = "voiceId", source = "voice.id")
    ShortFormResponse toResponse(ShortFormQueue shortForm);

    List<ShortFormResponse> toResponseList(List<ShortFormQueue> shortForms);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "organization", ignore = true)
    @Mapping(target = "project", ignore = true)
    @Mapping(target = "sourceArticle", ignore = true)
    @Mapping(target = "avatar", ignore = true)
    @Mapping(target = "voice", ignore = true)
    @Mapping(target = "status", constant = "PENDING")
    @Mapping(target = "progress", constant = "0")
    @Mapping(target = "createdAt", ignore = true)
    ShortFormQueue toEntity(CreateShortFormRequest request);
}
