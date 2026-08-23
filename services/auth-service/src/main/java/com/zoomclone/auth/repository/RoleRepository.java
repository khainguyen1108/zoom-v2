package com.zoomclone.auth.repository;

import com.zoomclone.auth.entity.RoleEntity;
import com.zoomclone.common.security.enums.SystemRoleEnum;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface RoleRepository extends JpaRepository<RoleEntity, UUID> {
    Optional<RoleEntity> findByCode(SystemRoleEnum code);
}
