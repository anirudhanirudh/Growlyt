package com.growlyt.module.content.repository;

import com.growlyt.module.content.entity.ArticleVersion;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface ArticleVersionRepository extends JpaRepository<ArticleVersion, UUID> {

    List<ArticleVersion> findByArticle_IdOrderByVersionDesc(UUID articleId);

    Optional<ArticleVersion> findByArticle_IdAndVersion(UUID articleId, Integer version);

    Optional<ArticleVersion> findTopByArticle_IdOrderByVersionDesc(UUID articleId);

    long countByArticle_Id(UUID articleId);

    void deleteByArticle_Id(UUID articleId);
}
