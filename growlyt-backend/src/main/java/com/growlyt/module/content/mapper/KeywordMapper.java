package com.growlyt.module.content.mapper;

import com.growlyt.module.content.dto.KeywordResponse;
import com.growlyt.module.content.entity.Keyword;
import org.mapstruct.*;

import java.util.List;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface KeywordMapper {

    @Mapping(target = "cluster", source = "cluster", qualifiedByName = "mapClusterSummary")
    @Mapping(target = "targetArticle", source = "targetArticle", qualifiedByName = "mapArticleSummary")
    @Mapping(target = "positionChange", expression = "java(keyword.getPositionChange())")
    KeywordResponse toResponse(Keyword keyword);

    List<KeywordResponse> toResponseList(List<Keyword> keywords);

    @Named("mapClusterSummary")
    default KeywordResponse.ClusterSummary mapClusterSummary(com.growlyt.module.content.entity.KeywordCluster cluster) {
        if (cluster == null) return null;
        return KeywordResponse.ClusterSummary.builder()
                .id(cluster.getId())
                .name(cluster.getName())
                .slug(cluster.getSlug())
                .build();
    }

    @Named("mapArticleSummary")
    default KeywordResponse.ArticleSummary mapArticleSummary(com.growlyt.module.content.entity.Article article) {
        if (article == null) return null;
        return KeywordResponse.ArticleSummary.builder()
                .id(article.getId())
                .title(article.getTitle())
                .slug(article.getSlug())
                .status(article.getStatus() != null ? article.getStatus().name() : null)
                .build();
    }
}
