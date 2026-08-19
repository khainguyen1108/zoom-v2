package com.zoomclone.common.security.context;

import com.zoomclone.common.security.exception.SecurityErrorCode;
import com.zoomclone.common.security.principal.UserPrincipal;
import com.zoomclone.common.web.exception.BusinessException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

import java.util.Optional;
import java.util.UUID;

public final class SecurityUtils {

    private SecurityUtils() {}

    public static Optional<UserPrincipal> getCurrentUser() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication != null && authentication.getPrincipal() instanceof UserPrincipal principal) {
            return Optional.of(principal);
        }
        return Optional.empty();
    }

    public static UUID getCurrentUserId() {
        return getCurrentUser()
                .map(UserPrincipal::getId)
                .orElseThrow(() -> new BusinessException(SecurityErrorCode.UNAUTHORIZED));
    }

    public static String getCurrentUserEmail() {
        return getCurrentUser()
                .map(UserPrincipal::getEmail)
                .orElseThrow(() -> new BusinessException(SecurityErrorCode.UNAUTHORIZED));
    }
}
