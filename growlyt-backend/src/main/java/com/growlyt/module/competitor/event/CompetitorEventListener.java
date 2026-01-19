package com.growlyt.module.competitor.event;

import com.growlyt.module.competitor.service.MarketPositionService;
import com.growlyt.module.competitor.service.crawler.CompetitorCrawlOrchestratorService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

import java.util.HashMap;
import java.util.Map;

/**
 * Event listener for competitor-related events.
 * Handles post-transaction operations like crawl triggering.
 */
@Slf4j
@Component
public class CompetitorEventListener {

    private final CompetitorCrawlOrchestratorService crawlOrchestratorService;
    private final MarketPositionService marketPositionService;

    // Use constructor injection with @Lazy to avoid circular dependencies
    public CompetitorEventListener(
            @Lazy CompetitorCrawlOrchestratorService crawlOrchestratorService,
            @Lazy MarketPositionService marketPositionService) {
        this.crawlOrchestratorService = crawlOrchestratorService;
        this.marketPositionService = marketPositionService;
    }

    /**
     * Handle competitor created event - triggered AFTER transaction commits.
     * This ensures the competitor exists in the database before we try to crawl it.
     */
    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void handleCompetitorCreated(CompetitorCreatedEvent event) {
        log.info("Handling CompetitorCreatedEvent for competitor: {} ({})",
                event.getDomain(), event.getCompetitorId());

        // Create initial comparison snapshot (with default values)
        try {
            marketPositionService.calculateSingleCompetitorComparison(event.getCompetitorId());
            log.info("Created initial comparison snapshot for competitor: {}", event.getDomain());
        } catch (Exception e) {
            log.error("Failed to create initial comparison for competitor {}: {}",
                    event.getDomain(), e.getMessage());
        }

        // Start the crawl
        try {
            Map<String, Object> options = new HashMap<>();
            options.put("maxPages", 100); // Start with fewer pages for initial crawl
            options.put("runAnalysis", true);

            crawlOrchestratorService.startCrawl(event.getCompetitorId(), options);
            log.info("Started initial crawl for competitor: {}", event.getDomain());
        } catch (Exception e) {
            log.error("Failed to start initial crawl for competitor {}: {}",
                    event.getDomain(), e.getMessage());
            // Don't fail - the competitor was created successfully
        }
    }
}
