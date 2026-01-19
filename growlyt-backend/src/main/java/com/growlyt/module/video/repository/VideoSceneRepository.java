package com.growlyt.module.video.repository;

import com.growlyt.module.video.entity.VideoScene;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface VideoSceneRepository extends JpaRepository<VideoScene, UUID> {

    /**
     * Find all scenes for a project.
     */
    List<VideoScene> findByProjectIdOrderBySceneNumberAsc(UUID projectId);

    /**
     * Find scene by project and number.
     */
    Optional<VideoScene> findByProjectIdAndSceneNumber(UUID projectId, Integer sceneNumber);

    /**
     * Count scenes for project.
     */
    long countByProjectId(UUID projectId);

    /**
     * Find scenes that need generation.
     */
    @Query("SELECT s FROM VideoScene s WHERE s.project.id = :projectId AND s.isGenerated = false " +
            "ORDER BY s.sceneNumber ASC")
    List<VideoScene> findNotGeneratedByProjectId(@Param("projectId") UUID projectId);

    /**
     * Find all generated scenes for project.
     */
    @Query("SELECT s FROM VideoScene s WHERE s.project.id = :projectId AND s.isGenerated = true " +
            "ORDER BY s.sceneNumber ASC")
    List<VideoScene> findGeneratedByProjectId(@Param("projectId") UUID projectId);

    /**
     * Get max scene number for project.
     */
    @Query("SELECT COALESCE(MAX(s.sceneNumber), 0) FROM VideoScene s WHERE s.project.id = :projectId")
    int getMaxSceneNumber(@Param("projectId") UUID projectId);

    /**
     * Delete all scenes for project.
     */
    @Modifying
    @Query("DELETE FROM VideoScene s WHERE s.project.id = :projectId")
    void deleteByProjectId(@Param("projectId") UUID projectId);

    /**
     * Update scene numbers after deletion.
     */
    @Modifying
    @Query("UPDATE VideoScene s SET s.sceneNumber = s.sceneNumber - 1 " +
            "WHERE s.project.id = :projectId AND s.sceneNumber > :deletedNumber")
    void decrementSceneNumbersAfter(@Param("projectId") UUID projectId, @Param("deletedNumber") int deletedNumber);
}
