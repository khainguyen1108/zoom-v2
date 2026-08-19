package com.zoomclone.meeting.dto.response;

import com.zoomclone.meeting.enums.MeetingStatus;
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
}
