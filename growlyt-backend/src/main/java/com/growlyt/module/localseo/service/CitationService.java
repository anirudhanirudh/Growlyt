package com.growlyt.module.localseo.service;

import com.growlyt.common.exception.BusinessException;
import com.growlyt.common.exception.ResourceNotFoundException;
import com.growlyt.module.localseo.dto.*;
import com.growlyt.module.localseo.entity.Citation;
import com.growlyt.module.localseo.entity.CitationDirectory;
import com.growlyt.module.localseo.entity.GbpProfile;
import com.growlyt.module.localseo.entity.NapAuditResult;
import com.growlyt.module.localseo.repository.*;
import jakarta.persistence.criteria.Predicate;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.*;
import java.util.stream.Collectors;

/**
 * Service for Citation and NAP management.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class CitationService {

    private final CitationRepository citationRepository;
    private final CitationDirectoryRepository citationDirectoryRepository;
    private final NapAuditResultRepository napAuditResultRepository;
    private final GbpProfileRepository gbpProfileRepository;

    /**
     * Get all available citation directories.
     */
    @Transactional(readOnly = true)
    public List<CitationDirectoryResponse> getDirectories(String category, String industry) {
        List<CitationDirectory> directories;

        if (category != null && !category.isBlank()) {
            directories = citationDirectoryRepository.findByCategoryAndIsActiveTrueOrderByPriorityDesc(category);
        } else if (industry != null && !industry.isBlank()) {
            directories = citationDirectoryRepository.findByIndustryAndIsActiveTrueOrderByPriorityDesc(industry);
        } else {
            directories = citationDirectoryRepository.findByIsActiveTrueOrderByPriorityDesc();
        }

        return directories.stream()
                .map(this::mapDirectoryToResponse)
                .toList();
    }

    /**
     * Get citations with filtering and pagination.
     */
    @Transactional(readOnly = true)
    public CitationListResponse getCitations(
            UUID organizationId,
            String status,
            Boolean hasIssues,
            Pageable pageable) {

        Specification<Citation> spec = buildCitationSpecification(organizationId, status, hasIssues);
        Page<Citation> page = citationRepository.findAll(spec, pageable);

        List<CitationResponse> items = page.getContent().stream()
                .map(this::mapToResponse)
                .toList();

        // Calculate summary
        Double avgNapScore = citationRepository.getAverageNapScore(organizationId);
        long totalCitations = citationRepository.countByOrganizationId(organizationId);
        long liveCitations = citationRepository.countLiveCitations(organizationId);
        long consistentCitations = citationRepository.countConsistentCitations(organizationId);
        long inconsistentCitations = citationRepository.countInconsistentCitations(organizationId);

        Map<String, Long> byStatus = new HashMap<>();
        List<Object[]> statusCounts = citationRepository.countByStatus(organizationId);
        for (Object[] row : statusCounts) {
            byStatus.put((String) row[0], (Long) row[1]);
        }

        return CitationListResponse.builder()
                .items(items)
                .pagination(CitationListResponse.Pagination.builder()
                        .page(page.getNumber())
                        .size(page.getSize())
                        .total(page.getTotalElements())
                        .totalPages(page.getTotalPages())
                        .build())
                .summary(CitationListResponse.Summary.builder()
                        .napScore(avgNapScore != null ? avgNapScore.intValue() : 0)
                        .totalCitations(totalCitations)
                        .liveCitations(liveCitations)
                        .consistentCitations(consistentCitations)
                        .inconsistentCitations(inconsistentCitations)
                        .byStatus(byStatus)
                        .build())
                .build();
    }

    /**
     * Get a specific citation.
     */
    @Transactional(readOnly = true)
    public CitationResponse getCitation(UUID organizationId, UUID citationId) {
        Citation citation = citationRepository.findByOrganizationIdAndId(organizationId, citationId)
                .orElseThrow(() -> new ResourceNotFoundException("Citation not found"));
        return mapToResponse(citation);
    }

    /**
     * Create a new citation.
     */
    @Transactional
    public CitationResponse createCitation(UUID organizationId, CreateCitationRequest request) {
        CitationDirectory directory = citationDirectoryRepository.findById(request.getDirectoryId())
                .orElseThrow(() -> new ResourceNotFoundException("Directory not found"));

        if (citationRepository.existsByOrganizationIdAndDirectoryDomain(organizationId, directory.getDomain())) {
            throw new BusinessException("DUPLICATE_CITATION", "A citation for this directory already exists");
        }

        Citation citation = Citation.builder()
                .organizationId(organizationId)
                .directoryId(directory.getId())
                .directoryName(directory.getName())
                .directoryDomain(directory.getDomain())
                .listingUrl(request.getListingUrl())
                .businessName(request.getBusinessName())
                .addressLine1(request.getAddressLine1())
                .addressLine2(request.getAddressLine2())
                .city(request.getCity())
                .state(request.getState())
                .zip(request.getZip())
                .country(request.getCountry())
                .phone(request.getPhone())
                .website(request.getWebsite())
                .description(request.getDescription())
                .categories(request.getCategories() != null ? request.getCategories() : new ArrayList<>())
                .status("pending")
                .submissionType("manual")
                .build();

        citation = citationRepository.save(citation);
        log.info("Created citation {} for organization {}", citation.getId(), organizationId);

        return mapToResponse(citation);
    }

    /**
     * Update a citation.
     */
    @Transactional
    public CitationResponse updateCitation(UUID organizationId, UUID citationId, CreateCitationRequest request) {
        Citation citation = citationRepository.findByOrganizationIdAndId(organizationId, citationId)
                .orElseThrow(() -> new ResourceNotFoundException("Citation not found"));

        citation.setListingUrl(request.getListingUrl());
        citation.setBusinessName(request.getBusinessName());
        citation.setAddressLine1(request.getAddressLine1());
        citation.setAddressLine2(request.getAddressLine2());
        citation.setCity(request.getCity());
        citation.setState(request.getState());
        citation.setZip(request.getZip());
        citation.setCountry(request.getCountry());
        citation.setPhone(request.getPhone());
        citation.setWebsite(request.getWebsite());
        citation.setDescription(request.getDescription());
        if (request.getCategories() != null) {
            citation.setCategories(request.getCategories());
        }

        citation = citationRepository.save(citation);
        log.info("Updated citation {}", citationId);

        return mapToResponse(citation);
    }

    /**
     * Delete a citation.
     */
    @Transactional
    public void deleteCitation(UUID organizationId, UUID citationId) {
        Citation citation = citationRepository.findByOrganizationIdAndId(organizationId, citationId)
                .orElseThrow(() -> new ResourceNotFoundException("Citation not found"));

        citationRepository.delete(citation);
        log.info("Deleted citation {}", citationId);
    }

    /**
     * Submit a citation (mark as submitted).
     */
    @Transactional
    public CitationResponse submitCitation(UUID organizationId, UUID citationId) {
        Citation citation = citationRepository.findByOrganizationIdAndId(organizationId, citationId)
                .orElseThrow(() -> new ResourceNotFoundException("Citation not found"));

        citation.setStatus("submitted");
        citation.setSubmittedAt(Instant.now());
        citation = citationRepository.save(citation);

        log.info("Submitted citation {}", citationId);
        return mapToResponse(citation);
    }

    /**
     * Run NAP consistency audit.
     */
    @Transactional
    public NapAuditResult runNapAudit(UUID organizationId) {
        // Get canonical NAP from GBP profile
        List<GbpProfile> profiles = gbpProfileRepository.findByOrganizationIdOrderByBusinessNameAsc(organizationId);
        if (profiles.isEmpty()) {
            throw new BusinessException("NO_PROFILE", "No GBP profile found to use as canonical NAP");
        }

        GbpProfile canonicalProfile = profiles.get(0);
        String canonicalName = canonicalProfile.getBusinessName();
        Map<String, String> addr = canonicalProfile.getAddress();
        String canonicalAddress = formatAddress(addr);
        String canonicalPhone = normalizePhone(canonicalProfile.getPhone());
        String canonicalWebsite = canonicalProfile.getWebsite();

        // Get all citations
        List<Citation> citations = citationRepository.findByOrganizationIdAndStatusOrderByDirectoryNameAsc(organizationId, "live");

        int totalChecked = citations.size();
        int consistent = 0;
        int inconsistent = 0;
        List<Map<String, Object>> issues = new ArrayList<>();
        List<Map<String, Object>> recommendations = new ArrayList<>();

        for (Citation citation : citations) {
            List<Map<String, Object>> citationIssues = new ArrayList<>();
            int matchScore = 100;

            // Check name
            if (!matchesName(canonicalName, citation.getBusinessName())) {
                matchScore -= 40;
                citationIssues.add(createNapIssue("businessName", canonicalName, citation.getBusinessName(), "high"));
            }

            // Check address
            String citationAddress = formatAddress(citation);
            if (!matchesAddress(canonicalAddress, citationAddress)) {
                matchScore -= 30;
                citationIssues.add(createNapIssue("address", canonicalAddress, citationAddress, "high"));
            }

            // Check phone
            String citationPhone = normalizePhone(citation.getPhone());
            if (!matchesPhone(canonicalPhone, citationPhone)) {
                matchScore -= 20;
                citationIssues.add(createNapIssue("phone", canonicalProfile.getPhone(), citation.getPhone(), "medium"));
            }

            // Check website
            if (canonicalWebsite != null && citation.getWebsite() != null) {
                if (!normalizeUrl(canonicalWebsite).equals(normalizeUrl(citation.getWebsite()))) {
                    matchScore -= 10;
                    citationIssues.add(createNapIssue("website", canonicalWebsite, citation.getWebsite(), "low"));
                }
            }

            citation.setNapMatchScore(Math.max(0, matchScore));
            citation.setNapIssues(citationIssues);
            citation.setLastCheckedAt(Instant.now());
            citationRepository.save(citation);

            if (matchScore == 100) {
                consistent++;
            } else {
                inconsistent++;
                issues.add(Map.of(
                        "citation", citation.getDirectoryName(),
                        "score", matchScore,
                        "issues", citationIssues
                ));
            }
        }

        // Calculate overall score
        int overallScore = totalChecked > 0 ? (consistent * 100) / totalChecked : 100;

        // Get previous audit for comparison
        Optional<NapAuditResult> previousAudit = napAuditResultRepository.findLatestByOrganizationId(organizationId);
        Integer previousScore = previousAudit.map(NapAuditResult::getOverallScore).orElse(null);
        Integer scoreChange = previousScore != null ? overallScore - previousScore : null;

        // Create recommendations
        if (inconsistent > 0) {
            recommendations.add(Map.of(
                    "type", "fix_inconsistencies",
                    "message", String.format("Fix NAP inconsistencies in %d citations", inconsistent),
                    "priority", "high"
            ));
        }

        long missingCount = citationDirectoryRepository.countActiveDirectories() - totalChecked;
        if (missingCount > 10) {
            recommendations.add(Map.of(
                    "type", "add_citations",
                    "message", String.format("Add citations to %d more directories", missingCount),
                    "priority", "medium"
            ));
        }

        // Save audit result
        NapAuditResult auditResult = NapAuditResult.builder()
                .organizationId(organizationId)
                .gbpProfileId(canonicalProfile.getId())
                .overallScore(overallScore)
                .totalCitationsChecked(totalChecked)
                .consistentCitations(consistent)
                .inconsistentCitations(inconsistent)
                .missingCitations((int) missingCount)
                .canonicalName(canonicalName)
                .canonicalAddress(canonicalAddress)
                .canonicalPhone(canonicalProfile.getPhone())
                .canonicalWebsite(canonicalWebsite)
                .issues(issues)
                .recommendations(recommendations)
                .previousScore(previousScore)
                .scoreChange(scoreChange)
                .build();

        auditResult = napAuditResultRepository.save(auditResult);
        log.info("Completed NAP audit for organization {} with score {}", organizationId, overallScore);

        return auditResult;
    }

    /**
     * Get recommended directories (directories without citations).
     */
    @Transactional(readOnly = true)
    public List<CitationDirectoryResponse> getRecommendedDirectories(UUID organizationId, int limit) {
        List<CitationDirectory> allDirectories = citationDirectoryRepository.findByIsActiveTrueOrderByPriorityDesc();

        Set<String> existingDomains = citationRepository.findByOrganizationIdAndStatusOrderByDirectoryNameAsc(organizationId, "live")
                .stream()
                .map(Citation::getDirectoryDomain)
                .collect(Collectors.toSet());

        return allDirectories.stream()
                .filter(d -> !existingDomains.contains(d.getDomain()))
                .limit(limit)
                .map(this::mapDirectoryToResponse)
                .toList();
    }

    private Specification<Citation> buildCitationSpecification(UUID organizationId, String status, Boolean hasIssues) {
        return (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();

            predicates.add(cb.equal(root.get("organizationId"), organizationId));

            if (status != null && !status.isBlank()) {
                predicates.add(cb.equal(root.get("status"), status));
            }

            if (hasIssues != null && hasIssues) {
                predicates.add(cb.lessThan(root.get("napMatchScore"), 100));
            }

            query.orderBy(cb.asc(root.get("directoryName")));

            return cb.and(predicates.toArray(new Predicate[0]));
        };
    }

    private Map<String, Object> createNapIssue(String field, String expected, String found, String severity) {
        Map<String, Object> issue = new HashMap<>();
        issue.put("field", field);
        issue.put("expected", expected);
        issue.put("found", found);
        issue.put("severity", severity);
        return issue;
    }

    private String formatAddress(Map<String, String> addr) {
        if (addr == null || addr.isEmpty()) return "";
        return String.format("%s, %s, %s %s",
                addr.getOrDefault("street", ""),
                addr.getOrDefault("city", ""),
                addr.getOrDefault("state", ""),
                addr.getOrDefault("zip", "")).trim();
    }

    private String formatAddress(Citation citation) {
        return String.format("%s, %s, %s %s",
                citation.getAddressLine1() != null ? citation.getAddressLine1() : "",
                citation.getCity() != null ? citation.getCity() : "",
                citation.getState() != null ? citation.getState() : "",
                citation.getZip() != null ? citation.getZip() : "").trim();
    }

    private String normalizePhone(String phone) {
        if (phone == null) return "";
        return phone.replaceAll("[^0-9]", "");
    }

    private String normalizeUrl(String url) {
        if (url == null) return "";
        return url.toLowerCase()
                .replaceAll("^https?://", "")
                .replaceAll("^www\\.", "")
                .replaceAll("/$", "");
    }

    private boolean matchesName(String canonical, String found) {
        if (canonical == null || found == null) return false;
        return canonical.equalsIgnoreCase(found.trim());
    }

    private boolean matchesAddress(String canonical, String found) {
        if (canonical == null || found == null) return false;
        String norm1 = canonical.toLowerCase().replaceAll("[^a-z0-9]", "");
        String norm2 = found.toLowerCase().replaceAll("[^a-z0-9]", "");
        return norm1.equals(norm2);
    }

    private boolean matchesPhone(String canonical, String found) {
        if (canonical == null || found == null) return false;
        return canonical.equals(found);
    }

    private CitationDirectoryResponse mapDirectoryToResponse(CitationDirectory directory) {
        return CitationDirectoryResponse.builder()
                .id(directory.getId())
                .name(directory.getName())
                .domain(directory.getDomain())
                .description(directory.getDescription())
                .category(directory.getCategory())
                .industry(directory.getIndustry())
                .country(directory.getCountry())
                .domainAuthority(directory.getDomainAuthority())
                .isFree(directory.getIsFree())
                .submissionUrl(directory.getSubmissionUrl())
                .submissionType(directory.getSubmissionType())
                .avgIndexingDays(directory.getAvgIndexingDays())
                .requiresVerification(directory.getRequiresVerification())
                .supportsImages(directory.getSupportsImages())
                .supportsHours(directory.getSupportsHours())
                .supportsDescription(directory.getSupportsDescription())
                .logoUrl(directory.getLogoUrl())
                .priority(directory.getPriority())
                .build();
    }

    private CitationResponse mapToResponse(Citation citation) {
        List<CitationResponse.NapIssue> napIssues = new ArrayList<>();
        if (citation.getNapIssues() != null) {
            for (Map<String, Object> issue : citation.getNapIssues()) {
                napIssues.add(CitationResponse.NapIssue.builder()
                        .field((String) issue.get("field"))
                        .expected((String) issue.get("expected"))
                        .found((String) issue.get("found"))
                        .severity((String) issue.get("severity"))
                        .build());
            }
        }

        return CitationResponse.builder()
                .id(citation.getId())
                .directoryId(citation.getDirectoryId())
                .directoryName(citation.getDirectoryName())
                .directoryDomain(citation.getDirectoryDomain())
                .listingUrl(citation.getListingUrl())
                .businessName(citation.getBusinessName())
                .addressLine1(citation.getAddressLine1())
                .addressLine2(citation.getAddressLine2())
                .city(citation.getCity())
                .state(citation.getState())
                .zip(citation.getZip())
                .country(citation.getCountry())
                .phone(citation.getPhone())
                .website(citation.getWebsite())
                .description(citation.getDescription())
                .categories(citation.getCategories())
                .napMatchScore(citation.getNapMatchScore())
                .napIssues(napIssues)
                .status(citation.getStatus())
                .submissionType(citation.getSubmissionType())
                .submittedAt(citation.getSubmittedAt())
                .verifiedAt(citation.getVerifiedAt())
                .lastCheckedAt(citation.getLastCheckedAt())
                .errorMessage(citation.getErrorMessage())
                .createdAt(citation.getCreatedAt())
                .updatedAt(citation.getUpdatedAt())
                .build();
    }
}
