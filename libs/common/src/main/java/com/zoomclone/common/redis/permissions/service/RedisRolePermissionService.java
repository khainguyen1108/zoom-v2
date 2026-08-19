package com.zoomclone.common.redis.permissions.service;

import com.zoomclone.common.redis.enums.RedisKeyType;
import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.util.Collections;
import java.util.Set;

@Service
@RequiredArgsConstructor
public class RedisRolePermissionService {
    private final StringRedisTemplate redisTemplate;

    public void setPermission(String roleCode, Set<String> permissions) {
        String key = RedisKeyType.ROLE_PERMISSIONS.getKey(roleCode);
        redisTemplate.opsForSet().add(key, permissions.toArray(String[]::new));

        Duration defaultTtl = RedisKeyType.ROLE_PERMISSIONS.getDefaultTtl();
        if (defaultTtl != null) {
            redisTemplate.expire(key, defaultTtl);
        }
    }

    public Set<String> getPermissions(String roleCode) {
        String key = RedisKeyType.ROLE_PERMISSIONS.getKey(roleCode);
        Set<String> permissions = redisTemplate.opsForSet().members(key);
        return permissions != null ? permissions : Collections.emptySet();
    }
}
