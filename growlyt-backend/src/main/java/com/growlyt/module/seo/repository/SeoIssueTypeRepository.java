package com.growlyt.module.seo.repository;

import com.growlyt.module.seo.entity.SeoIssueType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface SeoIssueTypeRepository extends JpaRepository<SeoIssueType, UUID> {

    Optional<SeoIssueType> findByIssueCode(String issueCode);

    List<SeoIssueType> findByCategory(String category);

    List<SeoIssueType> findByIsActiveTrue();

    List<SeoIssueType> findByCategoryAndIsActiveTrue(String category);

    List<SeoIssueType> findByAutoFixableTrue();
}
