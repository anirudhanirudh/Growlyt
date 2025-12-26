package com.growlyt.module.seo.service;

import com.growlyt.module.organization.entity.Organization;
import com.growlyt.module.organization.repository.OrganizationRepository;
import com.growlyt.module.seo.dto.*;
import com.growlyt.module.seo.entity.*;
import com.growlyt.module.seo.mapper.IndexStatusMapper;
import com.growlyt.module.seo.repository.*;
import com.growlyt.module.website.entity.Website;
import com.growlyt.module.website.entity.WebsitePage;
import com.growlyt.module.website.repository.WebsitePageRepository;
import com.growlyt.module.website.repository.WebsiteRepository;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.*;
import java.util.stream.Collectors;

/**
 * Service for page index status monitoring.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class IndexStatusService {

    private final IndexStatusRepository indexStatusRepository;
    private final GscConnectionRepository gscConnectionRepository;
    private final WebsiteRepository websiteRepository;
    private final WebsitePageRepository pageRepository;
    private final OrganizationRepository organizationRepository;
    private final IndexStatusMapper indexStatusMapper;

    /**
     * Get all index statuses for a website.
     */
    @Transactional(readOnly = true)
    public Page<IndexStatusResponse> getIndexStatuses(UUID websiteId, IndexState state, Pageable pageable) {
        Page<IndexStatus> statuses;

        if (state != null) {
            statuses = indexStatusRepository.findByWebsiteIdAndIndexStateOrderByCheckedAtDesc(websiteId, state, pageable);
        } else {
            statuses = indexStatusRepository.findByWebsiteIdOrderByCheckedAtDesc(websiteId, pageable);
        }

        return statuses.map(indexStatusMapper::toResponse);
    }

    /**
     * Get index status for a specific URL.
     */
    @Transactional(readOnly = true)
    public IndexStatusResponse getStatusForUrl(UUID websiteId, String url) {
        return indexStatusRepository.findByWebsiteIdAndUrl(websiteId, url)
                .map(indexStatusMapper::toResponse)
                .orElse(null);
    }

    /**
     * Get index status summary.
     */
    @Transactional(readOnly = true)
    public Map<String, Object> getIndexSummary(UUID websiteId) {
        Map<String, Object> summary = new HashMap<>();

        long total = indexStatusRepository.countByWebsiteId(websiteId);
        long indexed = indexStatusRepository.countIndexedPages(websiteId);
        long notIndexed = indexStatusRepository.countNotIndexedPages(websiteId);

        summary.put("totalPages", total);
        summary.put("indexedPages", indexed);
        summary.put("notIndexedPages", notIndexed);
        summary.put("indexRate", total > 0 ? (double) indexed / total * 100 : 0);

        // Get breakdown by state
        List<Object[]> stateData = indexStatusRepository.countGroupedByState(websiteId);
        Map<String, Long> byState = new HashMap<>();
        for (Object[] row : stateData) {
            IndexState state = (IndexState) row[0];
            Long count = (Long) row[1];
            byState.put(state.name(), count);
        }
        summary.put("byState", byState);

        return summary;
    }

    /**
     * Sync index status from GSC.
     */
    @Transactional
    public void syncIndexStatus(UUID websiteId) {
        Website website = websiteRepository.findById(websiteId)
                .orElseThrow(() -> new EntityNotFoundException("Website not found: " + websiteId));

        GscConnection gscConnection = gscConnectionRepository.findByWebsiteId(websiteId)
                .orElseThrow(() -> new IllegalStateException("GSC is not connected for this website"));

        if (!gscConnection.getIsConnected()) {
            throw new IllegalStateException("GSC is not connected for this website");
        }

        // In a real implementation, this would call GSC URL Inspection API
        // For now, update statuses based on simulated data
        List<WebsitePage> pages = pageRepository.findByWebsite_IdOrderBySortOrderAsc(websiteId);
        Random random = new Random();

        for (WebsitePage page : pages) {
            String url = buildPageUrl(website, page);

            IndexStatus status = indexStatusRepository.findByWebsiteIdAndUrl(websiteId, url)
                    .orElse(IndexStatus.builder()
                            .organization(website.getOrganization())
                            .website(website)
                            .page(page)
                            .url(url)
                            .build());

            // Simulate index status (80% indexed)
            boolean isIndexed = random.nextDouble() < 0.8;
            status.setIsIndexed(isIndexed);
            status.setIndexState(isIndexed ? IndexState.INDEXED : IndexState.NOT_INDEXED);
            status.setCoverageState(isIndexed ? "SUBMITTED_AND_INDEXED" : "CRAWLED_NOT_INDEXED");
            status.setLastCrawlTime(Instant.now().minusSeconds(random.nextInt(86400 * 7)));
            status.setCrawlAllowed(true);
            // Check noIndex field directly
            status.setIndexingAllowed(page.getNoIndex() == null || !page.getNoIndex());
            status.setRobotsTxtState("ALLOWED");
            status.setCanonicalUrl(url);
            status.setCheckedAt(Instant.now());

            if (!isIndexed) {
                status.addIndexingIssue("Page not yet indexed by Google");
            }

            indexStatusRepository.save(status);
        }

        log.info("Synced index status for {} pages on website {}", pages.size(), websiteId);
    }

    /**
     * Request indexing for URLs.
     */
    @Transactional
    public Map<String, Object> requestIndexing(UUID websiteId, List<String> urls) {
        Website website = websiteRepository.findById(websiteId)
                .orElseThrow(() -> new EntityNotFoundException("Website not found: " + websiteId));

        GscConnection gscConnection = gscConnectionRepository.findByWebsiteId(websiteId)
                .orElseThrow(() -> new IllegalStateException("GSC is not connected for this website"));

        if (!gscConnection.getIsConnected()) {
            throw new IllegalStateException("GSC is not connected for this website");
        }

        int requestedCount = 0;
        List<String> requestedUrls = new ArrayList<>();
        List<String> failedUrls = new ArrayList<>();

        for (String url : urls) {
            try {
                Optional<IndexStatus> statusOpt = indexStatusRepository.findByWebsiteIdAndUrl(websiteId, url);

                if (statusOpt.isPresent()) {
                    IndexStatus status = statusOpt.get();
                    status.requestIndexing();
                    indexStatusRepository.save(status);
                    requestedUrls.add(url);
                    requestedCount++;
                } else {
                    // Create new status entry
                    IndexStatus status = IndexStatus.builder()
                            .organization(website.getOrganization())
                            .website(website)
                            .url(url)
                            .indexState(IndexState.PENDING)
                            .build();
                    status.requestIndexing();
                    indexStatusRepository.save(status);
                    requestedUrls.add(url);
                    requestedCount++;
                }

                // In a real implementation, we would call GSC URL Inspection API
                // to submit the URL for indexing
                log.info("Requested indexing for URL: {}", url);

            } catch (Exception e) {
                log.error("Failed to request indexing for URL {}: {}", url, e.getMessage());
                failedUrls.add(url);
            }
        }

        Map<String, Object> result = new HashMap<>();
        result.put("requested", requestedCount);
        result.put("requestedUrls", requestedUrls);
        result.put("failedUrls", failedUrls);
        return result;
    }

    /**
     * Get pages needing indexing.
     */
    @Transactional(readOnly = true)
    public List<IndexStatusResponse> getPagesNeedingIndexing(UUID websiteId, int limit) {
        List<IndexStatus> pages = indexStatusRepository.findPagesNeedingIndexing(
                websiteId, PageRequest.of(0, limit));
        return indexStatusMapper.toResponseList(pages);
    }

    /**
     * Get not indexed pages.
     */
    @Transactional(readOnly = true)
    public List<IndexStatusResponse> getNotIndexedPages(UUID websiteId) {
        List<IndexStatus> pages = indexStatusRepository.findNotIndexedPages(websiteId);
        return indexStatusMapper.toResponseList(pages);
    }

    /**
     * Check index status for a single URL.
     */
    @Transactional
    public IndexStatusResponse checkUrl(UUID websiteId, String url) {
        Website website = websiteRepository.findById(websiteId)
                .orElseThrow(() -> new EntityNotFoundException("Website not found: " + websiteId));

        // In a real implementation, this would call GSC URL Inspection API
        Random random = new Random();
        boolean isIndexed = random.nextDouble() < 0.8;

        IndexStatus status = indexStatusRepository.findByWebsiteIdAndUrl(websiteId, url)
                .orElse(IndexStatus.builder()
                        .organization(website.getOrganization())
                        .website(website)
                        .url(url)
                        .build());

        status.setIsIndexed(isIndexed);
        status.setIndexState(isIndexed ? IndexState.INDEXED : IndexState.NOT_INDEXED);
        status.setCoverageState(isIndexed ? "SUBMITTED_AND_INDEXED" : "CRAWLED_NOT_INDEXED");
        status.setCheckedAt(Instant.now());

        status = indexStatusRepository.save(status);
        return indexStatusMapper.toResponse(status);
    }

    /**
     * Initialize index status for all pages.
     */
    @Async
    public void initializeIndexStatuses(UUID websiteId) {
        try {
            Website website = websiteRepository.findById(websiteId)
                    .orElseThrow(() -> new EntityNotFoundException("Website not found: " + websiteId));

            List<WebsitePage> pages = pageRepository.findByWebsite_IdOrderBySortOrderAsc(websiteId);

            for (WebsitePage page : pages) {
                String url = buildPageUrl(website, page);

                if (!indexStatusRepository.findByWebsiteIdAndUrl(websiteId, url).isPresent()) {
                    IndexStatus status = IndexStatus.builder()
                            .organization(website.getOrganization())
                            .website(website)
                            .page(page)
                            .url(url)
                            .indexState(IndexState.PENDING)
                            .build();
                    indexStatusRepository.save(status);
                }
            }

            log.info("Initialized index statuses for {} pages on website {}", pages.size(), websiteId);
        } catch (Exception e) {
            log.error("Failed to initialize index statuses for website {}: {}", websiteId, e.getMessage());
        }
    }

    private String buildPageUrl(Website website, WebsitePage page) {
        String domain = website.getCustomDomain() != null
                ? website.getCustomDomain()
                : website.getSubdomain() + ".growlyt.site";
        return "https://" + domain + "/" + page.getSlug();
    }
}
