package com.zoomclone.common.security.jwt.service;


import com.zoomclone.common.security.jwt.JwtProperties;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseCookie;
import org.springframework.stereotype.Service;

import java.time.Duration;

@Service
@RequiredArgsConstructor
public class CookieManagerService {
    private static final String ACCESS_TOKEN_NAME = "accessToken";
    private static final String REFRESH_TOKEN_NAME = "refreshToken";
    private static final String REFRESH_TOKEN_PATH = "/api/v1/auth/refresh";

    private final JwtProperties jwtProperties;

    public String extractAccessToken(HttpServletRequest request) {
        return extractTokenFromCookie(request, ACCESS_TOKEN_NAME);
    }

    public String extractRefreshToken(HttpServletRequest request) {
        return extractTokenFromCookie(request, REFRESH_TOKEN_NAME);
    }

    public void setTokenCookies(HttpServletResponse response, String accessToken, String refreshToken) {
        Duration accessMaxAge = Duration.ofMillis(jwtProperties.getAccessTokenValidity());
        Duration refreshMaxAge = Duration.ofMillis(jwtProperties.getRefreshTokenValidity());
        ResponseCookie accessCookie = buildCookie(accessToken, accessMaxAge);
        ResponseCookie refreshCookie = buildRefreshTokenCookie(refreshToken, refreshMaxAge);

        response.addHeader(HttpHeaders.SET_COOKIE, accessCookie.toString());
        response.addHeader(HttpHeaders.SET_COOKIE, refreshCookie.toString());
    }

    public void clearTokenCookies(HttpServletResponse response) {
        ResponseCookie accessCookie = buildCookie("", Duration.ZERO);
        ResponseCookie refreshCookie = buildRefreshTokenCookie("", Duration.ZERO);

        response.addHeader(HttpHeaders.SET_COOKIE, accessCookie.toString());
        response.addHeader(HttpHeaders.SET_COOKIE, refreshCookie.toString());
    }

    private String extractTokenFromCookie(HttpServletRequest request, String cookieName) {
        if (request.getCookies() == null) {
            return null;
        }

        for (Cookie cookie : request.getCookies()) {
            if (cookieName.equals(cookie.getName())) {
                return cookie.getValue();
            }
        }

        return null;
    }

    private ResponseCookie buildCookie(String value, Duration maxAge) {
        //todo: add secure cookie
        return ResponseCookie.from(ACCESS_TOKEN_NAME, value)
                .httpOnly(true)
                .secure(false)
                .sameSite("Lax")
                .path("/")
                .maxAge(maxAge)
                .build();
    }

    private ResponseCookie buildRefreshTokenCookie(String value, Duration maxAge) {
        //todo: add secure cookie
        return ResponseCookie.from(REFRESH_TOKEN_NAME, value)
                .httpOnly(true)
                .secure(false)
                .sameSite("Lax")
                .path(REFRESH_TOKEN_PATH)
                .maxAge(maxAge)
                .build();
    }
}
