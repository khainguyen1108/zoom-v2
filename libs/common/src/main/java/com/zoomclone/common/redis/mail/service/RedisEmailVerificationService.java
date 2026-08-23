package com.zoomclone.common.redis.mail.service;

import com.zoomclone.common.redis.enums.RedisKeyType;
import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;


@Service
@RequiredArgsConstructor
public class RedisEmailVerificationService {
    private final StringRedisTemplate redisTemplate;

    public void setVerificationCode(String email, String verificationCode) {
        redisTemplate.opsForValue().set(
                RedisKeyType.VERIFICATION_CODE.getKey(email),
                verificationCode,
                RedisKeyType.VERIFICATION_CODE.getDefaultTtl()
        );
    }

    public String getVerificationCode(String email) {
        return redisTemplate.opsForValue().get(RedisKeyType.VERIFICATION_CODE.getKey(email));
    }

    public void deleteVerificationCode(String email) {
        redisTemplate.delete(RedisKeyType.VERIFICATION_CODE.getKey(email));
    }

    public void setEmailVerified(String email) {
        redisTemplate.opsForValue().set(
                RedisKeyType.EMAIL_VERIFIED.getKey(email),
                "VERIFIED",
                RedisKeyType.EMAIL_VERIFIED.getDefaultTtl()
        );
    }

    public String getEmailVerified(String email) {
        return redisTemplate.opsForValue().get(RedisKeyType.EMAIL_VERIFIED.getKey(email));
    }

    public void deleteEmailVerified(String email) {
        redisTemplate.delete(RedisKeyType.EMAIL_VERIFIED.getKey(email));
    }

    public long increaseVerificationFailCount(String email) {
        String key = RedisKeyType.VERIFICATION_FAIL_COUNT.getKey(email);
        Boolean isNew = redisTemplate.opsForValue().setIfAbsent(key, "1", RedisKeyType.VERIFICATION_FAIL_COUNT.getDefaultTtl());

        if (Boolean.TRUE.equals(isNew)) {
            return 1L;
        }

        Long count = redisTemplate.opsForValue().increment(key);
        return count != null ? count : 0L;
    }

    public long getVerificationFailCount(String email) {
        String key = RedisKeyType.VERIFICATION_FAIL_COUNT.getKey(email);
        String count = redisTemplate.opsForValue().get(key);

        return count != null ? Long.parseLong(count) : 0L;
    }

    public void deleteVerificationFailCount(String email) {
        redisTemplate.delete(RedisKeyType.VERIFICATION_FAIL_COUNT.getKey(email));
    }
}
