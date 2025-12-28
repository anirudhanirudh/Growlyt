package com.growlyt.module.localseo.repository;

import com.growlyt.module.localseo.entity.CitationDirectory;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Repository for Citation Directory operations.
 */
@Repository
public interface CitationDirectoryRepository extends JpaRepository<CitationDirectory, UUID> {

    Optional<CitationDirectory> findByDomain(String domain);

    List<CitationDirectory> findByIsActiveTrueOrderByPriorityDesc();

    List<CitationDirectory> findByCategoryAndIsActiveTrueOrderByPriorityDesc(String category);

    List<CitationDirectory> findByIndustryAndIsActiveTrueOrderByPriorityDesc(String industry);

    @Query("SELECT d FROM CitationDirectory d WHERE d.isActive = true AND d.isFree = true ORDER BY d.priority DESC")
    List<CitationDirectory> findFreeDirectories();

    @Query("SELECT d FROM CitationDirectory d WHERE d.isActive = true AND d.domainAuthority >= :minDa ORDER BY d.domainAuthority DESC")
    List<CitationDirectory> findHighAuthorityDirectories(@Param("minDa") Integer minDomainAuthority);

    @Query("SELECT COUNT(d) FROM CitationDirectory d WHERE d.isActive = true")
    long countActiveDirectories();

    @Query("SELECT d FROM CitationDirectory d WHERE d.isActive = true AND d.submissionType = :type ORDER BY d.priority DESC")
    List<CitationDirectory> findBySubmissionType(@Param("type") String submissionType);
}
