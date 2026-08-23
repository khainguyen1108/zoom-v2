package com.zoomclone.auth.repository;

import com.zoomclone.auth.entity.UserRoleEntity;
import com.zoomclone.auth.entity.id.UserRoleId;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.UUID;

public interface UserRoleRepository extends JpaRepository<UserRoleEntity, UserRoleId> {
    @Query("SELECT ur FROM UserRoleEntity ur JOIN FETCH ur.role WHERE ur.user.id = :userId")
    List<UserRoleEntity> findAllByUserId(@Param("userId") UUID userId);
}
