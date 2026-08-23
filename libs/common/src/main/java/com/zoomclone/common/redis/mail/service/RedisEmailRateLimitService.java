package com.zoomclone.common.redis.mail.service;

import com.zoomclone.common.redis.enums.RedisKeyType;
import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class RedisEmailRateLimitService {
    private final StringRedisTemplate redisTemplate;

    public long increaseSendCount(String email) {
        String key = RedisKeyType.EMAIL_SEND_COUNT.getKey(email);
        Boolean isNew = redisTemplate.opsForValue().setIfAbsent(key, "1", RedisKeyType.EMAIL_SEND_COUNT.getDefaultTtl());

        if (Boolean.TRUE.equals(isNew)) {
            return 1L;
        }

        Long count = redisTemplate.opsForValue().increment(key);
        return count != null ? count : 0L;
    }
}
