package com.zoomclone.meeting.service;

import com.zoomclone.common.web.pagination.PageResponse;
import com.zoomclone.meeting.dto.request.CreateMeetingRequest;
import com.zoomclone.meeting.dto.request.UpdateMeetingRequest;
import com.zoomclone.meeting.dto.response.MeetingResponse;
import com.zoomclone.meeting.enums.MeetingStatus;
import org.springframework.data.domain.Pageable;

import java.util.UUID;

public interface MeetingService {
    MeetingResponse createMeeting(CreateMeetingRequest request);
    MeetingResponse getMeetingById(UUID meetingId);
    MeetingResponse getMeetingByCode(String meetingCode);
    PageResponse<MeetingResponse> getMyMeetings(MeetingStatus status, Pageable pageable);
    MeetingResponse updateMeeting(UUID meetingId, UpdateMeetingRequest request);
    void deleteMeeting(UUID meetingId);

    // Host Controls / State Transitions
    MeetingResponse startMeeting(UUID meetingId);
    MeetingResponse endMeeting(UUID meetingId);
    MeetingResponse lockMeeting(UUID meetingId);
    MeetingResponse unlockMeeting(UUID meetingId);
}
