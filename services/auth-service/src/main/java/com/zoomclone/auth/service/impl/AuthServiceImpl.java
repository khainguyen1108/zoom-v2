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
import com.zoomclone.auth.repository.AuthUserRepository;
import com.zoomclone.auth.repository.RefreshTokenRepository;
import com.zoomclone.auth.repository.RoleRepository;
import com.zoomclone.auth.repository.UserRoleRepository;
import com.zoomclone.auth.security.service.CookieManager;
import com.zoomclone.auth.service.AuthService;
import com.zoomclone.common.security.enums.SystemRoleEnum;
import com.zoomclone.common.security.jwt.JwtTokenProvider;
import com.zoomclone.common.web.exception.BusinessException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;

import static com.zoomclone.auth.exception.AuthErrorCode.DEFAULT_ROLE_NOTFOUND;

@Slf4j
@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {

    private final AuthUserRepository userRepository;
    private final RefreshTokenRepository refreshTokenRepository;
    private final RoleRepository roleRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtTokenProvider tokenProvider;
    private final UserRoleRepository userRoleRepository;
    private final CookieManager cookieManager;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public UserInfoResponse signup(RegisterRequest request) {
        validateEmailNotExists(request.getEmail());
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
    public UserInfoResponse login(LoginRequest request, HttpServletRequest httpRequest, HttpServletResponse httpResponse) {
        AuthUserEntity user = validateCredentials(request.getEmail(), request.getPassword());
        List<SystemRoleEnum> roles = userRoleRepository.findAllByUserId(user.getId())
                .stream()
                .map(UserRoleEntity::getRole)
                .map(RoleEntity::getCode).toList();
        validateLoginable(user);
        String accessToken = tokenProvider.generateAccessToken(user.getId(), roles);
        String refreshToken = tokenProvider.generateRefreshToken(user.getId());
        cookieManager.setTokenCookies(httpResponse, accessToken, refreshToken);

        return UserInfoResponse.from(user);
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
                .email(request.getEmail().trim().toLowerCase())
                .passwordHash(passwordEncoder.encode(request.getPassword()))
                .fullName(request.getFullName().trim())
                .status(AuthUserStatus.ACTIVE)
                .createdAt(OffsetDateTime.now())
                .updatedAt(OffsetDateTime.now())
                .build();
    }

    private void assignDefaultRole(AuthUserEntity user) {
        RoleEntity role = roleRepository.findByCode(SystemRoleEnum.ROLE_USER.getValue())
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
