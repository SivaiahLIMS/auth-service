package com.sivaiah.auth.repository;

import com.sivaiah.auth.entity.Permission;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

@Repository
public interface PermissionRepository extends JpaRepository<Permission, UUID> {
    Optional<Permission> findByResourceAndAction(String resource, String action);

    @Query("SELECT DISTINCT p FROM Permission p JOIN RolePermission rp ON rp.permission = p JOIN UserRole ur ON ur.role = rp.role WHERE ur.user.id = :userId")
    Set<Permission> findPermissionsByUserId(@Param("userId") UUID userId);

    @Query("SELECT DISTINCT p FROM Permission p JOIN RolePermission rp ON rp.permission = p WHERE rp.role.id = :roleId")
    List<Permission> findByRoleId(@Param("roleId") UUID roleId);
}
