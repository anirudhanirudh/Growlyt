package com.growlyt.module.onboarding.mapper;

import com.growlyt.module.onboarding.dto.BusinessProfileResponse;
import com.growlyt.module.onboarding.dto.CreateBusinessProfileRequest;
import com.growlyt.module.onboarding.dto.IndustryResponse;
import com.growlyt.module.onboarding.dto.UpdateBusinessProfileRequest;
import com.growlyt.module.onboarding.entity.BusinessProfile;
import com.growlyt.module.onboarding.entity.CompetitorSnapshot;
import com.growlyt.module.onboarding.entity.Industry;
import com.growlyt.module.onboarding.entity.TargetPersona;
import org.mapstruct.*;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Mapper for BusinessProfile entity to DTO conversion.
 */
@Mapper(componentModel = "spring")
public interface BusinessProfileMapper {

    @Mapping(target = "organizationId", source = "organization.id")
    @Mapping(target = "industry", expression = "java(mapIndustry(profile.getIndustry()))")
    @Mapping(target = "location", expression = "java(mapLocation(profile))")
    @Mapping(target = "brandVoice", expression = "java(mapBrandVoiceFromEntity(profile.getBrandVoice()))")
    @Mapping(target = "marketingGoals", expression = "java(mapMarketingGoalsFromEntity(profile.getMarketingGoals()))")
    @Mapping(target = "productsServices", expression = "java(mapProductsServicesFromEntity(profile.getProductsServices()))")
    @Mapping(target = "aiGenerated", expression = "java(profile.isAiGenerated())")
    @Mapping(target = "personas", expression = "java(mapPersonasSummary(profile.getPersonas()))")
    @Mapping(target = "competitors", expression = "java(mapCompetitorsSummary(profile.getCompetitors()))")
    BusinessProfileResponse toResponse(BusinessProfile profile);

    default IndustryResponse mapIndustry(Industry industry) {
        if (industry == null) return null;
        return IndustryResponse.builder()
                .id(industry.getId())
                .name(industry.getName())
                .slug(industry.getSlug())
                .icon(industry.getIcon())
                .description(industry.getDescription())
                .parentId(industry.getParent() != null ? industry.getParent().getId() : null)
                .parentName(industry.getParent() != null ? industry.getParent().getName() : null)
                .build();
    }

    List<BusinessProfileResponse> toResponseList(List<BusinessProfile> profiles);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "organization", ignore = true)
    @Mapping(target = "industry", ignore = true)
    @Mapping(target = "serviceAreas", source = "serviceAreas")
    @Mapping(target = "socialProfiles", source = "socialProfiles")
    @Mapping(target = "productsServices", expression = "java(mapProductsServicesToEntity(request.getProductsServices()))")
    @Mapping(target = "brandVoice", expression = "java(mapBrandVoiceToEntity(request.getBrandVoice()))")
    @Mapping(target = "marketingGoals", expression = "java(mapMarketingGoalsToEntity(request.getMarketingGoals()))")
    @Mapping(target = "brandColors", source = "brandColors")
    @Mapping(target = "aiGeneratedAt", ignore = true)
    @Mapping(target = "aiConfidenceScore", ignore = true)
    @Mapping(target = "aiWarnings", ignore = true)
    @Mapping(target = "sourceType", ignore = true)
    @Mapping(target = "sourceUrl", ignore = true)
    @Mapping(target = "sourceDocuments", ignore = true)
    @Mapping(target = "status", ignore = true)
    @Mapping(target = "onboardingCompleted", ignore = true)
    @Mapping(target = "onboardingStep", ignore = true)
    @Mapping(target = "personas", ignore = true)
    @Mapping(target = "competitors", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    @Mapping(target = "targetMonthlyTraffic", expression = "java(request.getMarketingGoals() != null ? request.getMarketingGoals().getTargetMonthlyTraffic() : null)")
    @Mapping(target = "targetMonthlyLeads", expression = "java(request.getMarketingGoals() != null ? request.getMarketingGoals().getTargetMonthlyLeads() : null)")
    @Mapping(target = "targetMonthlyRevenue", expression = "java(request.getMarketingGoals() != null ? request.getMarketingGoals().getTargetMonthlyRevenue() : null)")
    BusinessProfile toEntity(CreateBusinessProfileRequest request);

    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "organization", ignore = true)
    @Mapping(target = "industry", ignore = true)
    @Mapping(target = "productsServices", expression = "java(request.getProductsServices() != null ? mapProductsServicesToEntity(request.getProductsServices()) : profile.getProductsServices())")
    @Mapping(target = "brandVoice", expression = "java(request.getBrandVoice() != null ? mapBrandVoiceToEntity(request.getBrandVoice()) : profile.getBrandVoice())")
    @Mapping(target = "marketingGoals", expression = "java(request.getMarketingGoals() != null ? mapMarketingGoalsToEntity(request.getMarketingGoals()) : profile.getMarketingGoals())")
    @Mapping(target = "aiGeneratedAt", ignore = true)
    @Mapping(target = "aiConfidenceScore", ignore = true)
    @Mapping(target = "aiWarnings", ignore = true)
    @Mapping(target = "sourceType", ignore = true)
    @Mapping(target = "sourceUrl", ignore = true)
    @Mapping(target = "sourceDocuments", ignore = true)
    @Mapping(target = "status", ignore = true)
    @Mapping(target = "onboardingCompleted", ignore = true)
    @Mapping(target = "onboardingStep", ignore = true)
    @Mapping(target = "personas", ignore = true)
    @Mapping(target = "competitors", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    void updateEntity(UpdateBusinessProfileRequest request, @MappingTarget BusinessProfile profile);

    // Custom mapping methods

    default BusinessProfileResponse.LocationDto mapLocation(BusinessProfile profile) {
        return BusinessProfileResponse.LocationDto.builder()
                .city(profile.getHeadquartersCity())
                .country(profile.getHeadquartersCountry())
                .serviceAreas(profile.getServiceAreas())
                .isLocal(profile.getIsLocalBusiness())
                .build();
    }

    @SuppressWarnings("unchecked")
    default BusinessProfileResponse.BrandVoiceDto mapBrandVoiceFromEntity(Map<String, Object> brandVoice) {
        if (brandVoice == null || brandVoice.isEmpty()) return null;

        return BusinessProfileResponse.BrandVoiceDto.builder()
                .tone((String) brandVoice.get("tone"))
                .personality((String) brandVoice.get("personality"))
                .adjectives(brandVoice.get("adjectives") instanceof List ? (List<String>) brandVoice.get("adjectives") : null)
                .avoidWords(brandVoice.get("avoidWords") instanceof List ? (List<String>) brandVoice.get("avoidWords") : null)
                .build();
    }

    @SuppressWarnings("unchecked")
    default BusinessProfileResponse.MarketingGoalsDto mapMarketingGoalsFromEntity(Map<String, Object> marketingGoals) {
        if (marketingGoals == null || marketingGoals.isEmpty()) return null;

        Integer targetTraffic = marketingGoals.get("targetMonthlyTraffic") instanceof Number ?
                ((Number) marketingGoals.get("targetMonthlyTraffic")).intValue() : null;
        Integer targetLeads = marketingGoals.get("targetMonthlyLeads") instanceof Number ?
                ((Number) marketingGoals.get("targetMonthlyLeads")).intValue() : null;

        return BusinessProfileResponse.MarketingGoalsDto.builder()
                .targetMonthlyTraffic(targetTraffic)
                .targetMonthlyLeads(targetLeads)
                .primaryGoals(marketingGoals.get("primaryGoals") instanceof List ? (List<String>) marketingGoals.get("primaryGoals") : null)
                .build();
    }

    @SuppressWarnings("unchecked")
    default List<BusinessProfileResponse.ProductServiceDto> mapProductsServicesFromEntity(List<Map<String, Object>> productsServices) {
        if (productsServices == null) return null;

        List<BusinessProfileResponse.ProductServiceDto> result = new ArrayList<>();
        for (Map<String, Object> ps : productsServices) {
            result.add(BusinessProfileResponse.ProductServiceDto.builder()
                    .name((String) ps.get("name"))
                    .description((String) ps.get("description"))
                    .priceRange((String) ps.get("priceRange"))
                    .build());
        }
        return result;
    }

    default Map<String, Object> mapBrandVoiceToEntity(CreateBusinessProfileRequest.BrandVoiceDto brandVoice) {
        if (brandVoice == null) return new HashMap<>();

        Map<String, Object> result = new HashMap<>();
        if (brandVoice.getTone() != null) result.put("tone", brandVoice.getTone());
        if (brandVoice.getPersonality() != null) result.put("personality", brandVoice.getPersonality());
        if (brandVoice.getAdjectives() != null) result.put("adjectives", brandVoice.getAdjectives());
        if (brandVoice.getAvoidWords() != null) result.put("avoidWords", brandVoice.getAvoidWords());
        return result;
    }

    default Map<String, Object> mapMarketingGoalsToEntity(CreateBusinessProfileRequest.MarketingGoalsDto marketingGoals) {
        if (marketingGoals == null) return new HashMap<>();

        Map<String, Object> result = new HashMap<>();
        if (marketingGoals.getTargetMonthlyTraffic() != null) result.put("targetMonthlyTraffic", marketingGoals.getTargetMonthlyTraffic());
        if (marketingGoals.getTargetMonthlyLeads() != null) result.put("targetMonthlyLeads", marketingGoals.getTargetMonthlyLeads());
        if (marketingGoals.getTargetMonthlyRevenue() != null) result.put("targetMonthlyRevenue", marketingGoals.getTargetMonthlyRevenue());
        if (marketingGoals.getPrimaryGoals() != null) result.put("primaryGoals", marketingGoals.getPrimaryGoals());
        return result;
    }

    default List<Map<String, Object>> mapProductsServicesToEntity(List<CreateBusinessProfileRequest.ProductServiceDto> productsServices) {
        if (productsServices == null) return new ArrayList<>();

        List<Map<String, Object>> result = new ArrayList<>();
        for (CreateBusinessProfileRequest.ProductServiceDto ps : productsServices) {
            Map<String, Object> map = new HashMap<>();
            if (ps.getName() != null) map.put("name", ps.getName());
            if (ps.getDescription() != null) map.put("description", ps.getDescription());
            if (ps.getPriceRange() != null) map.put("priceRange", ps.getPriceRange());
            result.add(map);
        }
        return result;
    }

    default List<BusinessProfileResponse.PersonaSummaryDto> mapPersonasSummary(List<TargetPersona> personas) {
        if (personas == null) return new ArrayList<>();

        return personas.stream()
                .filter(p -> p.getIsActive() != null && p.getIsActive())
                .map(p -> BusinessProfileResponse.PersonaSummaryDto.builder()
                        .id(p.getId())
                        .name(p.getName())
                        .roleTitle(p.getRoleTitle())
                        .priority(p.getPriority())
                        .aiGenerated(p.getAiGenerated() != null && p.getAiGenerated())
                        .build())
                .toList();
    }

    default List<BusinessProfileResponse.CompetitorSummaryDto> mapCompetitorsSummary(List<CompetitorSnapshot> competitors) {
        if (competitors == null) return new ArrayList<>();

        return competitors.stream()
                .filter(c -> c.getIsActive() != null && c.getIsActive())
                .map(c -> BusinessProfileResponse.CompetitorSummaryDto.builder()
                        .id(c.getId())
                        .name(c.getName())
                        .url(c.getUrl())
                        .rankPosition(c.getRankPosition())
                        .build())
                .toList();
    }
}
