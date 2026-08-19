package com.zoomclone.auth.repository;

import com.zoomclone.auth.entity.UserRoleEntity;
import com.zoomclone.auth.entity.id.UserRoleId;
import org.springframework.data.jpa.repository.JpaRepository;

public interface UserRoleRepository extends JpaRepository<UserRoleEntity, UserRoleId> {
}
