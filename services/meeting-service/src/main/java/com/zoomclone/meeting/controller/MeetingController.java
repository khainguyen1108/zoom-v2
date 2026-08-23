package com.zoomclone.meeting.controller;


import com.zoomclone.common.web.pagination.PageResponse;
import com.zoomclone.common.web.response.ApiResponse;
import com.zoomclone.meeting.dto.request.CreateMeetingRequest;
import com.zoomclone.meeting.dto.request.UpdateMeetingRequest;
import com.zoomclone.meeting.dto.response.MeetingResponse;
import com.zoomclone.meeting.enums.MeetingStatus;
import com.zoomclone.meeting.service.MeetingService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/v1/meetings")
@RequiredArgsConstructor
public class MeetingController {
    private final MeetingService meetingService;

    @PostMapping
    public ResponseEntity<ApiResponse<MeetingResponse>> createMeeting(
            @Valid @RequestBody CreateMeetingRequest request
    ) {
        MeetingResponse response = meetingService.createMeeting(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.success(response));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<MeetingResponse>> getMeetingById(
            @PathVariable("id")
            UUID id
    ) {
        MeetingResponse response = meetingService.getMeetingById(id);
        return ResponseEntity.ok(ApiResponse.success(response));
    }

    @GetMapping("/code/{meetingCode}")
    public ResponseEntity<ApiResponse<MeetingResponse>> getMeetingByCode(
            @PathVariable("meetingCode")
            @NotBlank
            String meetingCode
    ) {
        MeetingResponse response = meetingService.getMeetingByCode(meetingCode);
        return ResponseEntity.ok(ApiResponse.success(response));
    }

    @GetMapping
    public ResponseEntity<ApiResponse<PageResponse<MeetingResponse>>> getMyMeetings(
            @RequestParam(name = "status", required = false) MeetingStatus status,
            Pageable pageable
    ) {
        PageResponse<MeetingResponse> response = meetingService.getMyMeetings(status, pageable);
        return ResponseEntity.ok(ApiResponse.success(response));
    }

    @PatchMapping("/{id}")
    public ResponseEntity<ApiResponse<MeetingResponse>> updateMeeting(
            @PathVariable("id") UUID id,
            @Valid @RequestBody UpdateMeetingRequest request
    ) {
        MeetingResponse response = meetingService.updateMeeting(id, request);
        return ResponseEntity.ok(ApiResponse.success(response));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteMeeting(
            @PathVariable("id") UUID id
    ) {
        meetingService.deleteMeeting(id);
        return ResponseEntity.ok().build();
    }

    // --- Host Controls Endpoints ---

    @PostMapping("/{id}/start")
    public ResponseEntity<ApiResponse<MeetingResponse>> startMeeting(
            @PathVariable("id") UUID id
    ) {
        MeetingResponse response = meetingService.startMeeting(id);
        return ResponseEntity.ok(ApiResponse.success(response));
    }

    @PostMapping("/{id}/end")
    public ResponseEntity<ApiResponse<MeetingResponse>> endMeeting(
            @PathVariable("id") UUID id
    ) {
        MeetingResponse response = meetingService.endMeeting(id);
        return ResponseEntity.ok(ApiResponse.success(response));
    }

    @PostMapping("/{id}/lock")
    public ResponseEntity<ApiResponse<MeetingResponse>> lockMeeting(
            @PathVariable("id") UUID id
    ) {
        MeetingResponse response = meetingService.lockMeeting(id);
        return ResponseEntity.ok(ApiResponse.success(response));
    }

    @PostMapping("/{id}/unlock")
    public ResponseEntity<ApiResponse<MeetingResponse>> unlockMeeting(
            @PathVariable("id") UUID id
    ) {
        MeetingResponse response = meetingService.unlockMeeting(id);
        return ResponseEntity.ok(ApiResponse.success(response));
    }
}
