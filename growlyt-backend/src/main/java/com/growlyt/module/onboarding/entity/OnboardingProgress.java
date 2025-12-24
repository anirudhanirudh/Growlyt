package com.growlyt.module.onboarding.entity;

import com.growlyt.module.organization.entity.Organization;
import io.hypersistence.utils.hibernate.type.array.EnumArrayType;
import io.hypersistence.utils.hibernate.type.json.JsonType;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.Parameter;
import org.hibernate.annotations.Type;

import java.time.Instant;
import java.util.*;

/**
 * Tracks onboarding wizard progress for an organization.
 */
@Entity
@Table(name = "onboarding_progress")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class OnboardingProgress {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "organization_id", nullable = false, unique = true)
    private Organization organization;

    // ========== Progress Tracking ==========

    @Type(
        value = EnumArrayType.class,
        parameters = @Parameter(name = EnumArrayType.SQL_ARRAY_TYPE, value = "onboarding_step")
    )
    @Column(name = "steps_completed", columnDefinition = "onboarding_step[]")
    @Builder.Default
    private OnboardingStepType[] stepsCompleted = new OnboardingStepType[0];

    @Enumerated(EnumType.STRING)
    @Column(name = "current_step", columnDefinition = "onboarding_step")
    @Builder.Default
    private OnboardingStepType currentStep = OnboardingStepType.WELCOME;

    // ========== Step Data ==========

    @Type(JsonType.class)
    @Column(name = "step_data", columnDefinition = "jsonb")
    @Builder.Default
    private Map<String, Object> stepData = new HashMap<>();

    // ========== Completion Status ==========

    @Column(name = "completed_at")
    private Instant completedAt;

    @Type(
        value = EnumArrayType.class,
        parameters = @Parameter(name = EnumArrayType.SQL_ARRAY_TYPE, value = "onboarding_step")
    )
    @Column(name = "skipped_steps", columnDefinition = "onboarding_step[]")
    @Builder.Default
    private OnboardingStepType[] skippedSteps = new OnboardingStepType[0];

    @Column(name = "last_active_at")
    @Builder.Default
    private Instant lastActiveAt = Instant.now();

    // ========== Timestamps ==========

    @Column(name = "created_at", updatable = false)
    @Builder.Default
    private Instant createdAt = Instant.now();

    @Column(name = "updated_at")
    @Builder.Default
    private Instant updatedAt = Instant.now();

    @PreUpdate
    protected void onUpdate() {
        this.updatedAt = Instant.now();
        this.lastActiveAt = Instant.now();
    }

    // ========== Helper Methods ==========

    /**
     * Check if onboarding is complete.
     */
    public boolean isCompleted() {
        return completedAt != null;
    }

    /**
     * Check if a specific step is completed.
     */
    public boolean isStepCompleted(OnboardingStepType step) {
        if (stepsCompleted == null) return false;
        return Arrays.asList(stepsCompleted).contains(step);
    }

    /**
     * Check if a specific step was skipped.
     */
    public boolean isStepSkipped(OnboardingStepType step) {
        if (skippedSteps == null) return false;
        return Arrays.asList(skippedSteps).contains(step);
    }

    /**
     * Mark a step as completed.
     */
    public void completeStep(OnboardingStepType step) {
        if (!isStepCompleted(step)) {
            List<OnboardingStepType> completed = new ArrayList<>(Arrays.asList(stepsCompleted));
            completed.add(step);
            this.stepsCompleted = completed.toArray(new OnboardingStepType[0]);
        }

        // Move to next step
        if (step.ordinal() < OnboardingStepType.COMPLETE.ordinal()) {
            this.currentStep = step.next();
        }
    }

    /**
     * Skip a step.
     */
    public void skipStep(OnboardingStepType step) {
        if (step.isOptional() && !isStepSkipped(step)) {
            List<OnboardingStepType> skipped = new ArrayList<>(Arrays.asList(skippedSteps));
            skipped.add(step);
            this.skippedSteps = skipped.toArray(new OnboardingStepType[0]);

            // Move to next step
            if (step.ordinal() < OnboardingStepType.COMPLETE.ordinal()) {
                this.currentStep = step.next();
            }
        }
    }

    /**
     * Complete the entire onboarding.
     */
    public void completeOnboarding() {
        this.currentStep = OnboardingStepType.COMPLETE;
        completeStep(OnboardingStepType.COMPLETE);
        this.completedAt = Instant.now();
    }

    /**
     * Get completion percentage.
     */
    public int getCompletionPercentage() {
        int totalSteps = OnboardingStepType.getTotalSteps();
        int completedCount = stepsCompleted != null ? stepsCompleted.length : 0;
        int skippedCount = skippedSteps != null ? skippedSteps.length : 0;
        return (int) (((double) (completedCount + skippedCount) / totalSteps) * 100);
    }

    /**
     * Get remaining steps.
     */
    public List<OnboardingStepType> getRemainingSteps() {
        List<OnboardingStepType> remaining = new ArrayList<>();
        Set<OnboardingStepType> completed = new HashSet<>(Arrays.asList(stepsCompleted != null ? stepsCompleted : new OnboardingStepType[0]));
        Set<OnboardingStepType> skipped = new HashSet<>(Arrays.asList(skippedSteps != null ? skippedSteps : new OnboardingStepType[0]));

        for (OnboardingStepType step : OnboardingStepType.values()) {
            if (!completed.contains(step) && !skipped.contains(step)) {
                remaining.add(step);
            }
        }
        return remaining;
    }

    /**
     * Get completed steps as a list.
     */
    public List<OnboardingStepType> getCompletedStepsList() {
        return stepsCompleted != null ? Arrays.asList(stepsCompleted) : Collections.emptyList();
    }

    /**
     * Set step-specific data.
     */
    public void setStepDataValue(String stepName, Object data) {
        if (stepData == null) {
            stepData = new HashMap<>();
        }
        stepData.put(stepName, data);
    }

    /**
     * Get step-specific data.
     */
    @SuppressWarnings("unchecked")
    public <T> T getStepDataValue(String stepName, Class<T> type) {
        if (stepData == null) return null;
        Object value = stepData.get(stepName);
        return type.isInstance(value) ? (T) value : null;
    }

    /**
     * Get organization ID.
     */
    public UUID getOrganizationId() {
        return organization != null ? organization.getId() : null;
    }

    /**
     * Go back to a previous step.
     */
    public void goToStep(OnboardingStepType step) {
        // Can only go back to completed steps or current step
        if (isStepCompleted(step) || step.ordinal() <= currentStep.ordinal()) {
            this.currentStep = step;
        }
    }
}
