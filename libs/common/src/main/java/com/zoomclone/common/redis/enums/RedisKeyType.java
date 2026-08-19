package com.zoomclone.common.redis.enums;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

import java.time.Duration;

@Getter
@RequiredArgsConstructor
public enum RedisKeyType {
    ROLE_PERMISSIONS("auth:role:{roleCode}", "permissions assigned to a role", RedisDataType.SET, Duration.ofDays(1));

    private final String keyPattern;
    private final String description;
    private final RedisDataType dataType;
    private final Duration defaultTtl;

    public String getKey() {
        if (keyPattern.contains("{")) {
            throw new IllegalStateException(String.format("This key don't requires a parameter: %s", keyPattern));
        }
        return keyPattern;
    }

    public String getKey(Object param) {
        if (!keyPattern.contains("{")) {
            throw new IllegalStateException(String.format("This key requires a parameter: %s", keyPattern));
        }
        return keyPattern.replaceFirst("\\{[^}]+}", String.valueOf(param));

    }
}
