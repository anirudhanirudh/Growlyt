package com.growlyt.module.user.entity;

/**
 * User account status enum.
 * Maps to PostgreSQL enum type 'user_status'.
 */
public enum UserStatus {
    ACTIVE,
    INACTIVE,
    SUSPENDED,
    PENDING_VERIFICATION
}
