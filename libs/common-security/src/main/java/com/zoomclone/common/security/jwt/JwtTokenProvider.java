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
    public String generateAccessToken(UUID userId, String email, List<SystemRoleEnum> roles) {
        Date now = new Date();
        Date expiryDate = new Date(now.getTime() + jwtProperties.getAccessTokenValidity());

        return Jwts.builder()
                .subject(userId.toString())
                .claim("email", email)
                .claim("roles", roles)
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
                .id(UUID.randomUUID().toString()) // JTI: Định danh duy nhất cho từng refresh token
                .claim("type", "REFRESH")
                .issuedAt(now)
                .expiration(expiryDate)
                .signWith(secretKey)
                .compact();
    }

    /**
     * 3. Sinh Password Reset Token
     */
    public String generatePasswordResetToken(UUID userId) {
        Date now = new Date();
        Date expiryDate = new Date(now.getTime() + jwtProperties.getPasswordResetTokenValidity());

        return Jwts.builder()
                .subject(userId.toString())
                .claim("type", "PASSWORD_RESET")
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
    public List<String> getRolesFromToken(String token) {
        Claims claims = getClaimsFromToken(token);
        return claims.get("roles", List.class);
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
        try {
            Jwts.parser()
                    .verifyWith(secretKey)
                    .build()
                    .parseSignedClaims(token);
        } catch (ExpiredJwtException e) {
            log.warn("JWT token đã hết hạn: {}", e.getMessage());
            throw new BusinessException(CommonErrorCode.EXPIRED_TOKEN);
        } catch (SecurityException | MalformedJwtException e) {
            log.warn("Chữ ký hoặc cấu trúc JWT không hợp lệ: {}", e.getMessage());
            throw new BusinessException(CommonErrorCode.INVALID_TOKEN);
        } catch (UnsupportedJwtException | IllegalArgumentException e) {
            log.warn("JWT không được hỗ trợ hoặc rỗng: {}", e.getMessage());
            throw new BusinessException(CommonErrorCode.INVALID_TOKEN);
        }
    }

    public boolean isValidToken(String token) {
        try {
            validateToken(token);
            return true;
        } catch (Exception e) {
            return false;
        }
    }
}