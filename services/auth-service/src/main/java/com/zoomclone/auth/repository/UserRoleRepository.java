package com.zoomclone.auth.repository;

import com.zoomclone.auth.entity.UserRoleEntity;
import com.zoomclone.auth.entity.id.UserRoleId;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface UserRoleRepository extends JpaRepository<UserRoleEntity, UserRoleId> {
    List<UserRoleEntity> findAllByUserId(UUID userId);
}
