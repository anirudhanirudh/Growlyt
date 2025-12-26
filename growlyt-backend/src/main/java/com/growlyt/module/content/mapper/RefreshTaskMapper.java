package com.growlyt.module.content.mapper;

import com.growlyt.module.content.dto.RefreshTaskResponse;
import com.growlyt.module.content.entity.ContentRefreshTask;
import org.mapstruct.*;

import java.util.List;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface RefreshTaskMapper {

    @Mapping(target = "article", source = "task", qualifiedByName = "mapArticleSummary")
    @Mapping(target = "assignedToId", source = "assignedTo.id")
    RefreshTaskResponse toResponse(ContentRefreshTask task);

    List<RefreshTaskResponse> toResponseList(List<ContentRefreshTask> tasks);

    @Named("mapArticleSummary")
    default RefreshTaskResponse.ArticleSummary mapArticleSummary(ContentRefreshTask task) {
        if (task == null || task.getArticle() == null) return null;
        return RefreshTaskResponse.ArticleSummary.builder()
                .id(task.getArticle().getId())
                .title(task.getArticle().getTitle())
                .url(task.getArticle().getUrl())
                .publishedAt(task.getArticle().getPublishedAt())
                .build();
    }
}
