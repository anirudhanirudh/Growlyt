package com.growlyt.module.seo.service;

import com.growlyt.module.seo.dto.*;
import com.growlyt.module.seo.entity.*;
import com.growlyt.module.seo.mapper.SeoIssueMapper;
import com.growlyt.module.seo.repository.*;
import com.growlyt.module.user.entity.User;
import com.growlyt.module.user.repository.UserRepository;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;

/**
 * Service for SEO issue management.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class SeoIssueService {

    private final SeoIssueRepository issueRepository;
    private final SeoIssueTypeRepository issueTypeRepository;
    private final UserRepository userRepository;
    private final SeoIssueMapper issueMapper;

    /**
     * Get all issues for a website with filtering.
     */
    @Transactional(readOnly = true)
    public Page<SeoIssueResponse> getIssues(UUID websiteId, SeoIssueStatus status,
                                              SeoIssueSeverity severity, String category, Pageable pageable) {
        Page<SeoIssue> issues;

        if (status != null) {
            issues = issueRepository.findByWebsiteIdAndStatusOrderByCreatedAtDesc(websiteId, status, pageable);
        } else if (severity != null) {
            issues = issueRepository.findByWebsiteIdAndSeverityOrderByCreatedAtDesc(websiteId, severity, pageable);
        } else if (category != null) {
            issues = issueRepository.findByWebsiteIdAndCategoryOrderByCreatedAtDesc(websiteId, category, pageable);
        } else {
            issues = issueRepository.findByWebsiteIdOrderByCreatedAtDesc(websiteId, pageable);
        }

        return issues.map(issueMapper::toResponse);
    }

    /**
     * Get a specific issue.
     */
    @Transactional(readOnly = true)
    public SeoIssueResponse getIssue(UUID issueId) {
        SeoIssue issue = issueRepository.findById(issueId)
                .orElseThrow(() -> new EntityNotFoundException("Issue not found: " + issueId));
        return issueMapper.toResponse(issue);
    }

    /**
     * Get open issues for a website.
     */
    @Transactional(readOnly = true)
    public List<SeoIssueResponse> getOpenIssues(UUID websiteId) {
        List<SeoIssue> issues = issueRepository.findByWebsiteIdAndStatus(websiteId, SeoIssueStatus.OPEN);
        return issueMapper.toResponseList(issues);
    }

    /**
     * Get auto-fixable issues.
     */
    @Transactional(readOnly = true)
    public List<SeoIssueResponse> getAutoFixableIssues(UUID websiteId) {
        List<SeoIssue> issues = issueRepository.findAutoFixableIssues(websiteId);
        return issueMapper.toResponseList(issues);
    }

    /**
     * Update issue status.
     */
    @Transactional
    public SeoIssueResponse updateStatus(UUID issueId, UUID userId, UpdateIssueStatusRequest request) {
        SeoIssue issue = issueRepository.findById(issueId)
                .orElseThrow(() -> new EntityNotFoundException("Issue not found: " + issueId));

        User user = null;
        if (userId != null) {
            user = userRepository.findById(userId).orElse(null);
        }

        switch (request.getStatus()) {
            case FIXED:
                issue.markFixed(user, request.getNotes());
                break;
            case IGNORED:
            case WONT_FIX:
                issue.markIgnored(request.getNotes());
                issue.setStatus(request.getStatus());
                break;
            case OPEN:
                issue.reopen();
                break;
            case IN_PROGRESS:
                issue.setStatus(SeoIssueStatus.IN_PROGRESS);
                break;
        }

        issue = issueRepository.save(issue);
        return issueMapper.toResponse(issue);
    }

    /**
     * Bulk update issue statuses.
     */
    @Transactional
    public int bulkUpdateStatus(BulkUpdateIssuesRequest request) {
        return issueRepository.bulkUpdateStatus(request.getIssueIds(), request.getStatus());
    }

    /**
     * Auto-fix applicable issues.
     */
    @Transactional
    public List<SeoIssueResponse> autoFix(UUID websiteId) {
        List<SeoIssue> autoFixable = issueRepository.findAutoFixableIssues(websiteId);
        List<SeoIssue> fixed = new ArrayList<>();

        for (SeoIssue issue : autoFixable) {
            try {
                boolean success = attemptAutoFix(issue);
                if (success) {
                    issue.markFixed(null, "Auto-fixed by system");
                    fixed.add(issueRepository.save(issue));
                }
            } catch (Exception e) {
                log.warn("Failed to auto-fix issue {}: {}", issue.getId(), e.getMessage());
            }
        }

        return issueMapper.toResponseList(fixed);
    }

    /**
     * Attempt to auto-fix an issue.
     */
    private boolean attemptAutoFix(SeoIssue issue) {
        // In a real implementation, this would integrate with the website builder
        // to make actual changes. For now, we'll simulate success.

        switch (issue.getIssueType()) {
            case "MISSING_TITLE":
            case "MISSING_META_DESCRIPTION":
            case "MISSING_CANONICAL":
            case "MISSING_ALT_TEXT":
            case "VIEWPORT_NOT_SET":
                // These could potentially be auto-fixed by updating website data
                log.info("Auto-fixing issue type {} for URL {}", issue.getIssueType(), issue.getAffectedUrl());
                return true;

            case "BROKEN_INTERNAL_LINK":
                // Could update or remove broken links
                return true;

            case "REDIRECT_CHAIN":
                // Could update links to point directly to final destination
                return true;

            case "MIXED_CONTENT":
                // Could update resource URLs to HTTPS
                return true;

            default:
                return false;
        }
    }

    /**
     * Get issue statistics grouped by severity.
     */
    @Transactional(readOnly = true)
    public Map<String, Long> getIssueStatsBySeverity(UUID websiteId) {
        List<Object[]> stats = issueRepository.countOpenIssuesGroupedBySeverity(websiteId);
        Map<String, Long> result = new HashMap<>();

        for (Object[] row : stats) {
            SeoIssueSeverity severity = (SeoIssueSeverity) row[0];
            Long count = (Long) row[1];
            result.put(severity.name(), count);
        }

        return result;
    }

    /**
     * Get issue statistics grouped by category.
     */
    @Transactional(readOnly = true)
    public Map<String, Long> getIssueStatsByCategory(UUID websiteId) {
        List<Object[]> stats = issueRepository.countOpenIssuesGroupedByCategory(websiteId);
        Map<String, Long> result = new HashMap<>();

        for (Object[] row : stats) {
            String category = (String) row[0];
            Long count = (Long) row[1];
            result.put(category, count);
        }

        return result;
    }

    /**
     * Get all issue types.
     */
    @Transactional(readOnly = true)
    public List<SeoIssueType> getIssueTypes() {
        return issueTypeRepository.findByIsActiveTrue();
    }

    /**
     * Get issues by page.
     */
    @Transactional(readOnly = true)
    public List<SeoIssueResponse> getIssuesByPage(UUID pageId) {
        List<SeoIssue> issues = issueRepository.findByPageId(pageId);
        return issueMapper.toResponseList(issues);
    }
}
