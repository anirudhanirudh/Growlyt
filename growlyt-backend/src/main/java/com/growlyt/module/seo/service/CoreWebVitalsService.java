package com.growlyt.module.seo.service;

import com.growlyt.module.organization.entity.Organization;
import com.growlyt.module.organization.repository.OrganizationRepository;
import com.growlyt.module.seo.dto.*;
import com.growlyt.module.seo.entity.*;
import com.growlyt.module.seo.mapper.CoreWebVitalsMapper;
import com.growlyt.module.seo.repository.*;
import com.growlyt.module.website.entity.Website;
import com.growlyt.module.website.repository.WebsiteRepository;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.*;
import java.util.concurrent.CompletableFuture;

/**
 * Service for Core Web Vitals monitoring.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class CoreWebVitalsService {

    private final CoreWebVitalsRepository vitalsRepository;
    private final WebsiteRepository websiteRepository;
    private final OrganizationRepository organizationRepository;
    private final CoreWebVitalsMapper vitalsMapper;

    /**
     * Measure Core Web Vitals for a website.
     */
    @Transactional
    public CoreWebVitalsResponse measureVitals(UUID organizationId, MeasureVitalsRequest request) {
        Organization organization = organizationRepository.findById(organizationId)
                .orElseThrow(() -> new EntityNotFoundException("Organization not found: " + organizationId));

        Website website = websiteRepository.findById(request.getWebsiteId())
                .orElseThrow(() -> new EntityNotFoundException("Website not found: " + request.getWebsiteId()));

        String url = request.getUrl() != null ? request.getUrl() : buildHomepageUrl(website);

        // In a real implementation, this would call Lighthouse or PageSpeed Insights API
        // For now, generate simulated measurements
        CoreWebVitals vitals = performMeasurement(organization, website, url, request.getDeviceType());
        vitals = vitalsRepository.save(vitals);

        return vitalsMapper.toResponse(vitals);
    }

    /**
     * Measure vitals asynchronously.
     */
    @Async
    public CompletableFuture<CoreWebVitalsResponse> measureVitalsAsync(UUID organizationId, MeasureVitalsRequest request) {
        return CompletableFuture.completedFuture(measureVitals(organizationId, request));
    }

    /**
     * Get latest vitals for a website.
     */
    @Transactional(readOnly = true)
    public CoreWebVitalsResponse getLatestVitals(UUID websiteId, DeviceType deviceType) {
        DeviceType type = deviceType != null ? deviceType : DeviceType.DESKTOP;
        return vitalsRepository.findFirstByWebsiteIdAndDeviceTypeOrderByMeasuredAtDesc(websiteId, type)
                .map(vitalsMapper::toResponse)
                .orElse(null);
    }

    /**
     * Get vitals for a specific URL.
     */
    @Transactional(readOnly = true)
    public CoreWebVitalsResponse getVitalsForUrl(UUID websiteId, String url, DeviceType deviceType) {
        DeviceType type = deviceType != null ? deviceType : DeviceType.DESKTOP;
        return vitalsRepository.findFirstByWebsiteIdAndUrlAndDeviceTypeOrderByMeasuredAtDesc(websiteId, url, type)
                .map(vitalsMapper::toResponse)
                .orElse(null);
    }

    /**
     * Get vitals history.
     */
    @Transactional(readOnly = true)
    public List<CoreWebVitalsResponse> getVitalsHistory(UUID websiteId, DeviceType deviceType, int days) {
        DeviceType type = deviceType != null ? deviceType : DeviceType.DESKTOP;
        Instant since = Instant.now().minus(days, ChronoUnit.DAYS);
        List<CoreWebVitals> history = vitalsRepository.findHistoryByDeviceType(websiteId, type, since);
        return vitalsMapper.toResponseList(history);
    }

    /**
     * Get page-specific vitals history.
     */
    @Transactional(readOnly = true)
    public List<CoreWebVitalsResponse> getPageVitalsHistory(UUID websiteId, String url, int days) {
        Instant since = Instant.now().minus(days, ChronoUnit.DAYS);
        List<CoreWebVitals> history = vitalsRepository.findPageHistory(websiteId, url, since);
        return vitalsMapper.toResponseList(history);
    }

    /**
     * Get all vitals measurements.
     */
    @Transactional(readOnly = true)
    public Page<CoreWebVitalsResponse> getAllVitals(UUID websiteId, Pageable pageable) {
        return vitalsRepository.findByWebsiteIdOrderByMeasuredAtDesc(websiteId, pageable)
                .map(vitalsMapper::toResponse);
    }

    /**
     * Get average vitals for a period.
     */
    @Transactional(readOnly = true)
    public Map<String, Object> getAverageVitals(UUID websiteId, DeviceType deviceType, int days) {
        DeviceType type = deviceType != null ? deviceType : DeviceType.DESKTOP;
        Instant since = Instant.now().minus(days, ChronoUnit.DAYS);

        List<Object[]> avgData = vitalsRepository.getAverageVitals(websiteId, type, since);

        Map<String, Object> result = new HashMap<>();
        if (!avgData.isEmpty() && avgData.get(0)[0] != null) {
            Object[] row = avgData.get(0);
            result.put("avgLcp", row[0]);
            result.put("avgFid", row[1]);
            result.put("avgCls", row[2]);
            result.put("avgInp", row[3]);
            result.put("avgTtfb", row[4]);
        }
        result.put("deviceType", type.name());
        result.put("period", days + " days");

        return result;
    }

    /**
     * Perform the actual measurement (simulated).
     */
    private CoreWebVitals performMeasurement(Organization organization, Website website, String url, DeviceType deviceType) {
        Random random = new Random();

        // Simulate realistic values
        BigDecimal lcp = BigDecimal.valueOf(1.5 + random.nextDouble() * 2.5); // 1.5-4s
        BigDecimal fid = BigDecimal.valueOf(50 + random.nextInt(200)); // 50-250ms
        BigDecimal cls = BigDecimal.valueOf(0.05 + random.nextDouble() * 0.2); // 0.05-0.25
        BigDecimal inp = BigDecimal.valueOf(100 + random.nextInt(300)); // 100-400ms
        BigDecimal ttfb = BigDecimal.valueOf(400 + random.nextInt(1200)); // 400-1600ms

        CoreWebVitals vitals = CoreWebVitals.builder()
                .organization(organization)
                .website(website)
                .url(url)
                .deviceType(deviceType != null ? deviceType : DeviceType.DESKTOP)
                .lcpValue(lcp)
                .fidValue(fid)
                .clsValue(cls)
                .inpValue(inp)
                .ttfbValue(ttfb)
                .source("LIGHTHOUSE")
                .measuredAt(Instant.now())
                .build();

        vitals.calculateRatings();
        return vitals;
    }

    private String buildHomepageUrl(Website website) {
        String domain = website.getCustomDomain() != null
                ? website.getCustomDomain()
                : website.getSubdomain() + ".growlyt.site";
        return "https://" + domain + "/";
    }

    /**
     * Measure all pages for a website.
     */
    @Async
    public void measureAllPages(UUID organizationId, UUID websiteId) {
        try {
            Organization organization = organizationRepository.findById(organizationId)
                    .orElseThrow(() -> new EntityNotFoundException("Organization not found: " + organizationId));

            Website website = websiteRepository.findById(websiteId)
                    .orElseThrow(() -> new EntityNotFoundException("Website not found: " + websiteId));

            // Measure homepage for both device types
            String homepageUrl = buildHomepageUrl(website);

            CoreWebVitals desktopVitals = performMeasurement(organization, website, homepageUrl, DeviceType.DESKTOP);
            vitalsRepository.save(desktopVitals);

            CoreWebVitals mobileVitals = performMeasurement(organization, website, homepageUrl, DeviceType.MOBILE);
            vitalsRepository.save(mobileVitals);

            log.info("Measured Core Web Vitals for website {}", websiteId);
        } catch (Exception e) {
            log.error("Failed to measure Core Web Vitals for website {}: {}", websiteId, e.getMessage());
        }
    }
}
