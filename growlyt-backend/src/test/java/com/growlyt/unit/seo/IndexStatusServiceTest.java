package com.growlyt.unit.seo;

import com.growlyt.module.organization.entity.Organization;
import com.growlyt.module.organization.repository.OrganizationRepository;
import com.growlyt.module.seo.dto.*;
import com.growlyt.module.seo.entity.*;
import com.growlyt.module.seo.mapper.IndexStatusMapper;
import com.growlyt.module.seo.repository.*;
import com.growlyt.module.seo.service.IndexStatusService;
import com.growlyt.module.website.entity.Website;
import com.growlyt.module.website.entity.WebsitePage;
import com.growlyt.module.website.repository.WebsitePageRepository;
import com.growlyt.module.website.repository.WebsiteRepository;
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
 * Unit tests for IndexStatusService.
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("IndexStatusService Tests")
class IndexStatusServiceTest {

    @Mock
    private IndexStatusRepository indexStatusRepository;
    @Mock
    private GscConnectionRepository gscConnectionRepository;
    @Mock
    private WebsiteRepository websiteRepository;
    @Mock
    private WebsitePageRepository pageRepository;
    @Mock
    private OrganizationRepository organizationRepository;
    @Mock
    private IndexStatusMapper indexStatusMapper;

    @InjectMocks
    private IndexStatusService indexStatusService;

    private UUID websiteId;
    private Website testWebsite;
    private Organization testOrganization;
    private IndexStatus testIndexStatus;
    private IndexStatusResponse testIndexStatusResponse;
    private GscConnection testGscConnection;

    @BeforeEach
    void setUp() {
        websiteId = UUID.randomUUID();

        testOrganization = Organization.builder()
                .id(UUID.randomUUID())
                .name("Test Org")
                .slug("test-org")
                .build();

        testWebsite = Website.builder()
                .id(websiteId)
                .organization(testOrganization)
                .name("Test Website")
                .subdomain("test")
                .build();

        testIndexStatus = IndexStatus.builder()
                .id(UUID.randomUUID())
                .organization(testOrganization)
                .website(testWebsite)
                .url("https://test.growlyt.site/page")
                .indexState(IndexState.INDEXED)
                .isIndexed(true)
                .coverageState("SUBMITTED_AND_INDEXED")
                .lastCrawlTime(Instant.now().minusSeconds(86400))
                .crawlAllowed(true)
                .indexingAllowed(true)
                .robotsTxtState("ALLOWED")
                .canonicalUrl("https://test.growlyt.site/page")
                .checkedAt(Instant.now())
                .build();

        testIndexStatusResponse = IndexStatusResponse.builder()
                .id(testIndexStatus.getId())
                .websiteId(websiteId)
                .url("https://test.growlyt.site/page")
                .indexState(IndexState.INDEXED)
                .isIndexed(true)
                .coverageState("SUBMITTED_AND_INDEXED")
                .lastCrawlTime(Instant.now().minusSeconds(86400))
                .crawlAllowed(true)
                .indexingAllowed(true)
                .robotsTxtState("ALLOWED")
                .canonicalUrl("https://test.growlyt.site/page")
                .checkedAt(Instant.now())
                .build();

        testGscConnection = GscConnection.builder()
                .id(UUID.randomUUID())
                .website(testWebsite)
                .isConnected(true)
                .propertyUrl("sc-domain:test.growlyt.site")
                .build();
    }

    @Nested
    @DisplayName("getIndexStatuses Tests")
    class GetIndexStatusesTests {

        @Test
        @DisplayName("Should return paginated index statuses")
        void shouldReturnPaginatedIndexStatuses() {
            // Arrange
            Pageable pageable = PageRequest.of(0, 10);
            Page<IndexStatus> statusPage = new PageImpl<>(Collections.singletonList(testIndexStatus));

            when(indexStatusRepository.findByWebsiteIdOrderByCheckedAtDesc(websiteId, pageable))
                    .thenReturn(statusPage);
            when(indexStatusMapper.toResponse(testIndexStatus)).thenReturn(testIndexStatusResponse);

            // Act
            Page<IndexStatusResponse> result = indexStatusService.getIndexStatuses(websiteId, null, pageable);

            // Assert
            assertThat(result).isNotNull();
            assertThat(result.getContent()).hasSize(1);
            assertThat(result.getContent().get(0).getIsIndexed()).isTrue();
        }

        @Test
        @DisplayName("Should filter index statuses by state")
        void shouldFilterIndexStatusesByState() {
            // Arrange
            Pageable pageable = PageRequest.of(0, 10);
            Page<IndexStatus> statusPage = new PageImpl<>(Collections.singletonList(testIndexStatus));

            when(indexStatusRepository.findByWebsiteIdAndIndexStateOrderByCheckedAtDesc(websiteId, IndexState.INDEXED, pageable))
                    .thenReturn(statusPage);
            when(indexStatusMapper.toResponse(testIndexStatus)).thenReturn(testIndexStatusResponse);

            // Act
            Page<IndexStatusResponse> result = indexStatusService.getIndexStatuses(websiteId, IndexState.INDEXED, pageable);

            // Assert
            assertThat(result.getContent()).hasSize(1);
            verify(indexStatusRepository).findByWebsiteIdAndIndexStateOrderByCheckedAtDesc(websiteId, IndexState.INDEXED, pageable);
        }
    }

    @Nested
    @DisplayName("getStatusForUrl Tests")
    class GetStatusForUrlTests {

        @Test
        @DisplayName("Should return index status for URL")
        void shouldReturnIndexStatusForUrl() {
            // Arrange
            String url = "https://test.growlyt.site/page";
            when(indexStatusRepository.findByWebsiteIdAndUrl(websiteId, url))
                    .thenReturn(Optional.of(testIndexStatus));
            when(indexStatusMapper.toResponse(testIndexStatus)).thenReturn(testIndexStatusResponse);

            // Act
            IndexStatusResponse result = indexStatusService.getStatusForUrl(websiteId, url);

            // Assert
            assertThat(result).isNotNull();
            assertThat(result.getUrl()).isEqualTo(url);
            assertThat(result.getIsIndexed()).isTrue();
        }

        @Test
        @DisplayName("Should return null for non-existent URL")
        void shouldReturnNullForNonExistentUrl() {
            // Arrange
            String url = "https://test.growlyt.site/nonexistent";
            when(indexStatusRepository.findByWebsiteIdAndUrl(websiteId, url))
                    .thenReturn(Optional.empty());

            // Act
            IndexStatusResponse result = indexStatusService.getStatusForUrl(websiteId, url);

            // Assert
            assertThat(result).isNull();
        }
    }

    @Nested
    @DisplayName("getIndexSummary Tests")
    class GetIndexSummaryTests {

        @Test
        @DisplayName("Should return index summary")
        void shouldReturnIndexSummary() {
            // Arrange
            when(indexStatusRepository.countByWebsiteId(websiteId)).thenReturn(100L);
            when(indexStatusRepository.countIndexedPages(websiteId)).thenReturn(80L);
            when(indexStatusRepository.countNotIndexedPages(websiteId)).thenReturn(20L);
            when(indexStatusRepository.countGroupedByState(websiteId)).thenReturn(Arrays.asList(
                    new Object[]{IndexState.INDEXED, 80L},
                    new Object[]{IndexState.NOT_INDEXED, 20L}
            ));

            // Act
            Map<String, Object> result = indexStatusService.getIndexSummary(websiteId);

            // Assert
            assertThat(result).containsKey("totalPages");
            assertThat(result).containsKey("indexedPages");
            assertThat(result).containsKey("notIndexedPages");
            assertThat(result).containsKey("indexRate");
            assertThat(result).containsKey("byState");
            assertThat(result.get("totalPages")).isEqualTo(100L);
            assertThat(result.get("indexedPages")).isEqualTo(80L);
            assertThat(result.get("indexRate")).isEqualTo(80.0);
        }

        @Test
        @DisplayName("Should handle zero pages")
        void shouldHandleZeroPages() {
            // Arrange
            when(indexStatusRepository.countByWebsiteId(websiteId)).thenReturn(0L);
            when(indexStatusRepository.countIndexedPages(websiteId)).thenReturn(0L);
            when(indexStatusRepository.countNotIndexedPages(websiteId)).thenReturn(0L);
            when(indexStatusRepository.countGroupedByState(websiteId)).thenReturn(Collections.emptyList());

            // Act
            Map<String, Object> result = indexStatusService.getIndexSummary(websiteId);

            // Assert
            assertThat(result.get("totalPages")).isEqualTo(0L);
            assertThat(result.get("indexRate")).isEqualTo(0.0);
        }
    }

    @Nested
    @DisplayName("syncIndexStatus Tests")
    class SyncIndexStatusTests {

        @Test
        @DisplayName("Should sync index status from GSC")
        void shouldSyncIndexStatusFromGsc() {
            // Arrange
            WebsitePage page = WebsitePage.builder()
                    .id(UUID.randomUUID())
                    .website(testWebsite)
                    .slug("page")
                    .title("Test Page")
                    .noIndex(false)
                    .build();

            when(websiteRepository.findById(websiteId)).thenReturn(Optional.of(testWebsite));
            when(gscConnectionRepository.findByWebsiteId(websiteId)).thenReturn(Optional.of(testGscConnection));
            when(pageRepository.findByWebsite_IdOrderBySortOrderAsc(websiteId))
                    .thenReturn(Collections.singletonList(page));
            when(indexStatusRepository.findByWebsiteIdAndUrl(eq(websiteId), anyString()))
                    .thenReturn(Optional.empty());
            when(indexStatusRepository.save(any(IndexStatus.class))).thenAnswer(inv -> inv.getArgument(0));

            // Act
            indexStatusService.syncIndexStatus(websiteId);

            // Assert
            verify(indexStatusRepository).save(any(IndexStatus.class));
        }

        @Test
        @DisplayName("Should throw exception when GSC not connected")
        void shouldThrowExceptionWhenGscNotConnected() {
            // Arrange
            when(websiteRepository.findById(websiteId)).thenReturn(Optional.of(testWebsite));
            when(gscConnectionRepository.findByWebsiteId(websiteId)).thenReturn(Optional.empty());

            // Act & Assert
            assertThatThrownBy(() -> indexStatusService.syncIndexStatus(websiteId))
                    .isInstanceOf(IllegalStateException.class)
                    .hasMessageContaining("GSC is not connected");
        }

        @Test
        @DisplayName("Should throw exception when GSC connection is inactive")
        void shouldThrowExceptionWhenGscConnectionInactive() {
            // Arrange
            testGscConnection.setIsConnected(false);
            when(websiteRepository.findById(websiteId)).thenReturn(Optional.of(testWebsite));
            when(gscConnectionRepository.findByWebsiteId(websiteId)).thenReturn(Optional.of(testGscConnection));

            // Act & Assert
            assertThatThrownBy(() -> indexStatusService.syncIndexStatus(websiteId))
                    .isInstanceOf(IllegalStateException.class)
                    .hasMessageContaining("GSC is not connected");
        }

        @Test
        @DisplayName("Should throw EntityNotFoundException for non-existent website")
        void shouldThrowExceptionForNonExistentWebsite() {
            // Arrange
            when(websiteRepository.findById(websiteId)).thenReturn(Optional.empty());

            // Act & Assert
            assertThatThrownBy(() -> indexStatusService.syncIndexStatus(websiteId))
                    .isInstanceOf(EntityNotFoundException.class)
                    .hasMessageContaining("Website not found");
        }
    }

    @Nested
    @DisplayName("requestIndexing Tests")
    class RequestIndexingTests {

        @Test
        @DisplayName("Should request indexing for URLs")
        void shouldRequestIndexingForUrls() {
            // Arrange
            List<String> urls = Arrays.asList(
                    "https://test.growlyt.site/page1",
                    "https://test.growlyt.site/page2"
            );

            when(websiteRepository.findById(websiteId)).thenReturn(Optional.of(testWebsite));
            when(gscConnectionRepository.findByWebsiteId(websiteId)).thenReturn(Optional.of(testGscConnection));
            when(indexStatusRepository.findByWebsiteIdAndUrl(eq(websiteId), anyString()))
                    .thenReturn(Optional.of(testIndexStatus));
            when(indexStatusRepository.save(any(IndexStatus.class))).thenAnswer(inv -> inv.getArgument(0));

            // Act
            Map<String, Object> result = indexStatusService.requestIndexing(websiteId, urls);

            // Assert
            assertThat(result).containsKey("requested");
            assertThat(result).containsKey("requestedUrls");
            assertThat(result).containsKey("failedUrls");
            assertThat(result.get("requested")).isEqualTo(2);
        }

        @Test
        @DisplayName("Should create new status entry for unknown URLs")
        void shouldCreateNewStatusEntryForUnknownUrls() {
            // Arrange
            List<String> urls = Collections.singletonList("https://test.growlyt.site/new-page");

            when(websiteRepository.findById(websiteId)).thenReturn(Optional.of(testWebsite));
            when(gscConnectionRepository.findByWebsiteId(websiteId)).thenReturn(Optional.of(testGscConnection));
            when(indexStatusRepository.findByWebsiteIdAndUrl(eq(websiteId), anyString()))
                    .thenReturn(Optional.empty());
            when(indexStatusRepository.save(any(IndexStatus.class))).thenAnswer(inv -> inv.getArgument(0));

            // Act
            Map<String, Object> result = indexStatusService.requestIndexing(websiteId, urls);

            // Assert
            assertThat(result.get("requested")).isEqualTo(1);
            verify(indexStatusRepository).save(argThat(status ->
                    status.getIndexState() == IndexState.PENDING));
        }
    }

    @Nested
    @DisplayName("getPagesNeedingIndexing Tests")
    class GetPagesNeedingIndexingTests {

        @Test
        @DisplayName("Should return pages needing indexing")
        void shouldReturnPagesNeedingIndexing() {
            // Arrange
            int limit = 10;
            when(indexStatusRepository.findPagesNeedingIndexing(eq(websiteId), any(PageRequest.class)))
                    .thenReturn(Collections.singletonList(testIndexStatus));
            when(indexStatusMapper.toResponseList(anyList()))
                    .thenReturn(Collections.singletonList(testIndexStatusResponse));

            // Act
            List<IndexStatusResponse> result = indexStatusService.getPagesNeedingIndexing(websiteId, limit);

            // Assert
            assertThat(result).hasSize(1);
            verify(indexStatusRepository).findPagesNeedingIndexing(eq(websiteId), any(PageRequest.class));
        }
    }

    @Nested
    @DisplayName("getNotIndexedPages Tests")
    class GetNotIndexedPagesTests {

        @Test
        @DisplayName("Should return not indexed pages")
        void shouldReturnNotIndexedPages() {
            // Arrange
            testIndexStatus.setIsIndexed(false);
            testIndexStatus.setIndexState(IndexState.NOT_INDEXED);
            testIndexStatusResponse.setIsIndexed(false);
            testIndexStatusResponse.setIndexState(IndexState.NOT_INDEXED);

            when(indexStatusRepository.findNotIndexedPages(websiteId))
                    .thenReturn(Collections.singletonList(testIndexStatus));
            when(indexStatusMapper.toResponseList(anyList()))
                    .thenReturn(Collections.singletonList(testIndexStatusResponse));

            // Act
            List<IndexStatusResponse> result = indexStatusService.getNotIndexedPages(websiteId);

            // Assert
            assertThat(result).hasSize(1);
            assertThat(result.get(0).getIsIndexed()).isFalse();
        }
    }

    @Nested
    @DisplayName("checkUrl Tests")
    class CheckUrlTests {

        @Test
        @DisplayName("Should check and update URL status")
        void shouldCheckAndUpdateUrlStatus() {
            // Arrange
            String url = "https://test.growlyt.site/page";
            when(websiteRepository.findById(websiteId)).thenReturn(Optional.of(testWebsite));
            when(indexStatusRepository.findByWebsiteIdAndUrl(websiteId, url))
                    .thenReturn(Optional.of(testIndexStatus));
            when(indexStatusRepository.save(any(IndexStatus.class))).thenAnswer(inv -> inv.getArgument(0));
            when(indexStatusMapper.toResponse(any(IndexStatus.class))).thenReturn(testIndexStatusResponse);

            // Act
            IndexStatusResponse result = indexStatusService.checkUrl(websiteId, url);

            // Assert
            assertThat(result).isNotNull();
            verify(indexStatusRepository).save(any(IndexStatus.class));
        }

        @Test
        @DisplayName("Should create new status for unknown URL")
        void shouldCreateNewStatusForUnknownUrl() {
            // Arrange
            String url = "https://test.growlyt.site/new-page";
            when(websiteRepository.findById(websiteId)).thenReturn(Optional.of(testWebsite));
            when(indexStatusRepository.findByWebsiteIdAndUrl(websiteId, url))
                    .thenReturn(Optional.empty());
            when(indexStatusRepository.save(any(IndexStatus.class))).thenAnswer(inv -> inv.getArgument(0));
            when(indexStatusMapper.toResponse(any(IndexStatus.class))).thenReturn(testIndexStatusResponse);

            // Act
            IndexStatusResponse result = indexStatusService.checkUrl(websiteId, url);

            // Assert
            assertThat(result).isNotNull();
            verify(indexStatusRepository).save(any(IndexStatus.class));
        }
    }
}
