package com.zoomclone.meeting.dto.response;

import com.zoomclone.meeting.entity.MeetingEntity;
import com.zoomclone.meeting.enums.MeetingStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.springframework.util.StringUtils;

import java.time.OffsetDateTime;
import java.util.UUID;

@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MeetingResponse {
    private UUID id;
    private String meetingCode;
    private UUID hostUserId;
    private String title;
    private Boolean hasPassword;
    private MeetingStatus status;
    private OffsetDateTime scheduledAt;
    private OffsetDateTime startedAt;
    private OffsetDateTime endedAt;
    private Integer durationMinutes;
    private Boolean waitingRoomEnabled;
    private Boolean joinBeforeHost;
    private Boolean muteOnEntry;
    private Boolean videoOnEntry;
    private Boolean allowScreenShare;
    private Boolean allowRecording;
    private Boolean locked;
    private Integer maxParticipants;
    private String joinUrl;
    private OffsetDateTime createdAt;

    public static MeetingResponse from(MeetingEntity entity) {
        return MeetingResponse.builder()
                .id(entity.getId())
                .meetingCode(entity.getMeetingCode())
                .hostUserId(entity.getHostUserId())
                .title(entity.getTitle())
                .hasPassword(StringUtils.hasText(entity.getPasswordHash()))
                .status(entity.getStatus())
                .scheduledAt(entity.getScheduledAt())
                .startedAt(entity.getStartedAt())
                .endedAt(entity.getEndedAt())
                .durationMinutes(entity.getDurationMinutes())
                .waitingRoomEnabled(entity.getWaitingRoomEnabled())
                .joinBeforeHost(entity.getJoinBeforeHost())
                .muteOnEntry(entity.getMuteOnEntry())
                .videoOnEntry(entity.getVideoOnEntry())
                .allowScreenShare(entity.getAllowScreenShare())
                .allowRecording(entity.getAllowRecording())
                .locked(entity.getLocked())
                .maxParticipants(entity.getMaxParticipants())
                .joinUrl(entity.getMeetingCode())
                .createdAt(entity.getCreatedAt())
                .build();
    }
}
