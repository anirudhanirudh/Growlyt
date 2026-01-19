package com.growlyt.module.competitor.entity;

import io.hypersistence.utils.hibernate.type.json.JsonType;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.annotations.Type;
import org.hibernate.type.SqlTypes;

import java.time.Instant;
import java.util.*;

/**
 * Entity representing a competitor website crawl job.
 * Tracks progress of URL discovery and content extraction.
 */
@Entity
@Table(name = "competitor_crawl_jobs")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CompetitorCrawlJob {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "competitor_id", nullable = false)
    private Competitor competitor;

    @Enumerated(EnumType.STRING)
    @JdbcTypeCode(SqlTypes.NAMED_ENUM)
    @Column(name = "status", columnDefinition = "crawl_job_status")
    @Builder.Default
    private CrawlJobStatus status = CrawlJobStatus.PENDING;

    @Column(name = "urls_discovered")
    @Builder.Default
    private Integer urlsDiscovered = 0;

    @Column(name = "urls_crawled")
    @Builder.Default
    private Integer urlsCrawled = 0;

    @Column(name = "urls_failed")
    @Builder.Default
    private Integer urlsFailed = 0;

    @Column(name = "content_items_created")
    @Builder.Default
    private Integer contentItemsCreated = 0;

    @Type(JsonType.class)
    @Column(name = "robots_info", columnDefinition = "jsonb")
    @Builder.Default
    private Map<String, Object> robotsInfo = new HashMap<>();

    @Type(JsonType.class)
    @Column(name = "options", columnDefinition = "jsonb")
    @Builder.Default
    private Map<String, Object> options = new HashMap<>();

    @Type(JsonType.class)
    @Column(name = "errors", columnDefinition = "jsonb")
    @Builder.Default
    private List<Map<String, Object>> errors = new ArrayList<>();

    @Column(name = "started_at")
    private Instant startedAt;

    @Column(name = "completed_at")
    private Instant completedAt;

    @Column(name = "created_at", updatable = false)
    @Builder.Default
    private Instant createdAt = Instant.now();

    /**
     * Start the crawl job.
     */
    public void start() {
        this.status = CrawlJobStatus.DISCOVERING;
        this.startedAt = Instant.now();
    }

    /**
     * Transition to crawling phase.
     */
    public void startCrawling() {
        this.status = CrawlJobStatus.CRAWLING;
    }

    /**
     * Transition to analyzing phase.
     */
    public void startAnalyzing() {
        this.status = CrawlJobStatus.ANALYZING;
    }

    /**
     * Mark as completed.
     */
    public void complete() {
        this.status = CrawlJobStatus.COMPLETED;
        this.completedAt = Instant.now();
    }

    /**
     * Mark as failed.
     */
    public void fail(String reason) {
        this.status = CrawlJobStatus.FAILED;
        this.completedAt = Instant.now();
        addError(null, reason);
    }

    /**
     * Cancel the job.
     */
    public void cancel() {
        this.status = CrawlJobStatus.CANCELLED;
        this.completedAt = Instant.now();
    }

    /**
     * Add an error to the error list.
     */
    public void addError(String url, String error) {
        Map<String, Object> errorEntry = new HashMap<>();
        errorEntry.put("url", url);
        errorEntry.put("error", error);
        errorEntry.put("timestamp", Instant.now().toString());
        this.errors.add(errorEntry);
    }

    /**
     * Increment URLs discovered count.
     */
    public void incrementUrlsDiscovered(int count) {
        this.urlsDiscovered += count;
    }

    /**
     * Increment URLs crawled count.
     */
    public void incrementUrlsCrawled() {
        this.urlsCrawled++;
    }

    /**
     * Increment URLs failed count.
     */
    public void incrementUrlsFailed() {
        this.urlsFailed++;
    }

    /**
     * Increment content items created count.
     */
    public void incrementContentItemsCreated() {
        this.contentItemsCreated++;
    }

    /**
     * Check if job is in progress.
     */
    public boolean isInProgress() {
        return status == CrawlJobStatus.PENDING ||
               status == CrawlJobStatus.DISCOVERING ||
               status == CrawlJobStatus.CRAWLING ||
               status == CrawlJobStatus.ANALYZING;
    }

    /**
     * Check if job is terminal.
     */
    public boolean isTerminal() {
        return status == CrawlJobStatus.COMPLETED ||
               status == CrawlJobStatus.FAILED ||
               status == CrawlJobStatus.CANCELLED;
    }

    /**
     * Get progress percentage.
     */
    public int getProgressPercentage() {
        if (urlsDiscovered == 0) return 0;
        return (int) ((urlsCrawled + urlsFailed) * 100.0 / urlsDiscovered);
    }

    /**
     * Get crawl delay from robots info.
     */
    public int getCrawlDelayMs() {
        Object delay = robotsInfo.get("crawlDelay");
        if (delay instanceof Number) {
            return ((Number) delay).intValue() * 1000;
        }
        Object defaultDelay = options.get("delayMs");
        if (defaultDelay instanceof Number) {
            return ((Number) defaultDelay).intValue();
        }
        return 1000; // Default 1 second
    }

    /**
     * Get max pages limit.
     */
    public int getMaxPages() {
        Object maxPages = options.get("maxPages");
        if (maxPages instanceof Number) {
            return ((Number) maxPages).intValue();
        }
        return 500; // Default
    }

    /**
     * Get sitemaps from robots info.
     */
    @SuppressWarnings("unchecked")
    public List<String> getSitemaps() {
        Object sitemaps = robotsInfo.get("sitemaps");
        if (sitemaps instanceof List) {
            return (List<String>) sitemaps;
        }
        return new ArrayList<>();
    }
}
