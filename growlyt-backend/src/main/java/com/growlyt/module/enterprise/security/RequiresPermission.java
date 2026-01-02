package com.growlyt.module.enterprise.security;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * Annotation to enforce granular permission checks on methods.
 * Uses the custom role permission system defined in enterprise module.
 */
@Target({ElementType.METHOD, ElementType.TYPE})
@Retention(RetentionPolicy.RUNTIME)
public @interface RequiresPermission {

    /**
     * Required permission(s). If multiple, user must have at least one (OR logic).
     * Examples: "content.create", "leads.view", "settings.edit"
     */
    String[] value();

    /**
     * If true, user must have ALL specified permissions (AND logic).
     * Default is false (OR logic).
     */
    boolean requireAll() default false;

    /**
     * Minimum role required regardless of custom permissions.
     * Default is VIEWER.
     */
    String minRole() default "VIEWER";

    /**
     * Whether to log denied access attempts.
     * Default is true.
     */
    boolean auditDenied() default true;
}
