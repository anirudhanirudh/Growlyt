package com.growlyt.module.localseo.service;

import com.growlyt.common.exception.BusinessException;
import com.growlyt.common.exception.ResourceNotFoundException;
import com.growlyt.module.localseo.dto.*;
import com.growlyt.module.localseo.entity.GbpProfile;
import com.growlyt.module.localseo.repository.GbpProfileRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.*;

/**
 * Service for Google Business Profile operations.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class GbpProfileService {

    private final GbpProfileRepository gbpProfileRepository;

    /**
     * Get all GBP profiles for an organization.
     */
    @Transactional(readOnly = true)
    public List<GbpProfileResponse> getProfiles(UUID organizationId) {
        return gbpProfileRepository.findByOrganizationIdOrderByBusinessNameAsc(organizationId)
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    /**
     * Get a specific GBP profile.
     */
    @Transactional(readOnly = true)
    public GbpProfileResponse getProfile(UUID organizationId, UUID profileId) {
        GbpProfile profile = gbpProfileRepository.findByOrganizationIdAndId(organizationId, profileId)
                .orElseThrow(() -> new ResourceNotFoundException("GBP Profile not found"));
        return mapToResponse(profile);
    }

    /**
     * Create a new GBP profile.
     */
    @Transactional
    public GbpProfileResponse createProfile(UUID organizationId, CreateGbpProfileRequest request) {
        if (gbpProfileRepository.existsByOrganizationIdAndBusinessName(organizationId, request.getBusinessName())) {
            throw new BusinessException("DUPLICATE_PROFILE", "A profile with this business name already exists");
        }

        GbpProfile profile = GbpProfile.builder()
                .organizationId(organizationId)
                .businessName(request.getBusinessName())
                .categoryPrimary(request.getCategoryPrimary())
                .categoriesSecondary(request.getCategoriesSecondary() != null ? request.getCategoriesSecondary() : new ArrayList<>())
                .address(request.getAddress() != null ? request.getAddress() : new HashMap<>())
                .phone(request.getPhone())
                .website(request.getWebsite())
                .shortDescription(request.getShortDescription())
                .description(request.getDescription())
                .hours(request.getHours() != null ? request.getHours() : new HashMap<>())
                .verificationStatus("pending")
                .optimizationScore(0)
                .build();

        profile = gbpProfileRepository.save(profile);

        // Calculate initial optimization score
        calculateOptimizationScore(profile);
        profile = gbpProfileRepository.save(profile);

        log.info("Created GBP profile {} for organization {}", profile.getId(), organizationId);
        return mapToResponse(profile);
    }

    /**
     * Update a GBP profile.
     */
    @Transactional
    public GbpProfileResponse updateProfile(UUID organizationId, UUID profileId, UpdateGbpProfileRequest request) {
        GbpProfile profile = gbpProfileRepository.findByOrganizationIdAndId(organizationId, profileId)
                .orElseThrow(() -> new ResourceNotFoundException("GBP Profile not found"));

        if (request.getBusinessName() != null) {
            profile.setBusinessName(request.getBusinessName());
        }
        if (request.getCategoryPrimary() != null) {
            profile.setCategoryPrimary(request.getCategoryPrimary());
        }
        if (request.getCategoriesSecondary() != null) {
            profile.setCategoriesSecondary(request.getCategoriesSecondary());
        }
        if (request.getAddress() != null) {
            profile.setAddress(request.getAddress());
        }
        if (request.getPhone() != null) {
            profile.setPhone(request.getPhone());
        }
        if (request.getWebsite() != null) {
            profile.setWebsite(request.getWebsite());
        }
        if (request.getShortDescription() != null) {
            profile.setShortDescription(request.getShortDescription());
        }
        if (request.getDescription() != null) {
            profile.setDescription(request.getDescription());
        }
        if (request.getHours() != null) {
            profile.setHours(request.getHours());
        }
        if (request.getSpecialHours() != null) {
            profile.setSpecialHours(request.getSpecialHours());
        }
        if (request.getAttributes() != null) {
            profile.setAttributes(request.getAttributes());
        }
        if (request.getServices() != null) {
            profile.setServices(request.getServices());
        }
        if (request.getProducts() != null) {
            profile.setProducts(request.getProducts());
        }
        if (request.getLogoUrl() != null) {
            profile.setLogoUrl(request.getLogoUrl());
        }
        if (request.getCoverUrl() != null) {
            profile.setCoverUrl(request.getCoverUrl());
        }

        // Recalculate optimization score
        calculateOptimizationScore(profile);
        profile = gbpProfileRepository.save(profile);

        log.info("Updated GBP profile {}", profileId);
        return mapToResponse(profile);
    }

    /**
     * Delete a GBP profile.
     */
    @Transactional
    public void deleteProfile(UUID organizationId, UUID profileId) {
        GbpProfile profile = gbpProfileRepository.findByOrganizationIdAndId(organizationId, profileId)
                .orElseThrow(() -> new ResourceNotFoundException("GBP Profile not found"));

        gbpProfileRepository.delete(profile);
        log.info("Deleted GBP profile {}", profileId);
    }

    /**
     * Sync profile with Google (placeholder for actual Google API integration).
     */
    @Transactional
    public GbpProfileResponse syncWithGoogle(UUID organizationId, UUID profileId) {
        GbpProfile profile = gbpProfileRepository.findByOrganizationIdAndId(organizationId, profileId)
                .orElseThrow(() -> new ResourceNotFoundException("GBP Profile not found"));

        // In production, this would call the Google Business Profile API
        // For now, we simulate a sync
        profile.setLastSyncedAt(Instant.now());
        profile = gbpProfileRepository.save(profile);

        log.info("Synced GBP profile {} with Google", profileId);
        return mapToResponse(profile);
    }

    /**
     * Calculate and update optimization score.
     */
    private void calculateOptimizationScore(GbpProfile profile) {
        int score = 0;
        List<Map<String, Object>> issues = new ArrayList<>();

        // Business name (10 points)
        if (profile.getBusinessName() != null && !profile.getBusinessName().isBlank()) {
            score += 10;
        } else {
            issues.add(createIssue("businessName", "Business name is missing", "Add your business name", "high"));
        }

        // Primary category (10 points)
        if (profile.getCategoryPrimary() != null && !profile.getCategoryPrimary().isBlank()) {
            score += 10;
        } else {
            issues.add(createIssue("categoryPrimary", "Primary category is missing", "Select your primary business category", "high"));
        }

        // Address (15 points)
        if (profile.getAddress() != null && !profile.getAddress().isEmpty()) {
            Map<String, String> addr = profile.getAddress();
            if (addr.containsKey("street") && addr.containsKey("city") && addr.containsKey("state") && addr.containsKey("zip")) {
                score += 15;
            } else {
                score += 5;
                issues.add(createIssue("address", "Address is incomplete", "Complete your full address", "high"));
            }
        } else {
            issues.add(createIssue("address", "Address is missing", "Add your business address", "high"));
        }

        // Phone (10 points)
        if (profile.getPhone() != null && !profile.getPhone().isBlank()) {
            score += 10;
        } else {
            issues.add(createIssue("phone", "Phone number is missing", "Add a phone number", "medium"));
        }

        // Website (10 points)
        if (profile.getWebsite() != null && !profile.getWebsite().isBlank()) {
            score += 10;
        } else {
            issues.add(createIssue("website", "Website is missing", "Add your website URL", "medium"));
        }

        // Description (10 points)
        if (profile.getDescription() != null && profile.getDescription().length() >= 100) {
            score += 10;
        } else if (profile.getDescription() != null && !profile.getDescription().isBlank()) {
            score += 5;
            issues.add(createIssue("description", "Description is too short", "Add at least 100 characters to your description", "low"));
        } else {
            issues.add(createIssue("description", "Description is missing", "Add a detailed business description", "medium"));
        }

        // Short description (5 points)
        if (profile.getShortDescription() != null && !profile.getShortDescription().isBlank()) {
            score += 5;
        } else {
            issues.add(createIssue("shortDescription", "Short description is missing", "Add a short description (max 750 chars)", "low"));
        }

        // Business hours (10 points)
        if (profile.getHours() != null && !profile.getHours().isEmpty()) {
            score += 10;
        } else {
            issues.add(createIssue("hours", "Business hours are missing", "Add your business hours", "high"));
        }

        // Photos (10 points)
        if (profile.getPhotos() != null && profile.getPhotos().size() >= 5) {
            score += 10;
        } else if (profile.getPhotos() != null && !profile.getPhotos().isEmpty()) {
            score += 5;
            issues.add(createIssue("photos", "Not enough photos", "Add at least 5 photos to your profile", "medium"));
        } else {
            issues.add(createIssue("photos", "No photos added", "Add photos of your business", "high"));
        }

        // Logo (5 points)
        if (profile.getLogoUrl() != null && !profile.getLogoUrl().isBlank()) {
            score += 5;
        } else {
            issues.add(createIssue("logoUrl", "Logo is missing", "Upload your business logo", "medium"));
        }

        // Cover photo (5 points)
        if (profile.getCoverUrl() != null && !profile.getCoverUrl().isBlank()) {
            score += 5;
        } else {
            issues.add(createIssue("coverUrl", "Cover photo is missing", "Upload a cover photo", "low"));
        }

        profile.setOptimizationScore(score);
        profile.setOptimizationIssues(issues);
    }

    private Map<String, Object> createIssue(String field, String issue, String recommendation, String severity) {
        Map<String, Object> issueMap = new HashMap<>();
        issueMap.put("field", field);
        issueMap.put("issue", issue);
        issueMap.put("recommendation", recommendation);
        issueMap.put("severity", severity);
        return issueMap;
    }

    private GbpProfileResponse mapToResponse(GbpProfile profile) {
        List<GbpProfileResponse.OptimizationIssue> issues = new ArrayList<>();
        if (profile.getOptimizationIssues() != null) {
            for (Map<String, Object> issue : profile.getOptimizationIssues()) {
                issues.add(GbpProfileResponse.OptimizationIssue.builder()
                        .field((String) issue.get("field"))
                        .issue((String) issue.get("issue"))
                        .recommendation((String) issue.get("recommendation"))
                        .severity((String) issue.get("severity"))
                        .build());
            }
        }

        return GbpProfileResponse.builder()
                .id(profile.getId())
                .googleLocationId(profile.getGoogleLocationId())
                .businessName(profile.getBusinessName())
                .categoryPrimary(profile.getCategoryPrimary())
                .categoriesSecondary(profile.getCategoriesSecondary())
                .address(profile.getAddress())
                .phone(profile.getPhone())
                .website(profile.getWebsite())
                .description(profile.getDescription())
                .shortDescription(profile.getShortDescription())
                .hours(profile.getHours())
                .specialHours(profile.getSpecialHours())
                .attributes(profile.getAttributes())
                .services(profile.getServices())
                .products(profile.getProducts())
                .photos(profile.getPhotos())
                .logoUrl(profile.getLogoUrl())
                .coverUrl(profile.getCoverUrl())
                .verificationStatus(profile.getVerificationStatus())
                .lastSyncedAt(profile.getLastSyncedAt())
                .optimizationScore(profile.getOptimizationScore())
                .optimizationIssues(issues)
                .isConnected(profile.getGoogleAccessToken() != null)
                .createdAt(profile.getCreatedAt())
                .updatedAt(profile.getUpdatedAt())
                .build();
    }
}
