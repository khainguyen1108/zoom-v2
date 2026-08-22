package com.zoomclone.common.security.jwt.service;

import com.zoomclone.common.redis.enums.RedisKeyType;
import com.zoomclone.common.security.jwt.JwtTokenProvider;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.time.Duration;

@Slf4j
@Service
@RequiredArgsConstructor
public class TokenBlackListService {
    private final StringRedisTemplate redisTemplate;
    private final JwtTokenProvider tokenProvider;

    public void blackListAccessToken(String token) {
        blacklistToken(token, RedisKeyType.BLACKLIST_ACCESS);
    }

    public void blackListRefreshToken(String token) {
        blacklistToken(token, RedisKeyType.BLACKLIST_REFRESH);
    }

    public void blacklistAllUserTokens(String token) {
    }

    private void blacklistToken(String token, RedisKeyType keyType) {
        long remainingTtl = tokenProvider.getRemainingValidity(token);
        if (remainingTtl <= 0) {
            return;
        }

        String jti = tokenProvider.getJtiFromToken(token);
        redisTemplate.opsForValue().set(
                keyType.getKey(jti),
                "1",
                Duration.ofMillis(remainingTtl)
        );
    }

    public boolean isAccessTokenBlacklisted(String token) {
        return redisTemplate.hasKey(RedisKeyType.BLACKLIST_ACCESS.getKey(tokenProvider.getJtiFromToken(token)));
    }

    public boolean isRefreshTokenBlacklisted(String token) {
        return redisTemplate.hasKey(RedisKeyType.BLACKLIST_REFRESH.getKey(tokenProvider.getJtiFromToken(token)));
    }
}
