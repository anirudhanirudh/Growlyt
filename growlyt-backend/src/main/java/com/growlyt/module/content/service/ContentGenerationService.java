package com.growlyt.module.content.service;

import com.growlyt.common.ai.AiService;
import com.growlyt.module.content.dto.*;
import com.growlyt.module.content.entity.*;
import com.growlyt.module.content.mapper.ArticleMapper;
import com.growlyt.module.content.repository.*;
import com.growlyt.module.organization.entity.Organization;
import com.growlyt.module.organization.repository.OrganizationRepository;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import lombok.Setter;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Lazy;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;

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
    private final AiService aiService;

    // Self-injection for @Async proxy to work
    @Setter(onMethod_ = {@Autowired, @Lazy})
    private ContentGenerationService self;

    // Max tokens for article generation (16K allows for ~4000 words output)
    private static final int ARTICLE_GENERATION_MAX_TOKENS = 16000;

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

        // Start async generation AFTER transaction commits (to avoid race condition)
        final UUID taskId = task.getId();
        TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
            @Override
            public void afterCommit() {
                log.info("Transaction committed, starting async generation for taskId: {}", taskId);
                self.processGenerationAsync(taskId);
            }
        });

        return GenerationStatusResponse.builder()
                .taskId(task.getId())
                .status("PROCESSING")
                .message("Article generation started. This may take a few minutes.")
                .progress(0)
                .build();
    }

    /**
     * Start article generation from a topic using AI.
     * This is the main entry point for topic-based AI article generation.
     */
    @Transactional
    public GenerationStatusResponse startTopicGeneration(UUID organizationId, TopicGenerateArticleRequest request) {
        Organization organization = organizationRepository.findById(organizationId)
                .orElseThrow(() -> new EntityNotFoundException("Organization not found: " + organizationId));

        // Build options map from request
        Map<String, Object> options = new HashMap<>();
        options.put("topic", request.getTopic());
        options.put("includeImages", request.getIncludeImages());
        options.put("imageStyle", request.getImageStyle());
        options.put("generateImagesImmediately", request.getGenerateImagesImmediately());
        options.put("includeFaq", request.getIncludeFaq());
        options.put("faqCount", request.getFaqCount());
        options.put("includeStats", request.getIncludeStats());
        options.put("citeSources", request.getCiteSources());

        // Create generation task
        ContentGenerationTask task = ContentGenerationTask.builder()
                .organization(organization)
                .contentType(request.getContentType() != null ? request.getContentType() : ContentType.BLOG_POST)
                .tone(request.getTone() != null ? request.getTone() : "professional")
                .targetWordCount(Math.max(3000, request.getTargetWordCount() != null ? request.getTargetWordCount() : 3000))
                .options(options)
                .status(ContentGenerationTask.STATUS_PENDING)
                .progress(0)
                .build();

        task = taskRepository.save(task);

        // Start async generation AFTER transaction commits (to avoid race condition)
        final UUID taskId = task.getId();
        TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
            @Override
            public void afterCommit() {
                log.info("Transaction committed, starting async generation for taskId: {}", taskId);
                self.processTopicGenerationAsync(taskId);
            }
        });

        return GenerationStatusResponse.builder()
                .taskId(task.getId())
                .status("PROCESSING")
                .message("AI article generation started. This may take 2-3 minutes for comprehensive content.")
                .progress(0)
                .build();
    }

    /**
     * Async processing of topic-based AI article generation.
     * Note: @Transactional removed - async methods run in separate thread,
     * transactions are managed per-operation internally.
     */
    @Async
    public void processTopicGenerationAsync(UUID taskId) {
        log.info("=== ASYNC TOPIC GENERATION STARTED for taskId: {} ===", taskId);

        ContentGenerationTask task = null;
        try {
            task = taskRepository.findById(taskId).orElse(null);
            if (task == null) {
                log.error("Task not found for ID: {}", taskId);
                return;
            }
            log.info("Task loaded successfully, status: {}", task.getStatus());

            task.start();
            taskRepository.save(task);
            log.info("Task started and saved, status: {}", task.getStatus());

            String topic = (String) task.getOptions().get("topic");
            log.info("Starting AI article generation for topic: {}", topic);

            // Step 1: Analyzing topic
            task.updateProgress(10, "Analyzing topic and planning structure");
            taskRepository.save(task);

            // Step 2: Generate article via AI
            task.updateProgress(25, "Generating article outline");
            taskRepository.save(task);

            AiArticleResponse aiResponse = generateArticleWithAI(topic, task);

            if (aiResponse == null) {
                // Fallback to template-based generation if AI fails
                log.warn("AI generation failed, falling back to template-based generation");
                task.updateProgress(40, "Using template-based generation (AI unavailable)");
                taskRepository.save(task);
                processGenerationAsync(taskId);
                return;
            }

            task.updateProgress(60, "Building article from AI response");
            taskRepository.save(task);

            // Step 3: Build article from AI response
            Article article = buildArticleFromAiResponse(task, aiResponse);

            task.updateProgress(80, "Analyzing SEO");
            taskRepository.save(task);

            // Step 4: Run SEO analysis
            try {
                SEOAnalysisResponse analysis = seoAnalysisService.analyzeContent(
                        article.getContent(),
                        article.getTitle(),
                        article.getMetaTitle(),
                        article.getMetaDescription(),
                        aiResponse.getFocusKeyphrase()
                );
                article.setSeoScore(analysis.getOverallScore());
            } catch (Exception e) {
                log.warn("SEO analysis failed for generated article", e);
            }

            task.updateProgress(90, "Saving article");
            article = articleRepository.save(article);

            // Create initial version
            ArticleVersion version = ArticleVersion.builder()
                    .article(article)
                    .version(1)
                    .title(article.getTitle())
                    .content(article.getContent())
                    .changeSummary("AI-generated from topic: " + topic)
                    .build();
            versionRepository.save(version);

            // Complete task
            task.complete(article);
            taskRepository.save(task);

            log.info("AI article generation completed for task {}: article {} with {} words",
                    taskId, article.getId(), article.getWordCount());

        } catch (Exception e) {
            log.error("AI article generation failed for task {}: {}", taskId, e.getMessage(), e);
            if (task != null) {
                task.fail(e.getMessage() != null ? e.getMessage() : "Unknown error: " + e.getClass().getSimpleName());
                taskRepository.save(task);
            }
        }
    }

    /**
     * Generate article content using AI service.
     */
    private AiArticleResponse generateArticleWithAI(String topic, ContentGenerationTask task) {
        log.info("=== generateArticleWithAI called for topic: {} ===", topic);

        if (!aiService.isAvailable()) {
            log.warn("AI service is not available - check API key configuration");
            return null;
        }
        log.info("AI service is available, building prompts...");

        String systemPrompt = buildSystemPrompt(task);
        String userPrompt = buildUserPrompt(topic, task);

        log.info("Calling OpenAI API with max_tokens={} (this may take 90-180 seconds)...", ARTICLE_GENERATION_MAX_TOKENS);
        long startTime = System.currentTimeMillis();

        try {
            AiArticleResponse response = aiService.completeAsJson(
                    systemPrompt,
                    userPrompt,
                    AiArticleResponse.class,
                    ARTICLE_GENERATION_MAX_TOKENS
            );

            long elapsed = System.currentTimeMillis() - startTime;
            if (response != null) {
                log.info("AI generated article with {} sections in {}ms",
                        response.getSections() != null ? response.getSections().size() : 0, elapsed);
            } else {
                log.warn("AI returned null response after {}ms", elapsed);
            }

            return response;
        } catch (Exception e) {
            long elapsed = System.currentTimeMillis() - startTime;
            log.error("OpenAI API call failed after {}ms: {}", elapsed, e.getMessage(), e);
            return null;
        }
    }

    /**
     * Build system prompt for AI article generation.
     */
    private String buildSystemPrompt(ContentGenerationTask task) {
        String tone = task.getTone() != null ? task.getTone() : "professional";
        int targetWordCount = task.getTargetWordCount() != null ? task.getTargetWordCount() : 3000;

        return """
            You are an expert SEO content writer and strategist. Generate comprehensive, high-quality articles that rank well in search engines and provide genuine value to readers.

            CRITICAL REQUIREMENTS:
            1. WORD COUNT: Generate at least %d words of substantive content. Each H2 section should be 400-600 words.
            2. STRUCTURE: Use a compelling H1 title, 6-10 H2 sections, and H3 subsections where appropriate.
            3. SEO: Include focus keyphrase naturally in title, first paragraph, at least 2 H2 headings, and conclusion.
            4. QUALITY: Provide actionable advice, specific examples, and statistics where appropriate.
            5. IMAGE PROMPTS: For each section, provide a detailed DALL-E image prompt describing subject, style, composition, and mood.

            TONE: %s
            - professional: formal, business-appropriate, expert voice
            - casual: friendly, approachable, conversational
            - technical: detailed, precise, jargon-appropriate for experts
            - conversational: like talking to a friend, relatable
            - authoritative: confident, decisive, thought-leader voice

            OUTPUT FORMAT: Return ONLY valid JSON matching this structure (no markdown, no explanation):
            {
              "title": "SEO-optimized article title with focus keyphrase",
              "focusKeyphrase": "main keyword phrase for SEO",
              "metaTitle": "SEO title under 60 characters",
              "metaDescription": "Meta description 150-160 characters",
              "excerpt": "Article summary 150-300 characters",
              "sections": [
                {
                  "headingLevel": "H2",
                  "heading": "Section heading with keyword variation",
                  "content": "<p>Full section content in HTML...</p>",
                  "imagePrompt": "Detailed DALL-E prompt: [describe scene, style, composition, mood, colors]",
                  "suggestedImageAlt": "Descriptive alt text"
                }
              ],
              "faq": [
                {"question": "Question?", "answer": "Answer..."}
              ],
              "tags": ["tag1", "tag2"],
              "category": "suggested category"
            }
            """.formatted(targetWordCount, tone);
    }

    /**
     * Build user prompt for AI article generation.
     */
    private String buildUserPrompt(String topic, ContentGenerationTask task) {
        Boolean includeFaq = (Boolean) task.getOptions().getOrDefault("includeFaq", true);
        Integer faqCount = (Integer) task.getOptions().getOrDefault("faqCount", 5);
        Boolean includeStats = (Boolean) task.getOptions().getOrDefault("includeStats", true);
        Boolean citeSources = (Boolean) task.getOptions().getOrDefault("citeSources", true);
        String imageStyle = (String) task.getOptions().getOrDefault("imageStyle", "AI_GENERATED");
        int targetWordCount = task.getTargetWordCount() != null ? task.getTargetWordCount() : 3000;

        return """
            Generate a comprehensive SEO-optimized article about: "%s"

            Requirements:
            - Content Type: %s
            - Minimum Word Count: %d words (IMPORTANT: content must be at least this long)
            - Include FAQ Section: %s (generate %d questions if true)
            - Include Statistics: %s
            - Cite Sources: %s
            - Image Style for prompts: %s (describe images in this style)

            Remember:
            - Each section should be 400-600 words minimum
            - Include practical, actionable advice
            - Use real-world examples where appropriate
            - Make content engaging and valuable to readers
            - Optimize for search intent behind the topic
            """.formatted(
                topic,
                task.getContentType() != null ? task.getContentType().name() : "BLOG_POST",
                targetWordCount,
                includeFaq,
                faqCount,
                includeStats,
                citeSources,
                imageStyle
        );
    }

    /**
     * Build Article entity from AI response.
     */
    private Article buildArticleFromAiResponse(ContentGenerationTask task, AiArticleResponse aiResponse) {
        StringBuilder fullContent = new StringBuilder();
        List<Article.ArticleSection> sections = new ArrayList<>();
        Map<String, String> imagePrompts = new HashMap<>();

        // Build HTML content from sections
        int order = 0;
        if (aiResponse.getSections() != null) {
            for (AiArticleResponse.Section section : aiResponse.getSections()) {
                String sectionId = UUID.randomUUID().toString();
                String headingTag = section.getHeadingLevel() != null ?
                        section.getHeadingLevel().toLowerCase() : "h2";

                // Add heading and content to full HTML
                fullContent.append("<").append(headingTag).append(">")
                        .append(escapeHtml(section.getHeading()))
                        .append("</").append(headingTag).append(">\n\n");
                fullContent.append(section.getContent()).append("\n\n");

                // Create section object
                int sectionWordCount = countWords(section.getContent());
                sections.add(Article.ArticleSection.builder()
                        .id(sectionId)
                        .headingLevel(section.getHeadingLevel())
                        .heading(section.getHeading())
                        .content(section.getContent())
                        .imagePrompt(section.getImagePrompt())
                        .wordCount(sectionWordCount)
                        .order(order++)
                        .build());

                // Store image prompt mapping
                if (section.getImagePrompt() != null && !section.getImagePrompt().isBlank()) {
                    imagePrompts.put(sectionId, section.getImagePrompt());
                }
            }
        }

        // Add FAQ section if present
        if (aiResponse.getFaq() != null && !aiResponse.getFaq().isEmpty()) {
            fullContent.append("<h2>Frequently Asked Questions</h2>\n\n");
            fullContent.append("<div class=\"faq-section\">\n");
            for (AiArticleResponse.FaqItem faq : aiResponse.getFaq()) {
                fullContent.append("<div class=\"faq-item\">\n")
                        .append("<h3>").append(escapeHtml(faq.getQuestion())).append("</h3>\n")
                        .append("<p>").append(faq.getAnswer()).append("</p>\n")
                        .append("</div>\n");
            }
            fullContent.append("</div>\n\n");
        }

        String content = fullContent.toString();
        int wordCount = countWords(content);

        return Article.builder()
                .organization(task.getOrganization())
                .title(aiResponse.getTitle())
                .slug(generateSlug(aiResponse.getTitle()))
                .excerpt(aiResponse.getExcerpt())
                .content(content)
                .contentType(task.getContentType())
                .status(ContentStatus.DRAFT)
                .wordCount(wordCount)
                .readingTimeMinutes(Math.max(1, wordCount / 200))
                .metaTitle(aiResponse.getMetaTitle())
                .metaDescription(aiResponse.getMetaDescription())
                .focusKeyphrase(aiResponse.getFocusKeyphrase())
                .sections(sections)
                .imagePrompts(imagePrompts)
                .tags(aiResponse.getTags() != null ? aiResponse.getTags() : new ArrayList<>())
                .category(aiResponse.getCategory())
                .aiGenerated(true)
                .aiModel(aiService.isAvailable() ? "ai-generated" : "template")
                .version(1)
                .build();
    }

    @Async
    @Transactional
    public void processGenerationAsync(UUID taskId) {
        log.info("=== ASYNC GENERATION STARTED for taskId: {} ===", taskId);
        ContentGenerationTask task = taskRepository.findById(taskId).orElse(null);
        if (task == null) {
            log.error("Task not found for ID: {}", taskId);
            return;
        }
        log.info("Task loaded successfully, status: {}", task.getStatus());

        try {
            task.start();
            taskRepository.save(task);
            log.info("Task started, status: {}", task.getStatus());

            ContentBrief brief = task.getBrief();
            log.info("Brief loaded: {}", brief != null ? brief.getTitle() : "null");

            // Update progress - analyzing brief
            task.updateProgress(20, "Analyzing content brief");
            taskRepository.save(task);
            log.info("Progress updated to 20%");

            // TODO: Integrate with AI service for actual content generation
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
