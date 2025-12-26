package com.growlyt.module.content.service;

import com.growlyt.module.content.dto.*;
import com.growlyt.module.content.entity.*;
import com.growlyt.module.content.mapper.ArticleMapper;
import com.growlyt.module.content.repository.*;
import com.growlyt.module.organization.entity.Organization;
import com.growlyt.module.organization.repository.OrganizationRepository;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.*;

@Slf4j
@Service
@RequiredArgsConstructor
public class ContentGenerationService {

    private final ContentGenerationTaskRepository taskRepository;
    private final ContentBriefRepository briefRepository;
    private final ArticleRepository articleRepository;
    private final ArticleVersionRepository versionRepository;
    private final OrganizationRepository organizationRepository;
    private final KeywordRepository keywordRepository;
    private final ArticleMapper articleMapper;
    private final SEOAnalysisService seoAnalysisService;

    @Transactional
    public GenerationStatusResponse startGeneration(UUID organizationId, GenerateArticleRequest request) {
        Organization organization = organizationRepository.findById(organizationId)
                .orElseThrow(() -> new EntityNotFoundException("Organization not found: " + organizationId));

        ContentBrief brief = null;
        Keyword targetKeyword = null;
        ContentType contentType = request.getContentType() != null ? request.getContentType() : ContentType.BLOG_POST;

        if (request.getBriefId() != null) {
            brief = briefRepository.findById(request.getBriefId())
                    .orElseThrow(() -> new EntityNotFoundException("Brief not found: " + request.getBriefId()));
            targetKeyword = brief.getTargetKeyword();
            contentType = brief.getContentType();
        } else if (request.getTargetKeywordId() != null) {
            targetKeyword = keywordRepository.findById(request.getTargetKeywordId())
                    .orElseThrow(() -> new EntityNotFoundException("Keyword not found: " + request.getTargetKeywordId()));
        }

        // Extract options
        GenerateArticleRequest.GenerationOptions opts = request.getOptions();
        String tone = "professional_friendly";
        Integer targetWordCount = 1500;
        Map<String, Object> options = new HashMap<>();

        if (opts != null) {
            if (opts.getTone() != null) tone = opts.getTone();
            if (opts.getTargetWordCount() != null) targetWordCount = opts.getTargetWordCount();
            options.put("includeImages", opts.getIncludeImages() != null && opts.getIncludeImages());
            options.put("imageStyle", opts.getImageStyle());
            options.put("includeFaq", opts.getIncludeFaq() != null && opts.getIncludeFaq());
            options.put("faqCount", opts.getFaqCount());
            options.put("includeStats", opts.getIncludeStats() != null && opts.getIncludeStats());
            options.put("citeSources", opts.getCiteSources() != null && opts.getCiteSources());
            options.put("internalLinkingEnabled", opts.getInternalLinkingEnabled() != null && opts.getInternalLinkingEnabled());
            if (opts.getCustomSettings() != null) {
                options.putAll(opts.getCustomSettings());
            }
        }

        // Create generation task
        ContentGenerationTask task = ContentGenerationTask.builder()
                .organization(organization)
                .brief(brief)
                .targetKeyword(targetKeyword)
                .contentType(contentType)
                .tone(tone)
                .targetWordCount(targetWordCount)
                .options(options)
                .status(ContentGenerationTask.STATUS_PENDING)
                .progress(0)
                .build();

        task = taskRepository.save(task);

        // Start async generation
        processGenerationAsync(task.getId());

        return GenerationStatusResponse.builder()
                .taskId(task.getId())
                .status("PROCESSING")
                .message("Article generation started. This may take a few minutes.")
                .progress(0)
                .build();
    }

    @Async
    @Transactional
    public void processGenerationAsync(UUID taskId) {
        ContentGenerationTask task = taskRepository.findById(taskId).orElse(null);
        if (task == null) return;

        try {
            task.start();
            taskRepository.save(task);

            ContentBrief brief = task.getBrief();

            // Update progress - analyzing brief
            task.updateProgress(20, "Analyzing content brief");
            taskRepository.save(task);

            // TODO: Integrate with AI service (Claude/OpenAI) for actual content generation
            // For now, generate structured content based on brief or keyword

            task.updateProgress(40, "Generating content structure");
            taskRepository.save(task);

            String generatedContent = generateContentFromTask(task);

            task.updateProgress(70, "Optimizing for SEO");
            taskRepository.save(task);

            // Create article from generated content
            String title = brief != null ? brief.getTitle() :
                    (task.getTargetKeyword() != null ? "Guide to " + task.getTargetKeyword().getKeyword() : "New Article");

            Article article = Article.builder()
                    .organization(task.getOrganization())
                    .brief(brief)
                    .targetKeyword(task.getTargetKeyword())
                    .title(title)
                    .slug(generateSlug(title))
                    .content(generatedContent)
                    .contentType(task.getContentType())
                    .status(ContentStatus.DRAFT)
                    .wordCount(countWords(generatedContent))
                    .metaTitle(generateMetaTitle(title))
                    .metaDescription(generateMetaDescription(title, task.getTargetKeyword()))
                    .aiGenerated(true)
                    .aiModel("template-based")
                    .version(1)
                    .build();

            article = articleRepository.save(article);

            // Create initial version
            ArticleVersion version = ArticleVersion.builder()
                    .article(article)
                    .version(1)
                    .title(article.getTitle())
                    .content(article.getContent())
                    .changeSummary("AI-generated initial draft")
                    .build();
            versionRepository.save(version);

            task.updateProgress(90, "Running SEO analysis");
            taskRepository.save(task);

            // Run SEO analysis
            try {
                String primaryKeyword = task.getTargetKeyword() != null ?
                        task.getTargetKeyword().getKeyword() : null;
                SEOAnalysisResponse analysis = seoAnalysisService.analyzeContent(
                        article.getContent(),
                        article.getTitle(),
                        article.getMetaTitle(),
                        article.getMetaDescription(),
                        primaryKeyword
                );
                article.setSeoScore(analysis.getOverallScore());
                articleRepository.save(article);
            } catch (Exception e) {
                log.warn("SEO analysis failed for generated article", e);
            }

            // Update brief status if present
            if (brief != null) {
                brief.markInProgress();
                briefRepository.save(brief);
            }

            // Complete task
            task.complete(article);
            taskRepository.save(task);

            log.info("Content generation completed for task {}: article {}", taskId, article.getId());

        } catch (Exception e) {
            log.error("Content generation failed for task {}", taskId, e);
            task.fail(e.getMessage());
            taskRepository.save(task);
        }
    }

    private String generateContentFromTask(ContentGenerationTask task) {
        StringBuilder content = new StringBuilder();

        ContentBrief brief = task.getBrief();
        String keyword = task.getTargetKeyword() != null ?
                task.getTargetKeyword().getKeyword() :
                (brief != null ? brief.getTitle() : "topic");
        String title = brief != null ? brief.getTitle() : "Guide to " + keyword;
        ContentType contentType = task.getContentType() != null ? task.getContentType() : ContentType.BLOG_POST;

        // Introduction
        content.append("<h1>").append(escapeHtml(title)).append("</h1>\n\n");
        content.append("<p>").append(generateIntroduction(keyword, contentType)).append("</p>\n\n");

        // Generate sections from brief outline if available
        if (brief != null && brief.getOutline() != null &&
                brief.getOutline().getSections() != null &&
                !brief.getOutline().getSections().isEmpty()) {

            for (ContentBrief.OutlineSection section : brief.getOutline().getSections()) {
                String heading = section.getHeading();

                if (heading != null && !heading.equalsIgnoreCase("Introduction") &&
                        !heading.equalsIgnoreCase("Conclusion")) {
                    content.append("<h2>").append(escapeHtml(heading)).append("</h2>\n\n");

                    // Use section points if available
                    if (section.getPoints() != null && !section.getPoints().isEmpty()) {
                        content.append("<ul>\n");
                        for (String point : section.getPoints()) {
                            content.append("<li>").append(escapeHtml(point)).append("</li>\n");
                        }
                        content.append("</ul>\n\n");
                    }

                    content.append("<p>").append(generateSectionContent(heading, keyword)).append("</p>\n\n");
                }
            }
        } else {
            // Default sections based on content type
            generateDefaultSections(content, contentType, keyword);
        }

        // FAQ section if requested
        Boolean includeFaq = (Boolean) task.getOptions().get("includeFaq");
        if (includeFaq != null && includeFaq) {
            content.append("<h2>Frequently Asked Questions</h2>\n\n");
            content.append(generateFAQSection(keyword));
        }

        // Conclusion
        content.append("<h2>Conclusion</h2>\n\n");
        content.append("<p>").append(generateConclusion(keyword, contentType)).append("</p>\n\n");

        return content.toString();
    }

    private String generateIntroduction(String keyword, ContentType contentType) {
        return switch (contentType) {
            case HOW_TO -> "Learning " + keyword + " doesn't have to be complicated. In this comprehensive guide, we'll walk you through everything you need to know, step by step. Whether you're a complete beginner or looking to refine your skills, this guide has you covered.";
            case LISTICLE -> "Looking for the best " + keyword + " tips? You've come to the right place. We've compiled the top insights and strategies that will help you achieve better results. Let's dive into what really works.";
            case COMPARISON -> "Choosing the right solution for " + keyword + " can be challenging with so many options available. In this detailed comparison, we'll break down the key differences to help you make an informed decision.";
            case GUIDE -> keyword + " is an essential topic that deserves thorough understanding. This ultimate guide covers everything from basics to advanced concepts, providing you with actionable insights you can use immediately.";
            case FAQ -> "Have questions about " + keyword + "? You're not alone. We've gathered the most frequently asked questions and provided detailed answers to help you understand this topic better.";
            case CASE_STUDY -> "Real-world results speak louder than theory. In this case study, we'll examine how " + keyword + " was implemented successfully and the measurable outcomes that were achieved.";
            default -> keyword + " is a topic that many people want to understand better. In this article, we'll explore the key aspects, benefits, and practical applications that you need to know.";
        };
    }

    private String generateSectionContent(String heading, String keyword) {
        return "Understanding " + heading.toLowerCase() + " is crucial when it comes to " + keyword + ". " +
                "This aspect plays a significant role in achieving your goals and should not be overlooked. " +
                "Consider the various factors involved and how they apply to your specific situation.";
    }

    private void generateDefaultSections(StringBuilder content, ContentType contentType, String keyword) {
        switch (contentType) {
            case HOW_TO -> {
                content.append("<h2>What You'll Need</h2>\n\n");
                content.append("<p>Before getting started with ").append(keyword).append(", make sure you have the following prerequisites in place. This will ensure a smooth process and better results.</p>\n\n");
                content.append("<ul>\n<li>Basic understanding of the fundamentals</li>\n<li>Required tools and resources</li>\n<li>Time to practice and implement</li>\n</ul>\n\n");

                content.append("<h2>Step-by-Step Instructions</h2>\n\n");
                content.append("<h3>Step 1: Getting Started</h3>\n\n");
                content.append("<p>The first step in ").append(keyword).append(" is to establish a solid foundation. Take time to understand the basics before moving forward.</p>\n\n");
                content.append("<h3>Step 2: Implementation</h3>\n\n");
                content.append("<p>Now that you understand the basics, it's time to put them into practice. Follow these guidelines to ensure success.</p>\n\n");
                content.append("<h3>Step 3: Optimization</h3>\n\n");
                content.append("<p>After completing the initial implementation, focus on refining and optimizing your approach for better results.</p>\n\n");
            }
            case LISTICLE -> {
                for (int i = 1; i <= 5; i++) {
                    content.append("<h2>").append(i).append(". Key Point About ").append(keyword).append("</h2>\n\n");
                    content.append("<p>This is an important aspect of ").append(keyword).append(" that you should pay attention to. Understanding this concept will help you achieve better outcomes and avoid common mistakes.</p>\n\n");
                }
            }
            default -> {
                content.append("<h2>Understanding ").append(keyword).append("</h2>\n\n");
                content.append("<p>To fully grasp ").append(keyword).append(", we need to examine its core components and how they work together. This foundational knowledge will serve you well as you apply these concepts.</p>\n\n");

                content.append("<h2>Key Benefits</h2>\n\n");
                content.append("<p>There are numerous advantages to understanding and implementing ").append(keyword).append(" effectively. These benefits extend across various areas and can have a significant positive impact.</p>\n\n");

                content.append("<h2>Best Practices</h2>\n\n");
                content.append("<p>Following established best practices for ").append(keyword).append(" will help you avoid common pitfalls and achieve optimal results. Keep these guidelines in mind as you proceed.</p>\n\n");
            }
        }
    }

    private String generateFAQSection(String keyword) {
        StringBuilder faq = new StringBuilder();
        faq.append("<div class=\"faq-section\">\n");

        String[][] questions = {
                {"What is " + keyword + "?", keyword + " refers to a concept or practice that involves specific processes and methodologies. Understanding its definition is the first step toward effective implementation."},
                {"Why is " + keyword + " important?", "The importance of " + keyword + " lies in its ability to deliver meaningful results. When applied correctly, it can significantly improve outcomes in your area of focus."},
                {"How do I get started with " + keyword + "?", "Getting started with " + keyword + " involves understanding the basics, gathering necessary resources, and following a structured approach. Begin with small steps and gradually build your expertise."},
                {"What are common mistakes to avoid?", "Common mistakes include rushing the process, skipping foundational steps, and not measuring results. Take a methodical approach and learn from each iteration."}
        };

        for (String[] qa : questions) {
            faq.append("<div class=\"faq-item\">\n");
            faq.append("<h3>").append(escapeHtml(qa[0])).append("</h3>\n");
            faq.append("<p>").append(qa[1]).append("</p>\n");
            faq.append("</div>\n\n");
        }

        faq.append("</div>\n\n");
        return faq.toString();
    }

    private String generateConclusion(String keyword, ContentType contentType) {
        return switch (contentType) {
            case HOW_TO -> "You now have all the knowledge needed to successfully implement " + keyword + ". Remember to start with the basics, practice consistently, and don't be afraid to iterate on your approach. With dedication and the right mindset, you'll achieve great results.";
            case LISTICLE -> "These " + keyword + " tips represent some of the most effective strategies available today. By implementing even a few of these recommendations, you'll be well on your way to improved outcomes. Start with what resonates most and build from there.";
            case COMPARISON -> "We've covered the key differences and considerations for " + keyword + ". The right choice depends on your specific needs, budget, and goals. Use this comparison as a guide to make an informed decision that aligns with your requirements.";
            default -> keyword + " is a powerful concept that can deliver significant value when understood and applied correctly. We encourage you to take what you've learned here and put it into practice. The results will speak for themselves.";
        };
    }

    private String escapeHtml(String text) {
        if (text == null) return "";
        return text.replace("&", "&amp;")
                .replace("<", "&lt;")
                .replace(">", "&gt;")
                .replace("\"", "&quot;");
    }

    private String generateSlug(String title) {
        if (title == null) return "";
        return title.toLowerCase()
                .replaceAll("[^a-z0-9\\s-]", "")
                .replaceAll("\\s+", "-")
                .replaceAll("-+", "-")
                .replaceAll("^-|-$", "");
    }

    private int countWords(String content) {
        if (content == null || content.isBlank()) return 0;
        String text = content.replaceAll("<[^>]+>", " ");
        return text.split("\\s+").length;
    }

    private String generateMetaTitle(String title) {
        if (title.length() <= 60) return title;
        return title.substring(0, 57) + "...";
    }

    private String generateMetaDescription(String title, Keyword keyword) {
        String keywordText = keyword != null ? keyword.getKeyword() : title;
        String desc = "Learn everything about " + keywordText + ". This comprehensive guide covers key concepts, best practices, and actionable tips.";
        if (desc.length() > 160) {
            return desc.substring(0, 157) + "...";
        }
        return desc;
    }

    @Transactional(readOnly = true)
    public GenerationStatusResponse getGenerationStatus(UUID taskId) {
        ContentGenerationTask task = taskRepository.findById(taskId)
                .orElseThrow(() -> new EntityNotFoundException("Generation task not found: " + taskId));

        GenerationStatusResponse.GenerationStatusResponseBuilder builder = GenerationStatusResponse.builder()
                .taskId(task.getId())
                .status(task.getStatus())
                .progress(task.getProgress())
                .currentStep(task.getCurrentStep())
                .estimatedTimeRemaining(task.getEstimatedTimeSeconds())
                .processingTimeMs(task.getProcessingTimeMs());

        switch (task.getStatus()) {
            case ContentGenerationTask.STATUS_PENDING -> builder.message("Task is queued for processing");
            case ContentGenerationTask.STATUS_IN_PROGRESS -> builder.message("Generating content...");
            case ContentGenerationTask.STATUS_COMPLETED -> {
                builder.message("Content generation completed");
                if (task.getArticle() != null) {
                    Article article = task.getArticle();
                    builder.article(GenerationStatusResponse.ArticleSummary.builder()
                            .id(article.getId())
                            .title(article.getTitle())
                            .wordCount(article.getWordCount())
                            .seoScore(article.getSeoScore())
                            .build());
                }
            }
            case ContentGenerationTask.STATUS_FAILED -> builder.message("Generation failed: " + task.getErrorMessage());
        }

        return builder.build();
    }

    @Transactional
    public void cancelGeneration(UUID taskId) {
        ContentGenerationTask task = taskRepository.findById(taskId)
                .orElseThrow(() -> new EntityNotFoundException("Generation task not found: " + taskId));

        if (ContentGenerationTask.STATUS_PENDING.equals(task.getStatus()) ||
            ContentGenerationTask.STATUS_IN_PROGRESS.equals(task.getStatus())) {
            task.fail("Cancelled by user");
            taskRepository.save(task);
        }
    }

    @Transactional(readOnly = true)
    public List<GenerationStatusResponse> getRecentTasks(UUID organizationId, int limit) {
        List<ContentGenerationTask> tasks = taskRepository.findRecentByOrganizationId(organizationId, limit);
        return tasks.stream()
                .map(task -> GenerationStatusResponse.builder()
                        .taskId(task.getId())
                        .status(task.getStatus())
                        .progress(task.getProgress())
                        .currentStep(task.getCurrentStep())
                        .article(task.getArticle() != null ?
                                GenerationStatusResponse.ArticleSummary.builder()
                                        .id(task.getArticle().getId())
                                        .title(task.getArticle().getTitle())
                                        .build() : null)
                        .build())
                .toList();
    }
}
