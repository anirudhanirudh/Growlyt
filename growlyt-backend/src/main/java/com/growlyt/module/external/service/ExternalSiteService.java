package com.growlyt.module.external.service;

import com.growlyt.common.exception.BusinessException;
import com.growlyt.common.exception.ConflictException;
import com.growlyt.common.exception.ResourceNotFoundException;
import com.growlyt.module.external.dto.ExternalSiteDto;
import com.growlyt.module.external.entity.ExternalSite;
import com.growlyt.module.external.entity.ExternalSiteType;
import com.growlyt.module.external.entity.VerificationMethod;
import com.growlyt.module.external.mapper.ExternalSiteMapper;
import com.growlyt.module.external.repository.CmsConnectionRepository;
import com.growlyt.module.external.repository.ExternalSiteRepository;
import com.growlyt.module.organization.entity.Organization;
import com.growlyt.module.organization.repository.OrganizationRepository;
import com.growlyt.module.system.service.AuditService;
import com.growlyt.module.user.entity.User;
import com.growlyt.module.user.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.client.RestTemplate;

import java.net.URI;
import java.time.Instant;
import java.util.*;
import java.util.stream.Collectors;

/**
 * Service for managing external websites.
 * Handles registration, CMS detection, verification, and CRUD operations.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class ExternalSiteService {

    private final ExternalSiteRepository externalSiteRepository;
    private final CmsConnectionRepository cmsConnectionRepository;
    private final OrganizationRepository organizationRepository;
    private final UserRepository userRepository;
    private final ExternalSiteMapper mapper;
    private final CmsDetectionService cmsDetectionService;
    private final AuditService auditService;
    private final RestTemplate restTemplate;

    // ==================== CRUD Operations ====================

    /**
     * Get all external sites for an organization.
     */
    @Transactional(readOnly = true)
    public List<ExternalSiteDto.Response> getExternalSites(UUID organizationId) {
        List<ExternalSite> sites = externalSiteRepository.findByOrganizationId(organizationId);
        return sites.stream()
                .map(site -> mapper.toResponse(site, checkCmsConnected(site.getId())))
                .toList();
    }

    /**
     * Get external sites with pagination.
     */
    @Transactional(readOnly = true)
    public Page<ExternalSiteDto.Response> getExternalSites(UUID organizationId, Pageable pageable) {
        Page<ExternalSite> sitesPage = externalSiteRepository.findByOrganizationId(organizationId, pageable);
        return sitesPage.map(site -> mapper.toResponse(site, checkCmsConnected(site.getId())));
    }

    /**
     * Get active external sites for an organization.
     */
    @Transactional(readOnly = true)
    public List<ExternalSiteDto.Response> getActiveExternalSites(UUID organizationId) {
        List<ExternalSite> sites = externalSiteRepository.findByOrganizationIdAndIsActiveTrue(organizationId);
        return sites.stream()
                .map(site -> mapper.toResponse(site, checkCmsConnected(site.getId())))
                .toList();
    }

    /**
     * Get a single external site by ID.
     */
    @Transactional(readOnly = true)
    public ExternalSiteDto.Response getExternalSite(UUID organizationId, UUID siteId) {
        ExternalSite site = findSiteOrThrow(organizationId, siteId);
        return mapper.toResponse(site, checkCmsConnected(site.getId()));
    }

    /**
     * Register a new external site.
     */
    @Transactional
    public ExternalSiteDto.Response createExternalSite(
            UUID organizationId,
            ExternalSiteDto.CreateRequest request,
            UUID userId) {

        // Validate organization exists
        Organization organization = organizationRepository.findById(organizationId)
                .orElseThrow(() -> new ResourceNotFoundException("Organization not found"));

        // Normalize URL
        String normalizedUrl = normalizeUrl(request.getSiteUrl());

        // Check for duplicate
        if (externalSiteRepository.existsByOrganizationIdAndSiteUrl(organizationId, normalizedUrl)) {
            throw new ConflictException("A site with this URL already exists");
        }

        // Create entity
        ExternalSite site = ExternalSite.builder()
                .organization(organization)
                .name(request.getName())
                .siteUrl(normalizedUrl)
                .siteType(request.getSiteType().name())
                .isActive(true)
                .isVerified(false)
                .settings(request.getSettings() != null ? request.getSettings() : new HashMap<>())
                .build();

        // Set creator
        if (userId != null) {
            userRepository.findById(userId).ifPresent(site::setCreatedBy);
        }

        // Generate verification token
        site.generateVerificationToken();

        // Detect CMS and check SSL
        try {
            ExternalSiteDto.CmsDetectionResponse detection = cmsDetectionService.detectCms(normalizedUrl);
            site.setDetectedCms(detection.getDetectedCms());
            site.setDetectedCmsVersion(detection.getVersion());
            site.setHasSsl(cmsDetectionService.checkSsl(normalizedUrl));
            site.setIsMobileFriendly(cmsDetectionService.checkMobileFriendly(normalizedUrl, null));
        } catch (Exception e) {
            log.warn("Could not detect CMS for {}: {}", normalizedUrl, e.getMessage());
        }

        site = externalSiteRepository.save(site);

        auditService.log("EXTERNAL_SITE_CREATED", "external_sites", site.getId(),
                Map.of("name", site.getName(), "url", site.getSiteUrl(), "type", site.getSiteType()));

        log.info("Created external site {} ({}) for org {}", site.getName(), site.getSiteUrl(), organizationId);

        return mapper.toResponse(site, false);
    }

    /**
     * Update an external site.
     */
    @Transactional
    public ExternalSiteDto.Response updateExternalSite(
            UUID organizationId,
            UUID siteId,
            ExternalSiteDto.UpdateRequest request) {

        ExternalSite site = findSiteOrThrow(organizationId, siteId);

        // Update fields
        if (request.getName() != null) {
            site.setName(request.getName());
        }
        if (request.getIsActive() != null) {
            site.setIsActive(request.getIsActive());
        }
        if (request.getGa4PropertyId() != null) {
            site.setGa4PropertyId(request.getGa4PropertyId());
            site.setGa4Connected(!request.getGa4PropertyId().isBlank());
        }
        if (request.getGscPropertyUrl() != null) {
            site.setGscPropertyUrl(request.getGscPropertyUrl());
            site.setGscConnected(!request.getGscPropertyUrl().isBlank());
        }
        if (request.getSettings() != null) {
            site.setSettings(request.getSettings());
        }

        site = externalSiteRepository.save(site);

        auditService.log("EXTERNAL_SITE_UPDATED", "external_sites", site.getId(),
                Map.of("name", site.getName()));

        log.info("Updated external site {} for org {}", siteId, organizationId);

        return mapper.toResponse(site, checkCmsConnected(site.getId()));
    }

    /**
     * Delete an external site.
     */
    @Transactional
    public void deleteExternalSite(UUID organizationId, UUID siteId) {
        ExternalSite site = findSiteOrThrow(organizationId, siteId);

        externalSiteRepository.delete(site);

        auditService.log("EXTERNAL_SITE_DELETED", "external_sites", siteId,
                Map.of("name", site.getName(), "url", site.getSiteUrl()));

        log.info("Deleted external site {} for org {}", siteId, organizationId);
    }

    // ==================== CMS Detection ====================

    /**
     * Detect CMS type for a site.
     */
    @Transactional
    public ExternalSiteDto.CmsDetectionResponse detectCms(UUID organizationId, UUID siteId) {
        ExternalSite site = findSiteOrThrow(organizationId, siteId);

        ExternalSiteDto.CmsDetectionResponse detection = cmsDetectionService.detectCms(site.getSiteUrl());

        // Update site with detection results
        site.setDetectedCms(detection.getDetectedCms());
        site.setDetectedCmsVersion(detection.getVersion());
        externalSiteRepository.save(site);

        return detection;
    }

    /**
     * Detect CMS type for a URL (without saving).
     */
    public ExternalSiteDto.CmsDetectionResponse detectCmsFromUrl(String url) {
        return cmsDetectionService.detectCms(url);
    }

    // ==================== Verification ====================

    /**
     * Initiate site ownership verification.
     */
    @Transactional
    public ExternalSiteDto.VerificationInitResponse initiateVerification(
            UUID organizationId,
            UUID siteId,
            ExternalSiteDto.VerificationInitRequest request) {

        ExternalSite site = findSiteOrThrow(organizationId, siteId);

        if (site.getIsVerified()) {
            throw new BusinessException("ALREADY_VERIFIED", "Site is already verified");
        }

        // Generate or use existing token
        if (site.getVerificationToken() == null) {
            site.generateVerificationToken();
        }

        site.setVerificationMethodEnum(request.getMethod());
        site = externalSiteRepository.save(site);

        String token = site.getVerificationToken();
        VerificationMethod method = request.getMethod();

        ExternalSiteDto.VerificationInitResponse.VerificationInitResponseBuilder responseBuilder =
                ExternalSiteDto.VerificationInitResponse.builder()
                        .method(method.name())
                        .token(token);

        switch (method) {
            case META_TAG:
                responseBuilder
                        .instructions("Add the following meta tag to your website's <head> section")
                        .codeSnippet("<meta name=\"growlyt-verification\" content=\"" + token + "\" />");
                break;
            case DNS_TXT:
                responseBuilder
                        .instructions("Add a TXT record to your domain's DNS configuration")
                        .dnsRecord("growlyt-verification=" + token);
                break;
            case HTML_FILE:
                responseBuilder
                        .instructions("Create a file named 'growlyt-verify.html' in your website's root directory")
                        .fileContent(token);
                break;
        }

        return responseBuilder.build();
    }

    /**
     * Check and complete site verification.
     */
    @Transactional
    public ExternalSiteDto.VerificationCheckResponse verifyOwnership(UUID organizationId, UUID siteId) {
        ExternalSite site = findSiteOrThrow(organizationId, siteId);

        if (site.getIsVerified()) {
            return ExternalSiteDto.VerificationCheckResponse.builder()
                    .verified(true)
                    .message("Site is already verified")
                    .verifiedAt(site.getVerifiedAt())
                    .build();
        }

        if (site.getVerificationMethod() == null || site.getVerificationToken() == null) {
            throw new BusinessException("VERIFICATION_NOT_INITIATED",
                    "Please initiate verification first by calling the verification endpoint");
        }

        VerificationMethod method = site.getVerificationMethodEnum();
        String token = site.getVerificationToken();
        String siteUrl = site.getSiteUrl();

        boolean verified = false;
        String message = "Verification failed";

        try {
            switch (method) {
                case META_TAG:
                    verified = verifyMetaTag(siteUrl, token);
                    message = verified ? "Meta tag verification successful" :
                            "Meta tag not found. Ensure the meta tag is in the <head> section.";
                    break;
                case DNS_TXT:
                    verified = verifyDnsTxt(siteUrl, token);
                    message = verified ? "DNS TXT record verification successful" :
                            "DNS TXT record not found. DNS changes may take up to 48 hours to propagate.";
                    break;
                case HTML_FILE:
                    verified = verifyHtmlFile(siteUrl, token);
                    message = verified ? "HTML file verification successful" :
                            "Verification file not found or content doesn't match.";
                    break;
            }
        } catch (Exception e) {
            log.error("Verification check failed for site {}: {}", siteId, e.getMessage());
            message = "Verification check failed: " + e.getMessage();
        }

        if (verified) {
            site.markVerified();
            externalSiteRepository.save(site);

            auditService.log("EXTERNAL_SITE_VERIFIED", "external_sites", siteId,
                    Map.of("method", method.name()));

            log.info("Site {} verified via {} for org {}", siteId, method, organizationId);
        }

        return ExternalSiteDto.VerificationCheckResponse.builder()
                .verified(verified)
                .message(message)
                .verifiedAt(verified ? site.getVerifiedAt() : null)
                .build();
    }

    // ==================== Summary & List ====================

    /**
     * Get external sites summary for dashboard.
     */
    @Transactional(readOnly = true)
    public ExternalSiteDto.Summary getSummary(UUID organizationId) {
        List<ExternalSite> sites = externalSiteRepository.findByOrganizationId(organizationId);

        int totalSites = sites.size();
        int activeSites = (int) sites.stream().filter(s -> Boolean.TRUE.equals(s.getIsActive())).count();
        int verifiedSites = (int) sites.stream().filter(s -> Boolean.TRUE.equals(s.getIsVerified())).count();
        int analyticsConnected = (int) sites.stream().filter(ExternalSite::hasAnalyticsConnected).count();

        // Count CMS connected sites
        int cmsConnectedSites = (int) sites.stream()
                .filter(site -> cmsConnectionRepository.existsByExternalSiteId(site.getId()))
                .count();

        Map<String, Integer> countBySiteType = sites.stream()
                .collect(Collectors.groupingBy(
                        ExternalSite::getSiteType,
                        Collectors.collectingAndThen(Collectors.counting(), Long::intValue)
                ));

        return ExternalSiteDto.Summary.builder()
                .totalSites(totalSites)
                .activeSites(activeSites)
                .verifiedSites(verifiedSites)
                .cmsConnectedSites(cmsConnectedSites)
                .analyticsConnectedSites(analyticsConnected)
                .countBySiteType(countBySiteType)
                .build();
    }

    /**
     * Get site list items for selectors/dropdowns.
     */
    @Transactional(readOnly = true)
    public List<ExternalSiteDto.ListItem> getSiteListItems(UUID organizationId) {
        List<ExternalSite> sites = externalSiteRepository.findByOrganizationIdAndIsActiveTrue(organizationId);
        return sites.stream()
                .map(site -> mapper.toListItem(site, checkCmsConnected(site.getId())))
                .toList();
    }

    /**
     * Search sites by name.
     */
    @Transactional(readOnly = true)
    public Page<ExternalSiteDto.Response> searchSites(UUID organizationId, String query, Pageable pageable) {
        Page<ExternalSite> sitesPage = externalSiteRepository.searchByName(organizationId, query, pageable);
        return sitesPage.map(site -> mapper.toResponse(site, checkCmsConnected(site.getId())));
    }

    /**
     * Get sites by type.
     */
    @Transactional(readOnly = true)
    public List<ExternalSiteDto.Response> getSitesByType(UUID organizationId, ExternalSiteType siteType) {
        List<ExternalSite> sites = externalSiteRepository.findByOrganizationIdAndSiteType(
                organizationId, siteType.name());
        return sites.stream()
                .map(site -> mapper.toResponse(site, checkCmsConnected(site.getId())))
                .toList();
    }

    // ==================== Internal Helpers ====================

    private ExternalSite findSiteOrThrow(UUID organizationId, UUID siteId) {
        return externalSiteRepository.findByIdAndOrganizationId(siteId, organizationId)
                .orElseThrow(() -> new ResourceNotFoundException("External site not found"));
    }

    private String normalizeUrl(String url) {
        if (url == null) {
            return null;
        }
        String normalized = url.toLowerCase().trim();
        if (!normalized.startsWith("http://") && !normalized.startsWith("https://")) {
            normalized = "https://" + normalized;
        }
        if (normalized.endsWith("/")) {
            normalized = normalized.substring(0, normalized.length() - 1);
        }
        return normalized;
    }

    private boolean checkCmsConnected(UUID siteId) {
        return cmsConnectionRepository.existsByExternalSiteId(siteId);
    }

    // ==================== Verification Methods ====================

    private boolean verifyMetaTag(String siteUrl, String token) {
        try {
            HttpHeaders headers = new HttpHeaders();
            headers.set("User-Agent", "Growlyt-Verification-Bot/1.0");
            HttpEntity<String> entity = new HttpEntity<>(headers);

            ResponseEntity<String> response = restTemplate.exchange(
                    siteUrl,
                    HttpMethod.GET,
                    entity,
                    String.class
            );

            if (response.getBody() != null) {
                String expectedTag = "growlyt-verification";
                return response.getBody().contains(expectedTag) && response.getBody().contains(token);
            }
        } catch (Exception e) {
            log.debug("Meta tag verification failed: {}", e.getMessage());
        }
        return false;
    }

    private boolean verifyDnsTxt(String siteUrl, String token) {
        try {
            // Extract domain from URL
            URI uri = URI.create(siteUrl);
            String domain = uri.getHost();

            // Perform DNS lookup
            // In production, use a DNS library like dnsjava
            // For now, this is a placeholder
            log.info("DNS verification for domain {} with token {}", domain, token);

            // This would need actual DNS lookup implementation
            return false;
        } catch (Exception e) {
            log.debug("DNS verification failed: {}", e.getMessage());
        }
        return false;
    }

    private boolean verifyHtmlFile(String siteUrl, String token) {
        try {
            String fileUrl = siteUrl + "/growlyt-verify.html";

            HttpHeaders headers = new HttpHeaders();
            headers.set("User-Agent", "Growlyt-Verification-Bot/1.0");
            HttpEntity<String> entity = new HttpEntity<>(headers);

            ResponseEntity<String> response = restTemplate.exchange(
                    fileUrl,
                    HttpMethod.GET,
                    entity,
                    String.class
            );

            if (response.getStatusCode().is2xxSuccessful() && response.getBody() != null) {
                return response.getBody().trim().equals(token);
            }
        } catch (Exception e) {
            log.debug("HTML file verification failed: {}", e.getMessage());
        }
        return false;
    }
}
