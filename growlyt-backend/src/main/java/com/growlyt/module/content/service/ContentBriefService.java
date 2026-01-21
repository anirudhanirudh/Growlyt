package com.growlyt.module.content.service;

import com.growlyt.module.content.dto.*;
import com.growlyt.module.content.entity.*;
import com.growlyt.module.content.mapper.ContentBriefMapper;
import com.growlyt.module.content.repository.*;
import com.growlyt.module.organization.entity.Organization;
import com.growlyt.module.organization.repository.OrganizationRepository;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;

@Slf4j
@Service
@RequiredArgsConstructor
public class ContentBriefService {

    private final ContentBriefRepository briefRepository;
    private final KeywordRepository keywordRepository;
    private final OrganizationRepository organizationRepository;
    private final ContentBriefMapper briefMapper;

    @Transactional(readOnly = true)
    public Page<ContentBriefResponse> getBriefs(UUID organizationId, String status,
                                                  ContentType contentType,
                                                  Pageable pageable) {
        Page<ContentBrief> briefs;

        if (status != null && contentType != null) {
            briefs = briefRepository.findByOrganizationIdAndStatusAndContentType(
                    organizationId, status, contentType, pageable);
        } else if (status != null) {
            briefs = briefRepository.findByOrganizationIdAndStatus(organizationId, status, pageable);
        } else if (contentType != null) {
            briefs = briefRepository.findByOrganizationIdAndContentType(organizationId, contentType, pageable);
        } else {
            briefs = briefRepository.findByOrganizationIdOrderByCreatedAtDesc(organizationId, pageable);
        }

        return briefs.map(briefMapper::toResponse);
    }

    @Transactional(readOnly = true)
    public ContentBriefResponse getBrief(UUID briefId) {
        ContentBrief brief = briefRepository.findById(briefId)
                .orElseThrow(() -> new EntityNotFoundException("Brief not found: " + briefId));
        return briefMapper.toResponse(brief);
    }

    @Transactional
    public ContentBriefResponse createBrief(UUID organizationId, CreateBriefRequest request) {
        Organization organization = organizationRepository.findById(organizationId)
                .orElseThrow(() -> new EntityNotFoundException("Organization not found: " + organizationId));

        ContentBrief.ContentBriefBuilder builder = ContentBrief.builder()
                .organization(organization)
                .title(request.getTitle())
                .contentType(request.getContentType())
                .targetWordCount(request.getTargetWordCount() != null ? request.getTargetWordCount() : 1500)
                .targetAudience(request.getTargetAudience())
                .outline(request.getOutline())
                .keyPoints(request.getKeyPoints() != null ? request.getKeyPoints() : new ArrayList<>())
                .questionsToAnswer(request.getQuestionsToAnswer() != null ? request.getQuestionsToAnswer() : new ArrayList<>())
                .status("DRAFT");

        // Set target keyword if provided
        if (request.getTargetKeywordId() != null) {
            Keyword keyword = keywordRepository.findById(request.getTargetKeywordId())
                    .orElseThrow(() -> new EntityNotFoundException("Keyword not found: " + request.getTargetKeywordId()));
            builder.targetKeyword(keyword);
        }

        // Set secondary keywords if provided
        if (request.getSecondaryKeywordIds() != null && !request.getSecondaryKeywordIds().isEmpty()) {
            UUID[] secondaryKeywords = request.getSecondaryKeywordIds().toArray(new UUID[0]);
            builder.secondaryKeywords(secondaryKeywords);
        }

        ContentBrief brief = builder.build();
        brief = briefRepository.save(brief);

        return briefMapper.toResponse(brief);
    }

    @Transactional
    public ContentBriefResponse updateBrief(UUID briefId, UpdateBriefRequest request) {
        ContentBrief brief = briefRepository.findById(briefId)
                .orElseThrow(() -> new EntityNotFoundException("Brief not found: " + briefId));

        if (request.getTitle() != null) {
            brief.setTitle(request.getTitle());
        }
        if (request.getContentType() != null) {
            brief.setContentType(request.getContentType());
        }
        if (request.getTargetWordCount() != null) {
            brief.setTargetWordCount(request.getTargetWordCount());
        }
        if (request.getTargetAudience() != null) {
            brief.setTargetAudience(request.getTargetAudience());
        }
        if (request.getOutline() != null) {
            brief.setOutline(request.getOutline());
        }
        if (request.getKeyPoints() != null) {
            brief.setKeyPoints(request.getKeyPoints());
        }
        if (request.getQuestionsToAnswer() != null) {
            brief.setQuestionsToAnswer(request.getQuestionsToAnswer());
        }
        if (request.getStatus() != null) {
            brief.setStatus(request.getStatus());
        }

        // Update target keyword if provided
        if (request.getTargetKeywordId() != null) {
            Keyword keyword = keywordRepository.findById(request.getTargetKeywordId())
                    .orElseThrow(() -> new EntityNotFoundException("Keyword not found: " + request.getTargetKeywordId()));
            brief.setTargetKeyword(keyword);
        }

        // Update secondary keywords if provided
        if (request.getSecondaryKeywordIds() != null) {
            UUID[] secondaryKeywords = request.getSecondaryKeywordIds().toArray(new UUID[0]);
            brief.setSecondaryKeywords(secondaryKeywords);
        }

        brief = briefRepository.save(brief);
        return briefMapper.toResponse(brief);
    }

    @Transactional
    public void deleteBrief(UUID briefId) {
        if (!briefRepository.existsById(briefId)) {
            throw new EntityNotFoundException("Brief not found: " + briefId);
        }
        briefRepository.deleteById(briefId);
    }

    @Transactional
    public ContentBriefResponse generateBrief(UUID organizationId, GenerateBriefRequest request) {
        Organization organization = organizationRepository.findById(organizationId)
                .orElseThrow(() -> new EntityNotFoundException("Organization not found: " + organizationId));

        Keyword keyword = keywordRepository.findById(request.getTargetKeywordId())
                .orElseThrow(() -> new EntityNotFoundException("Keyword not found: " + request.getTargetKeywordId()));

        // Generate brief using AI (placeholder implementation)
        ContentBrief brief = generateBriefFromKeyword(organization, keyword, request);
        brief = briefRepository.save(brief);

        log.info("Generated content brief for keyword: {}", keyword.getKeyword());

        return briefMapper.toResponse(brief);
    }

    private ContentBrief generateBriefFromKeyword(Organization organization, Keyword keyword, GenerateBriefRequest request) {
        // TODO: Integrate with AI service for actual brief generation
        // For now, create a structured brief based on keyword and content type

        ContentType contentType = request.getContentType() != null ? request.getContentType() : ContentType.BLOG_POST;
        int targetWordCount = getTargetWordCount(contentType);

        String title = generateTitle(keyword.getKeyword(), contentType);
        ContentBrief.BriefOutline outline = generateOutline(keyword.getKeyword(), contentType);
        List<String> keyPoints = generateKeyPoints(keyword.getKeyword(), contentType);
        List<String> questionsToAnswer = generateQuestions(keyword.getKeyword());

        ContentBrief.ContentBriefBuilder builder = ContentBrief.builder()
                .organization(organization)
                .targetKeyword(keyword)
                .title(title)
                .contentType(contentType)
                .targetWordCount(targetWordCount)
                .targetAudience(request.getTargetAudience())
                .outline(outline)
                .keyPoints(keyPoints)
                .questionsToAnswer(questionsToAnswer)
                .status("DRAFT");

        return builder.build();
    }

    private int getTargetWordCount(ContentType contentType) {
        return switch (contentType) {
            case BLOG_POST -> 1500;
            case LANDING_PAGE -> 800;
            case GUIDE -> 3000;
            case LISTICLE -> 2000;
            case COMPARISON -> 2500;
            case HOW_TO -> 1800;
            case NEWS -> 600;
            case CASE_STUDY -> 2000;
            case FAQ -> 1200;
            default -> 1500;
        };
    }

    private String generateTitle(String keyword, ContentType contentType) {
        return switch (contentType) {
            case HOW_TO -> "How to " + capitalizeFirst(keyword) + ": A Complete Guide";
            case LISTICLE -> "10 Best " + capitalizeFirst(keyword) + " Tips for 2024";
            case COMPARISON -> capitalizeFirst(keyword) + " Comparison: Which is Best?";
            case GUIDE -> "The Ultimate Guide to " + capitalizeFirst(keyword);
            case FAQ -> capitalizeFirst(keyword) + ": Frequently Asked Questions";
            case CASE_STUDY -> capitalizeFirst(keyword) + " Case Study: Results & Insights";
            default -> capitalizeFirst(keyword) + ": Everything You Need to Know";
        };
    }

    private ContentBrief.BriefOutline generateOutline(String keyword, ContentType contentType) {
        List<ContentBrief.OutlineSection> sections = new ArrayList<>();

        sections.add(ContentBrief.OutlineSection.builder()
                .heading("Introduction")
                .type("intro")
                .points(List.of("Introduce " + keyword + " and why it matters"))
                .targetWords(150)
                .build());

        switch (contentType) {
            case HOW_TO -> {
                sections.add(createSection("Prerequisites", "section",
                        List.of("What you need before starting"), 200));
                sections.add(createSection("Step 1: Getting Started", "section",
                        List.of("Initial setup and preparation"), 300));
                sections.add(createSection("Step 2: Core Process", "section",
                        List.of("Main steps to follow"), 400));
                sections.add(createSection("Step 3: Advanced Tips", "section",
                        List.of("Pro tips for better results"), 300));
            }
            case LISTICLE -> {
                for (int i = 1; i <= 5; i++) {
                    sections.add(createSection("Tip #" + i, "list-item",
                            List.of("Key point about " + keyword), 200));
                }
            }
            case COMPARISON -> {
                sections.add(createSection("Overview", "section",
                        List.of("Brief overview of options"), 200));
                sections.add(createSection("Feature Comparison", "section",
                        List.of("Detailed feature breakdown"), 400));
                sections.add(createSection("Pricing", "section",
                        List.of("Cost comparison"), 200));
                sections.add(createSection("Pros and Cons", "section",
                        List.of("Advantages and disadvantages"), 300));
            }
            default -> {
                sections.add(createSection("What is " + keyword + "?", "section",
                        List.of("Definition and explanation"), 300));
                sections.add(createSection("Benefits", "section",
                        List.of("Why " + keyword + " matters"), 300));
                sections.add(createSection("Best Practices", "section",
                        List.of("Tips for success"), 300));
            }
        }

        sections.add(ContentBrief.OutlineSection.builder()
                .heading("Conclusion")
                .type("conclusion")
                .points(List.of("Summary and call to action"))
                .targetWords(150)
                .build());

        return ContentBrief.BriefOutline.builder().sections(sections).build();
    }

    private ContentBrief.OutlineSection createSection(String heading, String type, List<String> points, int targetWords) {
        return ContentBrief.OutlineSection.builder()
                .heading(heading)
                .type(type)
                .points(points)
                .targetWords(targetWords)
                .build();
    }

    private List<String> generateKeyPoints(String keyword, ContentType contentType) {
        List<String> keyPoints = new ArrayList<>();
        keyPoints.add("Define " + keyword + " clearly for beginners");
        keyPoints.add("Include practical examples and use cases");
        keyPoints.add("Address common questions and concerns");
        keyPoints.add("Provide actionable takeaways");
        keyPoints.add("Include relevant statistics or data");
        return keyPoints;
    }

    private List<String> generateQuestions(String keyword) {
        List<String> questions = new ArrayList<>();
        questions.add("What is " + keyword + "?");
        questions.add("Why is " + keyword + " important?");
        questions.add("How do I get started with " + keyword + "?");
        questions.add("What are common mistakes to avoid?");
        return questions;
    }

    private String capitalizeFirst(String str) {
        if (str == null || str.isEmpty()) return str;
        return str.substring(0, 1).toUpperCase() + str.substring(1);
    }

    @Transactional(readOnly = true)
    public List<ContentBriefResponse> getRecentBriefs(UUID organizationId, int limit) {
        List<ContentBrief> briefs = briefRepository.findRecentByOrganizationId(organizationId, limit);
        return briefs.stream().map(briefMapper::toResponse).toList();
    }

    @Transactional
    public ContentBriefResponse approveBrief(UUID briefId) {
        ContentBrief brief = briefRepository.findById(briefId)
                .orElseThrow(() -> new EntityNotFoundException("Brief not found: " + briefId));
        brief.approve();
        brief = briefRepository.save(brief);
        return briefMapper.toResponse(brief);
    }
}
