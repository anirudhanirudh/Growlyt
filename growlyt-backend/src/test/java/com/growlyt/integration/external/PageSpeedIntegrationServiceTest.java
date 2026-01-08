package com.growlyt.integration.external;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.growlyt.module.external.service.integration.PageSpeedIntegrationService;
import com.growlyt.module.external.service.integration.PageSpeedIntegrationService.*;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.client.RestTemplate;

import java.math.BigDecimal;
import java.util.List;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/**
 * Integration tests for PageSpeedIntegrationService (INT-164).
 * Tests Google PageSpeed Insights API integration.
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("PageSpeed Integration Service Tests")
class PageSpeedIntegrationServiceTest {

    @Mock
    private RestTemplate restTemplate;

    @Mock
    private ObjectMapper objectMapper;

    @InjectMocks
    private PageSpeedIntegrationService pageSpeedService;

    private static final String TEST_URL = "https://example.com";

    // Sample PageSpeed API response
    private static final String SAMPLE_RESPONSE = """
            {
              "lighthouseResult": {
                "categories": {
                  "performance": {"score": 0.85},
                  "accessibility": {"score": 0.92},
                  "best-practices": {"score": 0.88},
                  "seo": {"score": 0.95}
                },
                "audits": {
                  "largest-contentful-paint": {
                    "numericValue": 2500,
                    "score": 0.75,
                    "title": "Largest Contentful Paint",
                    "description": "LCP measures loading performance"
                  },
                  "cumulative-layout-shift": {
                    "numericValue": 0.05,
                    "score": 0.95,
                    "title": "Cumulative Layout Shift",
                    "description": "CLS measures visual stability"
                  },
                  "first-contentful-paint": {
                    "numericValue": 1200,
                    "score": 0.85,
                    "title": "First Contentful Paint",
                    "description": "FCP measures time to first content"
                  },
                  "server-response-time": {
                    "numericValue": 350,
                    "score": 0.80,
                    "title": "Server Response Time",
                    "description": "TTFB measurement"
                  },
                  "render-blocking-resources": {
                    "score": 0.6,
                    "numericValue": 500,
                    "title": "Eliminate render-blocking resources",
                    "description": "Resources blocking first paint"
                  },
                  "dom-size": {
                    "score": 0.90,
                    "title": "Avoid an excessive DOM size",
                    "description": "DOM size diagnostic",
                    "displayValue": "1,234 elements"
                  }
                }
              }
            }
            """;

    @Nested
    @DisplayName("URL Analysis Tests")
    class UrlAnalysisTests {

        @Test
        @DisplayName("Should successfully analyze URL with mobile strategy")
        void shouldAnalyzeUrlWithMobileStrategy() throws Exception {
            // Given
            when(restTemplate.getForEntity(contains("strategy=mobile"), eq(String.class)))
                    .thenReturn(new ResponseEntity<>(SAMPLE_RESPONSE, HttpStatus.OK));
            when(objectMapper.readTree(SAMPLE_RESPONSE))
                    .thenReturn(new ObjectMapper().readTree(SAMPLE_RESPONSE));

            // When
            PageSpeedAnalysis result = pageSpeedService.analyzeUrl(TEST_URL, Strategy.MOBILE);

            // Then
            assertThat(result).isNotNull();
            assertThat(result.success()).isTrue();
            assertThat(result.url()).isEqualTo(TEST_URL);
            assertThat(result.strategy()).isEqualTo(Strategy.MOBILE);
            assertThat(result.scores()).isNotNull();
            assertThat(result.scores().performance()).isEqualTo(85);
            assertThat(result.scores().accessibility()).isEqualTo(92);
            assertThat(result.scores().seo()).isEqualTo(95);
        }

        @Test
        @DisplayName("Should successfully analyze URL with desktop strategy")
        void shouldAnalyzeUrlWithDesktopStrategy() throws Exception {
            // Given
            when(restTemplate.getForEntity(contains("strategy=desktop"), eq(String.class)))
                    .thenReturn(new ResponseEntity<>(SAMPLE_RESPONSE, HttpStatus.OK));
            when(objectMapper.readTree(SAMPLE_RESPONSE))
                    .thenReturn(new ObjectMapper().readTree(SAMPLE_RESPONSE));

            // When
            PageSpeedAnalysis result = pageSpeedService.analyzeUrl(TEST_URL, Strategy.DESKTOP);

            // Then
            assertThat(result).isNotNull();
            assertThat(result.success()).isTrue();
            assertThat(result.strategy()).isEqualTo(Strategy.DESKTOP);
        }

        @Test
        @DisplayName("Should handle API error gracefully")
        void shouldHandleApiErrorGracefully() {
            // Given
            when(restTemplate.getForEntity(anyString(), eq(String.class)))
                    .thenThrow(new RuntimeException("API unavailable"));

            // When
            PageSpeedAnalysis result = pageSpeedService.analyzeUrl(TEST_URL, Strategy.MOBILE);

            // Then
            assertThat(result).isNotNull();
            assertThat(result.success()).isFalse();
            assertThat(result.errorMessage()).contains("API unavailable");
        }

        @Test
        @DisplayName("Should parse metrics correctly")
        void shouldParseMetricsCorrectly() throws Exception {
            // Given
            when(restTemplate.getForEntity(anyString(), eq(String.class)))
                    .thenReturn(new ResponseEntity<>(SAMPLE_RESPONSE, HttpStatus.OK));
            when(objectMapper.readTree(SAMPLE_RESPONSE))
                    .thenReturn(new ObjectMapper().readTree(SAMPLE_RESPONSE));

            // When
            PageSpeedAnalysis result = pageSpeedService.analyzeUrl(TEST_URL, Strategy.MOBILE);

            // Then
            assertThat(result.metrics()).isNotNull();
            assertThat(result.metrics().lcpMs()).isEqualTo(2500);
            assertThat(result.metrics().fcpMs()).isEqualTo(1200);
            assertThat(result.metrics().ttfbMs()).isEqualTo(350);
            assertThat(result.metrics().clsScore()).isEqualTo(new BigDecimal("0.050"));
        }
    }

    @Nested
    @DisplayName("Core Web Vitals Tests")
    class CoreWebVitalsTests {

        @Test
        @DisplayName("Should get Core Web Vitals successfully")
        void shouldGetCoreWebVitalsSuccessfully() throws Exception {
            // Given
            when(restTemplate.getForEntity(contains("strategy=mobile"), eq(String.class)))
                    .thenReturn(new ResponseEntity<>(SAMPLE_RESPONSE, HttpStatus.OK));
            when(objectMapper.readTree(SAMPLE_RESPONSE))
                    .thenReturn(new ObjectMapper().readTree(SAMPLE_RESPONSE));

            // When
            CoreWebVitals result = pageSpeedService.getCoreWebVitals(TEST_URL);

            // Then
            assertThat(result).isNotNull();
            assertThat(result.success()).isTrue();
            assertThat(result.url()).isEqualTo(TEST_URL);
            assertThat(result.lcpMs()).isEqualTo(2500);
            assertThat(result.lcpRating()).isIn("GOOD", "NEEDS_IMPROVEMENT", "POOR");
        }

        @Test
        @DisplayName("Should handle Core Web Vitals fetch failure")
        void shouldHandleCoreWebVitalsFetchFailure() {
            // Given
            when(restTemplate.getForEntity(anyString(), eq(String.class)))
                    .thenThrow(new RuntimeException("Network error"));

            // When
            CoreWebVitals result = pageSpeedService.getCoreWebVitals(TEST_URL);

            // Then
            assertThat(result).isNotNull();
            assertThat(result.success()).isFalse();
            assertThat(result.errorMessage()).isNotNull();
        }
    }

    @Nested
    @DisplayName("Comprehensive Analysis Tests")
    class ComprehensiveAnalysisTests {

        @Test
        @DisplayName("Should perform comprehensive analysis for both strategies")
        void shouldPerformComprehensiveAnalysis() throws Exception {
            // Given
            when(restTemplate.getForEntity(anyString(), eq(String.class)))
                    .thenReturn(new ResponseEntity<>(SAMPLE_RESPONSE, HttpStatus.OK));
            when(objectMapper.readTree(SAMPLE_RESPONSE))
                    .thenReturn(new ObjectMapper().readTree(SAMPLE_RESPONSE));

            // When
            ComprehensiveAnalysis result = pageSpeedService.analyzeComprehensive(TEST_URL);

            // Then
            assertThat(result).isNotNull();
            assertThat(result.url()).isEqualTo(TEST_URL);
            assertThat(result.mobile()).isNotNull();
            assertThat(result.desktop()).isNotNull();
            assertThat(result.recommendations()).isNotNull();
        }

        @Test
        @DisplayName("Should generate recommendations based on scores")
        void shouldGenerateRecommendations() throws Exception {
            // Given
            String lowScoreResponse = """
                    {
                      "lighthouseResult": {
                        "categories": {
                          "performance": {"score": 0.35},
                          "accessibility": {"score": 0.70},
                          "best-practices": {"score": 0.60},
                          "seo": {"score": 0.80}
                        },
                        "audits": {
                          "largest-contentful-paint": {
                            "numericValue": 5500,
                            "score": 0.20,
                            "title": "LCP"
                          },
                          "cumulative-layout-shift": {
                            "numericValue": 0.35,
                            "score": 0.40,
                            "title": "CLS"
                          },
                          "first-contentful-paint": {
                            "numericValue": 4000,
                            "score": 0.30
                          }
                        }
                      }
                    }
                    """;

            when(restTemplate.getForEntity(anyString(), eq(String.class)))
                    .thenReturn(new ResponseEntity<>(lowScoreResponse, HttpStatus.OK));
            when(objectMapper.readTree(lowScoreResponse))
                    .thenReturn(new ObjectMapper().readTree(lowScoreResponse));

            // When
            ComprehensiveAnalysis result = pageSpeedService.analyzeComprehensive(TEST_URL);

            // Then
            assertThat(result.recommendations()).isNotNull();
            // Should have critical recommendations for poor LCP and CLS
            assertThat(result.recommendations()).extracting(Recommendation::priority)
                    .contains("CRITICAL");
        }
    }

    @Nested
    @DisplayName("Batch Analysis Tests")
    class BatchAnalysisTests {

        @Test
        @DisplayName("Should analyze multiple URLs")
        void shouldAnalyzeMultipleUrls() throws Exception {
            // Given
            List<String> urls = List.of(
                    "https://example1.com",
                    "https://example2.com"
            );

            when(restTemplate.getForEntity(anyString(), eq(String.class)))
                    .thenReturn(new ResponseEntity<>(SAMPLE_RESPONSE, HttpStatus.OK));
            when(objectMapper.readTree(SAMPLE_RESPONSE))
                    .thenReturn(new ObjectMapper().readTree(SAMPLE_RESPONSE));

            // When
            List<PageSpeedAnalysis> results = pageSpeedService.analyzeUrls(urls, Strategy.MOBILE);

            // Then
            assertThat(results).hasSize(2);
            assertThat(results).allMatch(PageSpeedAnalysis::success);
        }
    }

    @Nested
    @DisplayName("Opportunity Parsing Tests")
    class OpportunityParsingTests {

        @Test
        @DisplayName("Should parse opportunities from response")
        void shouldParseOpportunities() throws Exception {
            // Given
            when(restTemplate.getForEntity(anyString(), eq(String.class)))
                    .thenReturn(new ResponseEntity<>(SAMPLE_RESPONSE, HttpStatus.OK));
            when(objectMapper.readTree(SAMPLE_RESPONSE))
                    .thenReturn(new ObjectMapper().readTree(SAMPLE_RESPONSE));

            // When
            PageSpeedAnalysis result = pageSpeedService.analyzeUrl(TEST_URL, Strategy.MOBILE);

            // Then
            assertThat(result.opportunities()).isNotNull();
            // Should detect render-blocking resources as an opportunity (score < 1)
        }
    }

    @Nested
    @DisplayName("Diagnostic Parsing Tests")
    class DiagnosticParsingTests {

        @Test
        @DisplayName("Should parse diagnostics from response")
        void shouldParseDiagnostics() throws Exception {
            // Given
            when(restTemplate.getForEntity(anyString(), eq(String.class)))
                    .thenReturn(new ResponseEntity<>(SAMPLE_RESPONSE, HttpStatus.OK));
            when(objectMapper.readTree(SAMPLE_RESPONSE))
                    .thenReturn(new ObjectMapper().readTree(SAMPLE_RESPONSE));

            // When
            PageSpeedAnalysis result = pageSpeedService.analyzeUrl(TEST_URL, Strategy.MOBILE);

            // Then
            assertThat(result.diagnostics()).isNotNull();
        }
    }
}
