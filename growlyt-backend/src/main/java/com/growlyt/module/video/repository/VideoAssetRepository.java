package com.growlyt.module.video.repository;

import com.growlyt.module.video.entity.VideoAsset;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface VideoAssetRepository extends JpaRepository<VideoAsset, UUID> {

    /**
     * Find all assets for organization.
     */
    Page<VideoAsset> findByOrganizationIdOrderByCreatedAtDesc(UUID organizationId, Pageable pageable);

    /**
     * Find assets by type.
     */
    @Query("SELECT a FROM VideoAsset a WHERE a.organization.id = :orgId AND a.assetType = :type " +
            "ORDER BY a.useCount DESC, a.createdAt DESC")
    List<VideoAsset> findByOrganizationIdAndType(
            @Param("orgId") UUID organizationId,
            @Param("type") String assetType);

    /**
     * Find stock assets by type.
     */
    @Query("SELECT a FROM VideoAsset a WHERE a.isStock = true AND a.assetType = :type " +
            "ORDER BY a.useCount DESC")
    List<VideoAsset> findStockByType(@Param("type") String assetType);

    /**
     * Search assets by name.
     */
    @Query("SELECT a FROM VideoAsset a WHERE a.organization.id = :orgId " +
            "AND LOWER(a.name) LIKE LOWER(CONCAT('%', :search, '%'))")
    List<VideoAsset> searchByName(@Param("orgId") UUID organizationId, @Param("search") String search);

    /**
     * Find assets with specific tag.
     */
    @Query(value = "SELECT * FROM video_assets a WHERE a.organization_id = :orgId " +
            "AND :tag = ANY(a.tags)", nativeQuery = true)
    List<VideoAsset> findByTag(@Param("orgId") UUID organizationId, @Param("tag") String tag);
}
