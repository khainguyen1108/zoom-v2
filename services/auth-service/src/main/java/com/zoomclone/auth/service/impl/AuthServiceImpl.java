package com.zoomclone.auth.service.impl;

import com.zoomclone.auth.dto.request.RegisterRequest;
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
import com.zoomclone.auth.service.AuthService;
import com.zoomclone.common.security.enums.SystemRoleEnum;
import com.zoomclone.common.security.jwt.JwtTokenProvider;
import com.zoomclone.common.web.exception.BusinessException;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.OffsetDateTime;
import java.util.UUID;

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

    @Override
    @Transactional
    public void signup(RegisterRequest request) {
        validateEmailNotExists(request.getEmail());
        AuthUserEntity user = createUser(request);

        userRepository.save(user);

        assignDefaultRole(user);

    }

    private void validateEmailNotExists(String email) {
        if (userRepository.existsByEmail(email)) {
            throw new BusinessException(AuthErrorCode.EMAIL_ALREADY_EXISTS);
        }
    }

    private AuthUserEntity createUser(RegisterRequest request) {
        OffsetDateTime now = OffsetDateTime.now();

        return AuthUserEntity.builder()
                .id(UUID.randomUUID())
                .email(request.getEmail().trim().toLowerCase())
                .passwordHash(passwordEncoder.encode(request.getPassword()))
                .fullName(request.getFullName().trim())
                .status(AuthUserStatus.ACTIVE)
                .createdAt(now)
                .updatedAt(now)
                .build();
    }

    private void assignDefaultRole(AuthUserEntity user) {
        RoleEntity role = roleRepository.findByCode(SystemRoleEnum.ROLE_USER.getValue())
                .orElseThrow(() -> new IllegalStateException("Default role USER not found"));

        UserRoleEntity userRole = UserRoleEntity.builder()
                .id(new UserRoleId(user.getId(), role.getId()))
                .user(user)
                .role(role)
                .createdAt(OffsetDateTime.now())
                .build();

        userRoleRepository.save(userRole);
    }
}
