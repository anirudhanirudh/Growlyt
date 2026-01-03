package com.growlyt.module.enterprise.repository;

import com.growlyt.module.enterprise.entity.Permission;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface PermissionRepository extends JpaRepository<Permission, UUID> {

    Optional<Permission> findByCode(String code);

    List<Permission> findByCategory_CategoryOrderBySortOrder(String category);

    @Query("SELECT p FROM Permission p JOIN FETCH p.category ORDER BY p.category.sortOrder, p.sortOrder")
    List<Permission> findAllWithCategories();

    @Query("SELECT p.code FROM Permission p")
    List<String> findAllCodes();

    boolean existsByCode(String code);
}
