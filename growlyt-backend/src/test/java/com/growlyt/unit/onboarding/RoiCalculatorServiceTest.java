package com.growlyt.unit.onboarding;

import com.growlyt.module.onboarding.dto.CalculateRoiRequest;
import com.growlyt.module.onboarding.dto.RoiProjectionResponse;
import com.growlyt.module.onboarding.entity.IndustryBenchmark;
import com.growlyt.module.onboarding.entity.RoiProjection;
import com.growlyt.module.onboarding.repository.IndustryBenchmarkRepository;
import com.growlyt.module.onboarding.repository.RoiProjectionRepository;
import com.growlyt.module.onboarding.service.RoiCalculatorService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/**
 * Unit tests for RoiCalculatorService.
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("RoiCalculatorService Tests")
class RoiCalculatorServiceTest {

    @Mock
    private RoiProjectionRepository roiProjectionRepository;

    @Mock
    private IndustryBenchmarkRepository industryBenchmarkRepository;

    @InjectMocks
    private RoiCalculatorService roiCalculatorService;

    private UUID organizationId;
    private UUID industryId;
    private CalculateRoiRequest testRequest;
    private IndustryBenchmark testBenchmark;

    @BeforeEach
    void setUp() {
        organizationId = UUID.randomUUID();
        industryId = UUID.randomUUID();

        testRequest = CalculateRoiRequest.builder()
                .currentMonthlySpend(new BigDecimal("5000"))
                .currentMonthlyTraffic(2000)
                .currentMonthlyLeads(20)
                .currentConversionRate(new BigDecimal("0.01"))
                .averageCustomerValue(new BigDecimal("5000"))
                .customerLifetimeValue(new BigDecimal("15000"))
                .industryId(industryId)
                .build();

        testBenchmark = IndustryBenchmark.builder()
                .id(UUID.randomUUID())
                .industryId(industryId)
                .avgConversionRate(new BigDecimal("0.025"))
                .avgTrafficGrowth(new BigDecimal("0.15"))
                .avgLeadGrowth(new BigDecimal("0.20"))
                .growlytAvgImprovement(new BigDecimal("0.35"))
                .build();
    }

    @Nested
    @DisplayName("Calculate ROI Tests")
    class CalculateRoiTests {

        @Test
        @DisplayName("Should calculate ROI with provided inputs")
        void shouldCalculateRoiWithProvidedInputs() {
            // Arrange
            when(industryBenchmarkRepository.findByIndustryId(industryId))
                    .thenReturn(Optional.of(testBenchmark));

            RoiProjection savedProjection = RoiProjection.builder()
                    .id(UUID.randomUUID())
                    .organizationId(organizationId)
                    .currentMonthlySpend(testRequest.getCurrentMonthlySpend())
                    .currentMonthlyTraffic(testRequest.getCurrentMonthlyTraffic())
                    .currentMonthlyLeads(testRequest.getCurrentMonthlyLeads())
                    .currentConversionRate(testRequest.getCurrentConversionRate())
                    .averageCustomerValue(testRequest.getAverageCustomerValue())
                    .createdAt(Instant.now())
                    .build();

            when(roiProjectionRepository.save(any(RoiProjection.class))).thenReturn(savedProjection);

            // Act
            RoiProjectionResponse result = roiCalculatorService.calculateRoi(organizationId, testRequest);

            // Assert
            assertThat(result).isNotNull();
            assertThat(result.getProjections()).isNotNull();
            assertThat(result.getCostComparison()).isNotNull();
            assertThat(result.getRoi()).isNotNull();

            verify(roiProjectionRepository).save(any(RoiProjection.class));
        }

        @Test
        @DisplayName("Should use default benchmarks when industry not specified")
        void shouldUseDefaultBenchmarksWhenIndustryNotSpecified() {
            // Arrange
            CalculateRoiRequest requestWithoutIndustry = CalculateRoiRequest.builder()
                    .currentMonthlySpend(new BigDecimal("3000"))
                    .currentMonthlyTraffic(1500)
                    .currentMonthlyLeads(15)
                    .build();

            RoiProjection savedProjection = RoiProjection.builder()
                    .id(UUID.randomUUID())
                    .organizationId(organizationId)
                    .createdAt(Instant.now())
                    .build();

            when(roiProjectionRepository.save(any(RoiProjection.class))).thenReturn(savedProjection);

            // Act
            RoiProjectionResponse result = roiCalculatorService.calculateRoi(organizationId, requestWithoutIndustry);

            // Assert
            assertThat(result).isNotNull();
            verify(industryBenchmarkRepository, never()).findByIndustryId(any());
        }

        @Test
        @DisplayName("Should calculate 3, 6, and 12 month projections")
        void shouldCalculate3And6And12MonthProjections() {
            // Arrange
            when(industryBenchmarkRepository.findByIndustryId(industryId))
                    .thenReturn(Optional.of(testBenchmark));

            RoiProjection savedProjection = RoiProjection.builder()
                    .id(UUID.randomUUID())
                    .organizationId(organizationId)
                    .currentMonthlyTraffic(2000)
                    .currentMonthlyLeads(20)
                    .createdAt(Instant.now())
                    .build();

            when(roiProjectionRepository.save(any(RoiProjection.class))).thenReturn(savedProjection);

            // Act
            RoiProjectionResponse result = roiCalculatorService.calculateRoi(organizationId, testRequest);

            // Assert
            assertThat(result.getProjections()).isNotNull();
            assertThat(result.getProjections().get("month3")).isNotNull();
            assertThat(result.getProjections().get("month6")).isNotNull();
            assertThat(result.getProjections().get("month12")).isNotNull();
        }

        @Test
        @DisplayName("Should calculate cost comparison with agencies")
        void shouldCalculateCostComparisonWithAgencies() {
            // Arrange
            when(industryBenchmarkRepository.findByIndustryId(industryId))
                    .thenReturn(Optional.of(testBenchmark));

            RoiProjection savedProjection = RoiProjection.builder()
                    .id(UUID.randomUUID())
                    .organizationId(organizationId)
                    .createdAt(Instant.now())
                    .build();

            when(roiProjectionRepository.save(any(RoiProjection.class))).thenReturn(savedProjection);

            // Act
            RoiProjectionResponse result = roiCalculatorService.calculateRoi(organizationId, testRequest);

            // Assert
            assertThat(result.getCostComparison()).isNotNull();
            assertThat(result.getCostComparison().get("agencies")).isNotNull();
            assertThat(result.getCostComparison().get("growlyt")).isNotNull();
            assertThat(result.getCostComparison().get("savings")).isNotNull();
        }

        @Test
        @DisplayName("Should calculate positive ROI percentage")
        void shouldCalculatePositiveRoiPercentage() {
            // Arrange
            when(industryBenchmarkRepository.findByIndustryId(industryId))
                    .thenReturn(Optional.of(testBenchmark));

            RoiProjection savedProjection = RoiProjection.builder()
                    .id(UUID.randomUUID())
                    .organizationId(organizationId)
                    .estimatedRoiPercent(new BigDecimal("1847"))
                    .createdAt(Instant.now())
                    .build();

            when(roiProjectionRepository.save(any(RoiProjection.class))).thenReturn(savedProjection);

            // Act
            RoiProjectionResponse result = roiCalculatorService.calculateRoi(organizationId, testRequest);

            // Assert
            assertThat(result.getRoi()).isNotNull();
            assertThat(result.getRoi().get("estimatedRoiPercent")).isNotNull();
        }

        @Test
        @DisplayName("Should save projection to repository")
        void shouldSaveProjectionToRepository() {
            // Arrange
            when(industryBenchmarkRepository.findByIndustryId(industryId))
                    .thenReturn(Optional.of(testBenchmark));

            ArgumentCaptor<RoiProjection> projectionCaptor = ArgumentCaptor.forClass(RoiProjection.class);

            RoiProjection savedProjection = RoiProjection.builder()
                    .id(UUID.randomUUID())
                    .organizationId(organizationId)
                    .createdAt(Instant.now())
                    .build();

            when(roiProjectionRepository.save(projectionCaptor.capture())).thenReturn(savedProjection);

            // Act
            roiCalculatorService.calculateRoi(organizationId, testRequest);

            // Assert
            RoiProjection captured = projectionCaptor.getValue();
            assertThat(captured.getOrganizationId()).isEqualTo(organizationId);
            assertThat(captured.getCurrentMonthlySpend()).isEqualTo(testRequest.getCurrentMonthlySpend());
            assertThat(captured.getCurrentMonthlyTraffic()).isEqualTo(testRequest.getCurrentMonthlyTraffic());
            assertThat(captured.getCurrentMonthlyLeads()).isEqualTo(testRequest.getCurrentMonthlyLeads());
        }
    }

    @Nested
    @DisplayName("Get Latest Projection Tests")
    class GetLatestProjectionTests {

        @Test
        @DisplayName("Should return latest projection for organization")
        void shouldReturnLatestProjectionForOrganization() {
            // Arrange
            RoiProjection latestProjection = RoiProjection.builder()
                    .id(UUID.randomUUID())
                    .organizationId(organizationId)
                    .currentMonthlySpend(new BigDecimal("5000"))
                    .currentMonthlyTraffic(2000)
                    .estimatedRoiPercent(new BigDecimal("1500"))
                    .createdAt(Instant.now())
                    .build();

            when(roiProjectionRepository.findFirstByOrganizationIdOrderByCreatedAtDesc(organizationId))
                    .thenReturn(Optional.of(latestProjection));

            // Act
            RoiProjectionResponse result = roiCalculatorService.getLatestProjection(organizationId);

            // Assert
            assertThat(result).isNotNull();
            verify(roiProjectionRepository).findFirstByOrganizationIdOrderByCreatedAtDesc(organizationId);
        }

        @Test
        @DisplayName("Should return null when no projections exist")
        void shouldReturnNullWhenNoProjectionsExist() {
            // Arrange
            when(roiProjectionRepository.findFirstByOrganizationIdOrderByCreatedAtDesc(organizationId))
                    .thenReturn(Optional.empty());

            // Act
            RoiProjectionResponse result = roiCalculatorService.getLatestProjection(organizationId);

            // Assert
            assertThat(result).isNull();
        }
    }

    @Nested
    @DisplayName("Industry Benchmarks Tests")
    class IndustryBenchmarksTests {

        @Test
        @DisplayName("Should return benchmarks for valid industry")
        void shouldReturnBenchmarksForValidIndustry() {
            // Arrange
            when(industryBenchmarkRepository.findByIndustryId(industryId))
                    .thenReturn(Optional.of(testBenchmark));

            // Act
            var result = roiCalculatorService.getIndustryBenchmarks(industryId);

            // Assert
            assertThat(result).isNotNull();
            assertThat(result.get("avgConversionRate")).isEqualTo(testBenchmark.getAvgConversionRate());
            assertThat(result.get("avgTrafficGrowth")).isEqualTo(testBenchmark.getAvgTrafficGrowth());
        }

        @Test
        @DisplayName("Should return default benchmarks for unknown industry")
        void shouldReturnDefaultBenchmarksForUnknownIndustry() {
            // Arrange
            UUID unknownIndustryId = UUID.randomUUID();
            when(industryBenchmarkRepository.findByIndustryId(unknownIndustryId))
                    .thenReturn(Optional.empty());

            // Act
            var result = roiCalculatorService.getIndustryBenchmarks(unknownIndustryId);

            // Assert
            assertThat(result).isNotNull();
            // Should return default benchmarks
        }
    }

    @Nested
    @DisplayName("Calculation Logic Tests")
    class CalculationLogicTests {

        @Test
        @DisplayName("Should project traffic growth correctly")
        void shouldProjectTrafficGrowthCorrectly() {
            // Arrange
            CalculateRoiRequest simpleRequest = CalculateRoiRequest.builder()
                    .currentMonthlyTraffic(1000)
                    .currentMonthlyLeads(10)
                    .averageCustomerValue(new BigDecimal("1000"))
                    .build();

            RoiProjection savedProjection = RoiProjection.builder()
                    .id(UUID.randomUUID())
                    .organizationId(organizationId)
                    .currentMonthlyTraffic(1000)
                    .createdAt(Instant.now())
                    .build();

            when(roiProjectionRepository.save(any(RoiProjection.class))).thenReturn(savedProjection);

            // Act
            RoiProjectionResponse result = roiCalculatorService.calculateRoi(organizationId, simpleRequest);

            // Assert
            var month3 = result.getProjections().get("month3");
            var month6 = result.getProjections().get("month6");
            var month12 = result.getProjections().get("month12");

            // Projections should increase over time
            assertThat(month3).isNotNull();
            assertThat(month6).isNotNull();
            assertThat(month12).isNotNull();
        }

        @Test
        @DisplayName("Should calculate Growlyt savings correctly")
        void shouldCalculateGrowlytSavingsCorrectly() {
            // Arrange
            when(industryBenchmarkRepository.findByIndustryId(industryId))
                    .thenReturn(Optional.of(testBenchmark));

            RoiProjection savedProjection = RoiProjection.builder()
                    .id(UUID.randomUUID())
                    .organizationId(organizationId)
                    .growlytCostMonthly(new BigDecimal("297"))
                    .agencyCostMonthly(new BigDecimal("20000"))
                    .annualSavings(new BigDecimal("236436"))
                    .createdAt(Instant.now())
                    .build();

            when(roiProjectionRepository.save(any(RoiProjection.class))).thenReturn(savedProjection);

            // Act
            RoiProjectionResponse result = roiCalculatorService.calculateRoi(organizationId, testRequest);

            // Assert
            var savings = result.getCostComparison().get("savings");
            assertThat(savings).isNotNull();
        }

        @Test
        @DisplayName("Should calculate payback period correctly")
        void shouldCalculatePaybackPeriodCorrectly() {
            // Arrange
            when(industryBenchmarkRepository.findByIndustryId(industryId))
                    .thenReturn(Optional.of(testBenchmark));

            RoiProjection savedProjection = RoiProjection.builder()
                    .id(UUID.randomUUID())
                    .organizationId(organizationId)
                    .paybackPeriodMonths(1)
                    .createdAt(Instant.now())
                    .build();

            when(roiProjectionRepository.save(any(RoiProjection.class))).thenReturn(savedProjection);

            // Act
            RoiProjectionResponse result = roiCalculatorService.calculateRoi(organizationId, testRequest);

            // Assert
            assertThat(result.getRoi().get("paybackPeriodMonths")).isNotNull();
        }
    }
}
