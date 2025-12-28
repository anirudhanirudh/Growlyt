package com.growlyt.module.localseo.repository;

import com.growlyt.module.localseo.entity.GbpQa;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

/**
 * Repository for GBP Q&A operations.
 */
@Repository
public interface GbpQaRepository extends JpaRepository<GbpQa, UUID> {

    Page<GbpQa> findByGbpProfileIdOrderByQuestionDateDesc(UUID gbpProfileId, Pageable pageable);

    List<GbpQa> findByGbpProfileIdAndStatusOrderByQuestionDateDesc(UUID gbpProfileId, String status);

    @Query("SELECT q FROM GbpQa q WHERE q.gbpProfileId = :profileId AND q.status = 'unanswered' ORDER BY q.questionDate DESC")
    List<GbpQa> findUnansweredQuestions(@Param("profileId") UUID gbpProfileId);

    @Query("SELECT COUNT(q) FROM GbpQa q WHERE q.gbpProfileId = :profileId AND q.status = 'unanswered'")
    long countUnansweredQuestions(@Param("profileId") UUID gbpProfileId);

    @Query("SELECT COUNT(q) FROM GbpQa q WHERE q.gbpProfileId = :profileId AND q.isOwnerAnswer = true")
    long countOwnerAnswers(@Param("profileId") UUID gbpProfileId);
}
