package com.growlyt.unit.cro;

import com.growlyt.common.exception.ResourceNotFoundException;
import com.growlyt.module.cro.dto.CreatePersonalizationRuleRequest;
import com.growlyt.module.cro.dto.PersonalizationRuleResponse;
import com.growlyt.module.cro.entity.*;
import com.growlyt.module.cro.repository.*;
import com.growlyt.module.cro.service.PersonalizationService;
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
 * Unit tests for PersonalizationService.
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("PersonalizationService Tests")
class PersonalizationServiceTest {

    @Mock
    private PersonalizationRuleRepository ruleRepository;
    @Mock
    private PersonalizationSegmentRepository segmentRepository;

    @InjectMocks
    private PersonalizationService personalizationService;

    private UUID organizationId;
    private UUID websiteId;
    private UUID ruleId;
    private UUID userId;
    private PersonalizationRule testRule;

    @BeforeEach
    void setUp() {
        organizationId = UUID.randomUUID();
        websiteId = UUID.randomUUID();
        ruleId = UUID.randomUUID();
        userId = UUID.randomUUID();

        testRule = PersonalizationRule.builder()
                .id(ruleId)
                .organizationId(organizationId)
                .websiteId(websiteId)
                .name("VIP Customer Rule")
                .description("Show special offers to VIP customers")
                .isEnabled(true)
                .priority(80)
                .conditions(List.of(
                        Map.of("type", "segment", "operator", "equals", "value", "vip")
                ))
                .targetPages(List.of("/pricing", "/checkout"))
                .changes(List.of(
                        Map.of("type", "text", "selector", "#discount-banner", "value", "20% VIP Discount!")
                ))
                .impressions(1000)
                .conversions(150)
                .createdBy(userId)
                .build();
    }

    @Nested
    @DisplayName("getRules Tests")
    class GetRulesTests {

        @Test
        @DisplayName("Should return paginated rules for organization")
        void shouldReturnPaginatedRules() {
            Pageable pageable = PageRequest.of(0, 10);
            Page<PersonalizationRule> rulePage = new PageImpl<>(List.of(testRule));

            when(ruleRepository.findByOrganizationIdOrderByPriorityDesc(organizationId, pageable))
                    .thenReturn(rulePage);

            Page<PersonalizationRuleResponse> result = personalizationService.getRules(organizationId, pageable);

            assertThat(result).isNotNull();
            assertThat(result.getContent()).hasSize(1);
            assertThat(result.getContent().get(0).getName()).isEqualTo("VIP Customer Rule");
        }
    }

    @Nested
    @DisplayName("getRule Tests")
    class GetRuleTests {

        @Test
        @DisplayName("Should return rule by ID")
        void shouldReturnRuleById() {
            when(ruleRepository.findByIdAndOrganizationId(ruleId, organizationId))
                    .thenReturn(Optional.of(testRule));

            PersonalizationRuleResponse result = personalizationService.getRule(organizationId, ruleId);

            assertThat(result).isNotNull();
            assertThat(result.getId()).isEqualTo(ruleId);
            assertThat(result.getName()).isEqualTo("VIP Customer Rule");
        }

        @Test
        @DisplayName("Should throw ResourceNotFoundException for non-existent rule")
        void shouldThrowExceptionForNonExistentRule() {
            when(ruleRepository.findByIdAndOrganizationId(ruleId, organizationId))
                    .thenReturn(Optional.empty());

            assertThatThrownBy(() -> personalizationService.getRule(organizationId, ruleId))
                    .isInstanceOf(ResourceNotFoundException.class)
                    .hasMessageContaining("Rule not found");
        }
    }

    @Nested
    @DisplayName("createRule Tests")
    class CreateRuleTests {

        @Test
        @DisplayName("Should create rule with valid data")
        void shouldCreateRuleWithValidData() {
            CreatePersonalizationRuleRequest request = new CreatePersonalizationRuleRequest();
            request.setWebsiteId(websiteId);
            request.setName("New Rule");
            request.setDescription("A new personalization rule");
            request.setIsEnabled(true);
            request.setPriority(60);
            request.setConditions(List.of(Map.of("type", "country", "operator", "equals", "value", "US")));
            request.setTargetPages(List.of("*"));
            request.setChanges(List.of(Map.of("type", "text", "selector", "#cta", "value", "Buy Now!")));

            when(ruleRepository.save(any(PersonalizationRule.class))).thenAnswer(inv -> {
                PersonalizationRule rule = inv.getArgument(0);
                rule.setId(UUID.randomUUID());
                return rule;
            });

            PersonalizationRuleResponse result = personalizationService.createRule(organizationId, userId, request);

            assertThat(result).isNotNull();
            assertThat(result.getName()).isEqualTo("New Rule");
            verify(ruleRepository).save(any(PersonalizationRule.class));
        }

        @Test
        @DisplayName("Should use default values when not provided")
        void shouldUseDefaultValues() {
            CreatePersonalizationRuleRequest request = new CreatePersonalizationRuleRequest();
            request.setWebsiteId(websiteId);
            request.setName("Minimal Rule");
            request.setConditions(List.of(Map.of("type", "segment", "operator", "equals", "value", "all")));
            request.setChanges(List.of(Map.of("type", "hide", "selector", "#popup")));

            when(ruleRepository.save(any(PersonalizationRule.class))).thenAnswer(inv -> {
                PersonalizationRule rule = inv.getArgument(0);
                rule.setId(UUID.randomUUID());
                return rule;
            });

            PersonalizationRuleResponse result = personalizationService.createRule(organizationId, userId, request);

            assertThat(result).isNotNull();
            verify(ruleRepository).save(argThat(rule ->
                    rule.getIsEnabled() == true &&
                    rule.getPriority() == 50 &&
                    rule.getTargetPages().contains("*")
            ));
        }
    }

    @Nested
    @DisplayName("updateRule Tests")
    class UpdateRuleTests {

        @Test
        @DisplayName("Should update rule successfully")
        void shouldUpdateRuleSuccessfully() {
            CreatePersonalizationRuleRequest request = new CreatePersonalizationRuleRequest();
            request.setName("Updated Rule Name");
            request.setDescription("Updated description");
            request.setPriority(90);

            when(ruleRepository.findByIdAndOrganizationId(ruleId, organizationId))
                    .thenReturn(Optional.of(testRule));
            when(ruleRepository.save(any(PersonalizationRule.class))).thenReturn(testRule);

            PersonalizationRuleResponse result = personalizationService.updateRule(organizationId, ruleId, request);

            assertThat(result).isNotNull();
            verify(ruleRepository).save(any(PersonalizationRule.class));
        }

        @Test
        @DisplayName("Should only update provided fields")
        void shouldOnlyUpdateProvidedFields() {
            CreatePersonalizationRuleRequest request = new CreatePersonalizationRuleRequest();
            request.setName("Only Name Updated");
            // Other fields are null - should not be updated

            when(ruleRepository.findByIdAndOrganizationId(ruleId, organizationId))
                    .thenReturn(Optional.of(testRule));
            when(ruleRepository.save(any(PersonalizationRule.class))).thenReturn(testRule);

            personalizationService.updateRule(organizationId, ruleId, request);

            verify(ruleRepository).save(argThat(rule ->
                    rule.getName().equals("Only Name Updated") &&
                    rule.getDescription().equals("Show special offers to VIP customers") // Original value
            ));
        }
    }

    @Nested
    @DisplayName("toggleRule Tests")
    class ToggleRuleTests {

        @Test
        @DisplayName("Should toggle enabled rule to disabled")
        void shouldToggleEnabledToDisabled() {
            testRule.setIsEnabled(true);

            when(ruleRepository.findByIdAndOrganizationId(ruleId, organizationId))
                    .thenReturn(Optional.of(testRule));
            when(ruleRepository.save(any(PersonalizationRule.class))).thenAnswer(inv -> inv.getArgument(0));

            PersonalizationRuleResponse result = personalizationService.toggleRule(organizationId, ruleId);

            assertThat(result).isNotNull();
            verify(ruleRepository).save(argThat(rule -> rule.getIsEnabled() == false));
        }

        @Test
        @DisplayName("Should toggle disabled rule to enabled")
        void shouldToggleDisabledToEnabled() {
            testRule.setIsEnabled(false);

            when(ruleRepository.findByIdAndOrganizationId(ruleId, organizationId))
                    .thenReturn(Optional.of(testRule));
            when(ruleRepository.save(any(PersonalizationRule.class))).thenAnswer(inv -> inv.getArgument(0));

            PersonalizationRuleResponse result = personalizationService.toggleRule(organizationId, ruleId);

            assertThat(result).isNotNull();
            verify(ruleRepository).save(argThat(rule -> rule.getIsEnabled() == true));
        }
    }

    @Nested
    @DisplayName("deleteRule Tests")
    class DeleteRuleTests {

        @Test
        @DisplayName("Should delete rule")
        void shouldDeleteRule() {
            when(ruleRepository.findByIdAndOrganizationId(ruleId, organizationId))
                    .thenReturn(Optional.of(testRule));

            personalizationService.deleteRule(organizationId, ruleId);

            verify(ruleRepository).delete(testRule);
        }

        @Test
        @DisplayName("Should throw ResourceNotFoundException for non-existent rule")
        void shouldThrowExceptionForNonExistentRule() {
            when(ruleRepository.findByIdAndOrganizationId(ruleId, organizationId))
                    .thenReturn(Optional.empty());

            assertThatThrownBy(() -> personalizationService.deleteRule(organizationId, ruleId))
                    .isInstanceOf(ResourceNotFoundException.class)
                    .hasMessageContaining("Rule not found");
        }
    }

    @Nested
    @DisplayName("reorderRules Tests")
    class ReorderRulesTests {

        @Test
        @DisplayName("Should reorder rules by priority")
        void shouldReorderRulesByPriority() {
            UUID ruleId2 = UUID.randomUUID();
            UUID ruleId3 = UUID.randomUUID();

            PersonalizationRule rule2 = PersonalizationRule.builder()
                    .id(ruleId2)
                    .organizationId(organizationId)
                    .name("Rule 2")
                    .priority(60)
                    .build();

            PersonalizationRule rule3 = PersonalizationRule.builder()
                    .id(ruleId3)
                    .organizationId(organizationId)
                    .name("Rule 3")
                    .priority(40)
                    .build();

            when(ruleRepository.findByIdAndOrganizationId(ruleId, organizationId))
                    .thenReturn(Optional.of(testRule));
            when(ruleRepository.findByIdAndOrganizationId(ruleId2, organizationId))
                    .thenReturn(Optional.of(rule2));
            when(ruleRepository.findByIdAndOrganizationId(ruleId3, organizationId))
                    .thenReturn(Optional.of(rule3));

            List<PersonalizationRuleResponse> result = personalizationService.reorderRules(
                    organizationId, List.of(ruleId3, ruleId, ruleId2));

            assertThat(result).hasSize(3);
            verify(ruleRepository).saveAll(argThat(rules -> {
                List<PersonalizationRule> ruleList = (List<PersonalizationRule>) rules;
                return ruleList.get(0).getPriority() == 100 &&
                       ruleList.get(1).getPriority() == 99 &&
                       ruleList.get(2).getPriority() == 98;
            }));
        }
    }

    @Nested
    @DisplayName("evaluateRules Tests")
    class EvaluateRulesTests {

        @Test
        @DisplayName("Should return changes for matching rules")
        void shouldReturnChangesForMatchingRules() {
            Map<String, Object> visitorContext = new HashMap<>();
            visitorContext.put("segment", "vip");

            when(ruleRepository.findActiveRulesByWebsite(websiteId)).thenReturn(List.of(testRule));

            List<Map<String, Object>> result = personalizationService.evaluateRules(
                    websiteId, "/pricing", visitorContext);

            assertThat(result).hasSize(1);
            assertThat(result.get(0).get("selector")).isEqualTo("#discount-banner");
        }

        @Test
        @DisplayName("Should return empty list when no rules match")
        void shouldReturnEmptyListWhenNoRulesMatch() {
            Map<String, Object> visitorContext = new HashMap<>();
            visitorContext.put("segment", "standard");

            when(ruleRepository.findActiveRulesByWebsite(websiteId)).thenReturn(List.of(testRule));

            List<Map<String, Object>> result = personalizationService.evaluateRules(
                    websiteId, "/pricing", visitorContext);

            assertThat(result).isEmpty();
        }

        @Test
        @DisplayName("Should skip rule when page doesn't match")
        void shouldSkipRuleWhenPageDoesNotMatch() {
            Map<String, Object> visitorContext = new HashMap<>();
            visitorContext.put("segment", "vip");

            when(ruleRepository.findActiveRulesByWebsite(websiteId)).thenReturn(List.of(testRule));

            List<Map<String, Object>> result = personalizationService.evaluateRules(
                    websiteId, "/about", visitorContext);

            assertThat(result).isEmpty();
        }

        @Test
        @DisplayName("Should match wildcard page pattern")
        void shouldMatchWildcardPagePattern() {
            testRule.setTargetPages(List.of("*"));
            Map<String, Object> visitorContext = new HashMap<>();
            visitorContext.put("segment", "vip");

            when(ruleRepository.findActiveRulesByWebsite(websiteId)).thenReturn(List.of(testRule));

            List<Map<String, Object>> result = personalizationService.evaluateRules(
                    websiteId, "/any-page", visitorContext);

            assertThat(result).hasSize(1);
        }

        @Test
        @DisplayName("Should increment impressions on rule match")
        void shouldIncrementImpressionsOnMatch() {
            Map<String, Object> visitorContext = new HashMap<>();
            visitorContext.put("segment", "vip");

            when(ruleRepository.findActiveRulesByWebsite(websiteId)).thenReturn(List.of(testRule));

            personalizationService.evaluateRules(websiteId, "/pricing", visitorContext);

            verify(ruleRepository).save(argThat(rule -> rule.getImpressions() == 1001));
        }
    }

    @Nested
    @DisplayName("trackConversion Tests")
    class TrackConversionTests {

        @Test
        @DisplayName("Should track conversion for applied rules")
        void shouldTrackConversionForAppliedRules() {
            UUID ruleId2 = UUID.randomUUID();
            PersonalizationRule rule2 = PersonalizationRule.builder()
                    .id(ruleId2)
                    .conversions(50)
                    .build();

            when(ruleRepository.findById(ruleId)).thenReturn(Optional.of(testRule));
            when(ruleRepository.findById(ruleId2)).thenReturn(Optional.of(rule2));

            personalizationService.trackConversion(websiteId, List.of(ruleId, ruleId2));

            verify(ruleRepository, times(2)).save(any(PersonalizationRule.class));
        }
    }

    @Nested
    @DisplayName("getSegments Tests")
    class GetSegmentsTests {

        @Test
        @DisplayName("Should return paginated segments")
        void shouldReturnPaginatedSegments() {
            Pageable pageable = PageRequest.of(0, 10);
            PersonalizationSegment segment = PersonalizationSegment.builder()
                    .id(UUID.randomUUID())
                    .organizationId(organizationId)
                    .name("VIP Customers")
                    .segmentType(SegmentType.BEHAVIORAL)
                    .build();

            when(segmentRepository.findByOrganizationIdOrderByNameAsc(organizationId, pageable))
                    .thenReturn(new PageImpl<>(List.of(segment)));

            Page<PersonalizationSegment> result = personalizationService.getSegments(organizationId, pageable);

            assertThat(result.getContent()).hasSize(1);
            assertThat(result.getContent().get(0).getName()).isEqualTo("VIP Customers");
        }
    }

    @Nested
    @DisplayName("createSegment Tests")
    class CreateSegmentTests {

        @Test
        @DisplayName("Should create segment")
        void shouldCreateSegment() {
            List<Map<String, Object>> conditions = List.of(
                    Map.of("type", "totalPurchases", "operator", "greater_than", "value", "1000")
            );

            when(segmentRepository.save(any(PersonalizationSegment.class))).thenAnswer(inv -> {
                PersonalizationSegment seg = inv.getArgument(0);
                seg.setId(UUID.randomUUID());
                return seg;
            });

            PersonalizationSegment result = personalizationService.createSegment(
                    organizationId, "VIP Customers", "High-value customers", SegmentType.BEHAVIORAL, conditions);

            assertThat(result).isNotNull();
            assertThat(result.getName()).isEqualTo("VIP Customers");
            verify(segmentRepository).save(any(PersonalizationSegment.class));
        }
    }

    @Nested
    @DisplayName("deleteSegment Tests")
    class DeleteSegmentTests {

        @Test
        @DisplayName("Should delete segment")
        void shouldDeleteSegment() {
            UUID segmentId = UUID.randomUUID();
            PersonalizationSegment segment = PersonalizationSegment.builder()
                    .id(segmentId)
                    .organizationId(organizationId)
                    .name("Test Segment")
                    .build();

            when(segmentRepository.findByIdAndOrganizationId(segmentId, organizationId))
                    .thenReturn(Optional.of(segment));

            personalizationService.deleteSegment(organizationId, segmentId);

            verify(segmentRepository).delete(segment);
        }

        @Test
        @DisplayName("Should throw ResourceNotFoundException for non-existent segment")
        void shouldThrowExceptionForNonExistentSegment() {
            UUID segmentId = UUID.randomUUID();

            when(segmentRepository.findByIdAndOrganizationId(segmentId, organizationId))
                    .thenReturn(Optional.empty());

            assertThatThrownBy(() -> personalizationService.deleteSegment(organizationId, segmentId))
                    .isInstanceOf(ResourceNotFoundException.class)
                    .hasMessageContaining("Segment not found");
        }
    }

    @Nested
    @DisplayName("Condition Evaluation Tests")
    class ConditionEvaluationTests {

        @Test
        @DisplayName("Should evaluate equals condition")
        void shouldEvaluateEqualsCondition() {
            testRule.setConditions(List.of(Map.of("type", "country", "operator", "equals", "value", "US")));
            testRule.setTargetPages(List.of("*"));

            Map<String, Object> visitorContext = new HashMap<>();
            visitorContext.put("country", "US");

            when(ruleRepository.findActiveRulesByWebsite(websiteId)).thenReturn(List.of(testRule));

            List<Map<String, Object>> result = personalizationService.evaluateRules(
                    websiteId, "/page", visitorContext);

            assertThat(result).hasSize(1);
        }

        @Test
        @DisplayName("Should evaluate contains condition")
        void shouldEvaluateContainsCondition() {
            testRule.setConditions(List.of(Map.of("type", "referrer", "operator", "contains", "value", "google")));
            testRule.setTargetPages(List.of("*"));

            Map<String, Object> visitorContext = new HashMap<>();
            visitorContext.put("referrer", "https://www.google.com/search?q=test");

            when(ruleRepository.findActiveRulesByWebsite(websiteId)).thenReturn(List.of(testRule));

            List<Map<String, Object>> result = personalizationService.evaluateRules(
                    websiteId, "/page", visitorContext);

            assertThat(result).hasSize(1);
        }

        @Test
        @DisplayName("Should evaluate greater_than condition")
        void shouldEvaluateGreaterThanCondition() {
            testRule.setConditions(List.of(Map.of("type", "cartValue", "operator", "greater_than", "value", "100")));
            testRule.setTargetPages(List.of("*"));

            Map<String, Object> visitorContext = new HashMap<>();
            visitorContext.put("cartValue", "150");

            when(ruleRepository.findActiveRulesByWebsite(websiteId)).thenReturn(List.of(testRule));

            List<Map<String, Object>> result = personalizationService.evaluateRules(
                    websiteId, "/page", visitorContext);

            assertThat(result).hasSize(1);
        }

        @Test
        @DisplayName("Should evaluate less_than condition")
        void shouldEvaluateLessThanCondition() {
            testRule.setConditions(List.of(Map.of("type", "pageViews", "operator", "less_than", "value", "5")));
            testRule.setTargetPages(List.of("*"));

            Map<String, Object> visitorContext = new HashMap<>();
            visitorContext.put("pageViews", "3");

            when(ruleRepository.findActiveRulesByWebsite(websiteId)).thenReturn(List.of(testRule));

            List<Map<String, Object>> result = personalizationService.evaluateRules(
                    websiteId, "/page", visitorContext);

            assertThat(result).hasSize(1);
        }

        @Test
        @DisplayName("Should evaluate in condition")
        void shouldEvaluateInCondition() {
            testRule.setConditions(List.of(Map.of("type", "device", "operator", "in", "value", List.of("desktop", "tablet"))));
            testRule.setTargetPages(List.of("*"));

            Map<String, Object> visitorContext = new HashMap<>();
            visitorContext.put("device", "desktop");

            when(ruleRepository.findActiveRulesByWebsite(websiteId)).thenReturn(List.of(testRule));

            List<Map<String, Object>> result = personalizationService.evaluateRules(
                    websiteId, "/page", visitorContext);

            assertThat(result).hasSize(1);
        }

        @Test
        @DisplayName("Should return true when conditions are empty")
        void shouldReturnTrueWhenConditionsEmpty() {
            testRule.setConditions(new ArrayList<>());
            testRule.setTargetPages(List.of("*"));

            when(ruleRepository.findActiveRulesByWebsite(websiteId)).thenReturn(List.of(testRule));

            List<Map<String, Object>> result = personalizationService.evaluateRules(
                    websiteId, "/page", new HashMap<>());

            assertThat(result).hasSize(1);
        }
    }
}
