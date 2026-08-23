package com.zoomclone.auth.service.impl;

import com.zoomclone.auth.exception.AuthErrorCode;
import com.zoomclone.auth.repository.AuthUserRepository;
import com.zoomclone.auth.service.EmailVerificationService;
import com.zoomclone.common.mail.MailAdapter;
import com.zoomclone.common.mail.MailTemplateRenderer;
import com.zoomclone.common.redis.mail.service.RedisEmailRateLimitService;
import com.zoomclone.common.redis.mail.service.RedisEmailVerificationService;
import com.zoomclone.common.web.exception.BusinessException;
import com.zoomclone.common.web.exception.CommonErrorCode;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.Random;

@Slf4j
@Service
@RequiredArgsConstructor
public class EmailVerificationImpl implements EmailVerificationService {

    private final RedisEmailRateLimitService redisEmailRateLimitService;
    private final AuthUserRepository userRepository;
    private final RedisEmailVerificationService redisEmailVerificationService;
    private final MailTemplateRenderer mailTemplateRenderer;
    private final MailAdapter mailAdapter;

    private static final int VERIFICATION_CODE_LENGTH = 6;
    private static final int MAX_SEND_COUNT = 10;
    private static final int MAX_FAIL_COUNT = 10;


    @Override
    public void sendVerificationEmail(String email) {
        long count = redisEmailRateLimitService.increaseSendCount(email);

        if (count > MAX_SEND_COUNT) {
            throw new BusinessException(CommonErrorCode.TOO_MANY_REQUESTS);
        }

        if (userRepository.existsByEmail(email)) {
            throw new BusinessException(AuthErrorCode.EMAIL_ALREADY_EXISTS);
        }

        redisEmailVerificationService.deleteVerificationFailCount(email);
        String verificationCode = generateVerificationCode();
        redisEmailVerificationService.setVerificationCode(email, verificationCode);

        String title = "[ROOM] Email Verification";
        String content = mailTemplateRenderer.createVerificationEmailHtml(verificationCode);
        mailAdapter.send(email, title, content);

        log.info("Email sent to: {}", email);
    }

    @Override
    public void verifyEmail(String email, String verificationCode) {
        long failCount = redisEmailVerificationService.getVerificationFailCount(email);
        if (failCount >= MAX_FAIL_COUNT) {
            throw new BusinessException(AuthErrorCode.VERIFICATION_ATTEMPTS_EXCEEDED);
        }

        String verificationCodeInRedis = redisEmailVerificationService.getVerificationCode(email);

        if (verificationCodeInRedis == null) {
            throw new BusinessException(AuthErrorCode.VERIFICATION_CODE_EXPIRED);
        };

        if (!verificationCodeInRedis.equals(verificationCode)) {
            redisEmailVerificationService.increaseVerificationFailCount(email);
            throw new BusinessException(AuthErrorCode.INVALID_VERIFICATION_CODE);
        }

        redisEmailVerificationService.setEmailVerified(email);
        redisEmailVerificationService.deleteVerificationCode(email);
        redisEmailVerificationService.deleteVerificationFailCount(email);

        log.info("email verified: email={}", email);
    }

    @Override
    public boolean isEmailVerified(String email) {
        String isVerified = redisEmailVerificationService.getEmailVerified(email);
        return isVerified != null && isVerified.equals("VERIFIED");
    }

    private String generateVerificationCode() {
        Random random = new Random();
        StringBuilder code = new StringBuilder();
        for (int i = 0; i < VERIFICATION_CODE_LENGTH; i++) {
            code.append(random.nextInt(10));
        }
        return code.toString();
    }
}
