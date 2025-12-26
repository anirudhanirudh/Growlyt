package com.growlyt.module.content.mapper;

import com.growlyt.module.content.dto.KeywordClusterResponse;
import com.growlyt.module.content.entity.Article;
import com.growlyt.module.content.entity.Keyword;
import com.growlyt.module.content.entity.KeywordCluster;
import org.mapstruct.*;

import java.util.List;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface KeywordClusterMapper {

    @Mapping(target = "pillarKeyword", source = "pillarKeyword", qualifiedByName = "mapKeywordSummary")
    @Mapping(target = "pillarArticle", source = "pillarArticle", qualifiedByName = "mapArticleSummary")
    @Mapping(target = "keywords", source = "keywords", qualifiedByName = "mapKeywordSummaries")
    @Mapping(target = "metrics", source = "cluster", qualifiedByName = "mapMetrics")
    KeywordClusterResponse toResponse(KeywordCluster cluster);

    @Mapping(target = "pillarKeyword", source = "pillarKeyword", qualifiedByName = "mapKeywordSummary")
    @Mapping(target = "pillarArticle", source = "pillarArticle", qualifiedByName = "mapArticleSummary")
    @Mapping(target = "keywords", ignore = true)
    @Mapping(target = "metrics", source = "cluster", qualifiedByName = "mapMetrics")
    KeywordClusterResponse toSummaryResponse(KeywordCluster cluster);

    @Named("mapKeywordSummary")
    default KeywordClusterResponse.KeywordSummary mapKeywordSummary(Keyword keyword) {
        if (keyword == null) return null;
        return KeywordClusterResponse.KeywordSummary.builder()
                .id(keyword.getId())
                .keyword(keyword.getKeyword())
                .searchVolume(keyword.getSearchVolume())
                .keywordDifficulty(keyword.getKeywordDifficulty())
                .hasContent(keyword.getTargetArticle() != null)
                .build();
    }

    @Named("mapKeywordSummaries")
    default List<KeywordClusterResponse.KeywordSummary> mapKeywordSummaries(List<Keyword> keywords) {
        if (keywords == null) return null;
        return keywords.stream()
                .map(this::mapKeywordSummary)
                .toList();
    }

    @Named("mapArticleSummary")
    default KeywordClusterResponse.ArticleSummary mapArticleSummary(Article article) {
        if (article == null) return null;
        return KeywordClusterResponse.ArticleSummary.builder()
                .id(article.getId())
                .title(article.getTitle())
                .status(article.getStatus() != null ? article.getStatus().name() : null)
                .url(article.getUrl())
                .build();
    }

    @Named("mapMetrics")
    default KeywordClusterResponse.ClusterMetrics mapMetrics(KeywordCluster cluster) {
        if (cluster == null) return null;
        return KeywordClusterResponse.ClusterMetrics.builder()
                .totalSearchVolume(cluster.getTotalSearchVolume())
                .averageDifficulty(cluster.getAverageDifficulty())
                .keywordCount(cluster.getKeywordCount())
                .contentCoverage(cluster.getContentCoveragePercent())
                .articlesPublished((int) cluster.getPublishedArticleCount())
                .articlesInProgress((int) cluster.getInProgressArticleCount())
                .build();
    }
}
