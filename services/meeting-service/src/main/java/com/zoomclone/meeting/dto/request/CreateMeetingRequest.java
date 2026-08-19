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
public class CreateMeetingRequest {
    @Size(max = 255, message = "Tiêu đề không quá 255 ký tự")
    private String title;

    private OffsetDateTime scheduledAt;
    private Integer durationMinutes;

    @Builder.Default
    private Boolean waitingRoomEnabled = true;

    @Builder.Default
    private Boolean joinBeforeHost = false;

    @Size(max = 50, message = "Mật khẩu phòng không quá 50 ký tự")
    private String password;

    @Builder.Default
    private Boolean muteOnEntry = true;

    @Builder.Default
    private Boolean videoOnEntry = false;

    @Builder.Default
    private Boolean allowScreenShare = true;

    @Builder.Default
    private Boolean allowRecording = true;

    @Builder.Default
    private Integer maxParticipants = 100;
}
