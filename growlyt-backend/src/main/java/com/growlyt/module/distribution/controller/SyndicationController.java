package com.growlyt.module.distribution.controller;

import com.growlyt.module.distribution.dto.SyndicationDto;
import com.growlyt.module.distribution.service.SyndicationService;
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
 * REST Controller for Content Syndication (BE-196).
 */
@RestController
@RequestMapping("/api/v1/organizations/{organizationId}/distribution/syndication")
@RequiredArgsConstructor
@Tag(name = "Syndication", description = "Content syndication to Medium, LinkedIn, and HARO")
public class SyndicationController {

    private final SyndicationService syndicationService;

    @GetMapping("/channels")
    @PreAuthorize("@authz.hasOrgAccess(#organizationId, 'DISTRIBUTION_READ')")
    @Operation(summary = "Get syndication channels", description = "Get all available syndication channels")
    public ResponseEntity<List<SyndicationDto.ChannelResponse>> getChannels(
            @PathVariable UUID organizationId) {
        return ResponseEntity.ok(syndicationService.getChannels(organizationId));
    }

    @GetMapping("/channels/active")
    @PreAuthorize("@authz.hasOrgAccess(#organizationId, 'DISTRIBUTION_READ')")
    @Operation(summary = "Get active channels", description = "Get only active syndication channels")
    public ResponseEntity<List<SyndicationDto.ChannelResponse>> getActiveChannels(
            @PathVariable UUID organizationId) {
        return ResponseEntity.ok(syndicationService.getActiveChannels(organizationId));
    }

    @GetMapping("/channels/{channelId}")
    @PreAuthorize("@authz.hasOrgAccess(#organizationId, 'DISTRIBUTION_READ')")
    @Operation(summary = "Get channel by ID", description = "Get a specific syndication channel")
    public ResponseEntity<SyndicationDto.ChannelResponse> getChannel(
            @PathVariable UUID organizationId,
            @PathVariable UUID channelId) {
        return ResponseEntity.ok(syndicationService.getChannel(organizationId, channelId));
    }

    @PostMapping("/channels")
    @PreAuthorize("@authz.hasOrgAccess(#organizationId, 'DISTRIBUTION_WRITE')")
    @Operation(summary = "Create channel", description = "Create a new syndication channel")
    public ResponseEntity<SyndicationDto.ChannelResponse> createChannel(
            @PathVariable UUID organizationId,
            @Valid @RequestBody SyndicationDto.CreateChannelRequest request) {
        return ResponseEntity.ok(syndicationService.createChannel(organizationId, request));
    }

    @PutMapping("/channels/{channelId}")
    @PreAuthorize("@authz.hasOrgAccess(#organizationId, 'DISTRIBUTION_WRITE')")
    @Operation(summary = "Update channel", description = "Update a syndication channel")
    public ResponseEntity<SyndicationDto.ChannelResponse> updateChannel(
            @PathVariable UUID organizationId,
            @PathVariable UUID channelId,
            @Valid @RequestBody SyndicationDto.UpdateChannelRequest request) {
        return ResponseEntity.ok(syndicationService.updateChannel(organizationId, channelId, request));
    }

    @DeleteMapping("/channels/{channelId}")
    @PreAuthorize("@authz.hasOrgAccess(#organizationId, 'DISTRIBUTION_WRITE')")
    @Operation(summary = "Delete channel", description = "Delete a syndication channel")
    public ResponseEntity<Void> deleteChannel(
            @PathVariable UUID organizationId,
            @PathVariable UUID channelId) {
        syndicationService.deleteChannel(organizationId, channelId);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/submissions")
    @PreAuthorize("@authz.hasOrgAccess(#organizationId, 'DISTRIBUTION_READ')")
    @Operation(summary = "Get submissions", description = "Get all syndication submissions")
    public ResponseEntity<SyndicationDto.SubmissionPageResponse> getSubmissions(
            @PathVariable UUID organizationId,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) UUID channelId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(defaultValue = "createdAt") String sortBy,
            @RequestParam(defaultValue = "DESC") String sortDir) {
        Sort sort = Sort.by(Sort.Direction.fromString(sortDir), sortBy);
        PageRequest pageRequest = PageRequest.of(page, size, sort);
        return ResponseEntity.ok(syndicationService.getSubmissions(organizationId, status, channelId, pageRequest));
    }

    @GetMapping("/submissions/{submissionId}")
    @PreAuthorize("@authz.hasOrgAccess(#organizationId, 'DISTRIBUTION_READ')")
    @Operation(summary = "Get submission by ID", description = "Get a specific syndication submission")
    public ResponseEntity<SyndicationDto.SubmissionResponse> getSubmission(
            @PathVariable UUID organizationId,
            @PathVariable UUID submissionId) {
        return ResponseEntity.ok(syndicationService.getSubmission(organizationId, submissionId));
    }

    @PostMapping("/submit")
    @PreAuthorize("@authz.hasOrgAccess(#organizationId, 'DISTRIBUTION_WRITE')")
    @Operation(summary = "Submit content", description = "Submit content to syndication channels")
    public ResponseEntity<List<SyndicationDto.SubmissionResponse>> submitContent(
            @PathVariable UUID organizationId,
            @Valid @RequestBody SyndicationDto.SubmitRequest request,
            @RequestAttribute("userId") UUID userId) {
        return ResponseEntity.ok(syndicationService.submitContent(organizationId, request, userId));
    }

    @PostMapping("/submissions/{submissionId}/retry")
    @PreAuthorize("@authz.hasOrgAccess(#organizationId, 'DISTRIBUTION_WRITE')")
    @Operation(summary = "Retry submission", description = "Retry a failed syndication submission")
    public ResponseEntity<SyndicationDto.SubmissionResponse> retrySubmission(
            @PathVariable UUID organizationId,
            @PathVariable UUID submissionId) {
        return ResponseEntity.ok(syndicationService.retrySubmission(organizationId, submissionId));
    }

    @DeleteMapping("/submissions/{submissionId}")
    @PreAuthorize("@authz.hasOrgAccess(#organizationId, 'DISTRIBUTION_WRITE')")
    @Operation(summary = "Cancel submission", description = "Cancel a pending syndication submission")
    public ResponseEntity<Void> cancelSubmission(
            @PathVariable UUID organizationId,
            @PathVariable UUID submissionId) {
        syndicationService.cancelSubmission(organizationId, submissionId);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/summary")
    @PreAuthorize("@authz.hasOrgAccess(#organizationId, 'DISTRIBUTION_READ')")
    @Operation(summary = "Get syndication summary", description = "Get summary of syndication activity")
    public ResponseEntity<SyndicationDto.SummaryResponse> getSummary(
            @PathVariable UUID organizationId) {
        return ResponseEntity.ok(syndicationService.getSyndicationSummary(organizationId));
    }

    @GetMapping("/haro")
    @PreAuthorize("@authz.hasOrgAccess(#organizationId, 'DISTRIBUTION_READ')")
    @Operation(summary = "Get HARO queries", description = "Get available HARO queries for response")
    public ResponseEntity<List<SyndicationDto.HaroQuery>> getHaroQueries(
            @PathVariable UUID organizationId) {
        return ResponseEntity.ok(syndicationService.getHaroQueries(organizationId));
    }

    @PostMapping("/haro/{queryId}/respond")
    @PreAuthorize("@authz.hasOrgAccess(#organizationId, 'DISTRIBUTION_WRITE')")
    @Operation(summary = "Respond to HARO query", description = "Submit a response to a HARO query")
    public ResponseEntity<SyndicationDto.HaroResponse> respondToHaro(
            @PathVariable UUID organizationId,
            @PathVariable String queryId,
            @Valid @RequestBody SyndicationDto.HaroResponseRequest request,
            @RequestAttribute("userId") UUID userId) {
        return ResponseEntity.ok(syndicationService.respondToHaro(organizationId, queryId, request, userId));
    }

    @PostMapping("/medium/publish")
    @PreAuthorize("@authz.hasOrgAccess(#organizationId, 'DISTRIBUTION_WRITE')")
    @Operation(summary = "Publish to Medium", description = "Publish content directly to Medium")
    public ResponseEntity<SyndicationDto.SubmissionResponse> publishToMedium(
            @PathVariable UUID organizationId,
            @Valid @RequestBody SyndicationDto.MediumPublishRequest request,
            @RequestAttribute("userId") UUID userId) {
        return ResponseEntity.ok(syndicationService.publishToMedium(organizationId, request, userId));
    }

    @PostMapping("/linkedin/publish")
    @PreAuthorize("@authz.hasOrgAccess(#organizationId, 'DISTRIBUTION_WRITE')")
    @Operation(summary = "Publish to LinkedIn Article", description = "Publish content as LinkedIn article")
    public ResponseEntity<SyndicationDto.SubmissionResponse> publishToLinkedIn(
            @PathVariable UUID organizationId,
            @Valid @RequestBody SyndicationDto.LinkedInPublishRequest request,
            @RequestAttribute("userId") UUID userId) {
        return ResponseEntity.ok(syndicationService.publishToLinkedIn(organizationId, request, userId));
    }
}
