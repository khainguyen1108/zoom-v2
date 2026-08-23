package com.zoomclone.auth.repository;

import com.zoomclone.auth.entity.RolePermissionEntity;
import com.zoomclone.auth.entity.id.RolePermissionId;
import com.zoomclone.common.security.enums.SystemRoleEnum;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface RolePermissionRepository extends JpaRepository<RolePermissionEntity, RolePermissionId> {
    @Query("SELECT rp FROM RolePermissionEntity rp JOIN FETCH rp.permission JOIN FETCH rp.role WHERE rp.role.code IN :roles")
    List<RolePermissionEntity> findAllByRoleCodeIn(@Param("roles") List<SystemRoleEnum> roles);
}
