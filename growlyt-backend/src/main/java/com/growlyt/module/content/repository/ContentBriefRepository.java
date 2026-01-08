package com.growlyt.module.content.repository;

import com.growlyt.module.content.entity.ContentBrief;
import com.growlyt.module.content.entity.ContentType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface ContentBriefRepository extends JpaRepository<ContentBrief, UUID> {

    // Find by organization
    Page<ContentBrief> findByOrganizationIdOrderByCreatedAtDesc(UUID organizationId, Pageable pageable);

    List<ContentBrief> findByOrganizationIdOrderByCreatedAtDesc(UUID organizationId);

    // Find by status
    Page<ContentBrief> findByOrganizationIdAndStatusOrderByCreatedAtDesc(UUID organizationId, String status, Pageable pageable);

    List<ContentBrief> findByOrganizationIdAndStatusOrderByCreatedAtDesc(UUID organizationId, String status);

    // Find by content type
    Page<ContentBrief> findByOrganizationIdAndContentTypeOrderByCreatedAtDesc(UUID organizationId, ContentType contentType, Pageable pageable);

    default Page<ContentBrief> findByOrganizationIdAndStatus(UUID organizationId, String status, Pageable pageable) {
        return findByOrganizationIdAndStatusOrderByCreatedAtDesc(organizationId, status, pageable);
    }

    default Page<ContentBrief> findByOrganizationIdAndContentType(UUID organizationId, ContentType contentType, Pageable pageable) {
        return findByOrganizationIdAndContentTypeOrderByCreatedAtDesc(organizationId, contentType, pageable);
    }

    // Find by status and content type
    @Query("SELECT b FROM ContentBrief b WHERE b.organization.id = :orgId " +
           "AND b.status = :status AND b.contentType = :contentType ORDER BY b.createdAt DESC")
    Page<ContentBrief> findByOrganizationIdAndStatusAndContentType(
            @Param("orgId") UUID organizationId,
            @Param("status") String status,
            @Param("contentType") ContentType contentType,
            Pageable pageable);

    // Find by ID and org
    Optional<ContentBrief> findByIdAndOrganizationId(UUID id, UUID organizationId);

    // Find by keyword
    Optional<ContentBrief> findByTargetKeywordId(UUID keywordId);

    List<ContentBrief> findByTargetKeywordIdIn(List<UUID> keywordIds);

    // Recent briefs
    @Query("SELECT b FROM ContentBrief b WHERE b.organization.id = :orgId ORDER BY b.createdAt DESC")
    List<ContentBrief> findRecentBriefs(@Param("orgId") UUID organizationId, Pageable pageable);

    default List<ContentBrief> findRecentByOrganizationId(UUID organizationId, int limit) {
        return findRecentBriefs(organizationId, org.springframework.data.domain.PageRequest.of(0, limit));
    }

    // Search
    @Query("SELECT b FROM ContentBrief b WHERE b.organization.id = :orgId " +
           "AND LOWER(b.title) LIKE LOWER(CONCAT('%', :search, '%'))")
    Page<ContentBrief> searchByTitle(@Param("orgId") UUID organizationId, @Param("search") String search, Pageable pageable);

    // Count
    long countByOrganizationId(UUID organizationId);

    long countByOrganizationIdAndStatus(UUID organizationId, String status);

    // Find approved briefs awaiting content
    @Query("SELECT b FROM ContentBrief b WHERE b.organization.id = :orgId " +
           "AND b.status = 'APPROVED' " +
           "ORDER BY b.createdAt ASC")
    List<ContentBrief> findApprovedBriefsAwaitingContent(@Param("orgId") UUID organizationId);

    // Find by external site ID
    @Query("SELECT b FROM ContentBrief b WHERE b.organization.id = :orgId " +
           "AND b.externalSiteId = :externalSiteId ORDER BY b.createdAt DESC")
    List<ContentBrief> findByOrganizationIdAndExternalSiteId(
            @Param("orgId") UUID organizationId,
            @Param("externalSiteId") UUID externalSiteId);

    // Find by external site with pagination
    @Query("SELECT b FROM ContentBrief b WHERE b.organization.id = :orgId " +
           "AND b.externalSiteId = :externalSiteId ORDER BY b.createdAt DESC")
    Page<ContentBrief> findByOrganizationIdAndExternalSiteId(
            @Param("orgId") UUID organizationId,
            @Param("externalSiteId") UUID externalSiteId,
            Pageable pageable);

    // Count briefs for external site
    @Query("SELECT COUNT(b) FROM ContentBrief b WHERE b.organization.id = :orgId " +
           "AND b.externalSiteId = :externalSiteId")
    long countByOrganizationIdAndExternalSiteId(
            @Param("orgId") UUID organizationId,
            @Param("externalSiteId") UUID externalSiteId);
}
