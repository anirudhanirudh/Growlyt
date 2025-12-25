package com.growlyt.module.website.repository;

import com.growlyt.module.website.entity.MediaAsset;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Repository for MediaAsset entity operations.
 */
@Repository
public interface MediaAssetRepository extends JpaRepository<MediaAsset, UUID> {

    /**
     * Find assets for an organization.
     */
    Page<MediaAsset> findByOrganization_IdOrderByCreatedAtDesc(UUID organizationId, Pageable pageable);

    /**
     * Find assets for an organization and website.
     */
    Page<MediaAsset> findByOrganization_IdAndWebsite_IdOrderByCreatedAtDesc(
            UUID organizationId, UUID websiteId, Pageable pageable);

    /**
     * Find asset by ID and organization.
     */
    Optional<MediaAsset> findByIdAndOrganization_Id(UUID id, UUID organizationId);

    /**
     * Find assets by file type.
     */
    Page<MediaAsset> findByOrganization_IdAndFileTypeOrderByCreatedAtDesc(
            UUID organizationId, String fileType, Pageable pageable);

    /**
     * Find assets by folder.
     */
    Page<MediaAsset> findByOrganization_IdAndFolderOrderByCreatedAtDesc(
            UUID organizationId, String folder, Pageable pageable);

    /**
     * Find assets by tag.
     */
    @Query(value = "SELECT * FROM media_assets WHERE organization_id = :orgId AND :tag = ANY(tags) ORDER BY created_at DESC",
           countQuery = "SELECT COUNT(*) FROM media_assets WHERE organization_id = :orgId AND :tag = ANY(tags)",
           nativeQuery = true)
    Page<MediaAsset> findByOrganizationIdAndTag(
            @Param("orgId") UUID organizationId, @Param("tag") String tag, Pageable pageable);

    /**
     * Search assets by name.
     */
    @Query("SELECT a FROM MediaAsset a WHERE a.organization.id = :orgId " +
           "AND (LOWER(a.fileName) LIKE LOWER(CONCAT('%', :query, '%')) " +
           "OR LOWER(a.originalName) LIKE LOWER(CONCAT('%', :query, '%'))) " +
           "ORDER BY a.createdAt DESC")
    Page<MediaAsset> searchByName(
            @Param("orgId") UUID organizationId, @Param("query") String query, Pageable pageable);

    /**
     * Get all folders for an organization.
     */
    @Query("SELECT DISTINCT a.folder FROM MediaAsset a WHERE a.organization.id = :orgId AND a.folder IS NOT NULL ORDER BY a.folder")
    List<String> findAllFolders(@Param("orgId") UUID organizationId);

    /**
     * Get all tags for an organization.
     */
    @Query(value = "SELECT DISTINCT unnest(tags) FROM media_assets WHERE organization_id = :orgId ORDER BY 1",
           nativeQuery = true)
    List<String> findAllTags(@Param("orgId") UUID organizationId);

    /**
     * Count assets by organization.
     */
    long countByOrganization_Id(UUID organizationId);

    /**
     * Count assets by organization and file type.
     */
    long countByOrganization_IdAndFileType(UUID organizationId, String fileType);

    /**
     * Get total storage used by organization.
     */
    @Query("SELECT COALESCE(SUM(a.fileSize), 0) FROM MediaAsset a WHERE a.organization.id = :orgId")
    long getTotalStorageUsed(@Param("orgId") UUID organizationId);

    /**
     * Find asset by storage key.
     */
    Optional<MediaAsset> findByStorageKey(String storageKey);

    /**
     * Check if file name exists for organization.
     */
    boolean existsByOrganization_IdAndFileName(UUID organizationId, String fileName);
}
