package com.zoomclone.auth.service.impl;

import com.zoomclone.auth.dto.request.LoginRequest;
import com.zoomclone.auth.dto.request.RegisterRequest;
import com.zoomclone.auth.dto.response.UserInfoResponse;
import com.zoomclone.auth.entity.AuthUserEntity;
import com.zoomclone.auth.entity.RoleEntity;
import com.zoomclone.auth.entity.UserRoleEntity;
import com.zoomclone.auth.entity.id.UserRoleId;
import com.zoomclone.auth.enums.AuthUserStatus;
import com.zoomclone.auth.exception.AuthErrorCode;
import com.zoomclone.auth.repository.*;
import com.zoomclone.auth.service.AuthService;
import com.zoomclone.auth.service.EmailVerificationService;
import com.zoomclone.common.security.enums.SystemRoleEnum;
import com.zoomclone.common.security.jwt.JwtTokenProvider;
import com.zoomclone.common.security.jwt.service.CookieManagerService;
import com.zoomclone.common.security.jwt.service.TokenBlackListService;
import com.zoomclone.common.security.jwt.service.TokenStorageService;
import com.zoomclone.common.web.exception.BusinessException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import static com.zoomclone.auth.exception.AuthErrorCode.DEFAULT_ROLE_NOTFOUND;

@Slf4j
@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {

    private final AuthUserRepository userRepository;
    private final RoleRepository roleRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtTokenProvider tokenProvider;
    private final UserRoleRepository userRoleRepository;
    private final CookieManagerService cookieManager;
    private final RolePermissionRepository rolePermissionRepository;
    private final TokenStorageService tokenStorageService;
    private final TokenBlackListService tokenBlackListService;
    private final EmailVerificationService emailVerificationService;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public UserInfoResponse signup(RegisterRequest request) {
        if (!emailVerificationService.isEmailVerified(request.email())) {
            throw new BusinessException(AuthErrorCode.EMAIL_NOT_VERIFIED);
        }
        validateEmailNotExists(request.email());
        AuthUserEntity user = createUser(request);

        userRepository.save(user);

        assignDefaultRole(user);

        return UserInfoResponse.builder()
                .id(user.getId())
                .email(user.getEmail())
                .name(user.getFullName())
                .build();
    }

    @Override
    @Transactional(readOnly = true)
    public UserInfoResponse login(LoginRequest request, HttpServletRequest httpRequest, HttpServletResponse httpResponse) {
        AuthUserEntity user = validateCredentials(request.getEmail(), request.getPassword());
        validateLoginable(user);
        List<String> authorities = getAuthorities(user);
        String accessToken = tokenProvider.generateAccessToken(user.getId(), authorities);
        String refreshToken = tokenProvider.generateRefreshToken(user.getId());
        tokenStorageService.setRefreshToken(user.getId(), refreshToken);

        cookieManager.setTokenCookies(httpResponse, accessToken, refreshToken);

        return UserInfoResponse.from(user);
    }

    @Override
    @Transactional(readOnly = true)
    public void refreshTokens(HttpServletRequest httpRequest, HttpServletResponse httpResponse) {
        String refreshToken = cookieManager.extractRefreshToken(httpRequest);
        tokenProvider.validateToken(refreshToken);

        if (tokenBlackListService.isRefreshTokenBlacklisted(refreshToken)) {
            throw new BusinessException(AuthErrorCode.REFRESH_TOKEN_INVALID);
        }

        UUID userId = tokenProvider.getUserIdFromToken(refreshToken);

        AuthUserEntity user = userRepository.findById(userId)
                .orElseThrow(() -> new BusinessException(AuthErrorCode.USER_NOT_FOUND));

        validateLoginable(user);
        List<String> authorities = getAuthorities(user);

        String newAccessToken = tokenProvider.generateAccessToken(userId, authorities);
        String newRefreshToken = tokenProvider.generateRefreshToken(userId);
        cookieManager.setTokenCookies(httpResponse, newAccessToken, newRefreshToken);

        tokenBlackListService.blackListRefreshToken(refreshToken);

        log.info("Refreshing tokens for user: userId={}", userId);
    }

    @Override
    public void logout(HttpServletRequest httpRequest, HttpServletResponse httpResponse) {
        String accessToken = cookieManager.extractAccessToken(httpRequest);
        String refreshToken = cookieManager.extractRefreshToken(httpRequest);
        tokenBlackListService.blackListAccessToken(accessToken);
        tokenBlackListService.blackListRefreshToken(refreshToken);
        cookieManager.clearTokenCookies(httpResponse);

        log.info("Logging out user");
    }

    @Override
    @Transactional(readOnly = true)
    public UserInfoResponse getMyUserInfo(HttpServletRequest httpRequest) {
        String accessToken = cookieManager.extractAccessToken(httpRequest);
        tokenProvider.validateToken(accessToken);

        UUID userId = tokenProvider.getUserIdFromToken(accessToken);

        AuthUserEntity user = userRepository.findById(userId)
                .orElseThrow(() -> new BusinessException(AuthErrorCode.USER_NOT_FOUND));
        return UserInfoResponse.from(user);
    }

    private List<String> getAuthorities(AuthUserEntity user) {
        List<SystemRoleEnum> roles = userRoleRepository.findAllByUserId(user.getId())
                .stream()
                .map(ur -> ur.getRole().getCode())
                .toList();

        List<String> permissions = rolePermissionRepository.findAllByRoleCodeIn(roles)
                .stream()
                .map(rp -> rp.getPermission().getCode())
                .toList();
        List<String> authorities = new ArrayList<>();
        roles.forEach(role -> authorities.add("ROLE_" + role.getValue()));
        authorities.addAll(permissions);

        return authorities;
    }

    private void validateLoginable(AuthUserEntity user) {
        AuthUserStatus status = user.getStatus();
        if (status == AuthUserStatus.ACTIVE) {
            return;
        }
        switch (status) {
            case DEACTIVATED, SUSPENDED -> throw new BusinessException(AuthErrorCode.ACCOUNT_DEACTIVE);
            case LOCKED -> throw new BusinessException(AuthErrorCode.ACCOUNT_LOCKED);
            default -> throw new BusinessException(AuthErrorCode.ACCOUNT_STATUS_INVALID);
        }
    }

    private AuthUserEntity validateCredentials(String email, String password) {
        AuthUserEntity user = userRepository.findByEmail(email)
                .orElseThrow(() -> new BusinessException(AuthErrorCode.INVALID_CREDENTIALS));

        if (!passwordEncoder.matches(password, user.getPasswordHash())) {
            throw new BusinessException(AuthErrorCode.INVALID_CREDENTIALS);
        }

        return user;
    }

    private void validateEmailNotExists(String email) {
        if (userRepository.existsByEmail(email)) {
            throw new BusinessException(AuthErrorCode.EMAIL_ALREADY_EXISTS);
        }
    }

    private AuthUserEntity createUser(RegisterRequest request) {
        return AuthUserEntity.builder()
                .id(UUID.randomUUID())
                .email(request.email().trim().toLowerCase())
                .passwordHash(passwordEncoder.encode(request.password()))
                .fullName(request.fullName().trim())
                .status(AuthUserStatus.ACTIVE)
                .createdAt(OffsetDateTime.now())
                .updatedAt(OffsetDateTime.now())
                .build();
    }

    private void assignDefaultRole(AuthUserEntity user) {
        RoleEntity role = roleRepository.findByCode(SystemRoleEnum.ROLE_USER)
                .orElseThrow(() -> new BusinessException(DEFAULT_ROLE_NOTFOUND));

        UserRoleEntity userRole = UserRoleEntity.builder()
                .id(new UserRoleId(user.getId(), role.getId()))
                .user(user)
                .role(role)
                .createdAt(OffsetDateTime.now())
                .build();

        userRoleRepository.save(userRole);
    }
}
