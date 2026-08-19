package com.zoomclone.meeting.dto.request;

import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.OffsetDateTime;

@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UpdateMeetingRequest {
    @Size(max = 255, message = "Tiêu đề không quá 255 ký tự")
    private String title;

    private OffsetDateTime scheduledAt;
    private Integer durationMinutes;

    private Boolean waitingRoomEnabled;
    private Boolean joinBeforeHost;
    private String password;
    private Boolean muteOnEntry;
    private Boolean videoOnEntry;
    private Boolean allowScreenShare;
    private Boolean allowRecording;
    private Integer maxParticipants;
}
