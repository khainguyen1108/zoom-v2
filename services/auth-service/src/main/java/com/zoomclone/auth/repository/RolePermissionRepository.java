package com.zoomclone.auth.repository;

import com.zoomclone.auth.entity.RolePermissionEntity;
import com.zoomclone.auth.entity.id.RolePermissionId;
import com.zoomclone.common.security.enums.SystemRoleEnum;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface RolePermissionRepository extends JpaRepository<RolePermissionEntity, RolePermissionId> {
    List<RolePermissionEntity> findAllByRoleCodeIn(List<SystemRoleEnum> roles);
}
