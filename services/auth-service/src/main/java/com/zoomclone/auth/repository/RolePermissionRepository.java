package com.zoomclone.auth.repository;

import com.zoomclone.auth.entity.RolePermissionEntity;
import com.zoomclone.auth.entity.id.RolePermissionId;
import org.springframework.data.jpa.repository.JpaRepository;

public interface RolePermissionRepository extends JpaRepository<RolePermissionEntity, RolePermissionId> {
}
