package com.growlyt.module.ads.entity;

import com.growlyt.module.content.entity.Article;
import com.growlyt.module.organization.entity.Organization;
import io.hypersistence.utils.hibernate.type.json.JsonType;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.Type;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * Entity representing an ad creative (image, video, carousel).
 */
@Entity
@Table(name = "ad_creatives")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AdCreative {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "organization_id", nullable = false)
    private Organization organization;

    @Column(nullable = false, length = 500)
    private String name;

    @Column(name = "creative_type", nullable = false)
    private String creativeType;

    @Column(name = "primary_text", columnDefinition = "TEXT")
    private String primaryText;

    @Column(length = 255)
    private String headline;

    @Column(columnDefinition = "TEXT")
    private String description;

    @Column(name = "image_url", columnDefinition = "TEXT")
    private String imageUrl;

    @Column(name = "video_url", columnDefinition = "TEXT")
    private String videoUrl;

    @Column(name = "thumbnail_url", columnDefinition = "TEXT")
    private String thumbnailUrl;

    @Type(JsonType.class)
    @Column(name = "carousel_cards", columnDefinition = "jsonb")
    @Builder.Default
    private List<Map<String, Object>> carouselCards = new ArrayList<>();

    @Column
    private String dimensions;

    @Column(name = "aspect_ratio")
    private String aspectRatio;

    @Column(name = "file_size_bytes")
    private Long fileSizeBytes;

    @Column(name = "duration_seconds")
    private Integer durationSeconds;

    @Column(name = "ai_generated")
    @Builder.Default
    private Boolean aiGenerated = false;

    @Column(name = "generation_prompt", columnDefinition = "TEXT")
    private String generationPrompt;

    @Type(JsonType.class)
    @Column(name = "generation_config", columnDefinition = "jsonb")
    @Builder.Default
    private Map<String, Object> generationConfig = Map.of();

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "source_article_id")
    private Article sourceArticle;

    @Column(name = "test_group")
    private String testGroup;

    @Column(name = "performance_score")
    private Integer performanceScore;

    @Column(name = "use_count")
    @Builder.Default
    private Integer useCount = 0;

    @Column(name = "platforms_used", columnDefinition = "TEXT[]")
    @Type(io.hypersistence.utils.hibernate.type.array.ListArrayType.class)
    private List<String> platformsUsed;

    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private Instant createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at")
    private Instant updatedAt;

    // Business methods

    public CreativeType getCreativeTypeEnum() {
        try {
            return CreativeType.valueOf(creativeType);
        } catch (Exception e) {
            return null;
        }
    }

    public boolean hasImage() {
        return imageUrl != null && !imageUrl.isEmpty();
    }

    public boolean hasVideo() {
        return videoUrl != null && !videoUrl.isEmpty();
    }

    public boolean isCarousel() {
        return CreativeType.CAROUSEL.name().equals(creativeType) && carouselCards != null && !carouselCards.isEmpty();
    }

    public void incrementUseCount() {
        this.useCount = (this.useCount == null ? 0 : this.useCount) + 1;
    }
}
