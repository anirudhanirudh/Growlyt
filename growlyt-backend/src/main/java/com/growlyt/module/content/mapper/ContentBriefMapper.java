package com.growlyt.module.content.mapper;

import com.growlyt.module.content.dto.ContentBriefResponse;
import com.growlyt.module.content.entity.ContentBrief;
import com.growlyt.module.content.entity.Keyword;
import org.mapstruct.*;

import java.util.List;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface ContentBriefMapper {

    @Mapping(target = "targetKeyword", source = "targetKeyword", qualifiedByName = "mapKeywordSummary")
    @Mapping(target = "secondaryKeywords", ignore = true)
    ContentBriefResponse toResponse(ContentBrief brief);

    default List<ContentBriefResponse> toResponseList(List<ContentBrief> briefs) {
        if (briefs == null) return null;
        return briefs.stream().map(this::toResponse).toList();
    }

    @Named("mapKeywordSummary")
    default ContentBriefResponse.KeywordSummary mapKeywordSummary(Keyword keyword) {
        if (keyword == null) return null;
        return ContentBriefResponse.KeywordSummary.builder()
                .id(keyword.getId())
                .keyword(keyword.getKeyword())
                .searchVolume(keyword.getSearchVolume())
                .build();
    }
}
