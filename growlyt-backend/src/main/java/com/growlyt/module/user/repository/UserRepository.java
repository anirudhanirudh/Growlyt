package com.growlyt.module.user.repository;

import com.growlyt.module.user.entity.User;
import com.growlyt.module.user.entity.UserStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Repository for User entity operations.
 */
@Repository
public interface UserRepository extends JpaRepository<User, UUID> {

    /**
     * Find user by email address.
     */
    Optional<User> findByEmail(String email);

    /**
     * Find user by email, ignoring case.
     */
    Optional<User> findByEmailIgnoreCase(String email);

    /**
     * Check if a user exists with the given email.
     */
    boolean existsByEmail(String email);

    /**
     * Check if a user exists with the given email, ignoring case.
     */
    boolean existsByEmailIgnoreCase(String email);

    /**
     * Find users by status.
     */
    List<User> findByStatus(UserStatus status);

    /**
     * Find users by status with pagination.
     */
    Page<User> findByStatus(UserStatus status, Pageable pageable);

    /**
     * Find users created after a specific date.
     */
    List<User> findByCreatedAtAfter(Instant date);

    /**
     * Find users with verified email.
     */
    @Query("SELECT u FROM User u WHERE u.emailVerifiedAt IS NOT NULL")
    List<User> findVerifiedUsers();

    /**
     * Find users who haven't logged in since a specific date.
     */
    @Query("SELECT u FROM User u WHERE u.lastLoginAt < :date OR u.lastLoginAt IS NULL")
    List<User> findInactiveUsers(@Param("date") Instant date);

    /**
     * Find locked users.
     */
    @Query("SELECT u FROM User u WHERE u.lockedUntil > :now")
    List<User> findLockedUsers(@Param("now") Instant now);

    /**
     * Unlock users whose lock has expired.
     */
    @Modifying
    @Query("UPDATE User u SET u.lockedUntil = NULL, u.failedLoginAttempts = 0 WHERE u.lockedUntil <= :now")
    int unlockExpiredUsers(@Param("now") Instant now);

    /**
     * Find users by IDs.
     */
    List<User> findByIdIn(List<UUID> ids);

    /**
     * Search users by name or email.
     */
    @Query("SELECT u FROM User u WHERE LOWER(u.firstName) LIKE LOWER(CONCAT('%', :query, '%')) " +
           "OR LOWER(u.lastName) LIKE LOWER(CONCAT('%', :query, '%')) " +
           "OR LOWER(u.email) LIKE LOWER(CONCAT('%', :query, '%'))")
    Page<User> searchUsers(@Param("query") String query, Pageable pageable);
}
