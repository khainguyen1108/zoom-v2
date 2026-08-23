package com.zoomclone.meeting.service;

import com.zoomclone.meeting.dto.request.JoinMeetingRequest;
import com.zoomclone.meeting.dto.response.JoinMeetingResponse;
import com.zoomclone.meeting.dto.response.ParticipantResponse;

import java.util.List;
import java.util.UUID;

public interface ParticipantService {
    JoinMeetingResponse joinMeeting(String meetingCode, JoinMeetingRequest request);
    List<ParticipantResponse> getWaitingParticipants(UUID meetingId);
    List<ParticipantResponse> getActiveParticipants(UUID meetingId);
    ParticipantResponse admitParticipant(UUID meetingId, UUID participantId);
    void rejectParticipant(UUID meetingId, UUID participantId);
    void kickParticipant(UUID meetingId, UUID participantId);
    void leaveMeeting(UUID meetingId);
}
