package com.growlyt.module.enterprise.repository;

import com.growlyt.module.enterprise.entity.PermissionCategory;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface PermissionCategoryRepository extends JpaRepository<PermissionCategory, UUID> {

    Optional<PermissionCategory> findByCategory(String category);

    @Query("SELECT pc FROM PermissionCategory pc LEFT JOIN FETCH pc.permissions ORDER BY pc.sortOrder")
    List<PermissionCategory> findAllWithPermissions();

    List<PermissionCategory> findAllByOrderBySortOrder();
}
