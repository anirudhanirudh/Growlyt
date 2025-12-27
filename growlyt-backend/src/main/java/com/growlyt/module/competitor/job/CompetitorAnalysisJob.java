package com.growlyt.module.competitor.job;

import com.growlyt.module.competitor.entity.Competitor;
import com.growlyt.module.competitor.service.CompetitorAnalysisService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * Scheduled jobs for competitor analysis.
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class CompetitorAnalysisJob {

    private final CompetitorAnalysisService analysisService;

    /**
     * Daily competitor analysis job.
     * Runs at 2:00 AM every day.
     */
    @Scheduled(cron = "0 0 2 * * *")
    public void runDailyAnalysis() {
        log.info("Starting daily competitor analysis job");

        List<Competitor> competitorsDue = analysisService.getCompetitorsDueForAnalysis();
        log.info("Found {} competitors due for analysis", competitorsDue.size());

        // Group by organization
        var byOrganization = competitorsDue.stream()
                .collect(Collectors.groupingBy(c -> c.getOrganization().getId()));

        for (UUID orgId : byOrganization.keySet()) {
            try {
                analysisService.analyzeAllCompetitors(orgId);
                log.info("Completed analysis for organization: {}", orgId);
            } catch (Exception e) {
                log.error("Error analyzing competitors for organization {}: {}", orgId, e.getMessage(), e);
            }
        }

        log.info("Daily competitor analysis job completed");
    }

    /**
     * Hourly check for new competitor alerts.
     * Runs every hour at minute 30.
     */
    @Scheduled(cron = "0 30 * * * *")
    public void runHourlyAlertCheck() {
        log.debug("Running hourly competitor alert check");
        // Alert checks are integrated into the analysis process
        // This job can be used for additional real-time monitoring if needed
    }
}
