package com.zoomclone.common.security.jwt;

import com.zoomclone.common.security.enums.SystemRoleEnum;
import com.zoomclone.common.web.exception.BusinessException;
import com.zoomclone.common.web.exception.CommonErrorCode;
import io.jsonwebtoken.*;
import io.jsonwebtoken.security.Keys;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Date;
import java.util.List;
import java.util.UUID;

@Slf4j
@Component
@RequiredArgsConstructor
public class JwtTokenProvider {

    private final JwtProperties jwtProperties;
    private SecretKey secretKey;

    @PostConstruct
    public void init() {
        // Khởi tạo SecretKey 1 lần duy nhất khi nạp Bean để tối ưu hiệu năng
        byte[] keyBytes = jwtProperties.getSecret().getBytes(StandardCharsets.UTF_8);
        this.secretKey = Keys.hmacShaKeyFor(keyBytes);
    }

    /**
     * 1. Sinh Access Token (chứa userId, email và type = ACCESS)
     */
    public String generateAccessToken(UUID userId, List<String> authorities) {
        Date now = new Date();
        Date expiryDate = new Date(now.getTime() + jwtProperties.getAccessTokenValidity());

        return Jwts.builder()
                .subject(userId.toString())
                .id(UUID.randomUUID().toString())
                .claim("authorities", authorities)
                .claim("type", "ACCESS")
                .issuedAt(now)
                .expiration(expiryDate)
                .signWith(secretKey)
                .compact();
    }

    /**
     * 2. Sinh Refresh Token
     */
    public String generateRefreshToken(UUID userId) {
        Date now = new Date();
        Date expiryDate = new Date(now.getTime() + jwtProperties.getRefreshTokenValidity());

        return Jwts.builder()
                .subject(userId.toString())
                .id(UUID.randomUUID().toString())
                .claim("type", "REFRESH")
                .issuedAt(now)
                .expiration(expiryDate)
                .signWith(secretKey)
                .compact();
    }

    /**
     * 4. Giải mã toàn bộ Claims từ Token
     */
    public Claims getClaimsFromToken(String token) {
        return Jwts.parser()
                .verifyWith(secretKey)
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }

    public Integer getTokenVersionFromToken(String token) {
        Claims claims = getClaimsFromToken(token);
        return claims.get("version", Integer.class);
    }

    public String getJtiFromToken(String token) {
        return getClaimsFromToken(token).getId();
    }

    /**
     * 5. Lấy User ID (UUID) từ Token
     */
    public UUID getUserIdFromToken(String token) {
        Claims claims = getClaimsFromToken(token);
        return UUID.fromString(claims.getSubject());
    }

    /**
     * 6. Lấy Email từ Token
     */
    public String getEmailFromToken(String token) {
        Claims claims = getClaimsFromToken(token);
        return claims.get("email", String.class);
    }

    @SuppressWarnings("unchecked")
    public List<String> getAuthoritiesFromToken(String token) {
        Claims claims = getClaimsFromToken(token);
        return claims.get("authorities", List.class);
    }

    /**
     * 7. Lấy thời gian hiệu lực còn lại (milliseconds)
     */
    public long getRemainingValidity(String token) {
        try {
            Claims claims = getClaimsFromToken(token);
            return claims.getExpiration().getTime() - System.currentTimeMillis();
        } catch (Exception e) {
            return 0L;
        }
    }

    /**
     * 8. Xác thực Token và ném Exception nếu không hợp lệ
     */
    public void validateToken(String token) {
        if (!StringUtils.hasText(token)) {
            throw new BusinessException(CommonErrorCode.TOKEN_NOT_FOUND);
        }
        if (!validateSignatureAndExpiry(token)) {
            throw new BusinessException(CommonErrorCode.INVALID_TOKEN);
        }
    }

    private boolean validateSignatureAndExpiry(String token) {
        try {
            Claims claims = getClaimsFromToken(token);
            Date expiration = claims.getExpiration();
            return expiration.after(new Date());
        } catch (Exception e) {
            return false;
        }
    }
}