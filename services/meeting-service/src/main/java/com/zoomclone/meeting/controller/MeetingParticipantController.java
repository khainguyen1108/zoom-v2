package com.zoomclone.meeting.controller;

import com.zoomclone.common.web.response.ApiResponse;
import com.zoomclone.meeting.dto.request.JoinMeetingRequest;
import com.zoomclone.meeting.dto.response.JoinMeetingResponse;
import com.zoomclone.meeting.dto.response.ParticipantResponse;
import com.zoomclone.meeting.service.ParticipantService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/meetings")
@RequiredArgsConstructor
public class MeetingParticipantController {

    private final ParticipantService participantService;

    // 1. Tham gia cuộc họp (Join Meeting)
    @PostMapping("/{meetingCode}/join")
    public ResponseEntity<ApiResponse<JoinMeetingResponse>> joinMeeting(
            @PathVariable("meetingCode") String meetingCode,
            @Valid @RequestBody JoinMeetingRequest request
    ) {
        JoinMeetingResponse response = participantService.joinMeeting(meetingCode, request);
        return ResponseEntity.ok(ApiResponse.success(response));
    }

    // 2. Lấy danh sách người trong phòng chờ (Chỉ Host)
    @GetMapping("/{id}/participants/waiting")
    public ResponseEntity<ApiResponse<List<ParticipantResponse>>> getWaitingParticipants(@PathVariable("id") UUID id) {
        List<ParticipantResponse> list = participantService.getWaitingParticipants(id);
        return ResponseEntity.ok(ApiResponse.success(list));
    }

    // 3. Lấy danh sách người đang có mặt trong phòng
    @GetMapping("/{id}/participants")
    public ResponseEntity<ApiResponse<List<ParticipantResponse>>> getActiveParticipants(@PathVariable("id") UUID id) {
        List<ParticipantResponse> list = participantService.getActiveParticipants(id);
        return ResponseEntity.ok(ApiResponse.success(list));
    }

    // 4. Host duyệt cho vào phòng (Admit)
    @PostMapping("/{id}/participants/{participantId}/admit")
    public ResponseEntity<ApiResponse<ParticipantResponse>> admitParticipant(
            @PathVariable("id") UUID id,
            @PathVariable("participantId") UUID participantId
    ) {
        ParticipantResponse response = participantService.admitParticipant(id, participantId);
        return ResponseEntity.ok(ApiResponse.success(response));
    }

    // 5. Host từ chối người ở phòng chờ (Reject)
    @PostMapping("/{id}/participants/{participantId}/reject")
    public ResponseEntity<ApiResponse<Void>> rejectParticipant(
            @PathVariable("id") UUID id,
            @PathVariable("participantId") UUID participantId
    ) {
        participantService.rejectParticipant(id, participantId);
        return ResponseEntity.ok(ApiResponse.success(null));
    }

    // 6. Host kick người ra khỏi phòng
    @DeleteMapping("/{id}/participants/{participantId}")
    public ResponseEntity<ApiResponse<Void>> kickParticipant(
            @PathVariable("id") UUID id,
            @PathVariable("participantId") UUID participantId
    ) {
        participantService.kickParticipant(id, participantId);
        return ResponseEntity.ok(ApiResponse.success(null));
    }

    // 7. Tự rời phòng (Leave Meeting)
    @PostMapping("/{id}/leave")
    public ResponseEntity<ApiResponse<Void>> leaveMeeting(@PathVariable("id") UUID id) {
        participantService.leaveMeeting(id);
        return ResponseEntity.ok(ApiResponse.success(null));
    }
}
