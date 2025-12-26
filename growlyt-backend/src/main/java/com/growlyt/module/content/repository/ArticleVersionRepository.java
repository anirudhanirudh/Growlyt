package com.growlyt.module.content.repository;

import com.growlyt.module.content.entity.ArticleVersion;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface ArticleVersionRepository extends JpaRepository<ArticleVersion, UUID> {

    List<ArticleVersion> findByArticleIdOrderByVersionDesc(UUID articleId);

    Optional<ArticleVersion> findByArticleIdAndVersion(UUID articleId, Integer version);

    Optional<ArticleVersion> findTopByArticleIdOrderByVersionDesc(UUID articleId);

    long countByArticleId(UUID articleId);

    void deleteByArticleId(UUID articleId);
}
