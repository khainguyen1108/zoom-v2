package com.zoomclone.auth.service;

import com.zoomclone.auth.dto.request.LoginRequest;
import com.zoomclone.auth.dto.request.RefreshTokenRequest;
import com.zoomclone.auth.dto.request.RegisterRequest;
import com.zoomclone.auth.dto.response.AuthResponse;
import com.zoomclone.auth.dto.response.UserProfileResponse;
import com.zoomclone.auth.entity.AuthUserEntity;
import com.zoomclone.auth.entity.RefreshTokenEntity;
import com.zoomclone.auth.enums.AuthUserStatus;
import com.zoomclone.auth.exception.AuthErrorCode;
import com.zoomclone.auth.repository.AuthUserRepository;
import com.zoomclone.auth.repository.RefreshTokenRepository;
import com.zoomclone.common.security.jwt.JwtTokenProvider;
import com.zoomclone.common.web.exception.BusinessException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.time.OffsetDateTime;
import java.util.HexFormat;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {

    private final AuthUserRepository userRepository;
    private final RefreshTokenRepository refreshTokenRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtTokenProvider tokenProvider;

    @Override
    @Transactional
    public AuthResponse register(RegisterRequest request) {
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new BusinessException(AuthErrorCode.EMAIL_ALREADY_EXISTS);
        }

        OffsetDateTime now = OffsetDateTime.now();
        AuthUserEntity user = AuthUserEntity.builder()
                .id(UUID.randomUUID())
                .email(request.getEmail().toLowerCase().trim())
                .passwordHash(passwordEncoder.encode(request.getPassword()))
                .fullName(request.getFullName().trim())
                .status(AuthUserStatus.ACTIVE)
                .createdAt(now)
                .updatedAt(now)
                .build();

        userRepository.save(user);

        return generateAuthResponse(user, null);
    }

    @Override
    @Transactional
    public AuthResponse login(LoginRequest request) {
        AuthUserEntity user = userRepository.findByEmail(request.getEmail().toLowerCase().trim())
                .orElseThrow(() -> new BusinessException(AuthErrorCode.INVALID_CREDENTIALS));

        if (!passwordEncoder.matches(request.getPassword(), user.getPasswordHash())) {
            throw new BusinessException(AuthErrorCode.INVALID_CREDENTIALS);
        }

        if (user.getStatus() != AuthUserStatus.ACTIVE) {
            throw new BusinessException(AuthErrorCode.ACCOUNT_LOCKED);
        }

        return generateAuthResponse(user, request.getDeviceId());
    }

    @Override
    @Transactional
    public AuthResponse refreshToken(RefreshTokenRequest request) {
        String refreshToken = request.getRefreshToken();
        if (!tokenProvider.validateToken(refreshToken)) {
            throw new BusinessException(AuthErrorCode.REFRESH_TOKEN_INVALID);
        }

        String tokenHash = hashToken(refreshToken);
        RefreshTokenEntity tokenEntity = refreshTokenRepository.findByTokenHash(tokenHash)
                .orElseThrow(() -> new BusinessException(AuthErrorCode.REFRESH_TOKEN_INVALID));

        if (tokenEntity.isRevoked()) {
            throw new BusinessException(AuthErrorCode.REFRESH_TOKEN_REVOKED);
        }

        if (tokenEntity.isExpired()) {
            throw new BusinessException(AuthErrorCode.REFRESH_TOKEN_INVALID);
        }

        // Token Rotation: thu hồi token cũ
        tokenEntity.setRevokedAt(OffsetDateTime.now());
        refreshTokenRepository.save(tokenEntity);

        AuthUserEntity user = tokenEntity.getUser();
        if (user.getStatus() != AuthUserStatus.ACTIVE) {
            throw new BusinessException(AuthErrorCode.ACCOUNT_LOCKED);
        }

        return generateAuthResponse(user, tokenEntity.getDeviceId());
    }

    @Override
    @Transactional
    public void logout(String refreshToken) {
        if (refreshToken != null && tokenProvider.validateToken(refreshToken)) {
            String tokenHash = hashToken(refreshToken);
            refreshTokenRepository.findByTokenHash(tokenHash).ifPresent(entity -> {
                entity.setRevokedAt(OffsetDateTime.now());
                refreshTokenRepository.save(entity);
            });
        }
    }

    @Override
    @Transactional(readOnly = true)
    public UserProfileResponse getProfile(UUID userId) {
        AuthUserEntity user = userRepository.findById(userId)
                .orElseThrow(() -> new BusinessException(AuthErrorCode.USER_NOT_FOUND));
        return toProfileResponse(user);
    }

    private AuthResponse generateAuthResponse(AuthUserEntity user, String deviceId) {
        String accessToken = tokenProvider.generateAccessToken(user.getId(), user.getEmail());
        String refreshToken = tokenProvider.generateRefreshToken(user.getId());

        OffsetDateTime now = OffsetDateTime.now();
        RefreshTokenEntity refreshTokenEntity = RefreshTokenEntity.builder()
                .id(UUID.randomUUID())
                .user(user)
                .tokenHash(hashToken(refreshToken))
                .deviceId(deviceId)
                .expiresAt(now.plusDays(7))
                .createdAt(now)
                .build();

        refreshTokenRepository.save(refreshTokenEntity);

        return AuthResponse.builder()
                .accessToken(accessToken)
                .refreshToken(refreshToken)
                .expiresIn(tokenProvider.getAccessTokenExpirationInSeconds())
                .user(toProfileResponse(user))
                .build();
    }

    private UserProfileResponse toProfileResponse(AuthUserEntity user) {
        return UserProfileResponse.builder()
                .id(user.getId())
                .email(user.getEmail())
                .fullName(user.getFullName())
                .avatarUrl(user.getAvatarUrl())
                .status(user.getStatus())
                .build();
    }

    private String hashToken(String token) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hash = digest.digest(token.getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(hash);
        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException("SHA-256 algorithm not found", e);
        }
    }
}
