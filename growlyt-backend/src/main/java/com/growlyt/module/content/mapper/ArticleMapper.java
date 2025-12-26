package com.growlyt.module.content.mapper;

import com.growlyt.module.content.dto.ArticleResponse;
import com.growlyt.module.content.entity.Article;
import com.growlyt.module.content.entity.Keyword;
import com.growlyt.module.content.entity.KeywordCluster;
import com.growlyt.module.website.entity.MediaAsset;
import org.mapstruct.*;

import java.util.List;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface ArticleMapper {

    @Mapping(target = "organizationId", source = "organization.id")
    @Mapping(target = "websiteId", source = "website.id")
    @Mapping(target = "pageId", source = "page.id")
    @Mapping(target = "seo", source = "article", qualifiedByName = "mapSeoInfo")
    @Mapping(target = "media", source = "article", qualifiedByName = "mapMediaInfo")
    @Mapping(target = "author", source = "article", qualifiedByName = "mapAuthorInfo")
    @Mapping(target = "organization", source = "article", qualifiedByName = "mapOrganizationInfo")
    @Mapping(target = "generation", source = "article", qualifiedByName = "mapGenerationInfo")
    @Mapping(target = "scores", source = "article", qualifiedByName = "mapScoresInfo")
    @Mapping(target = "publishing", source = "article", qualifiedByName = "mapPublishingInfo")
    @Mapping(target = "versioning", source = "article", qualifiedByName = "mapVersioningInfo")
    @Mapping(target = "performance", source = "article", qualifiedByName = "mapPerformanceInfo")
    @Mapping(target = "url", expression = "java(article.getUrl())")
    ArticleResponse toResponse(Article article);

    @Mapping(target = "organizationId", source = "organization.id")
    @Mapping(target = "websiteId", source = "website.id")
    @Mapping(target = "pageId", source = "page.id")
    @Mapping(target = "content", ignore = true)
    @Mapping(target = "contentJson", ignore = true)
    @Mapping(target = "seo", ignore = true)
    @Mapping(target = "media", ignore = true)
    @Mapping(target = "author", ignore = true)
    @Mapping(target = "organization", ignore = true)
    @Mapping(target = "generation", ignore = true)
    @Mapping(target = "scores", source = "article", qualifiedByName = "mapScoresInfo")
    @Mapping(target = "publishing", source = "article", qualifiedByName = "mapPublishingInfo")
    @Mapping(target = "versioning", ignore = true)
    @Mapping(target = "performance", ignore = true)
    @Mapping(target = "url", expression = "java(article.getUrl())")
    ArticleResponse toSummaryResponse(Article article);

    default List<ArticleResponse> toResponseList(List<Article> articles) {
        if (articles == null) return null;
        return articles.stream().map(this::toResponse).toList();
    }

    default List<ArticleResponse> toSummaryResponseList(List<Article> articles) {
        if (articles == null) return null;
        return articles.stream().map(this::toSummaryResponse).toList();
    }

    @Named("mapSeoInfo")
    default ArticleResponse.SeoInfo mapSeoInfo(Article article) {
        if (article == null) return null;
        return ArticleResponse.SeoInfo.builder()
                .metaTitle(article.getMetaTitle())
                .metaDescription(article.getMetaDescription())
                .targetKeyword(mapKeywordSummary(article.getTargetKeyword()))
                .focusKeyphrase(article.getFocusKeyphrase())
                .build();
    }

    default ArticleResponse.KeywordSummary mapKeywordSummary(Keyword keyword) {
        if (keyword == null) return null;
        return ArticleResponse.KeywordSummary.builder()
                .id(keyword.getId())
                .keyword(keyword.getKeyword())
                .build();
    }

    @Named("mapMediaInfo")
    default ArticleResponse.MediaInfo mapMediaInfo(Article article) {
        if (article == null) return null;
        return ArticleResponse.MediaInfo.builder()
                .featuredImage(mapImageInfo(article.getFeaturedImage(), article.getFeaturedImageAlt()))
                .images(article.getImages())
                .build();
    }

    default ArticleResponse.ImageInfo mapImageInfo(MediaAsset asset, String alt) {
        if (asset == null) return null;
        return ArticleResponse.ImageInfo.builder()
                .id(asset.getId())
                .url(asset.getUrl())
                .alt(alt)
                .build();
    }

    @Named("mapAuthorInfo")
    default ArticleResponse.AuthorInfo mapAuthorInfo(Article article) {
        if (article == null) return null;
        ArticleResponse.AuthorInfo.AuthorInfoBuilder builder = ArticleResponse.AuthorInfo.builder()
                .name(article.getAuthorName())
                .bio(article.getAuthorBio());
        if (article.getAuthor() != null) {
            builder.id(article.getAuthor().getId())
                    .avatarUrl(article.getAuthor().getAvatarUrl());
        }
        return builder.build();
    }

    @Named("mapOrganizationInfo")
    default ArticleResponse.OrganizationInfo mapOrganizationInfo(Article article) {
        if (article == null) return null;
        return ArticleResponse.OrganizationInfo.builder()
                .category(article.getCategory())
                .tags(article.getTags())
                .cluster(mapClusterSummary(article.getCluster()))
                .build();
    }

    default ArticleResponse.ClusterSummary mapClusterSummary(KeywordCluster cluster) {
        if (cluster == null) return null;
        return ArticleResponse.ClusterSummary.builder()
                .id(cluster.getId())
                .name(cluster.getName())
                .build();
    }

    @Named("mapGenerationInfo")
    default ArticleResponse.GenerationInfo mapGenerationInfo(Article article) {
        if (article == null) return null;
        return ArticleResponse.GenerationInfo.builder()
                .briefId(article.getBrief() != null ? article.getBrief().getId() : null)
                .aiGenerated(article.getAiGenerated())
                .aiModel(article.getAiModel())
                .build();
    }

    @Named("mapScoresInfo")
    default ArticleResponse.ScoresInfo mapScoresInfo(Article article) {
        if (article == null) return null;
        return ArticleResponse.ScoresInfo.builder()
                .seoScore(article.getSeoScore())
                .readabilityScore(article.getReadabilityScore())
                .contentScore(article.getContentScore())
                .seoAnalysis(article.getSeoAnalysis())
                .build();
    }

    @Named("mapPublishingInfo")
    default ArticleResponse.PublishingInfo mapPublishingInfo(Article article) {
        if (article == null) return null;
        return ArticleResponse.PublishingInfo.builder()
                .status(article.getStatus())
                .scheduledAt(article.getScheduledAt())
                .publishedAt(article.getPublishedAt())
                .lastModifiedAt(article.getLastModifiedAt())
                .build();
    }

    @Named("mapVersioningInfo")
    default ArticleResponse.VersioningInfo mapVersioningInfo(Article article) {
        if (article == null) return null;
        return ArticleResponse.VersioningInfo.builder()
                .version(article.getVersion())
                .publishedVersion(article.getPublishedVersion())
                .build();
    }

    @Named("mapPerformanceInfo")
    default ArticleResponse.PerformanceInfo mapPerformanceInfo(Article article) {
        if (article == null) return null;
        return ArticleResponse.PerformanceInfo.builder()
                .totalViews(article.getTotalViews())
                .uniqueViews(article.getUniqueViews())
                .avgTimeOnPage(article.getAvgTimeOnPage())
                .bounceRate(article.getBounceRate())
                .build();
    }
}
