package com.zoomclone.common.security.jwt;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;

@Getter
@Setter
@ConfigurationProperties(prefix = "jwt")
public class JwtProperties {
    private String secret = "abc-secret-keyabc-secret-keyabc-secret-keyabc-secret-keyabc-secret-key";
    private Long passwordResetTokenValidity = 1800000L;
    private Long accessTokenValidity = 3600000L;
    private Long refreshTokenValidity = 2592000000L;
    private Long connectionTokenValidity = 300000L;
}