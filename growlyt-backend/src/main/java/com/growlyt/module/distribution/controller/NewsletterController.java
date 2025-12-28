package com.growlyt.module.distribution.controller;

import com.growlyt.module.distribution.dto.NewsletterDto;
import com.growlyt.module.distribution.service.NewsletterService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

/**
 * REST Controller for Newsletter Management (BE-195).
 */
@RestController
@RequestMapping("/api/v1/organizations/{organizationId}/distribution/newsletters")
@RequiredArgsConstructor
@Tag(name = "Newsletters", description = "Newsletter creation, scheduling, and delivery")
public class NewsletterController {

    private final NewsletterService newsletterService;

    @GetMapping
    @PreAuthorize("@authz.hasOrgAccess(#organizationId, 'DISTRIBUTION_READ')")
    @Operation(summary = "Get newsletters", description = "Get all newsletters with optional filtering")
    public ResponseEntity<NewsletterDto.PageResponse> getNewsletters(
            @PathVariable UUID organizationId,
            @RequestParam(required = false) String status,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(defaultValue = "createdAt") String sortBy,
            @RequestParam(defaultValue = "DESC") String sortDir) {
        Sort sort = Sort.by(Sort.Direction.fromString(sortDir), sortBy);
        PageRequest pageRequest = PageRequest.of(page, size, sort);
        return ResponseEntity.ok(newsletterService.getNewsletters(organizationId, status, pageRequest));
    }

    @GetMapping("/{newsletterId}")
    @PreAuthorize("@authz.hasOrgAccess(#organizationId, 'DISTRIBUTION_READ')")
    @Operation(summary = "Get newsletter by ID", description = "Get a specific newsletter")
    public ResponseEntity<NewsletterDto.Response> getNewsletter(
            @PathVariable UUID organizationId,
            @PathVariable UUID newsletterId) {
        return ResponseEntity.ok(newsletterService.getNewsletter(organizationId, newsletterId));
    }

    @PostMapping
    @PreAuthorize("@authz.hasOrgAccess(#organizationId, 'DISTRIBUTION_WRITE')")
    @Operation(summary = "Create newsletter", description = "Create a new newsletter")
    public ResponseEntity<NewsletterDto.Response> createNewsletter(
            @PathVariable UUID organizationId,
            @Valid @RequestBody NewsletterDto.CreateRequest request,
            @RequestAttribute("userId") UUID userId) {
        return ResponseEntity.ok(newsletterService.createNewsletter(organizationId, request, userId));
    }

    @PutMapping("/{newsletterId}")
    @PreAuthorize("@authz.hasOrgAccess(#organizationId, 'DISTRIBUTION_WRITE')")
    @Operation(summary = "Update newsletter", description = "Update a newsletter")
    public ResponseEntity<NewsletterDto.Response> updateNewsletter(
            @PathVariable UUID organizationId,
            @PathVariable UUID newsletterId,
            @Valid @RequestBody NewsletterDto.UpdateRequest request) {
        return ResponseEntity.ok(newsletterService.updateNewsletter(organizationId, newsletterId, request));
    }

    @DeleteMapping("/{newsletterId}")
    @PreAuthorize("@authz.hasOrgAccess(#organizationId, 'DISTRIBUTION_WRITE')")
    @Operation(summary = "Delete newsletter", description = "Delete a newsletter")
    public ResponseEntity<Void> deleteNewsletter(
            @PathVariable UUID organizationId,
            @PathVariable UUID newsletterId) {
        newsletterService.deleteNewsletter(organizationId, newsletterId);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/{newsletterId}/schedule")
    @PreAuthorize("@authz.hasOrgAccess(#organizationId, 'DISTRIBUTION_WRITE')")
    @Operation(summary = "Schedule newsletter", description = "Schedule a newsletter for sending")
    public ResponseEntity<NewsletterDto.Response> scheduleNewsletter(
            @PathVariable UUID organizationId,
            @PathVariable UUID newsletterId,
            @Valid @RequestBody NewsletterDto.ScheduleRequest request) {
        return ResponseEntity.ok(newsletterService.scheduleNewsletter(organizationId, newsletterId, request));
    }

    @PostMapping("/{newsletterId}/send-now")
    @PreAuthorize("@authz.hasOrgAccess(#organizationId, 'DISTRIBUTION_WRITE')")
    @Operation(summary = "Send newsletter now", description = "Immediately send a newsletter")
    public ResponseEntity<NewsletterDto.Response> sendNow(
            @PathVariable UUID organizationId,
            @PathVariable UUID newsletterId) {
        return ResponseEntity.ok(newsletterService.sendNow(organizationId, newsletterId));
    }

    @PostMapping("/{newsletterId}/send-test")
    @PreAuthorize("@authz.hasOrgAccess(#organizationId, 'DISTRIBUTION_WRITE')")
    @Operation(summary = "Send test email", description = "Send a test email to specified addresses")
    public ResponseEntity<Void> sendTestEmail(
            @PathVariable UUID organizationId,
            @PathVariable UUID newsletterId,
            @Valid @RequestBody NewsletterDto.TestEmailRequest request) {
        newsletterService.sendTestEmail(organizationId, newsletterId, request);
        return ResponseEntity.ok().build();
    }

    @PostMapping("/{newsletterId}/cancel")
    @PreAuthorize("@authz.hasOrgAccess(#organizationId, 'DISTRIBUTION_WRITE')")
    @Operation(summary = "Cancel scheduled newsletter", description = "Cancel a scheduled newsletter")
    public ResponseEntity<NewsletterDto.Response> cancelNewsletter(
            @PathVariable UUID organizationId,
            @PathVariable UUID newsletterId) {
        return ResponseEntity.ok(newsletterService.cancelNewsletter(organizationId, newsletterId));
    }

    @PostMapping("/{newsletterId}/duplicate")
    @PreAuthorize("@authz.hasOrgAccess(#organizationId, 'DISTRIBUTION_WRITE')")
    @Operation(summary = "Duplicate newsletter", description = "Create a copy of an existing newsletter")
    public ResponseEntity<NewsletterDto.Response> duplicateNewsletter(
            @PathVariable UUID organizationId,
            @PathVariable UUID newsletterId,
            @RequestAttribute("userId") UUID userId) {
        return ResponseEntity.ok(newsletterService.duplicateNewsletter(organizationId, newsletterId, userId));
    }

    @GetMapping("/{newsletterId}/analytics")
    @PreAuthorize("@authz.hasOrgAccess(#organizationId, 'DISTRIBUTION_READ')")
    @Operation(summary = "Get newsletter analytics", description = "Get detailed analytics for a newsletter")
    public ResponseEntity<NewsletterDto.AnalyticsResponse> getNewsletterAnalytics(
            @PathVariable UUID organizationId,
            @PathVariable UUID newsletterId) {
        return ResponseEntity.ok(newsletterService.getNewsletterAnalytics(organizationId, newsletterId));
    }

    @GetMapping("/{newsletterId}/preview")
    @PreAuthorize("@authz.hasOrgAccess(#organizationId, 'DISTRIBUTION_READ')")
    @Operation(summary = "Preview newsletter", description = "Get HTML preview of newsletter")
    public ResponseEntity<NewsletterDto.PreviewResponse> previewNewsletter(
            @PathVariable UUID organizationId,
            @PathVariable UUID newsletterId) {
        return ResponseEntity.ok(newsletterService.previewNewsletter(organizationId, newsletterId));
    }

    @GetMapping("/templates")
    @PreAuthorize("@authz.hasOrgAccess(#organizationId, 'DISTRIBUTION_READ')")
    @Operation(summary = "Get newsletter templates", description = "Get available newsletter templates")
    public ResponseEntity<List<NewsletterDto.Template>> getTemplates(
            @PathVariable UUID organizationId) {
        return ResponseEntity.ok(newsletterService.getTemplates(organizationId));
    }

    @PostMapping("/from-page")
    @PreAuthorize("@authz.hasOrgAccess(#organizationId, 'DISTRIBUTION_WRITE')")
    @Operation(summary = "Create from page", description = "Create newsletter from website page content")
    public ResponseEntity<NewsletterDto.Response> createFromPage(
            @PathVariable UUID organizationId,
            @Valid @RequestBody NewsletterDto.CreateFromPageRequest request,
            @RequestAttribute("userId") UUID userId) {
        return ResponseEntity.ok(newsletterService.createFromPage(organizationId, request, userId));
    }
}
