package com.growlyt.unit.cro;

import com.growlyt.common.exception.BusinessException;
import com.growlyt.common.exception.ResourceNotFoundException;
import com.growlyt.common.exception.ValidationException;
import com.growlyt.module.cro.dto.*;
import com.growlyt.module.cro.entity.*;
import com.growlyt.module.cro.repository.*;
import com.growlyt.module.cro.service.ExperimentService;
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
import java.time.Instant;
import java.util.*;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/**
 * Unit tests for ExperimentService.
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("ExperimentService Tests")
class ExperimentServiceTest {

    @Mock
    private ExperimentRepository experimentRepository;
    @Mock
    private ExperimentVariantRepository variantRepository;
    @Mock
    private ExperimentEventRepository eventRepository;
    @Mock
    private ExperimentResultRepository resultRepository;
    @Mock
    private VisitorVariantAssignmentRepository assignmentRepository;

    @InjectMocks
    private ExperimentService experimentService;

    private UUID organizationId;
    private UUID websiteId;
    private UUID experimentId;
    private UUID variantId;
    private UUID userId;
    private Experiment testExperiment;
    private ExperimentVariant controlVariant;
    private ExperimentVariant treatmentVariant;

    @BeforeEach
    void setUp() {
        organizationId = UUID.randomUUID();
        websiteId = UUID.randomUUID();
        experimentId = UUID.randomUUID();
        variantId = UUID.randomUUID();
        userId = UUID.randomUUID();

        controlVariant = ExperimentVariant.builder()
                .id(UUID.randomUUID())
                .name("Control")
                .isControl(true)
                .trafficWeight(50)
                .changes(new ArrayList<>())
                .build();

        treatmentVariant = ExperimentVariant.builder()
                .id(variantId)
                .name("Treatment A")
                .isControl(false)
                .trafficWeight(50)
                .changes(List.of(Map.of("type", "text", "selector", "#headline", "value", "New Headline")))
                .build();

        testExperiment = Experiment.builder()
                .id(experimentId)
                .organizationId(organizationId)
                .websiteId(websiteId)
                .name("Button Color Test")
                .description("Testing different button colors")
                .hypothesis("Red buttons will increase conversions")
                .experimentType(ExperimentType.AB)
                .targetPages(List.of("/pricing"))
                .trafficAllocation(100)
                .status(ExperimentStatus.DRAFT)
                .minSampleSize(1000)
                .confidenceLevel(new BigDecimal("0.95"))
                .primaryMetric("conversions")
                .autoWinner(false)
                .createdBy(userId)
                .variants(new ArrayList<>(List.of(controlVariant, treatmentVariant)))
                .build();
    }

    @Nested
    @DisplayName("getExperiments Tests")
    class GetExperimentsTests {

        @Test
        @DisplayName("Should return paginated experiments for organization")
        void shouldReturnPaginatedExperiments() {
            Pageable pageable = PageRequest.of(0, 10);
            Page<Experiment> experimentPage = new PageImpl<>(Collections.singletonList(testExperiment));

            when(experimentRepository.findByOrganizationIdOrderByCreatedAtDesc(organizationId, pageable))
                    .thenReturn(experimentPage);

            Page<ExperimentResponse> result = experimentService.getExperiments(organizationId, null, pageable);

            assertThat(result).isNotNull();
            assertThat(result.getContent()).hasSize(1);
            assertThat(result.getContent().get(0).getName()).isEqualTo("Button Color Test");
        }

        @Test
        @DisplayName("Should filter experiments by status")
        void shouldFilterExperimentsByStatus() {
            Pageable pageable = PageRequest.of(0, 10);
            Page<Experiment> experimentPage = new PageImpl<>(Collections.singletonList(testExperiment));

            when(experimentRepository.findByOrganizationIdAndStatusOrderByCreatedAtDesc(
                    organizationId, ExperimentStatus.DRAFT, pageable))
                    .thenReturn(experimentPage);

            Page<ExperimentResponse> result = experimentService.getExperiments(organizationId, ExperimentStatus.DRAFT, pageable);

            assertThat(result).isNotNull();
            assertThat(result.getContent()).hasSize(1);
            verify(experimentRepository).findByOrganizationIdAndStatusOrderByCreatedAtDesc(organizationId, ExperimentStatus.DRAFT, pageable);
        }
    }

    @Nested
    @DisplayName("getExperiment Tests")
    class GetExperimentTests {

        @Test
        @DisplayName("Should return experiment by ID")
        void shouldReturnExperimentById() {
            when(experimentRepository.findByIdAndOrganizationId(experimentId, organizationId))
                    .thenReturn(Optional.of(testExperiment));

            ExperimentResponse result = experimentService.getExperiment(organizationId, experimentId);

            assertThat(result).isNotNull();
            assertThat(result.getId()).isEqualTo(experimentId);
            assertThat(result.getName()).isEqualTo("Button Color Test");
            assertThat(result.getVariants()).hasSize(2);
        }

        @Test
        @DisplayName("Should throw ResourceNotFoundException for non-existent experiment")
        void shouldThrowExceptionForNonExistentExperiment() {
            when(experimentRepository.findByIdAndOrganizationId(experimentId, organizationId))
                    .thenReturn(Optional.empty());

            assertThatThrownBy(() -> experimentService.getExperiment(organizationId, experimentId))
                    .isInstanceOf(ResourceNotFoundException.class)
                    .hasMessageContaining("Experiment not found");
        }
    }

    @Nested
    @DisplayName("createExperiment Tests")
    class CreateExperimentTests {

        @Test
        @DisplayName("Should create experiment with valid data")
        void shouldCreateExperimentWithValidData() {
            CreateVariantRequest control = new CreateVariantRequest();
            control.setName("Control");
            control.setIsControl(true);
            control.setTrafficWeight(50);

            CreateVariantRequest treatment = new CreateVariantRequest();
            treatment.setName("Treatment");
            treatment.setIsControl(false);
            treatment.setTrafficWeight(50);

            CreateExperimentRequest request = new CreateExperimentRequest();
            request.setWebsiteId(websiteId);
            request.setName("New Experiment");
            request.setDescription("Test description");
            request.setHypothesis("Test hypothesis");
            request.setVariants(List.of(control, treatment));

            when(experimentRepository.save(any(Experiment.class))).thenAnswer(inv -> {
                Experiment exp = inv.getArgument(0);
                exp.setId(UUID.randomUUID());
                return exp;
            });

            ExperimentResponse result = experimentService.createExperiment(organizationId, userId, request);

            assertThat(result).isNotNull();
            assertThat(result.getName()).isEqualTo("New Experiment");
            assertThat(result.getStatus()).isEqualTo(ExperimentStatus.DRAFT);
            verify(experimentRepository).save(any(Experiment.class));
        }

        @Test
        @DisplayName("Should throw ValidationException when fewer than 2 variants")
        void shouldThrowExceptionForTooFewVariants() {
            CreateVariantRequest control = new CreateVariantRequest();
            control.setName("Control");
            control.setIsControl(true);
            control.setTrafficWeight(100);

            CreateExperimentRequest request = new CreateExperimentRequest();
            request.setWebsiteId(websiteId);
            request.setName("Invalid Experiment");
            request.setVariants(List.of(control));

            assertThatThrownBy(() -> experimentService.createExperiment(organizationId, userId, request))
                    .isInstanceOf(ValidationException.class)
                    .hasMessageContaining("At least 2 variants are required");
        }

        @Test
        @DisplayName("Should throw ValidationException when no control variant")
        void shouldThrowExceptionForNoControlVariant() {
            CreateVariantRequest variant1 = new CreateVariantRequest();
            variant1.setName("Variant 1");
            variant1.setIsControl(false);
            variant1.setTrafficWeight(50);

            CreateVariantRequest variant2 = new CreateVariantRequest();
            variant2.setName("Variant 2");
            variant2.setIsControl(false);
            variant2.setTrafficWeight(50);

            CreateExperimentRequest request = new CreateExperimentRequest();
            request.setWebsiteId(websiteId);
            request.setName("Invalid Experiment");
            request.setVariants(List.of(variant1, variant2));

            assertThatThrownBy(() -> experimentService.createExperiment(organizationId, userId, request))
                    .isInstanceOf(ValidationException.class)
                    .hasMessageContaining("Exactly one control variant is required");
        }

        @Test
        @DisplayName("Should throw ValidationException when traffic weights don't sum to 100")
        void shouldThrowExceptionForInvalidTrafficWeights() {
            CreateVariantRequest control = new CreateVariantRequest();
            control.setName("Control");
            control.setIsControl(true);
            control.setTrafficWeight(40);

            CreateVariantRequest treatment = new CreateVariantRequest();
            treatment.setName("Treatment");
            treatment.setIsControl(false);
            treatment.setTrafficWeight(40);

            CreateExperimentRequest request = new CreateExperimentRequest();
            request.setWebsiteId(websiteId);
            request.setName("Invalid Experiment");
            request.setVariants(List.of(control, treatment));

            assertThatThrownBy(() -> experimentService.createExperiment(organizationId, userId, request))
                    .isInstanceOf(ValidationException.class)
                    .hasMessageContaining("Traffic weights must sum to 100");
        }
    }

    @Nested
    @DisplayName("updateExperiment Tests")
    class UpdateExperimentTests {

        @Test
        @DisplayName("Should update experiment successfully")
        void shouldUpdateExperimentSuccessfully() {
            UpdateExperimentRequest request = new UpdateExperimentRequest();
            request.setName("Updated Name");
            request.setDescription("Updated description");

            when(experimentRepository.findByIdAndOrganizationId(experimentId, organizationId))
                    .thenReturn(Optional.of(testExperiment));
            when(experimentRepository.save(any(Experiment.class))).thenReturn(testExperiment);

            ExperimentResponse result = experimentService.updateExperiment(organizationId, experimentId, request);

            assertThat(result).isNotNull();
            verify(experimentRepository).save(any(Experiment.class));
        }

        @Test
        @DisplayName("Should throw BusinessException when updating running experiment")
        void shouldThrowExceptionWhenUpdatingRunningExperiment() {
            testExperiment.setStatus(ExperimentStatus.RUNNING);
            UpdateExperimentRequest request = new UpdateExperimentRequest();
            request.setName("Updated Name");

            when(experimentRepository.findByIdAndOrganizationId(experimentId, organizationId))
                    .thenReturn(Optional.of(testExperiment));

            assertThatThrownBy(() -> experimentService.updateExperiment(organizationId, experimentId, request))
                    .isInstanceOf(BusinessException.class)
                    .hasMessageContaining("Cannot update a running experiment");
        }
    }

    @Nested
    @DisplayName("startExperiment Tests")
    class StartExperimentTests {

        @Test
        @DisplayName("Should start experiment successfully")
        void shouldStartExperimentSuccessfully() {
            // Mock canStart to return true
            testExperiment.setVariants(new ArrayList<>(List.of(controlVariant, treatmentVariant)));

            when(experimentRepository.findByIdAndOrganizationId(experimentId, organizationId))
                    .thenReturn(Optional.of(testExperiment));
            when(experimentRepository.save(any(Experiment.class))).thenReturn(testExperiment);

            ExperimentResponse result = experimentService.startExperiment(organizationId, experimentId);

            assertThat(result).isNotNull();
            verify(experimentRepository).save(argThat(exp -> exp.getStatus() == ExperimentStatus.RUNNING));
        }

        @Test
        @DisplayName("Should throw BusinessException when experiment cannot start")
        void shouldThrowExceptionWhenCannotStart() {
            // Remove variants to make experiment invalid
            testExperiment.setVariants(new ArrayList<>());

            when(experimentRepository.findByIdAndOrganizationId(experimentId, organizationId))
                    .thenReturn(Optional.of(testExperiment));

            assertThatThrownBy(() -> experimentService.startExperiment(organizationId, experimentId))
                    .isInstanceOf(BusinessException.class)
                    .hasMessageContaining("cannot be started");
        }
    }

    @Nested
    @DisplayName("stopExperiment Tests")
    class StopExperimentTests {

        @Test
        @DisplayName("Should stop running experiment")
        void shouldStopRunningExperiment() {
            testExperiment.setStatus(ExperimentStatus.RUNNING);

            when(experimentRepository.findByIdAndOrganizationId(experimentId, organizationId))
                    .thenReturn(Optional.of(testExperiment));
            when(experimentRepository.save(any(Experiment.class))).thenReturn(testExperiment);

            ExperimentResponse result = experimentService.stopExperiment(organizationId, experimentId);

            assertThat(result).isNotNull();
            verify(experimentRepository).save(argThat(exp -> exp.getStatus() == ExperimentStatus.PAUSED));
        }

        @Test
        @DisplayName("Should throw BusinessException when experiment is not running")
        void shouldThrowExceptionWhenNotRunning() {
            testExperiment.setStatus(ExperimentStatus.DRAFT);

            when(experimentRepository.findByIdAndOrganizationId(experimentId, organizationId))
                    .thenReturn(Optional.of(testExperiment));

            assertThatThrownBy(() -> experimentService.stopExperiment(organizationId, experimentId))
                    .isInstanceOf(BusinessException.class)
                    .hasMessageContaining("not running");
        }
    }

    @Nested
    @DisplayName("declareWinner Tests")
    class DeclareWinnerTests {

        @Test
        @DisplayName("Should declare winner successfully")
        void shouldDeclareWinnerSuccessfully() {
            testExperiment.setStatus(ExperimentStatus.RUNNING);
            treatmentVariant.setExperiment(testExperiment);

            ExperimentResult result1 = ExperimentResult.builder()
                    .id(UUID.randomUUID())
                    .experimentId(experimentId)
                    .variantId(controlVariant.getId())
                    .isWinner(false)
                    .build();

            ExperimentResult result2 = ExperimentResult.builder()
                    .id(UUID.randomUUID())
                    .experimentId(experimentId)
                    .variantId(treatmentVariant.getId())
                    .isWinner(false)
                    .build();

            when(experimentRepository.findByIdAndOrganizationId(experimentId, organizationId))
                    .thenReturn(Optional.of(testExperiment));
            when(variantRepository.findByIdAndExperimentId(variantId, experimentId))
                    .thenReturn(Optional.of(treatmentVariant));
            when(experimentRepository.save(any(Experiment.class))).thenReturn(testExperiment);
            when(resultRepository.findLatestResultsByExperiment(experimentId))
                    .thenReturn(List.of(result1, result2));

            ExperimentResponse response = experimentService.declareWinner(organizationId, experimentId, variantId);

            assertThat(response).isNotNull();
            verify(experimentRepository).save(argThat(exp ->
                exp.getStatus() == ExperimentStatus.COMPLETED && exp.getWinnerVariantId().equals(variantId)));
        }
    }

    @Nested
    @DisplayName("deleteExperiment Tests")
    class DeleteExperimentTests {

        @Test
        @DisplayName("Should delete draft experiment")
        void shouldDeleteDraftExperiment() {
            when(experimentRepository.findByIdAndOrganizationId(experimentId, organizationId))
                    .thenReturn(Optional.of(testExperiment));

            experimentService.deleteExperiment(organizationId, experimentId);

            verify(experimentRepository).delete(testExperiment);
        }

        @Test
        @DisplayName("Should throw BusinessException when deleting running experiment")
        void shouldThrowExceptionWhenDeletingRunningExperiment() {
            testExperiment.setStatus(ExperimentStatus.RUNNING);

            when(experimentRepository.findByIdAndOrganizationId(experimentId, organizationId))
                    .thenReturn(Optional.of(testExperiment));

            assertThatThrownBy(() -> experimentService.deleteExperiment(organizationId, experimentId))
                    .isInstanceOf(BusinessException.class)
                    .hasMessageContaining("Cannot delete a running experiment");
        }
    }

    @Nested
    @DisplayName("addVariant Tests")
    class AddVariantTests {

        @Test
        @DisplayName("Should add variant to draft experiment")
        void shouldAddVariantToDraftExperiment() {
            CreateVariantRequest request = new CreateVariantRequest();
            request.setName("New Variant");
            request.setIsControl(false);
            request.setTrafficWeight(30);

            when(experimentRepository.findByIdAndOrganizationId(experimentId, organizationId))
                    .thenReturn(Optional.of(testExperiment));
            when(experimentRepository.save(any(Experiment.class))).thenReturn(testExperiment);

            ExperimentResponse result = experimentService.addVariant(organizationId, experimentId, request);

            assertThat(result).isNotNull();
            verify(experimentRepository).save(any(Experiment.class));
        }

        @Test
        @DisplayName("Should throw BusinessException when adding to running experiment")
        void shouldThrowExceptionWhenAddingToRunningExperiment() {
            testExperiment.setStatus(ExperimentStatus.RUNNING);
            CreateVariantRequest request = new CreateVariantRequest();
            request.setName("New Variant");

            when(experimentRepository.findByIdAndOrganizationId(experimentId, organizationId))
                    .thenReturn(Optional.of(testExperiment));

            assertThatThrownBy(() -> experimentService.addVariant(organizationId, experimentId, request))
                    .isInstanceOf(BusinessException.class)
                    .hasMessageContaining("Cannot add variants to a running experiment");
        }
    }

    @Nested
    @DisplayName("deleteVariant Tests")
    class DeleteVariantTests {

        @Test
        @DisplayName("Should delete variant from experiment with more than 2 variants")
        void shouldDeleteVariantFromExperimentWithMoreThanTwoVariants() {
            ExperimentVariant thirdVariant = ExperimentVariant.builder()
                    .id(UUID.randomUUID())
                    .name("Treatment B")
                    .isControl(false)
                    .trafficWeight(30)
                    .build();
            testExperiment.setVariants(new ArrayList<>(List.of(controlVariant, treatmentVariant, thirdVariant)));

            when(experimentRepository.findByIdAndOrganizationId(experimentId, organizationId))
                    .thenReturn(Optional.of(testExperiment));
            when(variantRepository.findByIdAndExperimentId(thirdVariant.getId(), experimentId))
                    .thenReturn(Optional.of(thirdVariant));
            when(experimentRepository.save(any(Experiment.class))).thenReturn(testExperiment);

            experimentService.deleteVariant(organizationId, experimentId, thirdVariant.getId());

            verify(experimentRepository).save(any(Experiment.class));
        }

        @Test
        @DisplayName("Should throw BusinessException when deleting variant leaves fewer than 2")
        void shouldThrowExceptionWhenDeletingLeavesFewerThanTwo() {
            when(experimentRepository.findByIdAndOrganizationId(experimentId, organizationId))
                    .thenReturn(Optional.of(testExperiment));

            assertThatThrownBy(() -> experimentService.deleteVariant(organizationId, experimentId, variantId))
                    .isInstanceOf(BusinessException.class)
                    .hasMessageContaining("must have at least 2 variants");
        }
    }

    @Nested
    @DisplayName("getExperimentResults Tests")
    class GetExperimentResultsTests {

        @Test
        @DisplayName("Should return experiment results")
        void shouldReturnExperimentResults() {
            ExperimentResult result = ExperimentResult.builder()
                    .id(UUID.randomUUID())
                    .experimentId(experimentId)
                    .variantId(controlVariant.getId())
                    .impressions(1000)
                    .conversions(100)
                    .conversionRate(new BigDecimal("0.10"))
                    .confidence(new BigDecimal("0.95"))
                    .uplift(BigDecimal.ZERO)
                    .isSignificant(true)
                    .isWinner(false)
                    .calculatedAt(Instant.now())
                    .build();

            when(experimentRepository.findByIdAndOrganizationId(experimentId, organizationId))
                    .thenReturn(Optional.of(testExperiment));
            when(resultRepository.findLatestResultsByExperiment(experimentId))
                    .thenReturn(List.of(result));
            when(variantRepository.findById(controlVariant.getId()))
                    .thenReturn(Optional.of(controlVariant));

            List<ExperimentResultResponse> results = experimentService.getExperimentResults(organizationId, experimentId);

            assertThat(results).hasSize(1);
            assertThat(results.get(0).getImpressions()).isEqualTo(1000);
            assertThat(results.get(0).getConversions()).isEqualTo(100);
        }
    }

    @Nested
    @DisplayName("calculateResults Tests")
    class CalculateResultsTests {

        @Test
        @DisplayName("Should calculate results for experiment")
        void shouldCalculateResultsForExperiment() {
            when(experimentRepository.findById(experimentId)).thenReturn(Optional.of(testExperiment));
            when(variantRepository.findByExperimentIdOrderByCreatedAtAsc(experimentId))
                    .thenReturn(List.of(controlVariant, treatmentVariant));
            when(eventRepository.countUniqueVisitorsByVariant(experimentId, controlVariant.getId())).thenReturn(1000L);
            when(eventRepository.countConversionsByVariant(experimentId, controlVariant.getId())).thenReturn(100L);
            when(eventRepository.sumRevenueByVariant(experimentId, controlVariant.getId())).thenReturn(new BigDecimal("5000"));
            when(eventRepository.countUniqueVisitorsByVariant(experimentId, treatmentVariant.getId())).thenReturn(1000L);
            when(eventRepository.countConversionsByVariant(experimentId, treatmentVariant.getId())).thenReturn(120L);
            when(eventRepository.sumRevenueByVariant(experimentId, treatmentVariant.getId())).thenReturn(new BigDecimal("6000"));

            experimentService.calculateResults(experimentId);

            verify(resultRepository, times(2)).save(any(ExperimentResult.class));
        }
    }

    @Nested
    @DisplayName("getRunningExperiments Tests")
    class GetRunningExperimentsTests {

        @Test
        @DisplayName("Should return running experiments for website")
        void shouldReturnRunningExperimentsForWebsite() {
            testExperiment.setStatus(ExperimentStatus.RUNNING);

            when(experimentRepository.findByWebsiteIdAndStatus(websiteId, ExperimentStatus.RUNNING))
                    .thenReturn(List.of(testExperiment));

            List<ExperimentResponse> results = experimentService.getRunningExperiments(websiteId);

            assertThat(results).hasSize(1);
            assertThat(results.get(0).getStatus()).isEqualTo(ExperimentStatus.RUNNING);
        }
    }
}
