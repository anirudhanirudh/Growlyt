package com.growlyt.module.onboarding.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/**
 * Industry classification for businesses.
 */
@Entity
@Table(name = "industries")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Industry {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(nullable = false)
    private String name;

    @Column(nullable = false, unique = true)
    private String slug;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "parent_id")
    private Industry parent;

    @OneToMany(mappedBy = "parent", cascade = CascadeType.ALL, orphanRemoval = true)
    @Builder.Default
    private List<Industry> children = new ArrayList<>();

    @Column(length = 100)
    private String icon;

    @Column(columnDefinition = "TEXT")
    private String description;

    @Column(name = "is_active")
    @Builder.Default
    private Boolean isActive = true;

    @Column(name = "display_order")
    @Builder.Default
    private Integer displayOrder = 0;

    @Column(name = "created_at", updatable = false)
    @Builder.Default
    private Instant createdAt = Instant.now();

    /**
     * Get the full hierarchical name (e.g., "Professional Services > Accounting").
     */
    public String getFullName() {
        if (parent != null) {
            return parent.getName() + " > " + name;
        }
        return name;
    }

    /**
     * Check if this industry is a top-level industry.
     */
    public boolean isTopLevel() {
        return parent == null;
    }

    /**
     * Check if this industry has sub-industries.
     */
    public boolean hasChildren() {
        return children != null && !children.isEmpty();
    }
}
