package com.growlyt.module.seo.repository;

import com.growlyt.module.seo.entity.IndexState;
import com.growlyt.module.seo.entity.IndexStatus;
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
public interface IndexStatusRepository extends JpaRepository<IndexStatus, UUID> {

    Page<IndexStatus> findByWebsiteIdOrderByCheckedAtDesc(UUID websiteId, Pageable pageable);

    Page<IndexStatus> findByWebsiteIdAndIndexStateOrderByCheckedAtDesc(
            UUID websiteId, IndexState indexState, Pageable pageable);

    Optional<IndexStatus> findByWebsiteIdAndUrl(UUID websiteId, String url);

    Optional<IndexStatus> findByPageId(UUID pageId);

    List<IndexStatus> findByWebsiteIdAndIsIndexedTrue(UUID websiteId);

    List<IndexStatus> findByWebsiteIdAndIsIndexedFalse(UUID websiteId);

    @Query("SELECT i FROM IndexStatus i WHERE i.website.id = :websiteId AND i.indexState = 'NOT_INDEXED'")
    List<IndexStatus> findNotIndexedPages(@Param("websiteId") UUID websiteId);

    @Query("SELECT COUNT(i) FROM IndexStatus i WHERE i.website.id = :websiteId")
    long countByWebsiteId(@Param("websiteId") UUID websiteId);

    @Query("SELECT COUNT(i) FROM IndexStatus i WHERE i.website.id = :websiteId AND i.isIndexed = true")
    long countIndexedPages(@Param("websiteId") UUID websiteId);

    @Query("SELECT COUNT(i) FROM IndexStatus i WHERE i.website.id = :websiteId AND i.isIndexed = false")
    long countNotIndexedPages(@Param("websiteId") UUID websiteId);

    @Query("SELECT i.indexState, COUNT(i) FROM IndexStatus i WHERE i.website.id = :websiteId GROUP BY i.indexState")
    List<Object[]> countGroupedByState(@Param("websiteId") UUID websiteId);

    @Query("SELECT i FROM IndexStatus i WHERE i.website.id = :websiteId " +
           "AND (i.indexingRequestStatus IS NULL OR i.indexingRequestStatus != 'REQUESTED') " +
           "AND i.isIndexed = false")
    List<IndexStatus> findPagesNeedingIndexing(@Param("websiteId") UUID websiteId, Pageable pageable);
}
