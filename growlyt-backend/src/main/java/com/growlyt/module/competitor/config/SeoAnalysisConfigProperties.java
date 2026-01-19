package com.growlyt.module.competitor.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

/**
 * Configuration properties for SEO analysis features.
 */
@Data
@Component
@ConfigurationProperties(prefix = "growlyt.seo-analysis")
public class SeoAnalysisConfigProperties {

    private ClusteringConfig clustering = new ClusteringConfig();
    private GapsConfig gaps = new GapsConfig();
    private RoadmapConfig roadmap = new RoadmapConfig();

    @Data
    public static class ClusteringConfig {
        /**
         * Minimum number of clusters to create.
         */
        private int minClusters = 3;

        /**
         * Maximum number of clusters to create.
         */
        private int maxClusters = 15;

        /**
         * Minimum content items required before clustering.
         */
        private int minContentForClustering = 10;
    }

    @Data
    public static class GapsConfig {
        /**
         * Minimum priority score to include in roadmap.
         */
        private int minPriorityScore = 30;

        /**
         * Maximum effort score for quick wins.
         */
        private int quickWinMaxEffort = 40;

        /**
         * Minimum priority score for quick wins.
         */
        private int quickWinMinPriority = 70;
    }

    @Data
    public static class RoadmapConfig {
        /**
         * Maximum quick wins to include.
         */
        private int maxQuickWins = 10;

        /**
         * Maximum mid-term items to include.
         */
        private int maxMidTerm = 15;

        /**
         * Maximum long-term items to include.
         */
        private int maxLongTerm = 10;
    }
}
