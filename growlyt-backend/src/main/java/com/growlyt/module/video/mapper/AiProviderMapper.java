package com.growlyt.module.video.mapper;

import com.growlyt.module.video.dto.AiProviderResponse;
import com.growlyt.module.video.entity.AiVideoProvider;
import org.mapstruct.*;

import java.util.List;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface AiProviderMapper {

    @Mapping(target = "hasApiKey", expression = "java(provider.getApiKeyEncrypted() != null && !provider.getApiKeyEncrypted().isEmpty())")
    @Mapping(target = "creditsRemaining", expression = "java(provider.getFreeCreditsMonthly() != null ? provider.getFreeCreditsMonthly() - (provider.getCreditsUsedThisMonth() != null ? provider.getCreditsUsedThisMonth() : 0) : null)")
    @Mapping(target = "fallbackProviderId", source = "fallbackProvider.id")
    AiProviderResponse toResponse(AiVideoProvider provider);

    List<AiProviderResponse> toResponseList(List<AiVideoProvider> providers);
}
