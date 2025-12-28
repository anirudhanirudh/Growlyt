package com.growlyt.module.cro.repository;

import com.growlyt.module.cro.entity.PersonalizationSegment;
import com.growlyt.module.cro.entity.SegmentType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Repository for PersonalizationSegment entities.
 */
@Repository
public interface PersonalizationSegmentRepository extends JpaRepository<PersonalizationSegment, UUID> {

    Page<PersonalizationSegment> findByOrganizationIdOrderByNameAsc(UUID organizationId, Pageable pageable);

    List<PersonalizationSegment> findByOrganizationId(UUID organizationId);

    List<PersonalizationSegment> findByOrganizationIdAndSegmentType(UUID organizationId, SegmentType segmentType);

    Optional<PersonalizationSegment> findByIdAndOrganizationId(UUID id, UUID organizationId);
}
