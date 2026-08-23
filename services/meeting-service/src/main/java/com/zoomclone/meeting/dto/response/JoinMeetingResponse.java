package com.zoomclone.meeting.dto.response;

import com.zoomclone.meeting.enums.ParticipantRole;
import com.zoomclone.meeting.enums.ParticipantStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.util.UUID;

@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class JoinMeetingResponse {
    private UUID participantId;
    private ParticipantRole role;
    private ParticipantStatus joinStatus; // ADMITTED (vào phòng) hoặc WAITING (ở phòng chờ)

    private String livekitToken; // Chỉ có khi joinStatus == ADMITTED
    private String livekitUrl;

    private String meetingCode;
    private String meetingTitle;
}
