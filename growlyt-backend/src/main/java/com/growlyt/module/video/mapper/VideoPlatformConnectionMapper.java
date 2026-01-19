package com.growlyt.module.video.mapper;

import com.growlyt.module.video.dto.VideoPlatformConnectionResponse;
import com.growlyt.module.video.entity.VideoPlatformConnection;
import com.growlyt.module.video.entity.VideoPlatform;
import org.mapstruct.*;

import java.util.List;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface VideoPlatformConnectionMapper {

    @Mapping(target = "platformDisplayName", expression = "java(getDisplayName(connection.getPlatform()))")
    @Mapping(target = "needsReconnect", expression = "java(connection.isTokenExpired() || !connection.getIsConnected())")
    VideoPlatformConnectionResponse toResponse(VideoPlatformConnection connection);

    List<VideoPlatformConnectionResponse> toResponseList(List<VideoPlatformConnection> connections);

    default String getDisplayName(String platform) {
        try {
            return VideoPlatform.valueOf(platform).getDisplayName();
        } catch (Exception e) {
            return platform;
        }
    }
}
