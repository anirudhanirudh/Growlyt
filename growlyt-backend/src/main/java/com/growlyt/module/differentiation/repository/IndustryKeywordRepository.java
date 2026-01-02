package com.growlyt.module.differentiation.repository;

import com.growlyt.module.differentiation.entity.IndustryKeyword;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

/**
 * Repository for IndustryKeyword entity.
 */
@Repository
public interface IndustryKeywordRepository extends JpaRepository<IndustryKeyword, UUID> {

    List<IndustryKeyword> findByIndustry_IdOrderBySearchVolumeDesc(UUID industryId);

    Page<IndustryKeyword> findByIndustry_Id(UUID industryId, Pageable pageable);

    @Query("SELECT ik FROM IndustryKeyword ik WHERE ik.industry.id = :industryId " +
           "AND ik.searchVolume >= :minVolume AND ik.keywordDifficulty <= :maxDifficulty " +
           "ORDER BY ik.searchVolume DESC")
    List<IndustryKeyword> findFilteredKeywords(UUID industryId, Integer minVolume, Integer maxDifficulty, Pageable pageable);

    @Query("SELECT ik FROM IndustryKeyword ik WHERE ik.industry.id = :industryId " +
           "AND ik.intent = :intent ORDER BY ik.searchVolume DESC")
    List<IndustryKeyword> findByIndustryAndIntent(UUID industryId, String intent, Pageable pageable);

    @Query("SELECT ik FROM IndustryKeyword ik WHERE ik.industry.id = :industryId " +
           "AND ik.funnelStage = :funnelStage ORDER BY ik.searchVolume DESC")
    List<IndustryKeyword> findByIndustryAndFunnelStage(UUID industryId, String funnelStage, Pageable pageable);

    long countByIndustry_Id(UUID industryId);

    boolean existsByIndustry_IdAndKeyword(UUID industryId, String keyword);
}
