package com.growlyt.module.localseo.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.Instant;
import java.util.UUID;

/**
 * Google Business Profile Q&A entity.
 */
@Entity
@Table(name = "gbp_qa")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class GbpQa {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "gbp_profile_id", nullable = false)
    private UUID gbpProfileId;

    @Column(name = "google_qa_id")
    private String googleQaId;

    @Column(name = "question", nullable = false, columnDefinition = "TEXT")
    private String question;

    @Column(name = "question_author")
    private String questionAuthor;

    @Column(name = "question_date")
    private Instant questionDate;

    @Column(name = "answer", columnDefinition = "TEXT")
    private String answer;

    @Column(name = "answer_author")
    private String answerAuthor;

    @Column(name = "answer_date")
    private Instant answerDate;

    @Column(name = "is_owner_answer")
    @Builder.Default
    private Boolean isOwnerAnswer = false;

    @Column(name = "upvotes")
    @Builder.Default
    private Integer upvotes = 0;

    @Column(name = "status")
    @Builder.Default
    private String status = "unanswered"; // unanswered, answered, flagged

    @Column(name = "suggested_answer", columnDefinition = "TEXT")
    private String suggestedAnswer;

    @Column(name = "suggested_answer_generated_at")
    private Instant suggestedAnswerGeneratedAt;

    @Column(name = "created_at")
    @Builder.Default
    private Instant createdAt = Instant.now();

    @Column(name = "updated_at")
    @Builder.Default
    private Instant updatedAt = Instant.now();

    @PreUpdate
    protected void onUpdate() {
        this.updatedAt = Instant.now();
    }
}
