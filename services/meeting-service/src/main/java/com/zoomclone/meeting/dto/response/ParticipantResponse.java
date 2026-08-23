package com.zoomclone.meeting.dto.response;

import com.zoomclone.meeting.entity.MeetingParticipantEntity;
import com.zoomclone.meeting.enums.ParticipantRole;
import com.zoomclone.meeting.enums.ParticipantStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.OffsetDateTime;
import java.util.UUID;

@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ParticipantResponse {
    private UUID id;
    private UUID meetingId;
    private UUID userId;
    private String displayName;
    private ParticipantRole role;
    private ParticipantStatus joinStatus;
    private OffsetDateTime joinedAt;

    public static ParticipantResponse from(MeetingParticipantEntity entity) {
        return ParticipantResponse.builder()
                .id(entity.getId())
                .meetingId(entity.getMeetingId())
                .userId(entity.getUserId())
                .displayName(entity.getDisplayName())
                .role(entity.getRole())
                .joinStatus(entity.getJoinStatus())
                .joinedAt(entity.getJoinedAt())
                .build();
    }
}