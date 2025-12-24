package com.growlyt.module.website.mapper;

import com.growlyt.module.website.dto.DomainConfigResponse;
import com.growlyt.module.website.entity.DomainConfig;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.ReportingPolicy;

import java.util.List;

/**
 * MapStruct mapper for DomainConfig entities and DTOs.
 */
@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface DomainMapper {

    /**
     * Map DomainConfig entity to response DTO.
     */
    @Mapping(target = "websiteId", expression = "java(config.getWebsiteId())")
    @Mapping(target = "fullUrl", expression = "java(config.getFullUrl())")
    @Mapping(target = "dns", expression = "java(mapDnsStatus(config))")
    @Mapping(target = "ssl", expression = "java(mapSslInfo(config))")
    @Mapping(target = "isReady", expression = "java(config.isDnsVerified() && config.isSslActive())")
    DomainConfigResponse toResponse(DomainConfig config);

    /**
     * Map list of DomainConfig entities to response DTOs.
     */
    List<DomainConfigResponse> toResponses(List<DomainConfig> configs);

    /**
     * Map DNS status.
     */
    default DomainConfigResponse.DnsStatus mapDnsStatus(DomainConfig config) {
        return DomainConfigResponse.DnsStatus.builder()
                .configured(config.getDnsConfigured())
                .verifiedAt(config.getDnsVerifiedAt())
                .requiredRecords(config.getDnsRecords())
                .verificationToken(config.getVerificationToken())
                .build();
    }

    /**
     * Map SSL info.
     */
    default DomainConfigResponse.SslInfo mapSslInfo(DomainConfig config) {
        return DomainConfigResponse.SslInfo.builder()
                .status(config.getSslStatus())
                .issuedAt(config.getSslIssuedAt())
                .expiresAt(config.getSslExpiresAt())
                .autoRenew(config.getSslAutoRenew())
                .expiringSoon(config.isSslExpiringSoon())
                .build();
    }
}
