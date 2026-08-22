package com.zoomclone.common.security.jwt.service;

import com.zoomclone.common.redis.enums.RedisKeyType;
import com.zoomclone.common.security.jwt.JwtProperties;
import com.zoomclone.common.security.jwt.JwtTokenProvider;
import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.util.Set;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class TokenStorageService {
    private final StringRedisTemplate redisTemplate;
    private final JwtProperties jwtProperties;
    private final JwtTokenProvider tokenProvider;

    public Set<String> getRefreshTokens(Long userId) {
        String key = RedisKeyType.REFRESH_TOKEN.getKey(userId);
        return redisTemplate.opsForSet().members(key);
    }

    public void setRefreshToken(UUID userId, String refreshToken) {
        String key = RedisKeyType.REFRESH_TOKEN.getKey(userId);
        String jti = tokenProvider.getJtiFromToken(refreshToken);
        redisTemplate.opsForSet().add(key, jti);
        redisTemplate.expire(key, Duration.ofMillis(jwtProperties.getRefreshTokenValidity()));
    }
}
