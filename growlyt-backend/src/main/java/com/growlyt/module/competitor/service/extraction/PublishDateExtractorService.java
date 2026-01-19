package com.growlyt.module.competitor.service.extraction;

import lombok.extern.slf4j.Slf4j;
import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.jsoup.nodes.Element;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Service for extracting publish dates from HTML pages.
 * Uses multiple strategies: JSON-LD, meta tags, HTML patterns, URL patterns.
 */
@Service
@Slf4j
public class PublishDateExtractorService {

    // Date patterns for parsing text
    private static final List<DateTimeFormatter> DATE_FORMATTERS = Arrays.asList(
            DateTimeFormatter.ofPattern("yyyy-MM-dd"),
            DateTimeFormatter.ofPattern("MMMM d, yyyy", Locale.ENGLISH),
            DateTimeFormatter.ofPattern("MMMM dd, yyyy", Locale.ENGLISH),
            DateTimeFormatter.ofPattern("MMM d, yyyy", Locale.ENGLISH),
            DateTimeFormatter.ofPattern("MMM dd, yyyy", Locale.ENGLISH),
            DateTimeFormatter.ofPattern("d MMMM yyyy", Locale.ENGLISH),
            DateTimeFormatter.ofPattern("dd MMMM yyyy", Locale.ENGLISH),
            DateTimeFormatter.ofPattern("MM/dd/yyyy"),
            DateTimeFormatter.ofPattern("dd/MM/yyyy"),
            DateTimeFormatter.ofPattern("yyyy/MM/dd")
    );

    // URL date patterns
    private static final Pattern URL_DATE_PATTERN =
            Pattern.compile("/(\\d{4})/(\\d{1,2})/(\\d{1,2})/");
    private static final Pattern URL_YEAR_MONTH_PATTERN =
            Pattern.compile("/(\\d{4})/(\\d{1,2})/");

    /**
     * Extract publish date from HTML page.
     *
     * @param html The raw HTML
     * @param url The page URL
     * @param structuredData Already extracted structured data (optional)
     * @return The publish date or null if not found
     */
    public Instant extract(String html, String url, StructuredDataExtractorService.StructuredDataResult structuredData) {
        // Priority 1: Structured data (most reliable)
        if (structuredData != null && structuredData.publishedDate != null) {
            return structuredData.publishedDate;
        }

        if (html == null || html.isBlank()) {
            // Try URL only
            return extractFromUrl(url);
        }

        try {
            Document doc = Jsoup.parse(html, url);

            // Priority 2: Meta tags
            Instant metaDate = extractFromMetaTags(doc);
            if (metaDate != null) return metaDate;

            // Priority 3: Time element
            Instant timeDate = extractFromTimeElement(doc);
            if (timeDate != null) return timeDate;

            // Priority 4: Common date selectors
            Instant selectorDate = extractFromSelectors(doc);
            if (selectorDate != null) return selectorDate;

            // Priority 5: URL pattern
            return extractFromUrl(url);
        } catch (Exception e) {
            log.debug("Error extracting date from {}: {}", url, e.getMessage());
            return extractFromUrl(url);
        }
    }

    /**
     * Extract date from meta tags.
     */
    private Instant extractFromMetaTags(Document doc) {
        // article:published_time
        Element articlePublished = doc.select("meta[property=article:published_time]").first();
        if (articlePublished != null) {
            Instant date = parseIsoDate(articlePublished.attr("content"));
            if (date != null) return date;
        }

        // og:article:published_time
        Element ogPublished = doc.select("meta[property=og:article:published_time]").first();
        if (ogPublished != null) {
            Instant date = parseIsoDate(ogPublished.attr("content"));
            if (date != null) return date;
        }

        // pubdate
        Element pubdate = doc.select("meta[name=pubdate]").first();
        if (pubdate != null) {
            Instant date = parseIsoDate(pubdate.attr("content"));
            if (date != null) return date;
        }

        // date
        Element dateMeta = doc.select("meta[name=date]").first();
        if (dateMeta != null) {
            Instant date = parseIsoDate(dateMeta.attr("content"));
            if (date != null) return date;
        }

        // DC.date
        Element dcDate = doc.select("meta[name=DC.date]").first();
        if (dcDate != null) {
            Instant date = parseIsoDate(dcDate.attr("content"));
            if (date != null) return date;
        }

        return null;
    }

    /**
     * Extract date from time elements.
     */
    private Instant extractFromTimeElement(Document doc) {
        // HTML5 time element with datetime attribute
        for (Element time : doc.select("time[datetime]")) {
            String datetime = time.attr("datetime");
            Instant date = parseIsoDate(datetime);
            if (date != null && isReasonableDate(date)) {
                return date;
            }
        }

        // time element text
        for (Element time : doc.select("time")) {
            Instant date = parseDateText(time.text());
            if (date != null && isReasonableDate(date)) {
                return date;
            }
        }

        return null;
    }

    /**
     * Extract date from common selectors.
     */
    private Instant extractFromSelectors(Document doc) {
        String[] dateSelectors = {
                "[class*=publish-date]", "[class*=published-date]",
                "[class*=post-date]", "[class*=entry-date]",
                "[class*=article-date]", "[class*=date-published]",
                "[itemprop=datePublished]", "[property=datePublished]",
                ".date", ".published", ".post-meta time",
                "[class*=byline] time"
        };

        for (String selector : dateSelectors) {
            for (Element el : doc.select(selector)) {
                // Check datetime attribute first
                if (el.hasAttr("datetime")) {
                    Instant date = parseIsoDate(el.attr("datetime"));
                    if (date != null && isReasonableDate(date)) {
                        return date;
                    }
                }

                // Try content attribute
                if (el.hasAttr("content")) {
                    Instant date = parseIsoDate(el.attr("content"));
                    if (date != null && isReasonableDate(date)) {
                        return date;
                    }
                }

                // Try text content
                Instant date = parseDateText(el.text());
                if (date != null && isReasonableDate(date)) {
                    return date;
                }
            }
        }

        return null;
    }

    /**
     * Extract date from URL pattern.
     */
    private Instant extractFromUrl(String url) {
        if (url == null) return null;

        try {
            // Full date pattern: /2024/01/15/
            Matcher fullMatcher = URL_DATE_PATTERN.matcher(url);
            if (fullMatcher.find()) {
                int year = Integer.parseInt(fullMatcher.group(1));
                int month = Integer.parseInt(fullMatcher.group(2));
                int day = Integer.parseInt(fullMatcher.group(3));

                LocalDate date = LocalDate.of(year, month, day);
                return date.atStartOfDay(ZoneOffset.UTC).toInstant();
            }

            // Year/month pattern: /2024/01/
            Matcher yearMonthMatcher = URL_YEAR_MONTH_PATTERN.matcher(url);
            if (yearMonthMatcher.find()) {
                int year = Integer.parseInt(yearMonthMatcher.group(1));
                int month = Integer.parseInt(yearMonthMatcher.group(2));

                LocalDate date = LocalDate.of(year, month, 1);
                return date.atStartOfDay(ZoneOffset.UTC).toInstant();
            }
        } catch (Exception e) {
            log.debug("Could not parse date from URL: {}", url);
        }

        return null;
    }

    /**
     * Parse an ISO date string.
     */
    private Instant parseIsoDate(String dateStr) {
        if (dateStr == null || dateStr.isBlank()) return null;

        try {
            // Full ISO datetime
            if (dateStr.contains("T")) {
                if (dateStr.endsWith("Z")) {
                    return Instant.parse(dateStr);
                }
                return java.time.OffsetDateTime.parse(dateStr).toInstant();
            }

            // Date only
            LocalDate date = LocalDate.parse(dateStr.substring(0, 10));
            return date.atStartOfDay(ZoneOffset.UTC).toInstant();
        } catch (Exception e) {
            log.debug("Could not parse ISO date: {}", dateStr);
            return null;
        }
    }

    /**
     * Parse date from human-readable text.
     */
    private Instant parseDateText(String text) {
        if (text == null || text.isBlank()) return null;

        // Clean the text
        text = text.trim()
                .replaceAll("^(Published|Posted|Updated|Written|Date)[:\\s]+", "")
                .replaceAll("\\s+", " ")
                .trim();

        // Try each formatter
        for (DateTimeFormatter formatter : DATE_FORMATTERS) {
            try {
                LocalDate date = LocalDate.parse(text, formatter);
                return date.atStartOfDay(ZoneOffset.UTC).toInstant();
            } catch (DateTimeParseException ignored) {}
        }

        return null;
    }

    /**
     * Check if a date is reasonable (not too far in past or future).
     */
    private boolean isReasonableDate(Instant date) {
        if (date == null) return false;

        Instant now = Instant.now();
        Instant minDate = LocalDate.of(2000, 1, 1).atStartOfDay(ZoneOffset.UTC).toInstant();
        Instant maxDate = now.plusSeconds(86400 * 7); // 1 week into future

        return date.isAfter(minDate) && date.isBefore(maxDate);
    }
}
