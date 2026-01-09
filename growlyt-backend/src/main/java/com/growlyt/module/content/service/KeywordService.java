package com.growlyt.module.content.service;

import com.growlyt.module.content.dto.*;
import com.growlyt.module.content.entity.*;
import com.growlyt.module.content.mapper.KeywordMapper;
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
public class KeywordService {

    private final KeywordRepository keywordRepository;
    private final KeywordClusterRepository clusterRepository;
    private final OrganizationRepository organizationRepository;
    private final KeywordMapper keywordMapper;

    @Transactional(readOnly = true)
    public Page<KeywordResponse> getKeywords(UUID organizationId, UUID clusterId, String search,
                                              SearchIntent intent, KeywordPriority priority,
                                              Pageable pageable) {
        Page<Keyword> keywords;

        if (clusterId != null) {
            keywords = keywordRepository.findByClusterId(clusterId, pageable);
        } else if (search != null && !search.isBlank()) {
            keywords = keywordRepository.searchByKeyword(organizationId, search.toLowerCase(), pageable);
        } else if (intent != null) {
            keywords = keywordRepository.findByOrganizationIdAndSearchIntent(organizationId, intent, pageable);
        } else if (priority != null) {
            keywords = keywordRepository.findByOrganizationIdAndPriority(organizationId, priority, pageable);
        } else {
            keywords = keywordRepository.findByOrganizationIdOrderBySearchVolumeDesc(organizationId, pageable);
        }

        return keywords.map(keywordMapper::toResponse);
    }

    @Transactional(readOnly = true)
    public KeywordResponse getKeyword(UUID keywordId) {
        Keyword keyword = keywordRepository.findById(keywordId)
                .orElseThrow(() -> new EntityNotFoundException("Keyword not found: " + keywordId));
        return keywordMapper.toResponse(keyword);
    }

    @Transactional(readOnly = true)
    public List<KeywordResponse> getQuickWins(UUID organizationId) {
        List<Keyword> quickWins = keywordRepository.findQuickWins(organizationId);
        return keywordMapper.toResponseList(quickWins);
    }

    @Transactional
    public KeywordResponse updateKeyword(UUID keywordId, UpdateKeywordRequest request) {
        Keyword keyword = keywordRepository.findById(keywordId)
                .orElseThrow(() -> new EntityNotFoundException("Keyword not found: " + keywordId));

        if (request.getPriority() != null) {
            keyword.setPriority(request.getPriority());
        }
        if (request.getClusterId() != null) {
            KeywordCluster cluster = clusterRepository.findById(request.getClusterId())
                    .orElseThrow(() -> new EntityNotFoundException("Cluster not found: " + request.getClusterId()));
            keyword.setCluster(cluster);
        }
        if (request.getIsPrimary() != null) {
            keyword.setIsPrimary(request.getIsPrimary());
        }

        keyword = keywordRepository.save(keyword);
        return keywordMapper.toResponse(keyword);
    }

    @Transactional
    public void deleteKeyword(UUID keywordId) {
        if (!keywordRepository.existsById(keywordId)) {
            throw new EntityNotFoundException("Keyword not found: " + keywordId);
        }
        keywordRepository.deleteById(keywordId);
    }

    @Transactional
    public void updateKeywordPosition(UUID keywordId, Integer newPosition) {
        Keyword keyword = keywordRepository.findById(keywordId)
                .orElseThrow(() -> new EntityNotFoundException("Keyword not found: " + keywordId));
        keyword.updatePosition(newPosition);
        keywordRepository.save(keyword);
    }

    @Transactional
    public KeywordResponse createKeyword(UUID organizationId, String keywordText, Integer searchVolume,
                                          Integer difficulty, SearchIntent intent) {
        Organization org = organizationRepository.findById(organizationId)
                .orElseThrow(() -> new EntityNotFoundException("Organization not found: " + organizationId));

        if (keywordRepository.existsByOrganizationIdAndKeyword(organizationId, keywordText)) {
            throw new IllegalArgumentException("Keyword already exists: " + keywordText);
        }

        Keyword keyword = Keyword.builder()
                .organization(org)
                .keyword(keywordText)
                .searchVolume(searchVolume)
                .keywordDifficulty(difficulty)
                .searchIntent(intent)
                .priority(classifyPriority(searchVolume, difficulty))
                .build();

        keyword = keywordRepository.save(keyword);
        return keywordMapper.toResponse(keyword);
    }

    private KeywordPriority classifyPriority(Integer volume, Integer difficulty) {
        if (volume == null || difficulty == null) return KeywordPriority.MONITOR;
        if (difficulty < 30 && volume > 500) return KeywordPriority.QUICK_WIN;
        if (difficulty < 50 && volume > 1000) return KeywordPriority.AUTHORITY_BUILDER;
        if (difficulty >= 70) return KeywordPriority.LONG_TERM;
        return KeywordPriority.MONITOR;
    }

    @Transactional(readOnly = true)
    public List<KeywordResponse> getUnclusteredKeywords(UUID organizationId) {
        List<Keyword> unclustered = keywordRepository.findUnclusteredKeywords(organizationId);
        return keywordMapper.toResponseList(unclustered);
    }

    @Transactional(readOnly = true)
    public List<KeywordResponse> getTrackedKeywords(UUID organizationId) {
        List<Keyword> tracked = keywordRepository.findByOrganizationIdAndIsTrackedTrueOrderBySearchVolumeDesc(organizationId);
        return keywordMapper.toResponseList(tracked);
    }

    // In-memory storage for research tasks (in production, use Redis or database)
    private final Map<UUID, KeywordResearchTask> researchTasks = new java.util.concurrent.ConcurrentHashMap<>();

    /**
     * Start keyword research task.
     * Returns a task ID that can be polled for status updates.
     */
    @Transactional
    public KeywordResearchResponse startKeywordResearch(UUID organizationId, KeywordResearchRequest request) {
        log.info("Starting keyword research for organization: {} with seeds: {}",
                organizationId, request.getSeedKeywords());

        Organization org = organizationRepository.findById(organizationId)
                .orElseThrow(() -> new EntityNotFoundException("Organization not found: " + organizationId));

        // Generate a task ID for tracking
        UUID taskId = UUID.randomUUID();

        // Create and store the task
        KeywordResearchTask task = new KeywordResearchTask(taskId, organizationId, request.getSeedKeywords());
        researchTasks.put(taskId, task);

        // Start async processing (simulated - in production use @Async or message queue)
        processKeywordResearch(org, task, request);

        return KeywordResearchResponse.builder()
                .taskId(taskId)
                .status(task.getStatus())
                .progress(task.getProgress())
                .currentStep(task.getCurrentStep())
                .estimatedTimeSeconds(5)
                .message("Keyword research started for: " + String.join(", ", request.getSeedKeywords()))
                .keywords(Collections.emptyList())
                .clusters(Collections.emptyList())
                .quickWins(Collections.emptyList())
                .contentGaps(Collections.emptyList())
                .totalKeywordsFound(0)
                .build();
    }

    /**
     * Process keyword research and create keywords.
     * In production, this would call external APIs like DataForSEO, SEMRush, etc.
     */
    private void processKeywordResearch(Organization org, KeywordResearchTask task, KeywordResearchRequest request) {
        try {
            task.setStatus("IN_PROGRESS");
            task.setCurrentStep("Generating keyword variations");
            task.setProgress(20);

            List<Keyword> createdKeywords = new ArrayList<>();
            List<KeywordResearchResponse.QuickWinResult> quickWins = new ArrayList<>();
            Random random = new Random();

            // Generate keywords from seeds
            for (String seed : request.getSeedKeywords()) {
                // Create the seed keyword itself
                Keyword seedKeyword = createKeywordIfNotExists(org, seed,
                        500 + random.nextInt(5000),
                        20 + random.nextInt(60),
                        determineIntent(seed));
                if (seedKeyword != null) {
                    createdKeywords.add(seedKeyword);
                }

                // Generate variations
                String[] prefixes = {"best", "top", "how to", "what is", "guide to"};
                String[] suffixes = {"tips", "guide", "tutorial", "examples", "for beginners", "2024"};

                // Add prefix variations
                for (String prefix : prefixes) {
                    String variation = prefix + " " + seed;
                    int volume = 100 + random.nextInt(2000);
                    int difficulty = 15 + random.nextInt(50);
                    Keyword kw = createKeywordIfNotExists(org, variation, volume, difficulty, determineIntent(variation));
                    if (kw != null) {
                        createdKeywords.add(kw);
                        if (difficulty < 30 && volume > 500) {
                            quickWins.add(KeywordResearchResponse.QuickWinResult.builder()
                                    .keyword(variation)
                                    .searchVolume(volume)
                                    .keywordDifficulty(difficulty)
                                    .reason("Low difficulty (" + difficulty + ") with good volume (" + volume + ")")
                                    .build());
                        }
                    }
                }

                // Add suffix variations
                for (String suffix : suffixes) {
                    String variation = seed + " " + suffix;
                    int volume = 100 + random.nextInt(1500);
                    int difficulty = 10 + random.nextInt(45);
                    Keyword kw = createKeywordIfNotExists(org, variation, volume, difficulty, determineIntent(variation));
                    if (kw != null) {
                        createdKeywords.add(kw);
                        if (difficulty < 30 && volume > 500) {
                            quickWins.add(KeywordResearchResponse.QuickWinResult.builder()
                                    .keyword(variation)
                                    .searchVolume(volume)
                                    .keywordDifficulty(difficulty)
                                    .reason("Low difficulty (" + difficulty + ") with good volume (" + volume + ")")
                                    .build());
                        }
                    }
                }

                // Add question variations if requested
                if (request.getIncludeQuestions() != null && request.getIncludeQuestions()) {
                    String[] questions = {"how to " + seed, "what is " + seed, "why " + seed, "when to use " + seed};
                    for (String question : questions) {
                        int volume = 50 + random.nextInt(1000);
                        int difficulty = 10 + random.nextInt(35);
                        Keyword kw = createKeywordIfNotExists(org, question, volume, difficulty, SearchIntent.INFORMATIONAL);
                        if (kw != null) {
                            createdKeywords.add(kw);
                        }
                    }
                }
            }

            task.setProgress(80);
            task.setCurrentStep("Finalizing results");

            // Store results in task
            task.setCreatedKeywords(createdKeywords);
            task.setQuickWins(quickWins);
            task.setStatus("COMPLETED");
            task.setProgress(100);
            task.setCurrentStep("Complete");
            task.setTotalKeywordsFound(createdKeywords.size());

            log.info("Keyword research completed. Created {} keywords", createdKeywords.size());

        } catch (Exception e) {
            log.error("Keyword research failed", e);
            task.setStatus("FAILED");
            task.setCurrentStep("Failed: " + e.getMessage());
        }
    }

    private Keyword createKeywordIfNotExists(Organization org, String keywordText, int volume, int difficulty, SearchIntent intent) {
        String normalizedKeyword = keywordText.toLowerCase().trim();
        if (keywordRepository.existsByOrganizationIdAndKeyword(org.getId(), normalizedKeyword)) {
            return null; // Already exists
        }

        Keyword keyword = Keyword.builder()
                .organization(org)
                .keyword(normalizedKeyword)
                .searchVolume(volume)
                .keywordDifficulty(difficulty)
                .searchIntent(intent)
                .priority(classifyPriority(volume, difficulty))
                .isTracked(false)
                .build();

        return keywordRepository.save(keyword);
    }

    private SearchIntent determineIntent(String keyword) {
        String lower = keyword.toLowerCase();
        if (lower.contains("buy") || lower.contains("price") || lower.contains("cost") || lower.contains("cheap")) {
            return SearchIntent.TRANSACTIONAL;
        }
        if (lower.contains("how") || lower.contains("what") || lower.contains("why") || lower.contains("guide") || lower.contains("tutorial")) {
            return SearchIntent.INFORMATIONAL;
        }
        if (lower.contains("best") || lower.contains("top") || lower.contains("review") || lower.contains("vs")) {
            return SearchIntent.COMMERCIAL;
        }
        return SearchIntent.INFORMATIONAL;
    }

    /**
     * Get keyword research task status.
     */
    @Transactional(readOnly = true)
    public KeywordResearchResponse getKeywordResearchStatus(UUID organizationId, UUID taskId) {
        log.info("Getting keyword research status for task: {}", taskId);

        KeywordResearchTask task = researchTasks.get(taskId);
        if (task == null) {
            throw new EntityNotFoundException("Research task not found: " + taskId);
        }

        List<KeywordResponse> keywordResponses = task.getCreatedKeywords() != null
                ? keywordMapper.toResponseList(task.getCreatedKeywords())
                : Collections.emptyList();

        return KeywordResearchResponse.builder()
                .taskId(taskId)
                .status(task.getStatus())
                .progress(task.getProgress())
                .currentStep(task.getCurrentStep())
                .estimatedTimeSeconds(task.getStatus().equals("COMPLETED") ? 0 : 5)
                .message(task.getStatus().equals("COMPLETED")
                        ? "Keyword research completed successfully"
                        : "Processing keyword research...")
                .keywords(keywordResponses)
                .clusters(List.of(
                        KeywordResearchResponse.ClusterResult.builder()
                                .name("Discovered Keywords")
                                .keywords(keywordResponses.stream()
                                        .map(KeywordResponse::getKeyword)
                                        .limit(10)
                                        .toList())
                                .totalVolume(keywordResponses.stream()
                                        .mapToInt(k -> k.getSearchVolume() != null ? k.getSearchVolume() : 0)
                                        .sum())
                                .avgDifficulty((int) keywordResponses.stream()
                                        .mapToInt(k -> k.getKeywordDifficulty() != null ? k.getKeywordDifficulty() : 0)
                                        .average()
                                        .orElse(0))
                                .build()
                ))
                .quickWins(task.getQuickWins() != null ? task.getQuickWins() : Collections.emptyList())
                .contentGaps(Collections.emptyList())
                .totalKeywordsFound(task.getTotalKeywordsFound())
                .processingTimeMs(5000)
                .build();
    }

    /**
     * Perform keyword research for a specific domain (for external sites).
     */
    @Transactional
    public KeywordResearchResponse researchKeywords(UUID organizationId, String seedKeyword, String locale, int limit) {
        log.info("Performing keyword research for org {} with seed: {} (locale: {}, limit: {})",
                organizationId, seedKeyword, locale, limit);

        KeywordResearchRequest request = new KeywordResearchRequest();
        request.setSeedKeywords(List.of(seedKeyword));
        // Parse locale to language (e.g., "en-US" -> "en")
        String language = locale != null && locale.contains("-") ? locale.split("-")[0] : locale;
        request.setLanguage(language);
        request.setMaxKeywords(limit);

        return startKeywordResearch(organizationId, request);
    }

    /**
     * Get keyword clusters for an organization.
     */
    @Transactional(readOnly = true)
    public List<KeywordClusterResponse> getClusters(UUID organizationId) {
        log.info("Getting keyword clusters for organization: {}", organizationId);

        List<KeywordCluster> clusters = clusterRepository.findByOrganizationIdOrderByTotalSearchVolumeDesc(organizationId);

        return clusters.stream()
                .map(c -> {
                    // Build keyword summaries
                    List<KeywordClusterResponse.KeywordSummary> keywordSummaries = c.getKeywords() != null ?
                            c.getKeywords().stream()
                                    .map(k -> KeywordClusterResponse.KeywordSummary.builder()
                                            .id(k.getId())
                                            .keyword(k.getKeyword())
                                            .searchVolume(k.getSearchVolume())
                                            .keywordDifficulty(k.getKeywordDifficulty())
                                            .hasContent(false)
                                            .build())
                                    .toList() :
                            Collections.emptyList();

                    // Build metrics
                    KeywordClusterResponse.ClusterMetrics metrics = KeywordClusterResponse.ClusterMetrics.builder()
                            .totalSearchVolume(c.getTotalSearchVolume())
                            .averageDifficulty(c.getAverageDifficulty())
                            .keywordCount(keywordSummaries.size())
                            .contentCoverage(0)
                            .articlesPublished(0)
                            .articlesInProgress(0)
                            .build();

                    return KeywordClusterResponse.builder()
                            .id(c.getId())
                            .name(c.getName())
                            .pillarKeyword(c.getPillarKeyword() != null ?
                                    KeywordClusterResponse.KeywordSummary.builder()
                                            .id(c.getPillarKeyword().getId())
                                            .keyword(c.getPillarKeyword().getKeyword())
                                            .searchVolume(c.getPillarKeyword().getSearchVolume())
                                            .keywordDifficulty(c.getPillarKeyword().getKeywordDifficulty())
                                            .build() : null)
                            .keywords(keywordSummaries)
                            .metrics(metrics)
                            .createdAt(c.getCreatedAt())
                            .updatedAt(c.getUpdatedAt())
                            .build();
                })
                .toList();
    }

    /**
     * Internal class to track research task state.
     */
    @lombok.Data
    @lombok.AllArgsConstructor
    private static class KeywordResearchTask {
        private UUID taskId;
        private UUID organizationId;
        private List<String> seedKeywords;
        private String status = "PENDING";
        private int progress = 0;
        private String currentStep = "Initializing";
        private List<Keyword> createdKeywords;
        private List<KeywordResearchResponse.QuickWinResult> quickWins;
        private int totalKeywordsFound = 0;

        public KeywordResearchTask(UUID taskId, UUID organizationId, List<String> seedKeywords) {
            this.taskId = taskId;
            this.organizationId = organizationId;
            this.seedKeywords = seedKeywords;
        }
    }
}
