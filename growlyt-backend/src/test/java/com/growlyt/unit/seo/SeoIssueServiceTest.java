package com.growlyt.unit.seo;

import com.growlyt.module.seo.dto.*;
import com.growlyt.module.seo.entity.*;
import com.growlyt.module.seo.mapper.SeoIssueMapper;
import com.growlyt.module.seo.repository.*;
import com.growlyt.module.seo.service.SeoIssueService;
import com.growlyt.module.user.entity.User;
import com.growlyt.module.user.repository.UserRepository;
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

import java.time.Instant;
import java.util.*;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/**
 * Unit tests for SeoIssueService.
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("SeoIssueService Tests")
class SeoIssueServiceTest {

    @Mock
    private SeoIssueRepository issueRepository;
    @Mock
    private SeoIssueTypeRepository issueTypeRepository;
    @Mock
    private UserRepository userRepository;
    @Mock
    private SeoIssueMapper issueMapper;

    @InjectMocks
    private SeoIssueService seoIssueService;

    private UUID websiteId;
    private UUID issueId;
    private SeoIssue testIssue;
    private SeoIssueResponse testIssueResponse;

    @BeforeEach
    void setUp() {
        websiteId = UUID.randomUUID();
        issueId = UUID.randomUUID();

        testIssue = SeoIssue.builder()
                .id(issueId)
                .issueType("MISSING_TITLE")
                .category("CONTENT")
                .severity(SeoIssueSeverity.HIGH)
                .status(SeoIssueStatus.OPEN)
                .affectedUrl("https://example.com/page")
                .title("Missing page title")
                .description("The page is missing a title tag")
                .recommendation("Add a descriptive title tag between 30-60 characters")
                .autoFixable(true)
                .createdAt(Instant.now())
                .build();

        testIssueResponse = SeoIssueResponse.builder()
                .id(issueId)
                .issueType("MISSING_TITLE")
                .category("CONTENT")
                .severity(SeoIssueSeverity.HIGH)
                .status(SeoIssueStatus.OPEN)
                .affectedUrl("https://example.com/page")
                .title("Missing page title")
                .description("The page is missing a title tag")
                .recommendation("Add a descriptive title tag between 30-60 characters")
                .autoFixable(true)
                .createdAt(Instant.now())
                .build();
    }

    @Nested
    @DisplayName("getIssues Tests")
    class GetIssuesTests {

        @Test
        @DisplayName("Should return paginated issues for website")
        void shouldReturnPaginatedIssuesForWebsite() {
            // Arrange
            Pageable pageable = PageRequest.of(0, 10);
            Page<SeoIssue> issuePage = new PageImpl<>(Collections.singletonList(testIssue));

            when(issueRepository.findByWebsiteIdOrderByCreatedAtDesc(websiteId, pageable))
                    .thenReturn(issuePage);
            when(issueMapper.toResponse(testIssue)).thenReturn(testIssueResponse);

            // Act
            Page<SeoIssueResponse> result = seoIssueService.getIssues(websiteId, null, null, null, pageable);

            // Assert
            assertThat(result).isNotNull();
            assertThat(result.getContent()).hasSize(1);
            assertThat(result.getContent().get(0).getIssueType()).isEqualTo("MISSING_TITLE");
        }

        @Test
        @DisplayName("Should filter issues by status")
        void shouldFilterIssuesByStatus() {
            // Arrange
            Pageable pageable = PageRequest.of(0, 10);
            Page<SeoIssue> issuePage = new PageImpl<>(Collections.singletonList(testIssue));

            when(issueRepository.findByWebsiteIdAndStatusOrderByCreatedAtDesc(websiteId, SeoIssueStatus.OPEN, pageable))
                    .thenReturn(issuePage);
            when(issueMapper.toResponse(testIssue)).thenReturn(testIssueResponse);

            // Act
            Page<SeoIssueResponse> result = seoIssueService.getIssues(websiteId, SeoIssueStatus.OPEN, null, null, pageable);

            // Assert
            assertThat(result.getContent()).hasSize(1);
            verify(issueRepository).findByWebsiteIdAndStatusOrderByCreatedAtDesc(websiteId, SeoIssueStatus.OPEN, pageable);
        }

        @Test
        @DisplayName("Should filter issues by severity")
        void shouldFilterIssuesBySeverity() {
            // Arrange
            Pageable pageable = PageRequest.of(0, 10);
            Page<SeoIssue> issuePage = new PageImpl<>(Collections.singletonList(testIssue));

            when(issueRepository.findByWebsiteIdAndSeverityOrderByCreatedAtDesc(websiteId, SeoIssueSeverity.HIGH, pageable))
                    .thenReturn(issuePage);
            when(issueMapper.toResponse(testIssue)).thenReturn(testIssueResponse);

            // Act
            Page<SeoIssueResponse> result = seoIssueService.getIssues(websiteId, null, SeoIssueSeverity.HIGH, null, pageable);

            // Assert
            assertThat(result.getContent()).hasSize(1);
            verify(issueRepository).findByWebsiteIdAndSeverityOrderByCreatedAtDesc(websiteId, SeoIssueSeverity.HIGH, pageable);
        }

        @Test
        @DisplayName("Should filter issues by category")
        void shouldFilterIssuesByCategory() {
            // Arrange
            Pageable pageable = PageRequest.of(0, 10);
            Page<SeoIssue> issuePage = new PageImpl<>(Collections.singletonList(testIssue));

            when(issueRepository.findByWebsiteIdAndCategoryOrderByCreatedAtDesc(websiteId, "CONTENT", pageable))
                    .thenReturn(issuePage);
            when(issueMapper.toResponse(testIssue)).thenReturn(testIssueResponse);

            // Act
            Page<SeoIssueResponse> result = seoIssueService.getIssues(websiteId, null, null, "CONTENT", pageable);

            // Assert
            assertThat(result.getContent()).hasSize(1);
            verify(issueRepository).findByWebsiteIdAndCategoryOrderByCreatedAtDesc(websiteId, "CONTENT", pageable);
        }
    }

    @Nested
    @DisplayName("getIssue Tests")
    class GetIssueTests {

        @Test
        @DisplayName("Should return issue by ID")
        void shouldReturnIssueById() {
            // Arrange
            when(issueRepository.findById(issueId)).thenReturn(Optional.of(testIssue));
            when(issueMapper.toResponse(testIssue)).thenReturn(testIssueResponse);

            // Act
            SeoIssueResponse result = seoIssueService.getIssue(issueId);

            // Assert
            assertThat(result).isNotNull();
            assertThat(result.getId()).isEqualTo(issueId);
            assertThat(result.getIssueType()).isEqualTo("MISSING_TITLE");
        }

        @Test
        @DisplayName("Should throw EntityNotFoundException for non-existent issue")
        void shouldThrowExceptionForNonExistentIssue() {
            // Arrange
            when(issueRepository.findById(issueId)).thenReturn(Optional.empty());

            // Act & Assert
            assertThatThrownBy(() -> seoIssueService.getIssue(issueId))
                    .isInstanceOf(EntityNotFoundException.class)
                    .hasMessageContaining("Issue not found");
        }
    }

    @Nested
    @DisplayName("updateStatus Tests")
    class UpdateStatusTests {

        @Test
        @DisplayName("Should mark issue as fixed")
        void shouldMarkIssueAsFixed() {
            // Arrange
            UUID userId = UUID.randomUUID();
            User user = User.builder().id(userId).email("test@example.com").build();
            UpdateIssueStatusRequest request = new UpdateIssueStatusRequest();
            request.setStatus(SeoIssueStatus.FIXED);
            request.setNotes("Fixed by updating title tag");

            when(issueRepository.findById(issueId)).thenReturn(Optional.of(testIssue));
            when(userRepository.findById(userId)).thenReturn(Optional.of(user));
            when(issueRepository.save(any(SeoIssue.class))).thenAnswer(inv -> inv.getArgument(0));
            when(issueMapper.toResponse(any(SeoIssue.class))).thenReturn(testIssueResponse);

            // Act
            SeoIssueResponse result = seoIssueService.updateStatus(issueId, userId, request);

            // Assert
            assertThat(result).isNotNull();
            verify(issueRepository).save(any(SeoIssue.class));
        }

        @Test
        @DisplayName("Should mark issue as ignored")
        void shouldMarkIssueAsIgnored() {
            // Arrange
            UpdateIssueStatusRequest request = new UpdateIssueStatusRequest();
            request.setStatus(SeoIssueStatus.IGNORED);
            request.setNotes("Intentional design choice");

            when(issueRepository.findById(issueId)).thenReturn(Optional.of(testIssue));
            when(issueRepository.save(any(SeoIssue.class))).thenAnswer(inv -> inv.getArgument(0));
            when(issueMapper.toResponse(any(SeoIssue.class))).thenReturn(testIssueResponse);

            // Act
            SeoIssueResponse result = seoIssueService.updateStatus(issueId, null, request);

            // Assert
            assertThat(result).isNotNull();
            verify(issueRepository).save(argThat(issue ->
                    issue.getStatus() == SeoIssueStatus.IGNORED));
        }

        @Test
        @DisplayName("Should reopen issue")
        void shouldReopenIssue() {
            // Arrange
            testIssue.setStatus(SeoIssueStatus.FIXED);
            UpdateIssueStatusRequest request = new UpdateIssueStatusRequest();
            request.setStatus(SeoIssueStatus.OPEN);

            when(issueRepository.findById(issueId)).thenReturn(Optional.of(testIssue));
            when(issueRepository.save(any(SeoIssue.class))).thenAnswer(inv -> inv.getArgument(0));
            when(issueMapper.toResponse(any(SeoIssue.class))).thenReturn(testIssueResponse);

            // Act
            SeoIssueResponse result = seoIssueService.updateStatus(issueId, null, request);

            // Assert
            assertThat(result).isNotNull();
            verify(issueRepository).save(any(SeoIssue.class));
        }
    }

    @Nested
    @DisplayName("bulkUpdateStatus Tests")
    class BulkUpdateStatusTests {

        @Test
        @DisplayName("Should bulk update issue statuses")
        void shouldBulkUpdateIssueStatuses() {
            // Arrange
            List<UUID> issueIds = Arrays.asList(UUID.randomUUID(), UUID.randomUUID());
            BulkUpdateIssuesRequest request = new BulkUpdateIssuesRequest();
            request.setIssueIds(issueIds);
            request.setStatus(SeoIssueStatus.IGNORED);

            when(issueRepository.bulkUpdateStatus(issueIds, SeoIssueStatus.IGNORED)).thenReturn(2);

            // Act
            int result = seoIssueService.bulkUpdateStatus(request);

            // Assert
            assertThat(result).isEqualTo(2);
            verify(issueRepository).bulkUpdateStatus(issueIds, SeoIssueStatus.IGNORED);
        }
    }

    @Nested
    @DisplayName("autoFix Tests")
    class AutoFixTests {

        @Test
        @DisplayName("Should auto-fix applicable issues")
        void shouldAutoFixApplicableIssues() {
            // Arrange
            SeoIssue autoFixableIssue = SeoIssue.builder()
                    .id(UUID.randomUUID())
                    .issueType("MISSING_TITLE")
                    .status(SeoIssueStatus.OPEN)
                    .autoFixable(true)
                    .build();

            when(issueRepository.findAutoFixableIssues(websiteId))
                    .thenReturn(Collections.singletonList(autoFixableIssue));
            when(issueRepository.save(any(SeoIssue.class))).thenAnswer(inv -> inv.getArgument(0));
            when(issueMapper.toResponseList(anyList())).thenReturn(Collections.singletonList(testIssueResponse));

            // Act
            List<SeoIssueResponse> result = seoIssueService.autoFix(websiteId);

            // Assert
            assertThat(result).hasSize(1);
            verify(issueRepository).save(argThat(issue ->
                    issue.getStatus() == SeoIssueStatus.FIXED));
        }

        @Test
        @DisplayName("Should handle auto-fix failures gracefully")
        void shouldHandleAutoFixFailuresGracefully() {
            // Arrange
            SeoIssue nonAutoFixableIssue = SeoIssue.builder()
                    .id(UUID.randomUUID())
                    .issueType("UNKNOWN_TYPE")
                    .status(SeoIssueStatus.OPEN)
                    .autoFixable(true)
                    .build();

            when(issueRepository.findAutoFixableIssues(websiteId))
                    .thenReturn(Collections.singletonList(nonAutoFixableIssue));
            when(issueMapper.toResponseList(anyList())).thenReturn(Collections.emptyList());

            // Act
            List<SeoIssueResponse> result = seoIssueService.autoFix(websiteId);

            // Assert - no issues should be fixed since the type doesn't match known fixable types
            assertThat(result).isEmpty();
        }
    }

    @Nested
    @DisplayName("getAutoFixableIssues Tests")
    class GetAutoFixableIssuesTests {

        @Test
        @DisplayName("Should return auto-fixable issues")
        void shouldReturnAutoFixableIssues() {
            // Arrange
            when(issueRepository.findAutoFixableIssues(websiteId))
                    .thenReturn(Collections.singletonList(testIssue));
            when(issueMapper.toResponseList(anyList()))
                    .thenReturn(Collections.singletonList(testIssueResponse));

            // Act
            List<SeoIssueResponse> result = seoIssueService.getAutoFixableIssues(websiteId);

            // Assert
            assertThat(result).hasSize(1);
            assertThat(result.get(0).getAutoFixable()).isTrue();
        }
    }

    @Nested
    @DisplayName("getIssueStatsBySeverity Tests")
    class GetIssueStatsBySeverityTests {

        @Test
        @DisplayName("Should return issue statistics grouped by severity")
        void shouldReturnIssueStatsBySeverity() {
            // Arrange
            List<Object[]> stats = Arrays.asList(
                    new Object[]{SeoIssueSeverity.CRITICAL, 5L},
                    new Object[]{SeoIssueSeverity.HIGH, 10L},
                    new Object[]{SeoIssueSeverity.MEDIUM, 15L},
                    new Object[]{SeoIssueSeverity.LOW, 20L}
            );

            when(issueRepository.countOpenIssuesGroupedBySeverity(websiteId)).thenReturn(stats);

            // Act
            Map<String, Long> result = seoIssueService.getIssueStatsBySeverity(websiteId);

            // Assert
            assertThat(result).hasSize(4);
            assertThat(result.get("CRITICAL")).isEqualTo(5L);
            assertThat(result.get("HIGH")).isEqualTo(10L);
            assertThat(result.get("MEDIUM")).isEqualTo(15L);
            assertThat(result.get("LOW")).isEqualTo(20L);
        }
    }

    @Nested
    @DisplayName("getIssueStatsByCategory Tests")
    class GetIssueStatsByCategoryTests {

        @Test
        @DisplayName("Should return issue statistics grouped by category")
        void shouldReturnIssueStatsByCategory() {
            // Arrange
            List<Object[]> stats = Arrays.asList(
                    new Object[]{"TECHNICAL", 10L},
                    new Object[]{"CONTENT", 15L},
                    new Object[]{"PERFORMANCE", 5L}
            );

            when(issueRepository.countOpenIssuesGroupedByCategory(websiteId)).thenReturn(stats);

            // Act
            Map<String, Long> result = seoIssueService.getIssueStatsByCategory(websiteId);

            // Assert
            assertThat(result).hasSize(3);
            assertThat(result.get("TECHNICAL")).isEqualTo(10L);
            assertThat(result.get("CONTENT")).isEqualTo(15L);
            assertThat(result.get("PERFORMANCE")).isEqualTo(5L);
        }
    }

    @Nested
    @DisplayName("getIssueTypes Tests")
    class GetIssueTypesTests {

        @Test
        @DisplayName("Should return active issue types")
        void shouldReturnActiveIssueTypes() {
            // Arrange
            List<SeoIssueType> issueTypes = Arrays.asList(
                    SeoIssueType.builder().issueCode("MISSING_TITLE").title("Missing Title").isActive(true).build(),
                    SeoIssueType.builder().issueCode("MISSING_META_DESCRIPTION").title("Missing Meta Description").isActive(true).build()
            );

            when(issueTypeRepository.findByIsActiveTrue()).thenReturn(issueTypes);

            // Act
            List<SeoIssueType> result = seoIssueService.getIssueTypes();

            // Assert
            assertThat(result).hasSize(2);
            assertThat(result.get(0).getIssueCode()).isEqualTo("MISSING_TITLE");
        }
    }

    @Nested
    @DisplayName("getIssuesByPage Tests")
    class GetIssuesByPageTests {

        @Test
        @DisplayName("Should return issues for a specific page")
        void shouldReturnIssuesForPage() {
            // Arrange
            UUID pageId = UUID.randomUUID();
            when(issueRepository.findByPageId(pageId))
                    .thenReturn(Collections.singletonList(testIssue));
            when(issueMapper.toResponseList(anyList()))
                    .thenReturn(Collections.singletonList(testIssueResponse));

            // Act
            List<SeoIssueResponse> result = seoIssueService.getIssuesByPage(pageId);

            // Assert
            assertThat(result).hasSize(1);
            verify(issueRepository).findByPageId(pageId);
        }
    }
}
