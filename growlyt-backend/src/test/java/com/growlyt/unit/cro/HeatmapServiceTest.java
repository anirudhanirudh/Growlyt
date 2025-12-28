package com.growlyt.unit.cro;

import com.growlyt.module.cro.dto.HeatmapResponse;
import com.growlyt.module.cro.dto.TrackHeatmapEventRequest;
import com.growlyt.module.cro.entity.*;
import com.growlyt.module.cro.repository.*;
import com.growlyt.module.cro.service.HeatmapService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.*;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/**
 * Unit tests for HeatmapService.
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("HeatmapService Tests")
class HeatmapServiceTest {

    @Mock
    private HeatmapDataRepository heatmapDataRepository;
    @Mock
    private HeatmapEventRepository heatmapEventRepository;

    @InjectMocks
    private HeatmapService heatmapService;

    private UUID organizationId;
    private UUID websiteId;
    private String pageUrl;
    private String pageUrlHash;

    @BeforeEach
    void setUp() {
        organizationId = UUID.randomUUID();
        websiteId = UUID.randomUUID();
        pageUrl = "https://example.com/pricing";
        // Hash is computed internally, we just need a sample
        pageUrlHash = "abc123hash";
    }

    @Nested
    @DisplayName("trackEvent Tests")
    class TrackEventTests {

        @Test
        @DisplayName("Should track single heatmap event")
        void shouldTrackSingleEvent() {
            TrackHeatmapEventRequest request = TrackHeatmapEventRequest.builder()
                    .websiteId(websiteId)
                    .pageUrl(pageUrl)
                    .visitorId("visitor-123")
                    .sessionId("session-456")
                    .eventType("click")
                    .xPosition(100)
                    .yPosition(200)
                    .viewportWidth(1920)
                    .viewportHeight(1080)
                    .pageHeight(3000)
                    .deviceType(DeviceType.DESKTOP)
                    .build();

            heatmapService.trackEvent(organizationId, request);

            verify(heatmapEventRepository).save(argThat(event ->
                    event.getOrganizationId().equals(organizationId) &&
                    event.getWebsiteId().equals(websiteId) &&
                    event.getXPosition() == 100 &&
                    event.getYPosition() == 200 &&
                    event.getEventType().equals("click")
            ));
        }

        @Test
        @DisplayName("Should use default device type when not provided")
        void shouldUseDefaultDeviceType() {
            TrackHeatmapEventRequest request = TrackHeatmapEventRequest.builder()
                    .websiteId(websiteId)
                    .pageUrl(pageUrl)
                    .visitorId("visitor-123")
                    .eventType("click")
                    .xPosition(100)
                    .yPosition(200)
                    .viewportWidth(1920)
                    .viewportHeight(1080)
                    .build();

            heatmapService.trackEvent(organizationId, request);

            verify(heatmapEventRepository).save(argThat(event ->
                    event.getDeviceType() == DeviceType.DESKTOP
            ));
        }
    }

    @Nested
    @DisplayName("batchTrackEvents Tests")
    class BatchTrackEventsTests {

        @Test
        @DisplayName("Should batch track multiple events")
        void shouldBatchTrackMultipleEvents() {
            List<TrackHeatmapEventRequest> requests = List.of(
                    TrackHeatmapEventRequest.builder()
                            .websiteId(websiteId)
                            .pageUrl(pageUrl)
                            .visitorId("visitor-1")
                            .eventType("click")
                            .xPosition(100)
                            .yPosition(200)
                            .viewportWidth(1920)
                            .viewportHeight(1080)
                            .build(),
                    TrackHeatmapEventRequest.builder()
                            .websiteId(websiteId)
                            .pageUrl(pageUrl)
                            .visitorId("visitor-2")
                            .eventType("scroll")
                            .xPosition(0)
                            .yPosition(500)
                            .viewportWidth(1920)
                            .viewportHeight(1080)
                            .build()
            );

            heatmapService.batchTrackEvents(organizationId, requests);

            verify(heatmapEventRepository).saveAll(argThat(events ->
                    ((List<?>) events).size() == 2
            ));
        }
    }

    @Nested
    @DisplayName("getHeatmap Tests")
    class GetHeatmapTests {

        @Test
        @DisplayName("Should return heatmap with data points")
        void shouldReturnHeatmapWithDataPoints() {
            LocalDate startDate = LocalDate.now().minusDays(7);
            LocalDate endDate = LocalDate.now();

            List<Map<String, Object>> dataPoints = new ArrayList<>();
            Map<String, Object> point1 = new HashMap<>();
            point1.put("x", 100);
            point1.put("y", 200);
            point1.put("count", 50);
            dataPoints.add(point1);

            HeatmapData heatmapData = HeatmapData.builder()
                    .id(UUID.randomUUID())
                    .websiteId(websiteId)
                    .pageUrl(pageUrl)
                    .heatmapType(HeatmapType.CLICK)
                    .deviceType(DeviceType.DESKTOP)
                    .dateBucket(LocalDate.now())
                    .dataPoints(dataPoints)
                    .totalSessions(100)
                    .viewportWidth(1920)
                    .viewportHeight(1080)
                    .pageHeight(3000)
                    .build();

            when(heatmapDataRepository.findByWebsiteAndPageAndTypeAndDeviceAndDateRange(
                    eq(websiteId), anyString(), eq(HeatmapType.CLICK), eq(DeviceType.DESKTOP), eq(startDate), eq(endDate)))
                    .thenReturn(List.of(heatmapData));

            HeatmapResponse result = heatmapService.getHeatmap(websiteId, pageUrl, HeatmapType.CLICK, DeviceType.DESKTOP, startDate, endDate);

            assertThat(result).isNotNull();
            assertThat(result.getTotalSessions()).isEqualTo(100);
            assertThat(result.getDataPoints()).hasSize(1);
            assertThat(result.getViewportWidth()).isEqualTo(1920);
        }

        @Test
        @DisplayName("Should return empty heatmap when no data exists")
        void shouldReturnEmptyHeatmapWhenNoData() {
            LocalDate startDate = LocalDate.now().minusDays(7);
            LocalDate endDate = LocalDate.now();

            when(heatmapDataRepository.findByWebsiteAndPageAndTypeAndDeviceAndDateRange(
                    eq(websiteId), anyString(), eq(HeatmapType.CLICK), eq(DeviceType.DESKTOP), eq(startDate), eq(endDate)))
                    .thenReturn(Collections.emptyList());

            HeatmapResponse result = heatmapService.getHeatmap(websiteId, pageUrl, HeatmapType.CLICK, DeviceType.DESKTOP, startDate, endDate);

            assertThat(result).isNotNull();
            assertThat(result.getTotalSessions()).isEqualTo(0);
            assertThat(result.getDataPoints()).isEmpty();
        }

        @Test
        @DisplayName("Should merge data points from multiple days")
        void shouldMergeDataPointsFromMultipleDays() {
            LocalDate startDate = LocalDate.now().minusDays(7);
            LocalDate endDate = LocalDate.now();

            List<Map<String, Object>> dataPoints1 = new ArrayList<>();
            Map<String, Object> point1 = new HashMap<>();
            point1.put("x", 100);
            point1.put("y", 200);
            point1.put("count", 30);
            dataPoints1.add(point1);

            List<Map<String, Object>> dataPoints2 = new ArrayList<>();
            Map<String, Object> point2 = new HashMap<>();
            point2.put("x", 100);
            point2.put("y", 200);
            point2.put("count", 20);
            dataPoints2.add(point2);

            HeatmapData day1 = HeatmapData.builder()
                    .id(UUID.randomUUID())
                    .websiteId(websiteId)
                    .pageUrl(pageUrl)
                    .heatmapType(HeatmapType.CLICK)
                    .deviceType(DeviceType.DESKTOP)
                    .dateBucket(LocalDate.now().minusDays(1))
                    .dataPoints(dataPoints1)
                    .totalSessions(50)
                    .viewportWidth(1920)
                    .viewportHeight(1080)
                    .pageHeight(3000)
                    .build();

            HeatmapData day2 = HeatmapData.builder()
                    .id(UUID.randomUUID())
                    .websiteId(websiteId)
                    .pageUrl(pageUrl)
                    .heatmapType(HeatmapType.CLICK)
                    .deviceType(DeviceType.DESKTOP)
                    .dateBucket(LocalDate.now())
                    .dataPoints(dataPoints2)
                    .totalSessions(40)
                    .viewportWidth(1920)
                    .viewportHeight(1080)
                    .pageHeight(3000)
                    .build();

            when(heatmapDataRepository.findByWebsiteAndPageAndTypeAndDeviceAndDateRange(
                    eq(websiteId), anyString(), eq(HeatmapType.CLICK), eq(DeviceType.DESKTOP), eq(startDate), eq(endDate)))
                    .thenReturn(List.of(day1, day2));

            HeatmapResponse result = heatmapService.getHeatmap(websiteId, pageUrl, HeatmapType.CLICK, DeviceType.DESKTOP, startDate, endDate);

            assertThat(result).isNotNull();
            assertThat(result.getTotalSessions()).isEqualTo(90); // 50 + 40
            assertThat(result.getDataPoints()).hasSize(1);
            assertThat((Integer) result.getDataPoints().get(0).get("count")).isEqualTo(50); // 30 + 20
        }
    }

    @Nested
    @DisplayName("getAvailablePages Tests")
    class GetAvailablePagesTests {

        @Test
        @DisplayName("Should return list of available pages")
        void shouldReturnAvailablePages() {
            List<String> pages = List.of("/pricing", "/features", "/about");

            when(heatmapDataRepository.findDistinctPageUrlsByWebsite(websiteId))
                    .thenReturn(pages);

            List<String> result = heatmapService.getAvailablePages(websiteId);

            assertThat(result).hasSize(3);
            assertThat(result).containsExactly("/pricing", "/features", "/about");
        }

        @Test
        @DisplayName("Should return empty list when no pages available")
        void shouldReturnEmptyListWhenNoPagesAvailable() {
            when(heatmapDataRepository.findDistinctPageUrlsByWebsite(websiteId))
                    .thenReturn(Collections.emptyList());

            List<String> result = heatmapService.getAvailablePages(websiteId);

            assertThat(result).isEmpty();
        }
    }

    @Nested
    @DisplayName("aggregateEvents Tests")
    class AggregateEventsTests {

        @Test
        @DisplayName("Should aggregate events into heatmap data")
        void shouldAggregateEventsIntoHeatmapData() {
            HeatmapEvent event = HeatmapEvent.builder()
                    .id(UUID.randomUUID())
                    .organizationId(organizationId)
                    .websiteId(websiteId)
                    .pageUrl(pageUrl)
                    .pageUrlHash("hash123")
                    .visitorId("visitor-1")
                    .sessionId("session-1")
                    .eventType("CLICK")
                    .xPosition(100)
                    .yPosition(200)
                    .viewportWidth(1920)
                    .viewportHeight(1080)
                    .pageHeight(3000)
                    .deviceType(DeviceType.DESKTOP)
                    .build();

            when(heatmapEventRepository.findAll()).thenReturn(List.of(event));
            when(heatmapDataRepository.findByWebsiteIdAndPageUrlHashAndHeatmapTypeAndDeviceTypeAndDateBucket(
                    any(), any(), any(), any(), any()))
                    .thenReturn(Optional.empty());
            when(heatmapDataRepository.save(any(HeatmapData.class))).thenAnswer(inv -> inv.getArgument(0));

            heatmapService.aggregateEvents();

            verify(heatmapDataRepository).save(any(HeatmapData.class));
        }
    }

    @Nested
    @DisplayName("cleanupOldData Tests")
    class CleanupOldDataTests {

        @Test
        @DisplayName("Should cleanup old heatmap data")
        void shouldCleanupOldData() {
            heatmapService.cleanupOldData();

            verify(heatmapDataRepository).deleteByDateBucketBefore(any(LocalDate.class));
        }
    }
}
