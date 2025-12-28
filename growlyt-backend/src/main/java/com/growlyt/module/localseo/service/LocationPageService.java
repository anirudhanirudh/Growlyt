package com.growlyt.module.localseo.service;

import com.growlyt.common.exception.BusinessException;
import com.growlyt.common.exception.ResourceNotFoundException;
import com.growlyt.module.localseo.dto.*;
import com.growlyt.module.localseo.entity.LocationPage;
import com.growlyt.module.localseo.repository.LocationPageRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.*;

/**
 * Service for Location Page operations.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class LocationPageService {

    private final LocationPageRepository locationPageRepository;

    /**
     * Get paginated location pages.
     */
    @Transactional(readOnly = true)
    public Page<LocationPageResponse> getPages(UUID organizationId, String status, String pageType, Pageable pageable) {
        Page<LocationPage> page;

        if (status != null && !status.isBlank()) {
            List<LocationPage> filtered = locationPageRepository.findByOrganizationIdAndStatusOrderByLocationNameAsc(organizationId, status);
            // Convert to Page - in production, use a proper paginated query
            return Page.empty(pageable);
        }

        page = locationPageRepository.findByOrganizationIdOrderByLocationNameAsc(organizationId, pageable);
        return page.map(this::mapToResponse);
    }

    /**
     * Get a specific location page.
     */
    @Transactional(readOnly = true)
    public LocationPageResponse getPage(UUID organizationId, UUID pageId) {
        LocationPage page = locationPageRepository.findByOrganizationIdAndId(organizationId, pageId)
                .orElseThrow(() -> new ResourceNotFoundException("Location page not found"));
        return mapToResponse(page);
    }

    /**
     * Create a new location page.
     */
    @Transactional
    public LocationPageResponse createPage(UUID organizationId, CreateLocationPageRequest request, UUID userId) {
        // Check for duplicate slug
        if (request.getWebsiteId() != null &&
                locationPageRepository.existsByWebsiteIdAndSlug(request.getWebsiteId(), request.getSlug())) {
            throw new BusinessException("DUPLICATE_SLUG", "A page with this slug already exists");
        }

        LocationPage page = LocationPage.builder()
                .organizationId(organizationId)
                .websiteId(request.getWebsiteId())
                .gbpProfileId(request.getGbpProfileId())
                .pageType(request.getPageType())
                .title(request.getTitle())
                .slug(request.getSlug())
                .locationName(request.getLocationName())
                .city(request.getCity())
                .state(request.getState())
                .zip(request.getZip())
                .country(request.getCountry())
                .latitude(request.getLatitude())
                .longitude(request.getLongitude())
                .contentSections(request.getContentSections() != null ? request.getContentSections() : new ArrayList<>())
                .metaTitle(request.getMetaTitle())
                .metaDescription(request.getMetaDescription())
                .targetKeywords(request.getTargetKeywords() != null ? request.getTargetKeywords() : new ArrayList<>())
                .heroImageUrl(request.getHeroImageUrl())
                .galleryImages(request.getGalleryImages() != null ? request.getGalleryImages() : new ArrayList<>())
                .localSchema(generateLocalBusinessSchema(request))
                .status("draft")
                .createdBy(userId)
                .build();

        page = locationPageRepository.save(page);
        log.info("Created location page {} for organization {}", page.getId(), organizationId);

        return mapToResponse(page);
    }

    /**
     * Update a location page.
     */
    @Transactional
    public LocationPageResponse updatePage(UUID organizationId, UUID pageId, UpdateLocationPageRequest request) {
        LocationPage page = locationPageRepository.findByOrganizationIdAndId(organizationId, pageId)
                .orElseThrow(() -> new ResourceNotFoundException("Location page not found"));

        // Check for duplicate slug if changing
        if (request.getSlug() != null && !request.getSlug().equals(page.getSlug())) {
            if (page.getWebsiteId() != null &&
                    locationPageRepository.existsByWebsiteIdAndSlug(page.getWebsiteId(), request.getSlug())) {
                throw new BusinessException("DUPLICATE_SLUG", "A page with this slug already exists");
            }
            page.setSlug(request.getSlug());
        }

        if (request.getPageType() != null) {
            page.setPageType(request.getPageType());
        }
        if (request.getTitle() != null) {
            page.setTitle(request.getTitle());
        }
        if (request.getLocationName() != null) {
            page.setLocationName(request.getLocationName());
        }
        if (request.getCity() != null) {
            page.setCity(request.getCity());
        }
        if (request.getState() != null) {
            page.setState(request.getState());
        }
        if (request.getZip() != null) {
            page.setZip(request.getZip());
        }
        if (request.getCountry() != null) {
            page.setCountry(request.getCountry());
        }
        if (request.getLatitude() != null) {
            page.setLatitude(request.getLatitude());
        }
        if (request.getLongitude() != null) {
            page.setLongitude(request.getLongitude());
        }
        if (request.getContentSections() != null) {
            page.setContentSections(request.getContentSections());
        }
        if (request.getLocalSchema() != null) {
            page.setLocalSchema(request.getLocalSchema());
        }
        if (request.getMetaTitle() != null) {
            page.setMetaTitle(request.getMetaTitle());
        }
        if (request.getMetaDescription() != null) {
            page.setMetaDescription(request.getMetaDescription());
        }
        if (request.getTargetKeywords() != null) {
            page.setTargetKeywords(request.getTargetKeywords());
        }
        if (request.getHeroImageUrl() != null) {
            page.setHeroImageUrl(request.getHeroImageUrl());
        }
        if (request.getGalleryImages() != null) {
            page.setGalleryImages(request.getGalleryImages());
        }
        if (request.getTestimonials() != null) {
            page.setTestimonials(request.getTestimonials());
        }
        if (request.getFaqs() != null) {
            page.setFaqs(request.getFaqs());
        }

        page = locationPageRepository.save(page);
        log.info("Updated location page {}", pageId);

        return mapToResponse(page);
    }

    /**
     * Delete a location page.
     */
    @Transactional
    public void deletePage(UUID organizationId, UUID pageId) {
        LocationPage page = locationPageRepository.findByOrganizationIdAndId(organizationId, pageId)
                .orElseThrow(() -> new ResourceNotFoundException("Location page not found"));

        locationPageRepository.delete(page);
        log.info("Deleted location page {}", pageId);
    }

    /**
     * Publish a location page.
     */
    @Transactional
    public LocationPageResponse publishPage(UUID organizationId, UUID pageId) {
        LocationPage page = locationPageRepository.findByOrganizationIdAndId(organizationId, pageId)
                .orElseThrow(() -> new ResourceNotFoundException("Location page not found"));

        if (!"draft".equals(page.getStatus())) {
            throw new BusinessException("INVALID_STATUS", "Only draft pages can be published");
        }

        page.setStatus("published");
        page.setPublishedAt(Instant.now());

        // Generate published URL (in production, this would be the actual deployed URL)
        String baseUrl = "https://example.com"; // Would come from website config
        page.setPublishedUrl(baseUrl + "/" + page.getSlug());

        page = locationPageRepository.save(page);
        log.info("Published location page {}", pageId);

        return mapToResponse(page);
    }

    /**
     * Unpublish a location page.
     */
    @Transactional
    public LocationPageResponse unpublishPage(UUID organizationId, UUID pageId) {
        LocationPage page = locationPageRepository.findByOrganizationIdAndId(organizationId, pageId)
                .orElseThrow(() -> new ResourceNotFoundException("Location page not found"));

        if (!"published".equals(page.getStatus())) {
            throw new BusinessException("INVALID_STATUS", "Only published pages can be unpublished");
        }

        page.setStatus("draft");
        page = locationPageRepository.save(page);
        log.info("Unpublished location page {}", pageId);

        return mapToResponse(page);
    }

    /**
     * Archive a location page.
     */
    @Transactional
    public LocationPageResponse archivePage(UUID organizationId, UUID pageId) {
        LocationPage page = locationPageRepository.findByOrganizationIdAndId(organizationId, pageId)
                .orElseThrow(() -> new ResourceNotFoundException("Location page not found"));

        page.setStatus("archived");
        page = locationPageRepository.save(page);
        log.info("Archived location page {}", pageId);

        return mapToResponse(page);
    }

    /**
     * Generate AI content for a location page.
     */
    @Transactional
    public LocationPageResponse generateContent(UUID organizationId, UUID pageId) {
        LocationPage page = locationPageRepository.findByOrganizationIdAndId(organizationId, pageId)
                .orElseThrow(() -> new ResourceNotFoundException("Location page not found"));

        // In production, this would call an AI service to generate content
        // For now, we generate template-based content
        List<Map<String, Object>> contentSections = new ArrayList<>();

        // Hero section
        Map<String, Object> heroSection = new HashMap<>();
        heroSection.put("type", "hero");
        heroSection.put("heading", String.format("Welcome to Our %s Location", page.getLocationName()));
        heroSection.put("subheading", String.format("Serving customers in %s, %s and surrounding areas", page.getCity(), page.getState()));
        contentSections.add(heroSection);

        // About section
        Map<String, Object> aboutSection = new HashMap<>();
        aboutSection.put("type", "about");
        aboutSection.put("heading", String.format("About Our %s Office", page.getLocationName()));
        aboutSection.put("content", String.format("Our %s location is dedicated to providing exceptional service to the local community. With convenient access and a friendly team, we're here to help with all your needs.", page.getLocationName()));
        contentSections.add(aboutSection);

        // Services section
        Map<String, Object> servicesSection = new HashMap<>();
        servicesSection.put("type", "services");
        servicesSection.put("heading", "Our Services");
        servicesSection.put("services", List.of("Service 1", "Service 2", "Service 3"));
        contentSections.add(servicesSection);

        // Contact section
        Map<String, Object> contactSection = new HashMap<>();
        contactSection.put("type", "contact");
        contactSection.put("heading", "Contact Us");
        contactSection.put("address", String.format("%s, %s %s", page.getCity(), page.getState(), page.getZip()));
        contentSections.add(contactSection);

        page.setContentSections(contentSections);

        // Generate meta content
        if (page.getMetaTitle() == null || page.getMetaTitle().isBlank()) {
            page.setMetaTitle(String.format("%s | %s, %s", page.getTitle(), page.getCity(), page.getState()));
        }
        if (page.getMetaDescription() == null || page.getMetaDescription().isBlank()) {
            page.setMetaDescription(String.format("Visit our %s location. Serving %s, %s and nearby areas with quality services.", page.getLocationName(), page.getCity(), page.getState()));
        }

        // Generate target keywords
        if (page.getTargetKeywords() == null || page.getTargetKeywords().isEmpty()) {
            page.setTargetKeywords(List.of(
                    page.getLocationName(),
                    page.getCity(),
                    String.format("%s %s", page.getCity(), page.getState())
            ));
        }

        page = locationPageRepository.save(page);
        log.info("Generated content for location page {}", pageId);

        return mapToResponse(page);
    }

    /**
     * Get page statistics.
     */
    @Transactional(readOnly = true)
    public PageStats getStats(UUID organizationId) {
        long total = locationPageRepository.countByOrganizationId(organizationId);
        long published = locationPageRepository.countPublishedPages(organizationId);
        Long totalTraffic = locationPageRepository.getTotalTraffic(organizationId);

        List<Object[]> byType = locationPageRepository.countByPageType(organizationId);
        Map<String, Long> pagesByType = new HashMap<>();
        for (Object[] row : byType) {
            pagesByType.put((String) row[0], (Long) row[1]);
        }

        return PageStats.builder()
                .totalPages(total)
                .publishedPages(published)
                .draftPages(total - published)
                .totalTraffic(totalTraffic != null ? totalTraffic : 0L)
                .pagesByType(pagesByType)
                .build();
    }

    private Map<String, Object> generateLocalBusinessSchema(CreateLocationPageRequest request) {
        Map<String, Object> schema = new HashMap<>();
        schema.put("@context", "https://schema.org");
        schema.put("@type", "LocalBusiness");
        schema.put("name", request.getTitle());

        if (request.getCity() != null || request.getState() != null || request.getZip() != null) {
            Map<String, String> address = new HashMap<>();
            address.put("@type", "PostalAddress");
            if (request.getCity() != null) address.put("addressLocality", request.getCity());
            if (request.getState() != null) address.put("addressRegion", request.getState());
            if (request.getZip() != null) address.put("postalCode", request.getZip());
            if (request.getCountry() != null) address.put("addressCountry", request.getCountry());
            schema.put("address", address);
        }

        if (request.getLatitude() != null && request.getLongitude() != null) {
            Map<String, Object> geo = new HashMap<>();
            geo.put("@type", "GeoCoordinates");
            geo.put("latitude", request.getLatitude());
            geo.put("longitude", request.getLongitude());
            schema.put("geo", geo);
        }

        return schema;
    }

    @SuppressWarnings("unchecked")
    private LocationPageResponse mapToResponse(LocationPage page) {
        List<LocationPageResponse.Testimonial> testimonials = new ArrayList<>();
        if (page.getTestimonials() != null) {
            for (Map<String, Object> t : page.getTestimonials()) {
                testimonials.add(LocationPageResponse.Testimonial.builder()
                        .author((String) t.get("author"))
                        .text((String) t.get("text"))
                        .rating(t.get("rating") != null ? ((Number) t.get("rating")).intValue() : null)
                        .source((String) t.get("source"))
                        .build());
            }
        }

        List<LocationPageResponse.Faq> faqs = new ArrayList<>();
        if (page.getFaqs() != null) {
            for (Map<String, String> f : page.getFaqs()) {
                faqs.add(LocationPageResponse.Faq.builder()
                        .question(f.get("question"))
                        .answer(f.get("answer"))
                        .build());
            }
        }

        List<LocationPageResponse.KeywordRanking> rankings = new ArrayList<>();
        if (page.getRankings() != null) {
            for (Map<String, Object> r : page.getRankings()) {
                rankings.add(LocationPageResponse.KeywordRanking.builder()
                        .keyword((String) r.get("keyword"))
                        .position(r.get("position") != null ? ((Number) r.get("position")).intValue() : null)
                        .change(r.get("change") != null ? ((Number) r.get("change")).intValue() : null)
                        .build());
            }
        }

        return LocationPageResponse.builder()
                .id(page.getId())
                .websiteId(page.getWebsiteId())
                .gbpProfileId(page.getGbpProfileId())
                .pageType(page.getPageType())
                .title(page.getTitle())
                .slug(page.getSlug())
                .locationName(page.getLocationName())
                .city(page.getCity())
                .state(page.getState())
                .zip(page.getZip())
                .country(page.getCountry())
                .latitude(page.getLatitude())
                .longitude(page.getLongitude())
                .contentSections(page.getContentSections())
                .localSchema(page.getLocalSchema())
                .metaTitle(page.getMetaTitle())
                .metaDescription(page.getMetaDescription())
                .targetKeywords(page.getTargetKeywords())
                .heroImageUrl(page.getHeroImageUrl())
                .galleryImages(page.getGalleryImages())
                .testimonials(testimonials)
                .faqs(faqs)
                .nearbyLocations(new ArrayList<>())
                .status(page.getStatus())
                .publishedAt(page.getPublishedAt())
                .publishedUrl(page.getPublishedUrl())
                .trafficLast30Days(page.getTrafficLast30Days())
                .rankings(rankings)
                .createdAt(page.getCreatedAt())
                .updatedAt(page.getUpdatedAt())
                .build();
    }

    @lombok.Data
    @lombok.Builder
    @lombok.NoArgsConstructor
    @lombok.AllArgsConstructor
    public static class PageStats {
        private Long totalPages;
        private Long publishedPages;
        private Long draftPages;
        private Long totalTraffic;
        private Map<String, Long> pagesByType;
    }
}
