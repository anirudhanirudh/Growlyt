package com.growlyt.module.enterprise.repository;

import com.growlyt.module.enterprise.entity.UserMfaSettings;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface UserMfaSettingsRepository extends JpaRepository<UserMfaSettings, UUID> {

    Optional<UserMfaSettings> findByUser_Id(UUID userId);

    boolean existsByUser_Id(UUID userId);

    @Query("SELECT ums.mfaEnabled FROM UserMfaSettings ums WHERE ums.user.id = :userId")
    Optional<Boolean> isMfaEnabledForUser(@Param("userId") UUID userId);

    @Query("SELECT ums FROM UserMfaSettings ums WHERE ums.user.id = :userId AND ums.mfaEnabled = true")
    Optional<UserMfaSettings> findEnabledByUserId(@Param("userId") UUID userId);
}
