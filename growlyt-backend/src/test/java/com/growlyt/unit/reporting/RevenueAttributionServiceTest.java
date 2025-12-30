package com.growlyt.unit.reporting;

import com.growlyt.module.reporting.dto.RevenueAttributionResponse;
import com.growlyt.module.reporting.dto.RevenueOverviewResponse;
import com.growlyt.module.reporting.entity.AttributionModel;
import com.growlyt.module.reporting.entity.RevenueAttribution;
import com.growlyt.module.reporting.mapper.RevenueAttributionMapper;
import com.growlyt.module.reporting.repository.RevenueAttributionRepository;
import com.growlyt.module.reporting.service.RevenueAttributionService;
import jakarta.persistence.EntityNotFoundException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Instant;
import java.time.LocalDate;
import java.util.*;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/**
 * Unit tests for RevenueAttributionService.
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("RevenueAttributionService Tests")
class RevenueAttributionServiceTest {

    @Mock
    private RevenueAttributionRepository attributionRepository;
    @Mock
    private RevenueAttributionMapper attributionMapper;

    @InjectMocks
    private RevenueAttributionService revenueAttributionService;

    private UUID organizationId;
    private UUID attributionId;
    private UUID leadId;
    private UUID articleId1;
    private UUID articleId2;
    private RevenueAttribution sampleAttribution;
    private RevenueAttributionResponse sampleResponse;
    private List<Map<String, Object>> sampleTouchpoints;

    @BeforeEach
    void setUp() {
        organizationId = UUID.randomUUID();
        attributionId = UUID.randomUUID();
        leadId = UUID.randomUUID();
        articleId1 = UUID.randomUUID();
        articleId2 = UUID.randomUUID();

        sampleTouchpoints = List.of(
                Map.of(
                        "type", "content",
                        "entity_id", articleId1.toString(),
                        "title", "How to Improve SEO",
                        "timestamp", Instant.now().minusSeconds(86400).toString()
                ),
                Map.of(
                        "type", "content",
                        "entity_id", articleId2.toString(),
                        "title", "Advanced SEO Techniques",
                        "timestamp", Instant.now().toString()
                )
        );

        sampleAttribution = RevenueAttribution.builder()
                .id(attributionId)
                .organizationId(organizationId)
                .leadId(leadId)
                .dealId("deal-123")
                .dealValue(BigDecimal.valueOf(10000))
                .dealClosedAt(Instant.now())
                .attributionModel(AttributionModel.LINEAR)
                .touchpoints(sampleTouchpoints)
                .firstTouchContentId(articleId1)
                .lastTouchContentId(articleId2)
                .attributedContent(List.of(
                        Map.of("article_id", articleId1.toString(), "weight", BigDecimal.valueOf(0.5), "value", BigDecimal.valueOf(5000)),
                        Map.of("article_id", articleId2.toString(), "weight", BigDecimal.valueOf(0.5), "value", BigDecimal.valueOf(5000))
                ))
                .createdAt(Instant.now())
                .build();

        sampleResponse = RevenueAttributionResponse.builder()
                .id(attributionId)
                .organizationId(organizationId)
                .leadId(leadId)
                .dealId("deal-123")
                .dealValue(BigDecimal.valueOf(10000))
                .dealClosedAt(Instant.now())
                .attributionModel(AttributionModel.LINEAR)
                .firstTouchContentId(articleId1)
                .lastTouchContentId(articleId2)
                .build();
    }

    @Nested
    @DisplayName("recordAttribution Tests")
    class RecordAttributionTests {

        @Test
        @DisplayName("Should record attribution with LINEAR model")
        void shouldRecordAttributionWithLinearModel() {
            // Arrange
            when(attributionRepository.save(any(RevenueAttribution.class))).thenReturn(sampleAttribution);
            when(attributionMapper.toResponse(any(RevenueAttribution.class))).thenReturn(sampleResponse);

            // Act
            RevenueAttributionResponse result = revenueAttributionService.recordAttribution(
                    organizationId,
                    leadId,
                    "deal-123",
                    BigDecimal.valueOf(10000),
                    Instant.now(),
                    sampleTouchpoints,
                    AttributionModel.LINEAR
            );

            // Assert
            assertThat(result).isNotNull();
            assertThat(result.getDealValue()).isEqualTo(BigDecimal.valueOf(10000));
            verify(attributionRepository).save(any(RevenueAttribution.class));
        }

        @Test
        @DisplayName("Should record attribution with FIRST_TOUCH model")
        void shouldRecordAttributionWithFirstTouchModel() {
            // Arrange
            when(attributionRepository.save(any(RevenueAttribution.class))).thenReturn(sampleAttribution);
            when(attributionMapper.toResponse(any(RevenueAttribution.class))).thenReturn(sampleResponse);

            // Act
            RevenueAttributionResponse result = revenueAttributionService.recordAttribution(
                    organizationId,
                    leadId,
                    "deal-123",
                    BigDecimal.valueOf(10000),
                    Instant.now(),
                    sampleTouchpoints,
                    AttributionModel.FIRST_TOUCH
            );

            // Assert
            assertThat(result).isNotNull();
            verify(attributionRepository).save(argThat(attr ->
                    attr.getAttributionModel() == AttributionModel.FIRST_TOUCH
            ));
        }

        @Test
        @DisplayName("Should record attribution with LAST_TOUCH model")
        void shouldRecordAttributionWithLastTouchModel() {
            // Arrange
            when(attributionRepository.save(any(RevenueAttribution.class))).thenReturn(sampleAttribution);
            when(attributionMapper.toResponse(any(RevenueAttribution.class))).thenReturn(sampleResponse);

            // Act
            RevenueAttributionResponse result = revenueAttributionService.recordAttribution(
                    organizationId,
                    leadId,
                    "deal-123",
                    BigDecimal.valueOf(10000),
                    Instant.now(),
                    sampleTouchpoints,
                    AttributionModel.LAST_TOUCH
            );

            // Assert
            assertThat(result).isNotNull();
            verify(attributionRepository).save(argThat(attr ->
                    attr.getAttributionModel() == AttributionModel.LAST_TOUCH
            ));
        }

        @Test
        @DisplayName("Should record attribution with TIME_DECAY model")
        void shouldRecordAttributionWithTimeDecayModel() {
            // Arrange
            when(attributionRepository.save(any(RevenueAttribution.class))).thenReturn(sampleAttribution);
            when(attributionMapper.toResponse(any(RevenueAttribution.class))).thenReturn(sampleResponse);

            // Act
            RevenueAttributionResponse result = revenueAttributionService.recordAttribution(
                    organizationId,
                    leadId,
                    "deal-123",
                    BigDecimal.valueOf(10000),
                    Instant.now(),
                    sampleTouchpoints,
                    AttributionModel.TIME_DECAY
            );

            // Assert
            assertThat(result).isNotNull();
            verify(attributionRepository).save(argThat(attr ->
                    attr.getAttributionModel() == AttributionModel.TIME_DECAY
            ));
        }

        @Test
        @DisplayName("Should throw exception when touchpoints are empty")
        void shouldThrowExceptionWhenTouchpointsEmpty() {
            // Act & Assert
            assertThatThrownBy(() -> revenueAttributionService.recordAttribution(
                    organizationId,
                    leadId,
                    "deal-123",
                    BigDecimal.valueOf(10000),
                    Instant.now(),
                    List.of(),
                    AttributionModel.LINEAR
            ))
                    .isInstanceOf(IllegalArgumentException.class)
                    .hasMessageContaining("At least one touchpoint is required");
        }

        @Test
        @DisplayName("Should throw exception when touchpoints are null")
        void shouldThrowExceptionWhenTouchpointsNull() {
            // Act & Assert
            assertThatThrownBy(() -> revenueAttributionService.recordAttribution(
                    organizationId,
                    leadId,
                    "deal-123",
                    BigDecimal.valueOf(10000),
                    Instant.now(),
                    null,
                    AttributionModel.LINEAR
            ))
                    .isInstanceOf(IllegalArgumentException.class)
                    .hasMessageContaining("At least one touchpoint is required");
        }

        @Test
        @DisplayName("Should use current time when dealClosedAt is null")
        void shouldUseCurrentTimeWhenDealClosedAtIsNull() {
            // Arrange
            when(attributionRepository.save(any(RevenueAttribution.class))).thenReturn(sampleAttribution);
            when(attributionMapper.toResponse(any(RevenueAttribution.class))).thenReturn(sampleResponse);

            // Act
            revenueAttributionService.recordAttribution(
                    organizationId,
                    leadId,
                    "deal-123",
                    BigDecimal.valueOf(10000),
                    null,
                    sampleTouchpoints,
                    AttributionModel.LINEAR
            );

            // Assert
            verify(attributionRepository).save(argThat(attr ->
                    attr.getDealClosedAt() != null
            ));
        }
    }

    @Nested
    @DisplayName("getAttribution Tests")
    class GetAttributionTests {

        @Test
        @DisplayName("Should return attribution by ID")
        void shouldReturnAttributionById() {
            // Arrange
            when(attributionRepository.findById(attributionId)).thenReturn(Optional.of(sampleAttribution));
            when(attributionMapper.toResponse(sampleAttribution)).thenReturn(sampleResponse);

            // Act
            RevenueAttributionResponse result = revenueAttributionService.getAttribution(attributionId);

            // Assert
            assertThat(result).isNotNull();
            assertThat(result.getId()).isEqualTo(attributionId);
        }

        @Test
        @DisplayName("Should throw EntityNotFoundException for non-existent attribution")
        void shouldThrowExceptionForNonExistentAttribution() {
            // Arrange
            when(attributionRepository.findById(attributionId)).thenReturn(Optional.empty());

            // Act & Assert
            assertThatThrownBy(() -> revenueAttributionService.getAttribution(attributionId))
                    .isInstanceOf(EntityNotFoundException.class)
                    .hasMessageContaining("Attribution not found");
        }
    }

    @Nested
    @DisplayName("getAttributions Tests")
    class GetAttributionsTests {

        @Test
        @DisplayName("Should return paginated attributions")
        void shouldReturnPaginatedAttributions() {
            // Arrange
            Pageable pageable = PageRequest.of(0, 10);
            Page<RevenueAttribution> page = new PageImpl<>(List.of(sampleAttribution), pageable, 1);

            when(attributionRepository.findByOrganizationId(organizationId, pageable)).thenReturn(page);
            when(attributionMapper.toResponse(sampleAttribution)).thenReturn(sampleResponse);

            // Act
            Page<RevenueAttributionResponse> result = revenueAttributionService.getAttributions(
                    organizationId, pageable);

            // Assert
            assertThat(result).isNotNull();
            assertThat(result.getContent()).hasSize(1);
            assertThat(result.getTotalElements()).isEqualTo(1);
        }
    }

    @Nested
    @DisplayName("getAttributionsForLead Tests")
    class GetAttributionsForLeadTests {

        @Test
        @DisplayName("Should return attributions for lead")
        void shouldReturnAttributionsForLead() {
            // Arrange
            when(attributionRepository.findByLeadId(leadId)).thenReturn(List.of(sampleAttribution));
            when(attributionMapper.toResponse(sampleAttribution)).thenReturn(sampleResponse);

            // Act
            List<RevenueAttributionResponse> result = revenueAttributionService.getAttributionsForLead(leadId);

            // Assert
            assertThat(result).isNotNull();
            assertThat(result).hasSize(1);
        }
    }

    @Nested
    @DisplayName("getAttributionsForContent Tests")
    class GetAttributionsForContentTests {

        @Test
        @DisplayName("Should return attributions for content")
        void shouldReturnAttributionsForContent() {
            // Arrange
            when(attributionRepository.findByFirstTouchContentId(articleId1)).thenReturn(List.of(sampleAttribution));
            when(attributionRepository.findByLastTouchContentId(articleId1)).thenReturn(List.of());
            when(attributionMapper.toResponse(sampleAttribution)).thenReturn(sampleResponse);

            // Act
            List<RevenueAttributionResponse> result = revenueAttributionService.getAttributionsForContent(articleId1);

            // Assert
            assertThat(result).isNotNull();
            assertThat(result).hasSize(1);
        }

        @Test
        @DisplayName("Should remove duplicates when content is both first and last touch")
        void shouldRemoveDuplicates() {
            // Arrange - same attribution returned for both queries
            when(attributionRepository.findByFirstTouchContentId(articleId1)).thenReturn(List.of(sampleAttribution));
            when(attributionRepository.findByLastTouchContentId(articleId1)).thenReturn(List.of(sampleAttribution));
            when(attributionMapper.toResponse(sampleAttribution)).thenReturn(sampleResponse);

            // Act
            List<RevenueAttributionResponse> result = revenueAttributionService.getAttributionsForContent(articleId1);

            // Assert
            assertThat(result).hasSize(1);
        }
    }

    @Nested
    @DisplayName("getRevenueOverview Tests")
    class GetRevenueOverviewTests {

        @Test
        @DisplayName("Should return revenue overview")
        void shouldReturnRevenueOverview() {
            // Arrange
            LocalDate startDate = LocalDate.now().minusDays(30);
            LocalDate endDate = LocalDate.now();

            when(attributionRepository.sumRevenueByDateRange(eq(organizationId), any(Instant.class), any(Instant.class)))
                    .thenReturn(BigDecimal.valueOf(100000))
                    .thenReturn(BigDecimal.valueOf(80000));
            when(attributionRepository.countDealsByDateRange(eq(organizationId), any(Instant.class), any(Instant.class)))
                    .thenReturn(10L);
            when(attributionRepository.avgDealValueByDateRange(eq(organizationId), any(Instant.class), any(Instant.class)))
                    .thenReturn(BigDecimal.valueOf(10000));
            when(attributionRepository.sumRevenueByFirstTouchContent(eq(organizationId), any(Instant.class), any(Instant.class), any(Pageable.class)))
                    .thenReturn(List.of(new Object[]{articleId1, BigDecimal.valueOf(50000)}));
            when(attributionRepository.findByDateRange(eq(organizationId), any(Instant.class), any(Instant.class)))
                    .thenReturn(List.of(sampleAttribution));

            // Act
            RevenueOverviewResponse result = revenueAttributionService.getRevenueOverview(
                    organizationId, startDate, endDate);

            // Assert
            assertThat(result).isNotNull();
            assertThat(result.getTotalRevenue()).isEqualTo(BigDecimal.valueOf(100000));
            assertThat(result.getDealsCount()).isEqualTo(10);
            assertThat(result.getTopContentByRevenue()).hasSize(1);
        }

        @Test
        @DisplayName("Should handle zero revenue gracefully")
        void shouldHandleZeroRevenueGracefully() {
            // Arrange
            LocalDate startDate = LocalDate.now().minusDays(30);
            LocalDate endDate = LocalDate.now();

            when(attributionRepository.sumRevenueByDateRange(eq(organizationId), any(Instant.class), any(Instant.class)))
                    .thenReturn(null);
            when(attributionRepository.countDealsByDateRange(eq(organizationId), any(Instant.class), any(Instant.class)))
                    .thenReturn(0L);
            when(attributionRepository.avgDealValueByDateRange(eq(organizationId), any(Instant.class), any(Instant.class)))
                    .thenReturn(null);
            when(attributionRepository.sumRevenueByFirstTouchContent(eq(organizationId), any(Instant.class), any(Instant.class), any(Pageable.class)))
                    .thenReturn(List.of());
            when(attributionRepository.findByDateRange(eq(organizationId), any(Instant.class), any(Instant.class)))
                    .thenReturn(List.of());

            // Act
            RevenueOverviewResponse result = revenueAttributionService.getRevenueOverview(
                    organizationId, startDate, endDate);

            // Assert
            assertThat(result).isNotNull();
            assertThat(result.getTotalRevenue()).isEqualTo(BigDecimal.ZERO);
            assertThat(result.getAvgDealValue()).isEqualTo(BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP));
        }

        @Test
        @DisplayName("Should calculate change percentage correctly")
        void shouldCalculateChangePercentageCorrectly() {
            // Arrange
            LocalDate startDate = LocalDate.now().minusDays(30);
            LocalDate endDate = LocalDate.now();

            // Current period: 100000, Previous period: 80000
            // Change: 20000, Percentage: 25%
            when(attributionRepository.sumRevenueByDateRange(eq(organizationId), any(Instant.class), any(Instant.class)))
                    .thenReturn(BigDecimal.valueOf(100000))
                    .thenReturn(BigDecimal.valueOf(80000));
            when(attributionRepository.countDealsByDateRange(eq(organizationId), any(Instant.class), any(Instant.class)))
                    .thenReturn(10L);
            when(attributionRepository.avgDealValueByDateRange(eq(organizationId), any(Instant.class), any(Instant.class)))
                    .thenReturn(BigDecimal.valueOf(10000));
            when(attributionRepository.sumRevenueByFirstTouchContent(eq(organizationId), any(Instant.class), any(Instant.class), any(Pageable.class)))
                    .thenReturn(List.of());
            when(attributionRepository.findByDateRange(eq(organizationId), any(Instant.class), any(Instant.class)))
                    .thenReturn(List.of());

            // Act
            RevenueOverviewResponse result = revenueAttributionService.getRevenueOverview(
                    organizationId, startDate, endDate);

            // Assert
            assertThat(result.getRevenueChange()).isEqualTo(BigDecimal.valueOf(20000));
            assertThat(result.getChangePercentage().doubleValue()).isCloseTo(25.0, org.assertj.core.data.Offset.offset(0.1));
        }
    }

    @Nested
    @DisplayName("recalculateAttribution Tests")
    class RecalculateAttributionTests {

        @Test
        @DisplayName("Should recalculate attribution with new model")
        void shouldRecalculateAttributionWithNewModel() {
            // Arrange
            when(attributionRepository.findById(attributionId)).thenReturn(Optional.of(sampleAttribution));
            when(attributionRepository.save(any(RevenueAttribution.class))).thenReturn(sampleAttribution);
            when(attributionMapper.toResponse(any(RevenueAttribution.class))).thenReturn(sampleResponse);

            // Act
            RevenueAttributionResponse result = revenueAttributionService.recalculateAttribution(
                    attributionId, AttributionModel.FIRST_TOUCH);

            // Assert
            assertThat(result).isNotNull();
            verify(attributionRepository).save(argThat(attr ->
                    attr.getAttributionModel() == AttributionModel.FIRST_TOUCH
            ));
        }

        @Test
        @DisplayName("Should throw EntityNotFoundException for non-existent attribution")
        void shouldThrowExceptionForNonExistentAttribution() {
            // Arrange
            when(attributionRepository.findById(attributionId)).thenReturn(Optional.empty());

            // Act & Assert
            assertThatThrownBy(() -> revenueAttributionService.recalculateAttribution(
                    attributionId, AttributionModel.FIRST_TOUCH))
                    .isInstanceOf(EntityNotFoundException.class)
                    .hasMessageContaining("Attribution not found");
        }
    }
}
