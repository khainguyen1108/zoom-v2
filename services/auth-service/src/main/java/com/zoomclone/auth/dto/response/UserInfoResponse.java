package com.zoomclone.auth.dto.response;

import com.zoomclone.auth.entity.AuthUserEntity;
import lombok.Builder;
import lombok.Getter;

import java.util.UUID;

@Getter
@Builder
public class UserInfoResponse {
    private UUID id;
    private String email;
    private String name;

    public static UserInfoResponse from(AuthUserEntity user) {
        return UserInfoResponse.builder()
                .id(user.getId())
                .email(user.getEmail())
                .name(user.getFullName())
                .build();
    }
}
