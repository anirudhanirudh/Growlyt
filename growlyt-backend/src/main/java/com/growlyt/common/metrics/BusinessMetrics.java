package com.growlyt.common.metrics;

import io.micrometer.core.instrument.Counter;
import io.micrometer.core.instrument.Gauge;
import io.micrometer.core.instrument.MeterRegistry;
import io.micrometer.core.instrument.Timer;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;
import java.util.function.Supplier;

/**
 * Custom business metrics for Growlyt platform.
 * Provides methods to track key business KPIs via Micrometer.
 */
@Slf4j
@Component
public class BusinessMetrics {

    private final MeterRegistry meterRegistry;

    // Atomic counters for gauge metrics
    private final AtomicLong activeUsers = new AtomicLong(0);
    private final AtomicLong activeSites = new AtomicLong(0);
    private final AtomicLong totalContent = new AtomicLong(0);
    private final AtomicLong totalLeads = new AtomicLong(0);

    // Counters cache
    private final Map<String, Counter> counters = new ConcurrentHashMap<>();
    private final Map<String, Timer> timers = new ConcurrentHashMap<>();

    public BusinessMetrics(MeterRegistry meterRegistry) {
        this.meterRegistry = meterRegistry;
        initializeGauges();
    }

    /**
     * Initialize gauge metrics.
     */
    private void initializeGauges() {
        // Active users gauge
        Gauge.builder("growlyt.users.active", activeUsers, AtomicLong::get)
                .description("Number of active users")
                .tag("type", "active")
                .register(meterRegistry);

        // Active sites gauge
        Gauge.builder("growlyt.sites.active", activeSites, AtomicLong::get)
                .description("Number of active sites")
                .tag("type", "active")
                .register(meterRegistry);

        // Total content gauge
        Gauge.builder("growlyt.content.total", totalContent, AtomicLong::get)
                .description("Total content pieces")
                .register(meterRegistry);

        // Total leads gauge
        Gauge.builder("growlyt.leads.total", totalLeads, AtomicLong::get)
                .description("Total leads captured")
                .register(meterRegistry);

        log.info("Business metrics gauges initialized");
    }

    // ==================== User Metrics ====================

    /**
     * Increment user registration counter.
     */
    public void incrementUserRegistration() {
        getOrCreateCounter("growlyt.users.registered", "User registrations", "action", "register")
                .increment();
    }

    /**
     * Increment user login counter.
     */
    public void incrementUserLogin(boolean success) {
        getOrCreateCounter("growlyt.users.login", "User login attempts",
                "action", "login", "success", String.valueOf(success))
                .increment();
    }

    /**
     * Update active users count.
     */
    public void setActiveUsers(long count) {
        activeUsers.set(count);
    }

    // ==================== Site Metrics ====================

    /**
     * Increment site creation counter.
     */
    public void incrementSiteCreation() {
        getOrCreateCounter("growlyt.sites.created", "Sites created", "action", "create")
                .increment();
    }

    /**
     * Update active sites count.
     */
    public void setActiveSites(long count) {
        activeSites.set(count);
    }

    // ==================== Content Metrics ====================

    /**
     * Increment content generation counter.
     */
    public void incrementContentGeneration(String contentType) {
        getOrCreateCounter("growlyt.content.generated", "Content generated",
                "type", contentType)
                .increment();
    }

    /**
     * Increment content publication counter.
     */
    public void incrementContentPublished(String platform) {
        getOrCreateCounter("growlyt.content.published", "Content published",
                "platform", platform)
                .increment();
    }

    /**
     * Update total content count.
     */
    public void setTotalContent(long count) {
        totalContent.set(count);
    }

    /**
     * Record content generation duration.
     */
    public Timer.Sample startContentGeneration() {
        return Timer.start(meterRegistry);
    }

    public void stopContentGeneration(Timer.Sample sample, String contentType) {
        sample.stop(getOrCreateTimer("growlyt.content.generation.duration",
                "Content generation duration", "type", contentType));
    }

    // ==================== AI Metrics ====================

    /**
     * Increment AI generation counter.
     */
    public void incrementAIGeneration(String model, boolean success) {
        getOrCreateCounter("growlyt.ai.generations", "AI generations",
                "model", model, "success", String.valueOf(success))
                .increment();
    }

    /**
     * Record AI token usage.
     */
    public void recordAITokenUsage(String model, int inputTokens, int outputTokens) {
        getOrCreateCounter("growlyt.ai.tokens.input", "AI input tokens", "model", model)
                .increment(inputTokens);
        getOrCreateCounter("growlyt.ai.tokens.output", "AI output tokens", "model", model)
                .increment(outputTokens);
    }

    /**
     * Record AI request duration.
     */
    public Timer.Sample startAIRequest() {
        return Timer.start(meterRegistry);
    }

    public void stopAIRequest(Timer.Sample sample, String model) {
        sample.stop(getOrCreateTimer("growlyt.ai.request.duration",
                "AI request duration", "model", model));
    }

    // ==================== Lead Metrics ====================

    /**
     * Increment lead capture counter.
     */
    public void incrementLeadCapture(String source) {
        getOrCreateCounter("growlyt.leads.captured", "Leads captured", "source", source)
                .increment();
    }

    /**
     * Increment lead conversion counter.
     */
    public void incrementLeadConversion(String source) {
        getOrCreateCounter("growlyt.leads.converted", "Leads converted", "source", source)
                .increment();
    }

    /**
     * Update total leads count.
     */
    public void setTotalLeads(long count) {
        totalLeads.set(count);
    }

    // ==================== SEO Metrics ====================

    /**
     * Increment SEO audit counter.
     */
    public void incrementSEOAudit() {
        getOrCreateCounter("growlyt.seo.audits", "SEO audits performed", "action", "audit")
                .increment();
    }

    /**
     * Record SEO score.
     */
    public void recordSEOScore(String siteId, int score) {
        meterRegistry.gauge("growlyt.seo.score",
                io.micrometer.core.instrument.Tags.of("site_id", siteId),
                score);
    }

    // ==================== Analytics Metrics ====================

    /**
     * Record page view.
     */
    public void recordPageView(String siteId, String page) {
        getOrCreateCounter("growlyt.analytics.pageviews", "Page views",
                "site_id", siteId, "page", page)
                .increment();
    }

    /**
     * Record event.
     */
    public void recordEvent(String siteId, String eventType) {
        getOrCreateCounter("growlyt.analytics.events", "Events",
                "site_id", siteId, "type", eventType)
                .increment();
    }

    // ==================== Subscription Metrics ====================

    /**
     * Increment subscription counter.
     */
    public void incrementSubscription(String tier, String action) {
        getOrCreateCounter("growlyt.subscriptions", "Subscription changes",
                "tier", tier, "action", action)
                .increment();
    }

    /**
     * Record revenue.
     */
    public void recordRevenue(String tier, double amount) {
        getOrCreateCounter("growlyt.revenue", "Revenue", "tier", tier)
                .increment(amount);
    }

    // ==================== Email Metrics ====================

    /**
     * Increment email sent counter.
     */
    public void incrementEmailSent(String type) {
        getOrCreateCounter("growlyt.emails.sent", "Emails sent", "type", type)
                .increment();
    }

    /**
     * Increment email opened counter.
     */
    public void incrementEmailOpened(String type) {
        getOrCreateCounter("growlyt.emails.opened", "Emails opened", "type", type)
                .increment();
    }

    // ==================== Integration Metrics ====================

    /**
     * Record integration call.
     */
    public void recordIntegrationCall(String integration, boolean success) {
        getOrCreateCounter("growlyt.integrations.calls", "Integration API calls",
                "integration", integration, "success", String.valueOf(success))
                .increment();
    }

    /**
     * Record integration duration.
     */
    public Timer.Sample startIntegrationCall() {
        return Timer.start(meterRegistry);
    }

    public void stopIntegrationCall(Timer.Sample sample, String integration) {
        sample.stop(getOrCreateTimer("growlyt.integrations.duration",
                "Integration call duration", "integration", integration));
    }

    // ==================== Helper Methods ====================

    /**
     * Get or create a counter.
     */
    private Counter getOrCreateCounter(String name, String description, String... tags) {
        String key = name + String.join("", tags);
        return counters.computeIfAbsent(key, k ->
                Counter.builder(name)
                        .description(description)
                        .tags(tags)
                        .register(meterRegistry)
        );
    }

    /**
     * Get or create a timer.
     */
    private Timer getOrCreateTimer(String name, String description, String... tags) {
        String key = name + String.join("", tags);
        return timers.computeIfAbsent(key, k ->
                Timer.builder(name)
                        .description(description)
                        .tags(tags)
                        .register(meterRegistry)
        );
    }

    /**
     * Register a custom gauge with a supplier.
     */
    public <T extends Number> void registerGauge(String name, String description,
                                                  Supplier<T> supplier, String... tags) {
        Gauge.builder(name, supplier, s -> s.get().doubleValue())
                .description(description)
                .tags(tags)
                .register(meterRegistry);
    }
}
