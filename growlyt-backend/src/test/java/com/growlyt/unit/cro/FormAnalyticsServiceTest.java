package com.growlyt.unit.cro;

import com.growlyt.module.cro.dto.FormAnalyticsResponse;
import com.growlyt.module.cro.dto.TrackFormEventRequest;
import com.growlyt.module.cro.entity.*;
import com.growlyt.module.cro.repository.*;
import com.growlyt.module.cro.service.FormAnalyticsService;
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
 * Unit tests for FormAnalyticsService.
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("FormAnalyticsService Tests")
class FormAnalyticsServiceTest {

    @Mock
    private FormAnalyticsRepository analyticsRepository;
    @Mock
    private FormEventRepository eventRepository;

    @InjectMocks
    private FormAnalyticsService formAnalyticsService;

    private UUID organizationId;
    private UUID websiteId;
    private String formId;

    @BeforeEach
    void setUp() {
        organizationId = UUID.randomUUID();
        websiteId = UUID.randomUUID();
        formId = "contact-form";
    }

    @Nested
    @DisplayName("trackEvent Tests")
    class TrackEventTests {

        @Test
        @DisplayName("Should track single form event")
        void shouldTrackSingleFormEvent() {
            TrackFormEventRequest request = TrackFormEventRequest.builder()
                    .websiteId(websiteId)
                    .formId(formId)
                    .visitorId("visitor-123")
                    .sessionId("session-456")
                    .eventType(FormEventType.FIELD_FOCUS)
                    .fieldName("email")
                    .fieldType("email")
                    .timeSpent(5)
                    .pageUrl("/contact")
                    .build();

            formAnalyticsService.trackEvent(organizationId, request);

            verify(eventRepository).save(argThat(event ->
                    event.getOrganizationId().equals(organizationId) &&
                    event.getFormId().equals(formId) &&
                    event.getEventType() == FormEventType.FIELD_FOCUS &&
                    event.getFieldName().equals("email")
            ));
        }

        @Test
        @DisplayName("Should track form submit event")
        void shouldTrackFormSubmitEvent() {
            TrackFormEventRequest request = TrackFormEventRequest.builder()
                    .websiteId(websiteId)
                    .formId(formId)
                    .visitorId("visitor-123")
                    .sessionId("session-456")
                    .eventType(FormEventType.SUBMIT)
                    .timeSpent(120)
                    .pageUrl("/contact")
                    .build();

            formAnalyticsService.trackEvent(organizationId, request);

            verify(eventRepository).save(argThat(event ->
                    event.getEventType() == FormEventType.SUBMIT &&
                    event.getTimeSpent() == 120
            ));
        }

        @Test
        @DisplayName("Should track field error event")
        void shouldTrackFieldErrorEvent() {
            TrackFormEventRequest request = TrackFormEventRequest.builder()
                    .websiteId(websiteId)
                    .formId(formId)
                    .visitorId("visitor-123")
                    .eventType(FormEventType.FIELD_ERROR)
                    .fieldName("email")
                    .errorMessage("Invalid email format")
                    .pageUrl("/contact")
                    .build();

            formAnalyticsService.trackEvent(organizationId, request);

            verify(eventRepository).save(argThat(event ->
                    event.getEventType() == FormEventType.FIELD_ERROR &&
                    event.getErrorMessage().equals("Invalid email format")
            ));
        }
    }

    @Nested
    @DisplayName("batchTrackEvents Tests")
    class BatchTrackEventsTests {

        @Test
        @DisplayName("Should batch track multiple form events")
        void shouldBatchTrackMultipleEvents() {
            List<TrackFormEventRequest> requests = List.of(
                    TrackFormEventRequest.builder()
                            .websiteId(websiteId)
                            .formId(formId)
                            .visitorId("visitor-1")
                            .eventType(FormEventType.VIEW)
                            .pageUrl("/contact")
                            .build(),
                    TrackFormEventRequest.builder()
                            .websiteId(websiteId)
                            .formId(formId)
                            .visitorId("visitor-1")
                            .eventType(FormEventType.START)
                            .pageUrl("/contact")
                            .build(),
                    TrackFormEventRequest.builder()
                            .websiteId(websiteId)
                            .formId(formId)
                            .visitorId("visitor-1")
                            .eventType(FormEventType.FIELD_FOCUS)
                            .fieldName("name")
                            .pageUrl("/contact")
                            .build()
            );

            formAnalyticsService.batchTrackEvents(organizationId, requests);

            verify(eventRepository).saveAll(argThat(events ->
                    ((List<?>) events).size() == 3
            ));
        }
    }

    @Nested
    @DisplayName("getFormAnalytics Tests")
    class GetFormAnalyticsTests {

        @Test
        @DisplayName("Should return aggregated form analytics for website")
        void shouldReturnAggregatedFormAnalytics() {
            LocalDate startDate = LocalDate.now().minusDays(7);
            LocalDate endDate = LocalDate.now();

            FormAnalytics analytics = FormAnalytics.builder()
                    .id(UUID.randomUUID())
                    .websiteId(websiteId)
                    .formId(formId)
                    .pageUrl("/contact")
                    .dateBucket(LocalDate.now())
                    .totalViews(1000)
                    .totalStarts(800)
                    .totalSubmissions(600)
                    .totalAbandons(200)
                    .avgTimeToComplete(90)
                    .fieldAnalytics(new ArrayList<>())
                    .dropOffPoints(new ArrayList<>())
                    .build();

            when(analyticsRepository.findByWebsiteAndDateRange(websiteId, startDate, endDate))
                    .thenReturn(List.of(analytics));

            List<FormAnalyticsResponse> result = formAnalyticsService.getFormAnalytics(websiteId, startDate, endDate);

            assertThat(result).hasSize(1);
            assertThat(result.get(0).getTotalViews()).isEqualTo(1000);
            assertThat(result.get(0).getTotalSubmissions()).isEqualTo(600);
        }

        @Test
        @DisplayName("Should aggregate analytics from multiple days")
        void shouldAggregateFromMultipleDays() {
            LocalDate startDate = LocalDate.now().minusDays(7);
            LocalDate endDate = LocalDate.now();

            FormAnalytics day1 = FormAnalytics.builder()
                    .id(UUID.randomUUID())
                    .websiteId(websiteId)
                    .formId(formId)
                    .pageUrl("/contact")
                    .dateBucket(LocalDate.now().minusDays(1))
                    .totalViews(500)
                    .totalStarts(400)
                    .totalSubmissions(300)
                    .totalAbandons(100)
                    .avgTimeToComplete(85)
                    .fieldAnalytics(new ArrayList<>())
                    .dropOffPoints(new ArrayList<>())
                    .build();

            FormAnalytics day2 = FormAnalytics.builder()
                    .id(UUID.randomUUID())
                    .websiteId(websiteId)
                    .formId(formId)
                    .pageUrl("/contact")
                    .dateBucket(LocalDate.now())
                    .totalViews(600)
                    .totalStarts(500)
                    .totalSubmissions(400)
                    .totalAbandons(100)
                    .avgTimeToComplete(95)
                    .fieldAnalytics(new ArrayList<>())
                    .dropOffPoints(new ArrayList<>())
                    .build();

            when(analyticsRepository.findByWebsiteAndDateRange(websiteId, startDate, endDate))
                    .thenReturn(List.of(day1, day2));

            List<FormAnalyticsResponse> result = formAnalyticsService.getFormAnalytics(websiteId, startDate, endDate);

            assertThat(result).hasSize(1);
            assertThat(result.get(0).getTotalViews()).isEqualTo(1100); // 500 + 600
            assertThat(result.get(0).getTotalSubmissions()).isEqualTo(700); // 300 + 400
        }

        @Test
        @DisplayName("Should return empty list when no analytics exist")
        void shouldReturnEmptyListWhenNoAnalytics() {
            LocalDate startDate = LocalDate.now().minusDays(7);
            LocalDate endDate = LocalDate.now();

            when(analyticsRepository.findByWebsiteAndDateRange(websiteId, startDate, endDate))
                    .thenReturn(Collections.emptyList());

            List<FormAnalyticsResponse> result = formAnalyticsService.getFormAnalytics(websiteId, startDate, endDate);

            assertThat(result).isEmpty();
        }
    }

    @Nested
    @DisplayName("getFormAnalytics (single form) Tests")
    class GetSingleFormAnalyticsTests {

        @Test
        @DisplayName("Should return analytics for specific form")
        void shouldReturnAnalyticsForSpecificForm() {
            LocalDate startDate = LocalDate.now().minusDays(7);
            LocalDate endDate = LocalDate.now();

            List<Map<String, Object>> fieldAnalytics = List.of(
                    Map.of("name", "email", "type", "email", "interactionRate", 0.95, "errorRate", 0.05, "avgTime", 8),
                    Map.of("name", "message", "type", "textarea", "interactionRate", 0.90, "errorRate", 0.02, "avgTime", 45)
            );

            List<Map<String, Object>> dropOffPoints = List.of(
                    Map.of("afterField", "email", "count", 50L, "percentage", 25.0),
                    Map.of("afterField", "message", "count", 30L, "percentage", 15.0)
            );

            FormAnalytics analytics = FormAnalytics.builder()
                    .id(UUID.randomUUID())
                    .websiteId(websiteId)
                    .formId(formId)
                    .pageUrl("/contact")
                    .dateBucket(LocalDate.now())
                    .totalViews(1000)
                    .totalStarts(800)
                    .totalSubmissions(600)
                    .totalAbandons(200)
                    .avgTimeToComplete(90)
                    .fieldAnalytics(fieldAnalytics)
                    .dropOffPoints(dropOffPoints)
                    .build();

            when(analyticsRepository.findByWebsiteAndFormAndDateRange(websiteId, formId, startDate, endDate))
                    .thenReturn(List.of(analytics));

            FormAnalyticsResponse result = formAnalyticsService.getFormAnalytics(websiteId, formId, startDate, endDate);

            assertThat(result).isNotNull();
            assertThat(result.getFormId()).isEqualTo(formId);
            assertThat(result.getTotalViews()).isEqualTo(1000);
            assertThat(result.getFieldAnalytics()).hasSize(2);
            assertThat(result.getDropOffPoints()).hasSize(2);
        }

        @Test
        @DisplayName("Should return empty analytics when no data exists")
        void shouldReturnEmptyAnalyticsWhenNoData() {
            LocalDate startDate = LocalDate.now().minusDays(7);
            LocalDate endDate = LocalDate.now();

            when(analyticsRepository.findByWebsiteAndFormAndDateRange(websiteId, formId, startDate, endDate))
                    .thenReturn(Collections.emptyList());

            FormAnalyticsResponse result = formAnalyticsService.getFormAnalytics(websiteId, formId, startDate, endDate);

            assertThat(result).isNotNull();
            assertThat(result.getFormId()).isEqualTo(formId);
            assertThat(result.getTotalViews()).isEqualTo(0);
            assertThat(result.getTotalSubmissions()).isEqualTo(0);
            assertThat(result.getConversionRate()).isEqualTo(0.0);
        }

        @Test
        @DisplayName("Should calculate conversion and abandonment rates")
        void shouldCalculateRates() {
            LocalDate startDate = LocalDate.now().minusDays(7);
            LocalDate endDate = LocalDate.now();

            FormAnalytics analytics = FormAnalytics.builder()
                    .id(UUID.randomUUID())
                    .websiteId(websiteId)
                    .formId(formId)
                    .pageUrl("/contact")
                    .dateBucket(LocalDate.now())
                    .totalViews(1000)
                    .totalStarts(800)
                    .totalSubmissions(400)
                    .totalAbandons(400)
                    .avgTimeToComplete(90)
                    .fieldAnalytics(new ArrayList<>())
                    .dropOffPoints(new ArrayList<>())
                    .build();

            when(analyticsRepository.findByWebsiteAndFormAndDateRange(websiteId, formId, startDate, endDate))
                    .thenReturn(List.of(analytics));

            FormAnalyticsResponse result = formAnalyticsService.getFormAnalytics(websiteId, formId, startDate, endDate);

            assertThat(result.getStartRate()).isEqualTo(0.8); // 800/1000
            assertThat(result.getConversionRate()).isEqualTo(0.4); // 400/1000
            assertThat(result.getAbandonmentRate()).isEqualTo(0.5); // 400/800
        }
    }

    @Nested
    @DisplayName("getAvailableForms Tests")
    class GetAvailableFormsTests {

        @Test
        @DisplayName("Should return list of available forms")
        void shouldReturnAvailableForms() {
            List<String> forms = List.of("contact-form", "signup-form", "newsletter-form");

            when(analyticsRepository.findDistinctFormIdsByWebsite(websiteId))
                    .thenReturn(forms);

            List<String> result = formAnalyticsService.getAvailableForms(websiteId);

            assertThat(result).hasSize(3);
            assertThat(result).containsExactly("contact-form", "signup-form", "newsletter-form");
        }

        @Test
        @DisplayName("Should return empty list when no forms available")
        void shouldReturnEmptyListWhenNoForms() {
            when(analyticsRepository.findDistinctFormIdsByWebsite(websiteId))
                    .thenReturn(Collections.emptyList());

            List<String> result = formAnalyticsService.getAvailableForms(websiteId);

            assertThat(result).isEmpty();
        }
    }

    @Nested
    @DisplayName("getFormPerformanceSummary Tests")
    class GetFormPerformanceSummaryTests {

        @Test
        @DisplayName("Should return form performance summary")
        void shouldReturnPerformanceSummary() {
            LocalDate startDate = LocalDate.now().minusDays(7);
            LocalDate endDate = LocalDate.now();

            Object[] metrics = new Object[]{5000L, 2000L}; // totalViews, totalSubmissions

            when(analyticsRepository.sumMetricsByWebsiteAndDateRange(websiteId, startDate, endDate))
                    .thenReturn(metrics);

            Map<String, Object> result = formAnalyticsService.getFormPerformanceSummary(websiteId, startDate, endDate);

            assertThat(result).isNotNull();
            assertThat(result.get("totalViews")).isEqualTo(5000L);
            assertThat(result.get("totalSubmissions")).isEqualTo(2000L);
            assertThat(result.get("overallConversionRate")).isEqualTo(0.4); // 2000/5000
        }

        @Test
        @DisplayName("Should handle null metrics")
        void shouldHandleNullMetrics() {
            LocalDate startDate = LocalDate.now().minusDays(7);
            LocalDate endDate = LocalDate.now();

            Object[] metrics = new Object[]{null, null};

            when(analyticsRepository.sumMetricsByWebsiteAndDateRange(websiteId, startDate, endDate))
                    .thenReturn(metrics);

            Map<String, Object> result = formAnalyticsService.getFormPerformanceSummary(websiteId, startDate, endDate);

            assertThat(result).isNotNull();
            assertThat(result.get("totalViews")).isEqualTo(0L);
            assertThat(result.get("totalSubmissions")).isEqualTo(0L);
            assertThat(result.get("overallConversionRate")).isEqualTo(0.0);
        }
    }

    @Nested
    @DisplayName("aggregateEvents Tests")
    class AggregateEventsTests {

        @Test
        @DisplayName("Should aggregate events into form analytics")
        void shouldAggregateEventsIntoAnalytics() {
            List<FormEvent> events = List.of(
                    FormEvent.builder()
                            .id(UUID.randomUUID())
                            .organizationId(organizationId)
                            .websiteId(websiteId)
                            .formId(formId)
                            .visitorId("visitor-1")
                            .eventType(FormEventType.VIEW)
                            .pageUrl("/contact")
                            .build(),
                    FormEvent.builder()
                            .id(UUID.randomUUID())
                            .organizationId(organizationId)
                            .websiteId(websiteId)
                            .formId(formId)
                            .visitorId("visitor-1")
                            .eventType(FormEventType.START)
                            .pageUrl("/contact")
                            .build(),
                    FormEvent.builder()
                            .id(UUID.randomUUID())
                            .organizationId(organizationId)
                            .websiteId(websiteId)
                            .formId(formId)
                            .visitorId("visitor-1")
                            .eventType(FormEventType.SUBMIT)
                            .timeSpent(60)
                            .pageUrl("/contact")
                            .build()
            );

            when(eventRepository.findAll()).thenReturn(events);
            when(analyticsRepository.findByWebsiteIdAndFormIdAndDateBucket(any(), any(), any()))
                    .thenReturn(Optional.empty());
            when(analyticsRepository.save(any(FormAnalytics.class))).thenAnswer(inv -> inv.getArgument(0));

            formAnalyticsService.aggregateEvents();

            verify(analyticsRepository).save(argThat(analytics ->
                    analytics.getTotalViews() == 1 &&
                    analytics.getTotalStarts() == 1 &&
                    analytics.getTotalSubmissions() == 1
            ));
        }

        @Test
        @DisplayName("Should update existing analytics record")
        void shouldUpdateExistingAnalytics() {
            FormEvent event = FormEvent.builder()
                    .id(UUID.randomUUID())
                    .organizationId(organizationId)
                    .websiteId(websiteId)
                    .formId(formId)
                    .visitorId("visitor-1")
                    .eventType(FormEventType.VIEW)
                    .pageUrl("/contact")
                    .build();

            FormAnalytics existingAnalytics = FormAnalytics.builder()
                    .id(UUID.randomUUID())
                    .organizationId(organizationId)
                    .websiteId(websiteId)
                    .formId(formId)
                    .totalViews(100)
                    .totalStarts(80)
                    .totalSubmissions(60)
                    .totalAbandons(20)
                    .fieldAnalytics(new ArrayList<>())
                    .dropOffPoints(new ArrayList<>())
                    .build();

            when(eventRepository.findAll()).thenReturn(List.of(event));
            when(analyticsRepository.findByWebsiteIdAndFormIdAndDateBucket(any(), any(), any()))
                    .thenReturn(Optional.of(existingAnalytics));
            when(analyticsRepository.save(any(FormAnalytics.class))).thenAnswer(inv -> inv.getArgument(0));

            formAnalyticsService.aggregateEvents();

            verify(analyticsRepository).save(argThat(analytics ->
                    analytics.getTotalViews() == 101 // 100 + 1
            ));
        }

        @Test
        @DisplayName("Should calculate field analytics")
        void shouldCalculateFieldAnalytics() {
            List<FormEvent> events = List.of(
                    FormEvent.builder()
                            .id(UUID.randomUUID())
                            .organizationId(organizationId)
                            .websiteId(websiteId)
                            .formId(formId)
                            .visitorId("visitor-1")
                            .eventType(FormEventType.FIELD_FOCUS)
                            .fieldName("email")
                            .fieldType("email")
                            .pageUrl("/contact")
                            .build(),
                    FormEvent.builder()
                            .id(UUID.randomUUID())
                            .organizationId(organizationId)
                            .websiteId(websiteId)
                            .formId(formId)
                            .visitorId("visitor-1")
                            .eventType(FormEventType.FIELD_BLUR)
                            .fieldName("email")
                            .fieldType("email")
                            .timeSpent(10)
                            .pageUrl("/contact")
                            .build(),
                    FormEvent.builder()
                            .id(UUID.randomUUID())
                            .organizationId(organizationId)
                            .websiteId(websiteId)
                            .formId(formId)
                            .visitorId("visitor-1")
                            .eventType(FormEventType.FIELD_ERROR)
                            .fieldName("email")
                            .fieldType("email")
                            .errorMessage("Invalid format")
                            .pageUrl("/contact")
                            .build()
            );

            when(eventRepository.findAll()).thenReturn(events);
            when(analyticsRepository.findByWebsiteIdAndFormIdAndDateBucket(any(), any(), any()))
                    .thenReturn(Optional.empty());
            when(analyticsRepository.save(any(FormAnalytics.class))).thenAnswer(inv -> inv.getArgument(0));

            formAnalyticsService.aggregateEvents();

            verify(analyticsRepository).save(argThat(analytics -> {
                List<Map<String, Object>> fieldAnalytics = analytics.getFieldAnalytics();
                return !fieldAnalytics.isEmpty() &&
                       fieldAnalytics.get(0).get("name").equals("email");
            }));
        }
    }
}
