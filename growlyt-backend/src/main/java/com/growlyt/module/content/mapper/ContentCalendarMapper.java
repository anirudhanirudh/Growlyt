package com.growlyt.module.content.mapper;

import com.growlyt.module.content.dto.ContentCalendarResponse;
import com.growlyt.module.content.entity.ContentCalendar;
import org.mapstruct.*;

import java.util.List;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface ContentCalendarMapper {

    @Mapping(target = "date", source = "scheduledDate")
    @Mapping(target = "time", source = "scheduledTime")
    @Mapping(target = "article", source = "entry", qualifiedByName = "mapArticleSummary")
    @Mapping(target = "brief", source = "entry", qualifiedByName = "mapBriefSummary")
    ContentCalendarResponse.CalendarEntry toCalendarEntry(ContentCalendar entry);

    List<ContentCalendarResponse.CalendarEntry> toCalendarEntryList(List<ContentCalendar> entries);

    @Named("mapArticleSummary")
    default ContentCalendarResponse.ArticleSummary mapArticleSummary(ContentCalendar entry) {
        if (entry == null || entry.getArticle() == null) return null;
        return ContentCalendarResponse.ArticleSummary.builder()
                .id(entry.getArticle().getId())
                .title(entry.getArticle().getTitle())
                .status(entry.getArticle().getStatus() != null ? entry.getArticle().getStatus().name() : null)
                .contentType(entry.getArticle().getContentType() != null ? entry.getArticle().getContentType().name() : null)
                .build();
    }

    @Named("mapBriefSummary")
    default ContentCalendarResponse.BriefSummary mapBriefSummary(ContentCalendar entry) {
        if (entry == null || entry.getBrief() == null) return null;
        return ContentCalendarResponse.BriefSummary.builder()
                .id(entry.getBrief().getId())
                .title(entry.getBrief().getTitle())
                .contentType(entry.getBrief().getContentType() != null ? entry.getBrief().getContentType().name() : null)
                .build();
    }
}
