package com.growlyt.module.website.mapper;

import com.growlyt.module.website.dto.MediaAssetResponse;
import com.growlyt.module.website.entity.MediaAsset;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.ReportingPolicy;

import java.util.List;

/**
 * MapStruct mapper for MediaAsset entities and DTOs.
 */
@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface MediaAssetMapper {

    /**
     * Map MediaAsset entity to response DTO.
     */
    @Mapping(target = "organizationId", expression = "java(asset.getOrganizationId())")
    @Mapping(target = "websiteId", expression = "java(asset.getWebsiteId())")
    @Mapping(target = "url", expression = "java(asset.getUrl())")
    @Mapping(target = "fileSizeFormatted", expression = "java(asset.getFileSizeFormatted())")
    @Mapping(target = "fileExtension", expression = "java(asset.getFileExtension())")
    @Mapping(target = "aspectRatio", expression = "java(asset.getAspectRatio())")
    MediaAssetResponse toResponse(MediaAsset asset);

    /**
     * Map list of MediaAsset entities to response DTOs.
     */
    List<MediaAssetResponse> toResponses(List<MediaAsset> assets);
}
