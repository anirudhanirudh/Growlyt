package com.growlyt.module.website.mapper;

import com.growlyt.module.website.dto.PublishHistoryResponse;
import com.growlyt.module.website.dto.PublishResponse;
import com.growlyt.module.website.entity.PublishHistory;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Named;
import org.mapstruct.ReportingPolicy;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * MapStruct mapper for Publish entities and DTOs.
 */
@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface PublishMapper {

    /**
     * Map PublishHistory to history response DTO.
     */
    @Mapping(target = "websiteId", expression = "java(history.getWebsiteId())")
    @Mapping(target = "durationSeconds", expression = "java(history.getDurationSeconds())")
    @Mapping(target = "publishedById", expression = "java(history.getPublishedById())")
    @Mapping(target = "publishedByName", expression = "java(history.getPublishedBy() != null ? history.getPublishedBy().getFullName() : null)")
    @Mapping(target = "changes", source = "changes", qualifiedByName = "mapChanges")
    PublishHistoryResponse toHistoryResponse(PublishHistory history);

    /**
     * Map list of PublishHistory to response DTOs.
     */
    List<PublishHistoryResponse> toHistoryResponses(List<PublishHistory> histories);

    /**
     * Map PublishHistory to publish response DTO (for in-progress status).
     */
    @Mapping(target = "publishId", source = "id")
    @Mapping(target = "durationSeconds", expression = "java(history.getDurationSeconds())")
    @Mapping(target = "changes", source = "changes", qualifiedByName = "mapChanges")
    PublishResponse toPublishResponse(PublishHistory history);

    /**
     * Map changes list.
     */
    @Named("mapChanges")
    default List<PublishResponse.ChangeRecord> mapChanges(List<Map<String, Object>> changes) {
        if (changes == null) return new ArrayList<>();

        List<PublishResponse.ChangeRecord> records = new ArrayList<>();
        for (Map<String, Object> change : changes) {
            PublishResponse.ChangeRecord record = PublishResponse.ChangeRecord.builder()
                    .pageId(change.get("pageId") != null ? UUID.fromString(change.get("pageId").toString()) : null)
                    .page(change.get("page") != null ? change.get("page").toString() : null)
                    .action(change.get("action") != null ? change.get("action").toString() : null)
                    .details(change.get("details") != null ? change.get("details").toString() : null)
                    .build();
            records.add(record);
        }
        return records;
    }
}
