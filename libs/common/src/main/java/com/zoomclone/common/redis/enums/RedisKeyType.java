package com.zoomclone.common.redis.enums;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

import java.time.Duration;

@Getter
@RequiredArgsConstructor
public enum RedisKeyType {
    BLACKLIST_ACCESS("blacklist:access:{token}", "Access token blacklist", RedisDataType.STRING, null), // Dynamic TTL
    BLACKLIST_REFRESH("blacklist:refresh:{token}", "Refresh token blacklist", RedisDataType.STRING, null), // Dynamic TTL
    BLACKLIST_USERID("blacklist:userid:{userId}", "User blacklist", RedisDataType.STRING, null),
    EMAIL_SEND_COUNT("email_send_count:{email}", "email send count", RedisDataType.STRING, Duration.ofHours(1)),
    REFRESH_TOKEN("refresh_token:{userId}", "refresh token", RedisDataType.STRING, Duration.ofDays(7)),
    VERIFICATION_CODE("verification_code:{email}","verification code" , RedisDataType.STRING , Duration.ofMinutes(5)),
    EMAIL_VERIFIED("email_verified:{email}","email verified" , RedisDataType.STRING ,  Duration.ofDays(1) ),
    VERIFICATION_FAIL_COUNT("verification_fail_count:{email}","verification fail count" ,RedisDataType.STRING , Duration.ofMinutes(5));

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
