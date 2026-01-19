package com.growlyt.module.competitor.entity;

/**
 * Status of a competitor crawl job.
 * Maps to PostgreSQL enum type 'crawl_job_status'.
 */
public enum CrawlJobStatus {
    PENDING,
    DISCOVERING,
    CRAWLING,
    ANALYZING,
    COMPLETED,
    FAILED,
    CANCELLED
}
