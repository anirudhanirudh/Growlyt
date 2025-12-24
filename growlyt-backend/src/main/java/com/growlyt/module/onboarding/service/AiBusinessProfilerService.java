package com.growlyt.module.onboarding.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.growlyt.common.ai.AiService;
import com.growlyt.common.exception.ServiceUnavailableException;
import com.growlyt.module.onboarding.dto.GenerateProfileRequest;
import com.growlyt.module.onboarding.entity.*;
import com.growlyt.module.onboarding.repository.*;
import com.growlyt.module.organization.entity.Organization;
import com.growlyt.module.organization.repository.OrganizationRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.*;

/**
 * AI-powered business profile generation service.
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class AiBusinessProfilerService {

    private final AiService aiService;
    private final WebsiteAnalyzerService websiteAnalyzer;
    private final BusinessProfileRepository profileRepository;
    private final TargetPersonaRepository personaRepository;
    private final AiGenerationTaskRepository taskRepository;
    private final IndustryRepository industryRepository;
    private final OrganizationRepository organizationRepository;
    private final ObjectMapper objectMapper;

    private static final String PROFILE_GENERATION_SYSTEM_PROMPT = """
            You are a marketing expert AI that analyzes businesses and creates comprehensive business profiles.
            You extract and synthesize information to create a structured marketing profile.

            Always respond with valid JSON matching the exact structure requested.
            Be thorough but concise. Focus on marketing-relevant information.
            If information is not available, use reasonable defaults or null values.

            Consider:
            - Target audience and their pain points
            - Unique value proposition and differentiators
            - Brand voice and messaging style
            - Marketing opportunities and challenges
            """;

    private static final String PERSONA_GENERATION_SYSTEM_PROMPT = """
            You are a marketing expert AI that creates detailed customer personas.
            Based on the business information provided, create realistic target customer personas.

            Each persona should include:
            - Name and role/title
            - Demographics (age range, location, income)
            - Professional context (industry, company size, role in decisions)
            - Goals and pain points
            - Motivations and objections
            - Information sources and preferred content types
            - Search terms they would use

            Always respond with valid JSON matching the exact structure requested.
            Create distinct personas that represent different segments of the target audience.
            """;

    /**
     * Process a pending AI generation task.
     */
    @Async
    @Transactional
    public void processTask(UUID taskId) {
        AiGenerationTask task = taskRepository.findById(taskId).orElse(null);
        if (task == null || !task.isPending()) {
            log.warn("Task {} not found or not pending", taskId);
            return;
        }

        try {
            task.startProcessing();
            taskRepository.save(task);

            // Get task input
            String inputType = task.getInputValue("inputType", String.class);
            String input = task.getInputValue("input", String.class);
            boolean generatePersonas = Boolean.TRUE.equals(task.getInputValue("generatePersonas", Boolean.class));
            int personaCount = task.getInputValue("personaCount", Number.class) != null ?
                    task.getInputValue("personaCount", Number.class).intValue() : 5;

            // Analyze the input
            task.updateProgress(10);
            taskRepository.save(task);

            String analysisContent;
            String sourceUrl = null;

            if ("URL".equals(inputType)) {
                WebsiteAnalyzerService.WebsiteAnalysis analysis = websiteAnalyzer.analyzeWebsite(input);
                if (!analysis.isSuccess()) {
                    task.fail("Failed to analyze website: " + analysis.getError());
                    taskRepository.save(task);
                    return;
                }
                analysisContent = analysis.getSummaryText();
                sourceUrl = input;
                task.updateProgress(30);
            } else if ("DOCUMENT".equals(inputType)) {
                // For document analysis, the input contains the document content
                analysisContent = input;
                task.updateProgress(30);
            } else {
                // DESCRIPTION - use the description directly
                analysisContent = input;
                task.updateProgress(30);
            }

            taskRepository.save(task);

            // Generate profile with AI
            if (!aiService.isAvailable()) {
                log.warn("AI service not available, using mock profile");
                generateMockProfile(task, input, sourceUrl, generatePersonas, personaCount);
                return;
            }

            // Generate business profile
            task.updateProgress(40);
            taskRepository.save(task);

            Map<String, Object> profileData = generateProfileWithAi(analysisContent);
            if (profileData.isEmpty()) {
                task.fail("AI failed to generate profile");
                taskRepository.save(task);
                return;
            }

            task.updateProgress(60);
            taskRepository.save(task);

            // Create the business profile
            Organization organization = organizationRepository.findById(task.getOrganizationId()).orElse(null);
            if (organization == null) {
                task.fail("Organization not found");
                taskRepository.save(task);
                return;
            }

            BusinessProfile profile = createProfileFromAiResponse(profileData, organization, sourceUrl);
            profile = profileRepository.save(profile);

            task.updateProgress(70);
            taskRepository.save(task);

            // Generate personas if requested
            if (generatePersonas) {
                List<TargetPersona> personas = generatePersonasWithAi(profile, profileData, personaCount);
                for (TargetPersona persona : personas) {
                    persona.setBusinessProfile(profile);
                    personaRepository.save(persona);
                }
                task.updateProgress(90);
                taskRepository.save(task);
            }

            // Complete the task
            Map<String, Object> result = new HashMap<>();
            result.put("profileId", profile.getId().toString());
            result.put("businessName", profile.getBusinessName());
            result.put("personasGenerated", generatePersonas ? personaCount : 0);

            task.complete(result, "PROFILE");
            taskRepository.save(task);

            log.info("Successfully generated profile {} for organization {}", profile.getId(), task.getOrganizationId());

        } catch (Exception e) {
            log.error("Failed to process generation task {}", taskId, e);
            task.fail(e.getMessage());
            taskRepository.save(task);
        }
    }

    private Map<String, Object> generateProfileWithAi(String analysisContent) {
        String userPrompt = String.format("""
                Analyze the following business information and create a comprehensive business profile.

                Business Information:
                %s

                Respond with a JSON object containing:
                {
                    "businessName": "string",
                    "businessDescription": "string (2-3 sentences)",
                    "tagline": "string (optional)",
                    "industrySlug": "string (e.g., 'professional-services', 'healthcare', 'saas-technology')",
                    "niche": "string (specific niche within industry)",
                    "businessModel": "B2B|B2C|B2B2C|D2C|MARKETPLACE|HYBRID",
                    "companyStage": "IDEA|STARTUP|GROWTH|ESTABLISHED|ENTERPRISE",
                    "valueProposition": "string (2-3 sentences)",
                    "uniqueSellingPoints": ["string", ...],
                    "keyDifferentiators": ["string", ...],
                    "productsServices": [{"name": "string", "description": "string", "priceRange": "string|null"}],
                    "brandVoice": {
                        "tone": "string (e.g., professional, friendly, authoritative)",
                        "personality": "string (e.g., innovative, trustworthy, dynamic)",
                        "adjectives": ["string", ...]
                    },
                    "targetAudience": {
                        "primary": "string",
                        "secondary": "string|null",
                        "characteristics": ["string", ...]
                    },
                    "confidenceScore": 0.0-1.0,
                    "warnings": ["string", ...]
                }
                """, analysisContent);

        return aiService.completeAsMap(PROFILE_GENERATION_SYSTEM_PROMPT, userPrompt);
    }

    @SuppressWarnings("unchecked")
    private BusinessProfile createProfileFromAiResponse(Map<String, Object> data, Organization organization, String sourceUrl) {
        BusinessProfile profile = new BusinessProfile();
        profile.setOrganization(organization);
        profile.setStatus(ProfileStatus.DRAFT);
        profile.setSourceType(sourceUrl != null ? ProfileSourceType.URL_ANALYSIS : ProfileSourceType.AI_GENERATED);
        profile.setSourceUrl(sourceUrl);
        profile.setAiGeneratedAt(Instant.now());

        // Basic info
        profile.setBusinessName((String) data.getOrDefault("businessName", organization.getName()));
        profile.setBusinessDescription((String) data.get("businessDescription"));
        profile.setTagline((String) data.get("tagline"));

        // Industry
        String industrySlug = (String) data.get("industrySlug");
        if (industrySlug != null) {
            industryRepository.findBySlug(industrySlug).ifPresent(profile::setIndustry);
        }

        profile.setNiche((String) data.get("niche"));

        // Business model
        String businessModelStr = (String) data.get("businessModel");
        if (businessModelStr != null) {
            try {
                profile.setBusinessModel(BusinessModel.valueOf(businessModelStr));
            } catch (IllegalArgumentException ignored) {}
        }

        // Company stage
        String stageStr = (String) data.get("companyStage");
        if (stageStr != null) {
            try {
                profile.setCompanyStage(CompanyStage.valueOf(stageStr));
            } catch (IllegalArgumentException ignored) {}
        }

        // Value proposition
        profile.setValueProposition((String) data.get("valueProposition"));

        // USPs and differentiators
        if (data.get("uniqueSellingPoints") instanceof List) {
            profile.setUniqueSellingPoints((List<String>) data.get("uniqueSellingPoints"));
        }
        if (data.get("keyDifferentiators") instanceof List) {
            profile.setKeyDifferentiators((List<String>) data.get("keyDifferentiators"));
        }

        // Products/Services
        if (data.get("productsServices") instanceof List) {
            List<Map<String, Object>> products = new ArrayList<>();
            for (Object ps : (List<?>) data.get("productsServices")) {
                if (ps instanceof Map) {
                    products.add((Map<String, Object>) ps);
                }
            }
            profile.setProductsServices(products);
        }

        // Brand voice
        if (data.get("brandVoice") instanceof Map) {
            profile.setBrandVoice((Map<String, Object>) data.get("brandVoice"));
        }

        // Confidence score
        if (data.get("confidenceScore") instanceof Number) {
            profile.setAiConfidenceScore(BigDecimal.valueOf(((Number) data.get("confidenceScore")).doubleValue()));
        }

        // Warnings
        if (data.get("warnings") instanceof List) {
            profile.setAiWarnings((List<String>) data.get("warnings"));
        }

        return profile;
    }

    @SuppressWarnings("unchecked")
    private List<TargetPersona> generatePersonasWithAi(BusinessProfile profile, Map<String, Object> profileData, int count) {
        String userPrompt = String.format("""
                Based on this business profile, create %d detailed target customer personas:

                Business: %s
                Description: %s
                Industry/Niche: %s / %s
                Business Model: %s
                Value Proposition: %s
                Target Audience: %s

                Respond with a JSON array containing %d persona objects:
                [
                    {
                        "name": "string (e.g., 'Marketing Manager Maria')",
                        "roleTitle": "string",
                        "ageRange": "string (e.g., '35-44')",
                        "gender": "string|null",
                        "incomeRange": "string|null",
                        "educationLevel": "string|null",
                        "locationType": "string (e.g., 'Urban', 'Suburban')",
                        "companySize": "string|null (for B2B)",
                        "industry": "string|null",
                        "decisionMakingRole": "string (e.g., 'Decision Maker', 'Influencer')",
                        "goals": ["string", ...],
                        "painPoints": ["string", ...],
                        "motivations": ["string", ...],
                        "objections": ["string", ...],
                        "informationSources": ["string", ...],
                        "preferredContentTypes": ["string", ...],
                        "buyingJourneyStage": "string",
                        "purchaseTriggers": ["string", ...],
                        "searchTerms": ["string", ...],
                        "topicsOfInterest": ["string", ...],
                        "priority": 1-%d
                    }
                ]
                """,
                count,
                profile.getBusinessName(),
                profile.getBusinessDescription(),
                profile.getIndustry() != null ? profile.getIndustry().getName() : "Unknown",
                profile.getNiche(),
                profile.getBusinessModel(),
                profile.getValueProposition(),
                profileData.get("targetAudience"),
                count,
                count);

        String response = aiService.complete(PERSONA_GENERATION_SYSTEM_PROMPT, userPrompt);
        if (response.isBlank()) {
            return createDefaultPersonas(profile, count);
        }

        try {
            // Clean response
            response = response.trim();
            if (response.startsWith("```json")) {
                response = response.substring(7);
            } else if (response.startsWith("```")) {
                response = response.substring(3);
            }
            if (response.endsWith("```")) {
                response = response.substring(0, response.length() - 3);
            }

            List<Map<String, Object>> personaDataList = objectMapper.readValue(response, List.class);
            List<TargetPersona> personas = new ArrayList<>();

            for (int i = 0; i < personaDataList.size(); i++) {
                Map<String, Object> personaData = personaDataList.get(i);
                TargetPersona persona = createPersonaFromAiResponse(personaData, i + 1);
                personas.add(persona);
            }

            return personas;

        } catch (Exception e) {
            log.error("Failed to parse persona response", e);
            return createDefaultPersonas(profile, count);
        }
    }

    @SuppressWarnings("unchecked")
    private TargetPersona createPersonaFromAiResponse(Map<String, Object> data, int priority) {
        TargetPersona persona = new TargetPersona();
        persona.setAiGenerated(true);
        persona.setAiConfidenceScore(BigDecimal.valueOf(0.8));
        persona.setPriority(priority);
        persona.setIsActive(true);

        persona.setName((String) data.getOrDefault("name", "Persona " + priority));
        persona.setRoleTitle((String) data.get("roleTitle"));
        persona.setAgeRange((String) data.get("ageRange"));
        persona.setGender((String) data.get("gender"));
        persona.setIncomeRange((String) data.get("incomeRange"));
        persona.setEducationLevel((String) data.get("educationLevel"));
        persona.setLocationType((String) data.get("locationType"));
        persona.setCompanySize((String) data.get("companySize"));
        persona.setIndustry((String) data.get("industry"));
        persona.setDecisionMakingRole((String) data.get("decisionMakingRole"));
        persona.setBuyingJourneyStage((String) data.get("buyingJourneyStage"));

        if (data.get("goals") instanceof List) {
            persona.setGoals((List<String>) data.get("goals"));
        }
        if (data.get("painPoints") instanceof List) {
            persona.setPainPoints((List<String>) data.get("painPoints"));
        }
        if (data.get("motivations") instanceof List) {
            persona.setMotivations((List<String>) data.get("motivations"));
        }
        if (data.get("objections") instanceof List) {
            persona.setObjections((List<String>) data.get("objections"));
        }
        if (data.get("informationSources") instanceof List) {
            persona.setInformationSources((List<String>) data.get("informationSources"));
        }
        if (data.get("preferredContentTypes") instanceof List) {
            persona.setPreferredContentTypes((List<String>) data.get("preferredContentTypes"));
        }
        if (data.get("purchaseTriggers") instanceof List) {
            persona.setPurchaseTriggers((List<String>) data.get("purchaseTriggers"));
        }
        if (data.get("searchTerms") instanceof List) {
            persona.setSearchTerms((List<String>) data.get("searchTerms"));
        }
        if (data.get("topicsOfInterest") instanceof List) {
            persona.setTopicsOfInterest((List<String>) data.get("topicsOfInterest"));
        }

        return persona;
    }

    private List<TargetPersona> createDefaultPersonas(BusinessProfile profile, int count) {
        List<TargetPersona> personas = new ArrayList<>();
        String[] defaultNames = {"Primary Decision Maker", "Secondary Influencer", "End User", "Budget Holder", "Technical Evaluator"};

        for (int i = 0; i < Math.min(count, defaultNames.length); i++) {
            TargetPersona persona = new TargetPersona();
            persona.setName(defaultNames[i]);
            persona.setAiGenerated(false);
            persona.setPriority(i + 1);
            persona.setIsActive(true);
            persona.setGoals(List.of("Improve efficiency", "Reduce costs", "Grow business"));
            persona.setPainPoints(List.of("Limited resources", "Time constraints", "Competition"));
            personas.add(persona);
        }

        return personas;
    }

    private void generateMockProfile(AiGenerationTask task, String input, String sourceUrl,
                                     boolean generatePersonas, int personaCount) {
        try {
            Organization organization = organizationRepository.findById(task.getOrganizationId()).orElse(null);
            if (organization == null) {
                task.fail("Organization not found");
                taskRepository.save(task);
                return;
            }

            BusinessProfile profile = new BusinessProfile();
            profile.setOrganization(organization);
            profile.setBusinessName(organization.getName());
            profile.setBusinessDescription("A business providing quality products and services to its customers.");
            profile.setTagline("Excellence in Everything We Do");
            profile.setValueProposition("We help our customers achieve their goals through innovative solutions and dedicated support.");
            profile.setUniqueSellingPoints(List.of("Quality service", "Experienced team", "Customer-focused approach"));
            profile.setKeyDifferentiators(List.of("Industry expertise", "Personalized solutions", "Fast response time"));
            profile.setStatus(ProfileStatus.DRAFT);
            profile.setSourceType(sourceUrl != null ? ProfileSourceType.URL_ANALYSIS : ProfileSourceType.MANUAL);
            profile.setSourceUrl(sourceUrl);
            profile.setAiConfidenceScore(BigDecimal.valueOf(0.5));
            profile.setAiWarnings(List.of("AI service unavailable - using placeholder data"));

            profile = profileRepository.save(profile);

            if (generatePersonas) {
                List<TargetPersona> personas = createDefaultPersonas(profile, personaCount);
                for (TargetPersona persona : personas) {
                    persona.setBusinessProfile(profile);
                    personaRepository.save(persona);
                }
            }

            Map<String, Object> result = new HashMap<>();
            result.put("profileId", profile.getId().toString());
            result.put("businessName", profile.getBusinessName());
            result.put("personasGenerated", generatePersonas ? personaCount : 0);
            result.put("warning", "AI service unavailable - placeholder data generated");

            task.complete(result, "PROFILE");
            taskRepository.save(task);

        } catch (Exception e) {
            log.error("Failed to generate mock profile", e);
            task.fail(e.getMessage());
            taskRepository.save(task);
        }
    }

    /**
     * Start processing a generation task.
     */
    public void startTask(UUID taskId) {
        processTask(taskId);
    }
}
