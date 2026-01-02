package com.growlyt.module.differentiation.repository;

import com.growlyt.module.differentiation.entity.IndustryVertical;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Repository for IndustryVertical entity.
 */
@Repository
public interface IndustryVerticalRepository extends JpaRepository<IndustryVertical, UUID> {

    Optional<IndustryVertical> findByCode(String code);

    boolean existsByCode(String code);

    List<IndustryVertical> findByIsActiveTrueOrderByNameAsc();

    @Query("SELECT iv FROM IndustryVertical iv WHERE iv.isActive = true ORDER BY iv.organizationCount DESC")
    List<IndustryVertical> findActiveOrderByPopularity();

    @Query("SELECT iv FROM IndustryVertical iv WHERE " +
           "LOWER(iv.name) LIKE LOWER(CONCAT('%', :search, '%')) OR " +
           "LOWER(iv.description) LIKE LOWER(CONCAT('%', :search, '%'))")
    List<IndustryVertical> searchByNameOrDescription(String search);
}
