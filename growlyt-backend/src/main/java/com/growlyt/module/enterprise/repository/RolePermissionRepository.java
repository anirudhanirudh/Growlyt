package com.growlyt.module.enterprise.repository;

import com.growlyt.module.enterprise.entity.RolePermission;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface RolePermissionRepository extends JpaRepository<RolePermission, UUID> {

    List<RolePermission> findByCustomRole_Id(UUID customRoleId);

    List<RolePermission> findByCustomRole_IdAndGrantedTrue(UUID customRoleId);

    @Modifying
    @Query("DELETE FROM RolePermission rp WHERE rp.customRole.id = :roleId")
    void deleteByCustomRoleId(@Param("roleId") UUID customRoleId);

    boolean existsByCustomRole_IdAndPermission(UUID customRoleId, String permission);

    @Query("SELECT rp.permission FROM RolePermission rp WHERE rp.customRole.id = :roleId AND rp.granted = true")
    List<String> findGrantedPermissionsByRoleId(@Param("roleId") UUID roleId);
}
