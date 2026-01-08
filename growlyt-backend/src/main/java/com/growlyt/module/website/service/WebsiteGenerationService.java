package com.growlyt.module.website.service;

import com.growlyt.common.exception.BusinessException;
import com.growlyt.common.exception.ResourceNotFoundException;
import com.growlyt.module.onboarding.entity.BusinessProfile;
import com.growlyt.module.onboarding.repository.BusinessProfileRepository;
import com.growlyt.module.organization.entity.Organization;
import com.growlyt.module.organization.repository.OrganizationRepository;
import com.growlyt.module.website.dto.GenerationTaskResponse;
import com.growlyt.module.website.dto.StartGenerationRequest;
import com.growlyt.module.website.entity.*;
import com.growlyt.module.website.repository.WebsiteGenerationTaskRepository;
import com.growlyt.module.website.repository.WebsitePageRepository;
import com.growlyt.module.website.repository.WebsiteRepository;
import com.growlyt.module.website.repository.WebsiteThemeRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.*;

/**
 * Service for AI-powered website content generation.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class WebsiteGenerationService {

    private final WebsiteGenerationTaskRepository taskRepository;
    private final WebsiteRepository websiteRepository;
    private final WebsitePageRepository pageRepository;
    private final WebsiteThemeRepository themeRepository;
    private final BusinessProfileRepository businessProfileRepository;
    private final OrganizationRepository organizationRepository;

    // Generation step definitions
    private static final List<String> COMPANY_SITE_STEPS = List.of(
            "Loading business profile",
            "Analyzing business information",
            "Selecting theme",
            "Generating Home page",
            "Generating About page",
            "Generating Services page",
            "Generating Contact page",
            "Generating FAQ content",
            "Selecting images",
            "Applying branding",
            "Creating preview",
            "Finalizing"
    );

    private static final List<String> BLOG_SITE_STEPS = List.of(
            "Loading business profile",
            "Analyzing target audience",
            "Selecting theme",
            "Generating Blog home",
            "Generating category pages",
            "Generating author page",
            "Creating topic clusters",
            "Generating initial blog posts",
            "Selecting images",
            "Applying branding",
            "Creating preview",
            "Finalizing"
    );

    /**
     * Start website generation.
     */
    @Transactional
    public GenerationTaskResponse startGeneration(StartGenerationRequest request, UUID organizationId) {
        log.info("Starting website generation for organization: {}", organizationId);

        // Validate request
        if (request.getWebsiteType() == null) {
            throw new BusinessException("VALIDATION_ERROR", "Website type is required");
        }
        if (request.getBusinessProfileId() == null) {
            throw new BusinessException("VALIDATION_ERROR", "Business profile ID is required");
        }

        // Validate organization
        Organization organization = organizationRepository.findById(organizationId)
                .orElseThrow(() -> new ResourceNotFoundException("Organization", organizationId));

        // Validate business profile
        BusinessProfile businessProfile = businessProfileRepository.findByIdAndOrganizationId(
                request.getBusinessProfileId(), organizationId)
                .orElseThrow(() -> new ResourceNotFoundException("BusinessProfile", request.getBusinessProfileId()));

        // Get or create website
        Website website;
        if (request.getWebsiteId() != null) {
            website = websiteRepository.findByIdAndOrganization_Id(request.getWebsiteId(), organizationId)
                    .orElseThrow(() -> new ResourceNotFoundException("Website", request.getWebsiteId()));

            // Cancel any pending tasks
            taskRepository.cancelPendingTasksForWebsite(website.getId(), Instant.now());
        } else {
            // Validate subdomain
            if (request.getSubdomain() == null || request.getSubdomain().isBlank()) {
                throw new BusinessException("VALIDATION_ERROR", "Subdomain is required for new websites");
            }
            if (websiteRepository.existsBySubdomain(request.getSubdomain())) {
                throw new BusinessException("SUBDOMAIN_TAKEN", "Subdomain is already taken");
            }

            // Get theme
            WebsiteTheme theme = null;
            if (request.getThemeId() != null) {
                theme = themeRepository.findById(request.getThemeId())
                        .orElseThrow(() -> new ResourceNotFoundException("Theme", request.getThemeId()));
            } else {
                String defaultSlug = request.getWebsiteType() == WebsiteType.COMPANY
                        ? "modern-business" : "minimal-blog";
                theme = themeRepository.findBySlug(defaultSlug).orElse(null);
            }

            // Determine website name with fallbacks
            String websiteName = request.getWebsiteName();
            if (websiteName == null || websiteName.isBlank()) {
                websiteName = businessProfile.getBusinessName();
            }
            if (websiteName == null || websiteName.isBlank()) {
                websiteName = "My Website";
            }

            // Create new website
            website = Website.builder()
                    .organization(organization)
                    .businessProfile(businessProfile)
                    .name(websiteName)
                    .type(request.getWebsiteType())
                    .subdomain(request.getSubdomain().toLowerCase())
                    .theme(theme)
                    .status(WebsiteStatus.GENERATING)
                    .generationStatus(GenerationStatus.PENDING)
                    .build();

            if (theme != null) {
                if (theme.getDefaultColors() != null) {
                    website.setBrandColors(new HashMap<>(theme.getDefaultColors()));
                }
                if (theme.getDefaultTypography() != null) {
                    website.setTypography(new HashMap<>(theme.getDefaultTypography()));
                }
            }

            // Set site title and description with null safety
            String siteTitle = businessProfile.getBusinessName();
            website.setSiteTitle(siteTitle != null ? siteTitle : websiteName);

            String siteDescription = businessProfile.getBusinessDescription();
            website.setSiteDescription(siteDescription != null ? siteDescription : "");

            website.setPreviewUrl("https://" + request.getSubdomain() + ".growlyt.site");

            website = websiteRepository.save(website);
        }

        // Create generation task
        Map<String, Object> config = new HashMap<>();
        config.put("themeId", request.getThemeId() != null ? request.getThemeId().toString() : null);
        config.put("pagesToGenerate", request.getPagesToGenerate());
        config.put("generateImages", request.isGenerateImages());
        config.put("imageStyle", request.getImageStyle());
        config.put("generateTestimonials", request.isGenerateTestimonials());
        config.put("testimonialCount", request.getTestimonialCount());

        String taskType = request.getWebsiteType() == WebsiteType.COMPANY ? "COMPANY_SITE" : "BLOG_SITE";
        int estimatedDuration = request.getWebsiteType() == WebsiteType.COMPANY ? 180 : 300; // seconds

        WebsiteGenerationTask task = WebsiteGenerationTask.builder()
                .organization(organization)
                .website(website)
                .businessProfile(businessProfile)
                .taskType(taskType)
                .config(config)
                .status(GenerationStatus.QUEUED)
                .estimatedDurationSeconds(estimatedDuration)
                .expiresAt(Instant.now().plusSeconds(24 * 60 * 60))
                .build();

        task = taskRepository.save(task);

        // Update website with task reference
        website.setGenerationTaskId(task.getId().toString());
        website.setGenerationStatus(GenerationStatus.QUEUED);
        website.setStatus(WebsiteStatus.GENERATING);
        websiteRepository.save(website);

        // Start async generation
        executeGenerationAsync(task.getId());

        log.info("Generation task created: {} for website: {}", task.getId(), website.getId());

        return mapToResponse(task);
    }

    /**
     * Get generation status.
     */
    @Transactional(readOnly = true)
    public GenerationTaskResponse getGenerationStatus(UUID taskId, UUID organizationId) {
        WebsiteGenerationTask task = taskRepository.findByIdAndOrganization_Id(taskId, organizationId)
                .orElseThrow(() -> new ResourceNotFoundException("GenerationTask", taskId));

        return mapToResponse(task);
    }

    /**
     * Cancel generation.
     */
    @Transactional
    public void cancelGeneration(UUID taskId, UUID organizationId) {
        WebsiteGenerationTask task = taskRepository.findByIdAndOrganization_Id(taskId, organizationId)
                .orElseThrow(() -> new ResourceNotFoundException("GenerationTask", taskId));

        if (task.isDone()) {
            throw new BusinessException("INVALID_STATE", "Cannot cancel a completed task");
        }

        task.cancel();
        taskRepository.save(task);

        // Update website status
        if (task.getWebsite() != null) {
            Website website = task.getWebsite();
            website.setGenerationStatus(GenerationStatus.CANCELLED);
            website.setStatus(WebsiteStatus.DRAFT);
            websiteRepository.save(website);
        }

        log.info("Generation task cancelled: {}", taskId);
    }

    /**
     * Execute generation asynchronously.
     */
    @Async("websiteGenerationExecutor")
    public void executeGenerationAsync(UUID taskId) {
        try {
            executeGeneration(taskId);
        } catch (Exception e) {
            log.error("Generation failed for task: {}", taskId, e);
            handleGenerationFailure(taskId, e.getMessage());
        }
    }

    /**
     * Execute the generation process.
     */
    @Transactional
    public void executeGeneration(UUID taskId) {
        log.info("Executing generation for task: {}", taskId);

        WebsiteGenerationTask task = taskRepository.findById(taskId)
                .orElseThrow(() -> new ResourceNotFoundException("GenerationTask", taskId));

        if (task.getStatus() == GenerationStatus.CANCELLED) {
            log.info("Task {} was cancelled, skipping", taskId);
            return;
        }

        // Start the task
        task.start();
        taskRepository.save(task);

        // Update website status
        Website website = task.getWebsite();
        if (website != null) {
            website.setGenerationStatus(GenerationStatus.IN_PROGRESS);
            websiteRepository.save(website);
        }

        try {
            // Get steps based on type
            List<String> steps = task.isCompanySiteTask() ? COMPANY_SITE_STEPS : BLOG_SITE_STEPS;
            int totalSteps = steps.size();

            // Execute each step
            for (int i = 0; i < steps.size(); i++) {
                String step = steps.get(i);
                int progress = (int) ((i + 1.0) / totalSteps * 100);

                task.updateProgress(progress, step);
                task.completeStep(step);
                taskRepository.save(task);

                // Simulate step execution (in production, this would be real AI generation)
                executeStep(task, step, website);

                // Check for cancellation
                task = taskRepository.findById(taskId).orElseThrow();
                if (task.getStatus() == GenerationStatus.CANCELLED) {
                    log.info("Task {} was cancelled during execution", taskId);
                    return;
                }
            }

            // Complete the task
            Map<String, Object> result = new HashMap<>();
            result.put("pagesGenerated", website != null ? pageRepository.countByWebsite_Id(website.getId()) : 0);
            result.put("previewUrl", website != null ? website.getPreviewUrl() : null);

            task.complete(result);
            taskRepository.save(task);

            // Update website
            if (website != null) {
                website.completeGeneration();
                websiteRepository.save(website);
            }

            log.info("Generation completed for task: {}", taskId);

        } catch (Exception e) {
            log.error("Generation error for task: {}", taskId, e);
            handleGenerationFailure(taskId, e.getMessage());
            throw e;
        }
    }

    /**
     * Execute a single generation step.
     */
    private void executeStep(WebsiteGenerationTask task, String step, Website website) {
        log.debug("Executing step: {} for task: {}", step, task.getId());

        // Simulate step duration (in production, this would be actual AI generation)
        try {
            Thread.sleep(500); // 0.5 second per step for simulation
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }

        // Generate pages based on step
        if (website != null && step.contains("Generating") && step.contains("page")) {
            generatePage(website, step);
        }
    }

    /**
     * Generate a page based on the step.
     */
    @Transactional
    public void generatePage(Website website, String step) {
        String pageType = extractPageType(step);
        if (pageType == null) return;

        // Check if page already exists
        String slug = pageType.equals("HOME") ? "/" : "/" + pageType.toLowerCase().replace("_", "-");
        if (pageRepository.existsByWebsite_IdAndSlug(website.getId(), slug)) {
            return;
        }

        // Get max sort order
        int sortOrder = pageRepository.getMaxSortOrder(website.getId()) + 1;

        // Create page with default content
        WebsitePage page = WebsitePage.builder()
                .website(website)
                .title(formatPageTitle(pageType))
                .slug(slug)
                .pageType(pageType)
                .status(PageStatus.DRAFT)
                .sortOrder(sortOrder)
                .isInNavigation(true)
                .content(generateDefaultContent(pageType, website))
                .build();

        pageRepository.save(page);
        log.debug("Generated page: {} for website: {}", pageType, website.getId());
    }

    /**
     * Extract page type from step description.
     */
    private String extractPageType(String step) {
        if (step.contains("Home")) return "HOME";
        if (step.contains("About")) return "ABOUT";
        if (step.contains("Services")) return "SERVICES";
        if (step.contains("Contact")) return "CONTACT";
        if (step.contains("FAQ")) return "FAQ";
        if (step.contains("Blog home")) return "BLOG_LIST";
        if (step.contains("category")) return "CATEGORY";
        if (step.contains("author")) return "AUTHOR";
        return null;
    }

    /**
     * Format page type to title.
     */
    private String formatPageTitle(String pageType) {
        return switch (pageType) {
            case "HOME" -> "Home";
            case "ABOUT" -> "About Us";
            case "SERVICES" -> "Our Services";
            case "CONTACT" -> "Contact Us";
            case "FAQ" -> "FAQ";
            case "BLOG_LIST" -> "Blog";
            case "CATEGORY" -> "Categories";
            case "AUTHOR" -> "About the Author";
            default -> pageType;
        };
    }

    /**
     * Generate default content for a page type.
     */
    private Map<String, Object> generateDefaultContent(String pageType, Website website) {
        Map<String, Object> content = new HashMap<>();
        List<Map<String, Object>> sections = new ArrayList<>();

        BusinessProfile profile = website.getBusinessProfile();
        String businessName = profile != null && profile.getBusinessName() != null
                ? profile.getBusinessName() : website.getName();
        if (businessName == null) {
            businessName = "Your Business";
        }
        String description = profile != null && profile.getBusinessDescription() != null
                ? profile.getBusinessDescription() : "";
        // Ensure description is never null for Map.of() calls
        if (description == null) {
            description = "";
        }

        switch (pageType) {
            case "HOME" -> {
                // Hero section
                Map<String, Object> hero = new HashMap<>();
                hero.put("sectionType", "HERO");
                hero.put("content", Map.of(
                        "headline", "Welcome to " + businessName,
                        "subheadline", description != null && description.length() > 200
                                ? description.substring(0, 200) + "..." : description,
                        "ctaText", "Get Started",
                        "ctaUrl", "/contact"
                ));
                hero.put("settings", Map.of("layout", "center", "height", "full"));
                sections.add(hero);

                // Value props
                Map<String, Object> valueProps = new HashMap<>();
                valueProps.put("sectionType", "VALUE_PROPS");
                valueProps.put("content", Map.of(
                        "headline", "Why Choose Us",
                        "items", List.of(
                                Map.of("icon", "star", "title", "Quality Service", "description", "We deliver exceptional quality in everything we do."),
                                Map.of("icon", "clock", "title", "Fast Delivery", "description", "Quick turnaround times without compromising quality."),
                                Map.of("icon", "shield", "title", "Reliable Support", "description", "24/7 support to help you whenever you need it.")
                        )
                ));
                sections.add(valueProps);

                // CTA section
                Map<String, Object> cta = new HashMap<>();
                cta.put("sectionType", "CTA_BANNER");
                cta.put("content", Map.of(
                        "headline", "Ready to Get Started?",
                        "subheadline", "Contact us today to learn more about how we can help.",
                        "ctaText", "Contact Us",
                        "ctaUrl", "/contact"
                ));
                sections.add(cta);
            }
            case "ABOUT" -> {
                Map<String, Object> text = new HashMap<>();
                text.put("sectionType", "TEXT_WITH_IMAGE");
                text.put("content", Map.of(
                        "headline", "About " + businessName,
                        "content", "<p>" + (description != null ? description : "We are dedicated to providing the best service to our customers.") + "</p>"
                ));
                sections.add(text);
            }
            case "SERVICES" -> {
                Map<String, Object> features = new HashMap<>();
                features.put("sectionType", "FEATURES");
                features.put("content", Map.of(
                        "headline", "Our Services",
                        "subheadline", "What we offer",
                        "features", List.of(
                                Map.of("title", "Service 1", "description", "Description of service 1"),
                                Map.of("title", "Service 2", "description", "Description of service 2"),
                                Map.of("title", "Service 3", "description", "Description of service 3")
                        )
                ));
                sections.add(features);
            }
            case "CONTACT" -> {
                Map<String, Object> form = new HashMap<>();
                form.put("sectionType", "CONTACT_FORM");
                form.put("content", Map.of(
                        "headline", "Get In Touch",
                        "description", "We'd love to hear from you. Send us a message and we'll respond as soon as possible.",
                        "submitText", "Send Message",
                        "fields", List.of(
                                Map.of("type", "text", "label", "Name", "name", "name", "required", true),
                                Map.of("type", "email", "label", "Email", "name", "email", "required", true),
                                Map.of("type", "textarea", "label", "Message", "name", "message", "required", true)
                        )
                ));
                sections.add(form);
            }
            case "FAQ" -> {
                Map<String, Object> faq = new HashMap<>();
                faq.put("sectionType", "FAQ_ACCORDION");
                faq.put("content", Map.of(
                        "headline", "Frequently Asked Questions",
                        "faqs", List.of(
                                Map.of("question", "What services do you offer?", "answer", "We offer a wide range of services tailored to meet your needs."),
                                Map.of("question", "How can I contact you?", "answer", "You can reach us through our contact form or by phone."),
                                Map.of("question", "What are your hours of operation?", "answer", "We are available Monday through Friday, 9 AM to 5 PM.")
                        )
                ));
                sections.add(faq);
            }
            case "BLOG_LIST" -> {
                Map<String, Object> blogList = new HashMap<>();
                blogList.put("sectionType", "BLOG_LIST");
                blogList.put("content", Map.of(
                        "headline", "Latest Articles"
                ));
                blogList.put("settings", Map.of("layout", "grid", "columns", 3));
                sections.add(blogList);
            }
        }

        content.put("sections", sections);
        return content;
    }

    /**
     * Handle generation failure.
     */
    @Transactional
    public void handleGenerationFailure(UUID taskId, String errorMessage) {
        try {
            WebsiteGenerationTask task = taskRepository.findById(taskId).orElse(null);
            if (task != null) {
                task.fail(errorMessage, null);
                taskRepository.save(task);

                if (task.getWebsite() != null) {
                    Website website = task.getWebsite();
                    website.failGeneration();
                    websiteRepository.save(website);
                }
            }
        } catch (Exception e) {
            log.error("Failed to handle generation failure: {}", e.getMessage());
        }
    }

    /**
     * Map task entity to response DTO.
     */
    private GenerationTaskResponse mapToResponse(WebsiteGenerationTask task) {
        GenerationTaskResponse.ResultSummary result = null;
        if (task.isCompleted() && task.getResult() != null) {
            // Safely convert number types (JSONB may store as Long)
            Object pagesGeneratedObj = task.getResult().getOrDefault("pagesGenerated", 0);
            int pagesGenerated = pagesGeneratedObj instanceof Number
                    ? ((Number) pagesGeneratedObj).intValue()
                    : 0;

            result = GenerationTaskResponse.ResultSummary.builder()
                    .pagesGenerated(pagesGenerated)
                    .previewUrl((String) task.getResult().get("previewUrl"))
                    .metadata(task.getResult())
                    .build();
        }

        return GenerationTaskResponse.builder()
                .taskId(task.getId())
                .websiteId(task.getWebsiteId())
                .taskType(task.getTaskType())
                .status(task.getStatus())
                .progress(task.getProgress())
                .currentStep(task.getCurrentStep())
                .stepsCompleted(task.getStepsCompleted())
                .errorMessage(task.getErrorMessage())
                .startedAt(task.getStartedAt())
                .completedAt(task.getCompletedAt())
                .estimatedCompletion(task.getEstimatedCompletion())
                .estimatedDurationSeconds(task.getEstimatedDurationSeconds())
                .result(result)
                .build();
    }
}
