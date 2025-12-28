package com.growlyt.module.distribution.service;

import com.growlyt.common.exception.BusinessException;
import com.growlyt.common.exception.ResourceNotFoundException;
import com.growlyt.common.exception.ValidationException;
import com.growlyt.module.distribution.dto.NewsletterDto;
import com.growlyt.module.distribution.entity.EmailIntegration;
import com.growlyt.module.distribution.entity.Newsletter;
import com.growlyt.module.distribution.entity.NewsletterSend;
import com.growlyt.module.distribution.repository.EmailIntegrationRepository;
import com.growlyt.module.distribution.repository.NewsletterRepository;
import com.growlyt.module.distribution.repository.NewsletterSendRepository;
import com.growlyt.module.system.service.AuditService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.*;

/**
 * Service for Newsletter operations (BE-195).
 * Block-based content builder, auto-include articles, send via connected platforms.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class NewsletterService {

    private final NewsletterRepository newsletterRepository;
    private final NewsletterSendRepository sendRepository;
    private final EmailIntegrationRepository integrationRepository;
    private final EmailIntegrationService integrationService;
    private final AuditService auditService;

    /**
     * Get newsletters with pagination.
     */
    @Transactional(readOnly = true)
    public NewsletterDto.ListResponse getNewsletters(UUID organizationId, String status, Pageable pageable) {
        Page<Newsletter> page;
        if (status != null && !status.isBlank()) {
            page = newsletterRepository.findByOrganizationIdAndStatus(organizationId, status, pageable);
        } else {
            page = newsletterRepository.findByOrganizationId(organizationId, pageable);
        }

        List<NewsletterDto.Response> items = page.getContent().stream()
                .map(this::mapToResponse)
                .toList();

        // Build summary
        NewsletterDto.Summary summary = buildSummary(organizationId);

        return NewsletterDto.ListResponse.builder()
                .items(items)
                .page(page.getNumber())
                .size(page.getSize())
                .total(page.getTotalElements())
                .totalPages(page.getTotalPages())
                .summary(summary)
                .build();
    }

    /**
     * Get a specific newsletter.
     */
    @Transactional(readOnly = true)
    public NewsletterDto.Response getNewsletter(UUID organizationId, UUID newsletterId) {
        Newsletter newsletter = newsletterRepository.findByOrganizationIdAndId(organizationId, newsletterId)
                .orElseThrow(() -> new ResourceNotFoundException("Newsletter not found"));
        return mapToResponse(newsletter);
    }

    /**
     * Create a new newsletter.
     */
    @Transactional
    public NewsletterDto.Response createNewsletter(
            UUID organizationId,
            NewsletterDto.CreateRequest request,
            UUID userId) {

        // Validate integration if specified
        if (request.getEmailIntegrationId() != null) {
            integrationRepository.findByOrganizationIdAndId(organizationId, request.getEmailIntegrationId())
                    .orElseThrow(() -> new ResourceNotFoundException("Email integration not found"));
        }

        Newsletter newsletter = Newsletter.builder()
                .organizationId(organizationId)
                .emailIntegrationId(request.getEmailIntegrationId())
                .name(request.getName())
                .subject(request.getSubject())
                .previewText(request.getPreviewText())
                .fromName(request.getFromName())
                .fromEmail(request.getFromEmail())
                .replyTo(request.getReplyTo())
                .recipientListId(request.getRecipientListId())
                .contentJson(request.getContentBlocks() != null ?
                        convertBlocksToJson(request.getContentBlocks()) : new ArrayList<>())
                .contentHtml(generateHtml(request.getContentBlocks()))
                .includedArticles(request.getIncludedArticleIds() != null ?
                        request.getIncludedArticleIds().stream().map(UUID::toString).toList() : new ArrayList<>())
                .status("draft")
                .createdBy(userId)
                .build();

        newsletter = newsletterRepository.save(newsletter);

        auditService.log("NEWSLETTER_CREATED", "newsletters", newsletter.getId(),
                Map.of("name", request.getName()));

        log.info("Created newsletter {} for org {}", newsletter.getId(), organizationId);

        return mapToResponse(newsletter);
    }

    /**
     * Update a newsletter.
     */
    @Transactional
    public NewsletterDto.Response updateNewsletter(
            UUID organizationId,
            UUID newsletterId,
            NewsletterDto.UpdateRequest request) {

        Newsletter newsletter = newsletterRepository.findByOrganizationIdAndId(organizationId, newsletterId)
                .orElseThrow(() -> new ResourceNotFoundException("Newsletter not found"));

        if ("sent".equals(newsletter.getStatus())) {
            throw new BusinessException("NEWSLETTER_SENT", "Cannot update a sent newsletter");
        }

        if (request.getName() != null) {
            newsletter.setName(request.getName());
        }
        if (request.getSubject() != null) {
            newsletter.setSubject(request.getSubject());
        }
        if (request.getPreviewText() != null) {
            newsletter.setPreviewText(request.getPreviewText());
        }
        if (request.getFromName() != null) {
            newsletter.setFromName(request.getFromName());
        }
        if (request.getFromEmail() != null) {
            newsletter.setFromEmail(request.getFromEmail());
        }
        if (request.getReplyTo() != null) {
            newsletter.setReplyTo(request.getReplyTo());
        }
        if (request.getRecipientListId() != null) {
            newsletter.setRecipientListId(request.getRecipientListId());
        }
        if (request.getContentBlocks() != null) {
            newsletter.setContentJson(convertBlocksToJson(request.getContentBlocks()));
            newsletter.setContentHtml(generateHtml(request.getContentBlocks()));
        }
        if (request.getIncludedArticleIds() != null) {
            newsletter.setIncludedArticles(
                    request.getIncludedArticleIds().stream().map(UUID::toString).toList());
        }

        newsletter = newsletterRepository.save(newsletter);

        log.info("Updated newsletter {}", newsletterId);

        return mapToResponse(newsletter);
    }

    /**
     * Delete a newsletter.
     */
    @Transactional
    public void deleteNewsletter(UUID organizationId, UUID newsletterId) {
        Newsletter newsletter = newsletterRepository.findByOrganizationIdAndId(organizationId, newsletterId)
                .orElseThrow(() -> new ResourceNotFoundException("Newsletter not found"));

        if ("sending".equals(newsletter.getStatus())) {
            throw new BusinessException("NEWSLETTER_SENDING", "Cannot delete a newsletter that is sending");
        }

        newsletterRepository.delete(newsletter);
        log.info("Deleted newsletter {}", newsletterId);
    }

    /**
     * Schedule a newsletter.
     */
    @Transactional
    public NewsletterDto.Response scheduleNewsletter(
            UUID organizationId,
            UUID newsletterId,
            NewsletterDto.ScheduleRequest request) {

        Newsletter newsletter = newsletterRepository.findByOrganizationIdAndId(organizationId, newsletterId)
                .orElseThrow(() -> new ResourceNotFoundException("Newsletter not found"));

        if ("sent".equals(newsletter.getStatus())) {
            throw new BusinessException("NEWSLETTER_SENT", "Newsletter has already been sent");
        }

        validateNewsletterForSend(newsletter);

        if (request.getScheduledAt().isBefore(Instant.now())) {
            throw new ValidationException("Scheduled time must be in the future");
        }

        newsletter.setScheduledAt(request.getScheduledAt());
        newsletter.setStatus("scheduled");
        newsletter = newsletterRepository.save(newsletter);

        auditService.log("NEWSLETTER_SCHEDULED", "newsletters", newsletterId,
                Map.of("scheduledAt", request.getScheduledAt().toString()));

        log.info("Scheduled newsletter {} for {}", newsletterId, request.getScheduledAt());

        return mapToResponse(newsletter);
    }

    /**
     * Unschedule a newsletter.
     */
    @Transactional
    public NewsletterDto.Response unscheduleNewsletter(UUID organizationId, UUID newsletterId) {
        Newsletter newsletter = newsletterRepository.findByOrganizationIdAndId(organizationId, newsletterId)
                .orElseThrow(() -> new ResourceNotFoundException("Newsletter not found"));

        if (!"scheduled".equals(newsletter.getStatus())) {
            throw new BusinessException("NOT_SCHEDULED", "Newsletter is not scheduled");
        }

        newsletter.setScheduledAt(null);
        newsletter.setStatus("draft");
        newsletter = newsletterRepository.save(newsletter);

        log.info("Unscheduled newsletter {}", newsletterId);

        return mapToResponse(newsletter);
    }

    /**
     * Send newsletter now.
     */
    @Transactional
    public NewsletterDto.Response sendNow(UUID organizationId, UUID newsletterId) {
        Newsletter newsletter = newsletterRepository.findByOrganizationIdAndId(organizationId, newsletterId)
                .orElseThrow(() -> new ResourceNotFoundException("Newsletter not found"));

        if ("sent".equals(newsletter.getStatus()) || "sending".equals(newsletter.getStatus())) {
            throw new BusinessException("ALREADY_SENDING", "Newsletter is already sent or sending");
        }

        validateNewsletterForSend(newsletter);

        newsletter.markSending();
        newsletter = newsletterRepository.save(newsletter);

        // Perform actual send
        sendNewsletter(newsletter);

        return mapToResponse(newsletter);
    }

    /**
     * Send test email.
     */
    @Transactional
    public void sendTest(UUID organizationId, UUID newsletterId, NewsletterDto.SendTestRequest request) {
        Newsletter newsletter = newsletterRepository.findByOrganizationIdAndId(organizationId, newsletterId)
                .orElseThrow(() -> new ResourceNotFoundException("Newsletter not found"));

        if (request.getRecipients() == null || request.getRecipients().isEmpty()) {
            throw new ValidationException("At least one test recipient is required");
        }

        // Validate email addresses
        for (String email : request.getRecipients()) {
            if (!email.matches("^[\\w.-]+@[\\w.-]+\\.[a-zA-Z]{2,}$")) {
                throw new ValidationException("Invalid email address: " + email);
            }
        }

        // In production, this would send actual test emails
        log.info("Sending test newsletter {} to {}", newsletterId, request.getRecipients());

        newsletter.setTestSentAt(Instant.now());
        newsletter.setTestRecipients(request.getRecipients());
        newsletterRepository.save(newsletter);
    }

    /**
     * Duplicate a newsletter.
     */
    @Transactional
    public NewsletterDto.Response duplicateNewsletter(UUID organizationId, UUID newsletterId, UUID userId) {
        Newsletter original = newsletterRepository.findByOrganizationIdAndId(organizationId, newsletterId)
                .orElseThrow(() -> new ResourceNotFoundException("Newsletter not found"));

        Newsletter duplicate = Newsletter.builder()
                .organizationId(organizationId)
                .emailIntegrationId(original.getEmailIntegrationId())
                .name(original.getName() + " (Copy)")
                .subject(original.getSubject())
                .previewText(original.getPreviewText())
                .fromName(original.getFromName())
                .fromEmail(original.getFromEmail())
                .replyTo(original.getReplyTo())
                .recipientListId(original.getRecipientListId())
                .contentJson(original.getContentJson())
                .contentHtml(original.getContentHtml())
                .includedArticles(new ArrayList<>(original.getIncludedArticles()))
                .status("draft")
                .createdBy(userId)
                .build();

        duplicate = newsletterRepository.save(duplicate);

        log.info("Duplicated newsletter {} to {}", newsletterId, duplicate.getId());

        return mapToResponse(duplicate);
    }

    /**
     * Get newsletters with pagination returning PageResponse.
     */
    @Transactional(readOnly = true)
    public NewsletterDto.PageResponse getNewsletters(UUID organizationId, String status, org.springframework.data.domain.PageRequest pageRequest) {
        NewsletterDto.ListResponse listResponse = getNewsletters(organizationId, status, (Pageable) pageRequest);
        return NewsletterDto.PageResponse.builder()
                .items(listResponse.getItems())
                .page(listResponse.getPage())
                .size(listResponse.getSize())
                .total(listResponse.getTotal())
                .totalPages(listResponse.getTotalPages())
                .summary(listResponse.getSummary())
                .build();
    }

    /**
     * Send test email (alias for sendTest).
     */
    @Transactional
    public void sendTestEmail(UUID organizationId, UUID newsletterId, NewsletterDto.TestEmailRequest request) {
        NewsletterDto.SendTestRequest sendTestRequest = NewsletterDto.SendTestRequest.builder()
                .recipients(request.getRecipients())
                .build();
        sendTest(organizationId, newsletterId, sendTestRequest);
    }

    /**
     * Cancel a scheduled newsletter.
     */
    @Transactional
    public NewsletterDto.Response cancelNewsletter(UUID organizationId, UUID newsletterId) {
        return unscheduleNewsletter(organizationId, newsletterId);
    }

    /**
     * Get newsletter analytics.
     */
    @Transactional(readOnly = true)
    public NewsletterDto.AnalyticsResponse getNewsletterAnalytics(UUID organizationId, UUID newsletterId) {
        Newsletter newsletter = newsletterRepository.findByOrganizationIdAndId(organizationId, newsletterId)
                .orElseThrow(() -> new ResourceNotFoundException("Newsletter not found"));

        List<NewsletterSend> sends = sendRepository.findByNewsletterId(newsletterId);
        NewsletterSend latestSend = sends.isEmpty() ? null : sends.get(sends.size() - 1);

        NewsletterDto.SendMetrics metrics = latestSend != null ? NewsletterDto.SendMetrics.builder()
                .recipientCount(latestSend.getRecipientCount())
                .delivered(latestSend.getDelivered())
                .bounced(latestSend.getBounced())
                .opened(latestSend.getOpened())
                .uniqueOpens(latestSend.getUniqueOpens())
                .clicked(latestSend.getClicked())
                .uniqueClicks(latestSend.getUniqueClicks())
                .unsubscribed(latestSend.getUnsubscribed())
                .openRate(latestSend.getOpenRate())
                .clickRate(latestSend.getClickRate())
                .clickToOpenRate(latestSend.getClickToOpenRate())
                .build() : null;

        return NewsletterDto.AnalyticsResponse.builder()
                .newsletterId(newsletter.getId())
                .name(newsletter.getName())
                .subject(newsletter.getSubject())
                .sentAt(newsletter.getSentAt())
                .metrics(metrics)
                .topLinks(List.of())
                .openTimeline(List.of())
                .deviceBreakdown(Map.of())
                .locationBreakdown(Map.of())
                .build();
    }

    /**
     * Preview newsletter.
     */
    @Transactional(readOnly = true)
    public NewsletterDto.PreviewResponse previewNewsletter(UUID organizationId, UUID newsletterId) {
        Newsletter newsletter = newsletterRepository.findByOrganizationIdAndId(organizationId, newsletterId)
                .orElseThrow(() -> new ResourceNotFoundException("Newsletter not found"));

        return NewsletterDto.PreviewResponse.builder()
                .html(newsletter.getContentHtml())
                .plainText(newsletter.getContentHtml() != null ?
                        newsletter.getContentHtml().replaceAll("<[^>]*>", "") : "")
                .subject(newsletter.getSubject())
                .previewText(newsletter.getPreviewText())
                .fromName(newsletter.getFromName())
                .fromEmail(newsletter.getFromEmail())
                .build();
    }

    /**
     * Get newsletter templates.
     */
    @Transactional(readOnly = true)
    public List<NewsletterDto.Template> getTemplates(UUID organizationId) {
        return List.of(
                NewsletterDto.Template.builder()
                        .id("basic")
                        .name("Basic Newsletter")
                        .description("A simple, clean newsletter layout")
                        .category("General")
                        .thumbnailUrl("https://via.placeholder.com/300x200")
                        .defaultBlocks(List.of(
                                NewsletterDto.ContentBlock.builder()
                                        .type("heading")
                                        .content("Newsletter Title")
                                        .build(),
                                NewsletterDto.ContentBlock.builder()
                                        .type("text")
                                        .content("Add your content here...")
                                        .build()
                        ))
                        .build(),
                NewsletterDto.Template.builder()
                        .id("article-digest")
                        .name("Article Digest")
                        .description("Showcase multiple articles")
                        .category("Content")
                        .thumbnailUrl("https://via.placeholder.com/300x200")
                        .defaultBlocks(List.of())
                        .build(),
                NewsletterDto.Template.builder()
                        .id("announcement")
                        .name("Product Announcement")
                        .description("Announce new features or products")
                        .category("Marketing")
                        .thumbnailUrl("https://via.placeholder.com/300x200")
                        .defaultBlocks(List.of())
                        .build()
        );
    }

    /**
     * Create newsletter from website page.
     */
    @Transactional
    public NewsletterDto.Response createFromPage(UUID organizationId, NewsletterDto.CreateFromPageRequest request, UUID userId) {
        // In production, would fetch page content and convert
        NewsletterDto.CreateRequest createRequest = NewsletterDto.CreateRequest.builder()
                .name(request.getName())
                .subject(request.getSubject())
                .previewText(request.getPreviewText())
                .emailIntegrationId(request.getEmailIntegrationId())
                .recipientListId(request.getRecipientListId())
                .contentBlocks(List.of(
                        NewsletterDto.ContentBlock.builder()
                                .type("heading")
                                .content(request.getName())
                                .build(),
                        NewsletterDto.ContentBlock.builder()
                                .type("text")
                                .content("Content imported from page " + request.getPageId())
                                .build()
                ))
                .build();

        return createNewsletter(organizationId, createRequest, userId);
    }

    /**
     * Get available articles for inclusion.
     */
    @Transactional(readOnly = true)
    public List<NewsletterDto.ArticleOption> getAvailableArticles(UUID organizationId) {
        // In production, this would fetch from Article repository
        // For now, return mock data
        return List.of(
                NewsletterDto.ArticleOption.builder()
                        .id(UUID.randomUUID())
                        .title("5 Content Marketing Strategies for 2024")
                        .excerpt("Discover the most effective content marketing strategies...")
                        .featuredImageUrl("https://via.placeholder.com/600x400")
                        .publishedDate("2024-12-20")
                        .url("/blog/content-marketing-strategies-2024")
                        .build(),
                NewsletterDto.ArticleOption.builder()
                        .id(UUID.randomUUID())
                        .title("SEO Best Practices Guide")
                        .excerpt("A comprehensive guide to modern SEO practices...")
                        .featuredImageUrl("https://via.placeholder.com/600x400")
                        .publishedDate("2024-12-18")
                        .url("/blog/seo-best-practices")
                        .build()
        );
    }

    /**
     * Scheduled task to send scheduled newsletters.
     * Runs every minute.
     */
    @Scheduled(fixedRate = 60000)
    @Transactional
    public void processSendingQueue() {
        List<Newsletter> dueForSending = newsletterRepository.findNewslettersDueForSending(Instant.now());

        for (Newsletter newsletter : dueForSending) {
            try {
                newsletter.markSending();
                newsletterRepository.save(newsletter);
                sendNewsletter(newsletter);
            } catch (Exception e) {
                log.error("Failed to send newsletter {}: {}", newsletter.getId(), e.getMessage());
                newsletter.markFailed();
                newsletterRepository.save(newsletter);
            }
        }

        if (!dueForSending.isEmpty()) {
            log.info("Processed {} newsletters from sending queue", dueForSending.size());
        }
    }

    // ==================== Private Helper Methods ====================

    private void validateNewsletterForSend(Newsletter newsletter) {
        List<String> errors = new ArrayList<>();

        if (newsletter.getSubject() == null || newsletter.getSubject().isBlank()) {
            errors.add("Subject is required");
        }
        if (!newsletter.hasContent()) {
            errors.add("Newsletter has no content");
        }
        if (newsletter.getEmailIntegrationId() == null) {
            errors.add("Email integration is required");
        }
        if (newsletter.getRecipientListId() == null) {
            errors.add("Recipient list is required");
        }

        if (!errors.isEmpty()) {
            throw new ValidationException("Newsletter validation failed: " + String.join(", ", errors));
        }
    }

    private void sendNewsletter(Newsletter newsletter) {
        try {
            // Get integration
            EmailIntegration integration = integrationRepository.findById(newsletter.getEmailIntegrationId())
                    .orElseThrow(() -> new BusinessException("INTEGRATION_NOT_FOUND", "Email integration not found"));

            // In production, this would send via the platform's API
            log.info("Sending newsletter {} via {}", newsletter.getId(), integration.getPlatform());

            // Simulate sending
            int recipientCount = 1000; // Would get from platform API

            // Create send record
            NewsletterSend send = NewsletterSend.builder()
                    .newsletterId(newsletter.getId())
                    .platformCampaignId("campaign_" + UUID.randomUUID().toString().substring(0, 8))
                    .recipientCount(recipientCount)
                    .build();
            sendRepository.save(send);

            newsletter.markSent(recipientCount);
            newsletterRepository.save(newsletter);

            auditService.log("NEWSLETTER_SENT", "newsletters", newsletter.getId(),
                    Map.of("recipientCount", String.valueOf(recipientCount)));

            log.info("Sent newsletter {} to {} recipients", newsletter.getId(), recipientCount);
        } catch (Exception e) {
            newsletter.markFailed();
            newsletterRepository.save(newsletter);
            throw new BusinessException("SEND_FAILED", "Failed to send newsletter: " + e.getMessage());
        }
    }

    private NewsletterDto.Summary buildSummary(UUID organizationId) {
        long drafts = newsletterRepository.findByOrganizationIdAndStatus(organizationId, "draft", Pageable.unpaged())
                .getTotalElements();
        long scheduled = newsletterRepository.findByOrganizationIdAndStatus(organizationId, "scheduled", Pageable.unpaged())
                .getTotalElements();
        long sent = newsletterRepository.findByOrganizationIdAndStatus(organizationId, "sent", Pageable.unpaged())
                .getTotalElements();

        // Calculate average rates from sends
        List<Newsletter> sentNewsletters = newsletterRepository.findByOrganizationIdAndStatus(
                organizationId, "sent", Pageable.unpaged()).getContent();
        List<UUID> sentIds = sentNewsletters.stream().map(Newsletter::getId).toList();

        BigDecimal avgOpenRate = sentIds.isEmpty() ? BigDecimal.ZERO :
                sendRepository.getAverageOpenRate(sentIds);
        BigDecimal avgClickRate = sentIds.isEmpty() ? BigDecimal.ZERO :
                sendRepository.getAverageClickRate(sentIds);
        long totalRecipients = sentIds.isEmpty() ? 0 :
                sendRepository.getTotalRecipients(sentIds);

        return NewsletterDto.Summary.builder()
                .drafts((int) drafts)
                .scheduled((int) scheduled)
                .sent((int) sent)
                .avgOpenRate(avgOpenRate != null ? avgOpenRate : BigDecimal.ZERO)
                .avgClickRate(avgClickRate != null ? avgClickRate : BigDecimal.ZERO)
                .totalRecipients((int) totalRecipients)
                .build();
    }

    private List<Map<String, Object>> convertBlocksToJson(List<NewsletterDto.ContentBlock> blocks) {
        if (blocks == null) return new ArrayList<>();

        List<Map<String, Object>> result = new ArrayList<>();
        for (NewsletterDto.ContentBlock block : blocks) {
            Map<String, Object> blockMap = new HashMap<>();
            blockMap.put("id", block.getId() != null ? block.getId() : UUID.randomUUID().toString());
            blockMap.put("type", block.getType());
            blockMap.put("content", block.getContent());
            if (block.getSettings() != null) {
                blockMap.put("settings", block.getSettings());
            }
            result.add(blockMap);
        }
        return result;
    }

    private String generateHtml(List<NewsletterDto.ContentBlock> blocks) {
        if (blocks == null || blocks.isEmpty()) {
            return "";
        }

        StringBuilder html = new StringBuilder();
        html.append("<!DOCTYPE html><html><head><meta charset='utf-8'></head><body>");
        html.append("<div style='max-width:600px;margin:0 auto;font-family:Arial,sans-serif;'>");

        for (NewsletterDto.ContentBlock block : blocks) {
            switch (block.getType()) {
                case "heading" -> html.append("<h2 style='color:#333;'>").append(block.getContent()).append("</h2>");
                case "text" -> html.append("<p style='color:#666;line-height:1.6;'>").append(block.getContent()).append("</p>");
                case "image" -> html.append("<img src='").append(block.getContent()).append("' style='max-width:100%;' alt=''/>");
                case "button" -> html.append("<a href='#' style='display:inline-block;padding:12px 24px;background:#3b82f6;color:#fff;text-decoration:none;border-radius:4px;'>").append(block.getContent()).append("</a>");
                case "divider" -> html.append("<hr style='border:0;border-top:1px solid #eee;margin:24px 0;'/>");
                case "spacer" -> html.append("<div style='height:24px;'></div>");
                default -> html.append("<div>").append(block.getContent()).append("</div>");
            }
        }

        html.append("</div></body></html>");
        return html.toString();
    }

    private NewsletterDto.Response mapToResponse(Newsletter newsletter) {
        // Get platform name if integration exists
        String platformName = null;
        if (newsletter.getEmailIntegrationId() != null) {
            EmailIntegration integration = integrationRepository.findById(newsletter.getEmailIntegrationId()).orElse(null);
            if (integration != null) {
                platformName = integration.getPlatform();
            }
        }

        // Convert content JSON to blocks
        List<NewsletterDto.ContentBlock> blocks = new ArrayList<>();
        if (newsletter.getContentJson() != null) {
            for (Map<String, Object> blockData : newsletter.getContentJson()) {
                blocks.add(NewsletterDto.ContentBlock.builder()
                        .id((String) blockData.get("id"))
                        .type((String) blockData.get("type"))
                        .content((String) blockData.get("content"))
                        .settings(blockData.containsKey("settings") ?
                                (Map<String, Object>) blockData.get("settings") : null)
                        .build());
            }
        }

        // Get metrics if sent
        NewsletterDto.SendMetrics metrics = null;
        if ("sent".equals(newsletter.getStatus())) {
            List<NewsletterSend> sends = sendRepository.findByNewsletterId(newsletter.getId());
            if (!sends.isEmpty()) {
                NewsletterSend latestSend = sends.get(sends.size() - 1);
                metrics = NewsletterDto.SendMetrics.builder()
                        .recipientCount(latestSend.getRecipientCount())
                        .delivered(latestSend.getDelivered())
                        .bounced(latestSend.getBounced())
                        .opened(latestSend.getOpened())
                        .uniqueOpens(latestSend.getUniqueOpens())
                        .clicked(latestSend.getClicked())
                        .uniqueClicks(latestSend.getUniqueClicks())
                        .unsubscribed(latestSend.getUnsubscribed())
                        .openRate(latestSend.getOpenRate())
                        .clickRate(latestSend.getClickRate())
                        .clickToOpenRate(latestSend.getClickToOpenRate())
                        .build();
            }
        }

        return NewsletterDto.Response.builder()
                .id(newsletter.getId())
                .emailIntegrationId(newsletter.getEmailIntegrationId())
                .platformName(platformName)
                .name(newsletter.getName())
                .subject(newsletter.getSubject())
                .previewText(newsletter.getPreviewText())
                .fromName(newsletter.getFromName())
                .fromEmail(newsletter.getFromEmail())
                .replyTo(newsletter.getReplyTo())
                .contentHtml(newsletter.getContentHtml())
                .contentBlocks(blocks)
                .includedArticles(newsletter.getIncludedArticles())
                .status(newsletter.getStatus())
                .scheduledAt(newsletter.getScheduledAt())
                .sentAt(newsletter.getSentAt())
                .recipientListId(newsletter.getRecipientListId())
                .recipientListName(null) // Would fetch from integration
                .recipientCount(newsletter.getRecipientCount())
                .metrics(metrics)
                .createdAt(newsletter.getCreatedAt())
                .updatedAt(newsletter.getUpdatedAt())
                .build();
    }
}
