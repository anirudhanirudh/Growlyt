package com.growlyt.module.video.mapper;

import com.growlyt.module.video.dto.PublishedVideoResponse;
import com.growlyt.module.video.entity.PublishedVideo;
import org.mapstruct.*;

import java.util.List;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface PublishedVideoMapper {

    @Mapping(target = "projectTitle", source = "project.title")
    @Mapping(target = "watchTimeHours", expression = "java(video.getWatchTimeSeconds() != null ? video.getWatchTimeSeconds() / 3600.0 : null)")
    @Mapping(target = "engagementRate", expression = "java(video.getEngagementRate())")
    @Mapping(target = "netSubscribers", expression = "java(video.getNetSubscribers())")
    PublishedVideoResponse toResponse(PublishedVideo video);

    List<PublishedVideoResponse> toResponseList(List<PublishedVideo> videos);
}
