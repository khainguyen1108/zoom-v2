package com.zoomclone.meeting.service.impl;

import com.zoomclone.common.security.context.SecurityUtils;
import com.zoomclone.common.web.exception.BusinessException;
import com.zoomclone.common.web.pagination.PageResponse;
import com.zoomclone.common.web.pagination.PageUtils;
import com.zoomclone.meeting.dto.request.CreateMeetingRequest;
import com.zoomclone.meeting.dto.request.UpdateMeetingRequest;
import com.zoomclone.meeting.dto.response.MeetingResponse;
import com.zoomclone.meeting.entity.MeetingEntity;
import com.zoomclone.meeting.enums.MeetingStatus;
import com.zoomclone.meeting.exception.MeetingErrorCode;
import com.zoomclone.meeting.repository.MeetingRepository;
import com.zoomclone.meeting.service.MeetingService;
import com.zoomclone.meeting.specifications.MeetingSpecifications;
import com.zoomclone.meeting.util.MeetingCodeGenerator;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.time.OffsetDateTime;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class MeetingServiceImpl implements MeetingService {

    private final MeetingCodeGenerator meetingCodeGenerator;
    private final MeetingRepository meetingRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public MeetingResponse createMeeting(CreateMeetingRequest request) {
        UUID userId = SecurityUtils.getCurrentUserId();

        String meetingCode = generateUniqueMeetingCode();
        OffsetDateTime now = OffsetDateTime.now();
        MeetingEntity meeting = MeetingEntity.builder()
                .id(UUID.randomUUID())
                .meetingCode(meetingCode)
                .hostUserId(userId)
                .title(StringUtils.hasText(request.getTitle()) ? request.getTitle().trim() : "my meeting")
                .passwordHash(passwordEncoder.encode(request.getPassword()))
                .status(MeetingStatus.SCHEDULED)
                .scheduledAt(request.getScheduledAt() != null ? request.getScheduledAt() : now)
                .durationMinutes(request.getDurationMinutes() != null ? request.getDurationMinutes() : 60)
                .waitingRoomEnabled(request.getWaitingRoomEnabled())
                .joinBeforeHost(request.getJoinBeforeHost())
                .muteOnEntry(request.getMuteOnEntry())
                .videoOnEntry(request.getVideoOnEntry())
                .allowScreenShare(request.getAllowScreenShare())
                .allowRecording( request.getAllowRecording())
                .locked(false)
                .maxParticipants(request.getMaxParticipants())
                .createdAt(now)
                .updatedAt(now)
                .build();

        meetingRepository.save(meeting);
        return MeetingResponse.from(meeting);
    }

    @Override
    @Transactional(readOnly = true)
    public MeetingResponse getMeetingById(UUID meetingId) {
        MeetingEntity meeting = findMeetingOrThrow(meetingId);
        return MeetingResponse.from(meeting);
    }

    @Override
    @Transactional(readOnly = true)
    public MeetingResponse getMeetingByCode(String meetingCode) {
        MeetingEntity meeting = meetingRepository.findByMeetingCode(meetingCode)
                .orElseThrow(() -> new BusinessException(MeetingErrorCode.MEETING_NOT_FOUND));
        return MeetingResponse.from(meeting);
    }

    @Override
    public PageResponse<MeetingResponse> getMyMeetings(MeetingStatus status, Pageable pageable) {
        UUID userId = SecurityUtils.getCurrentUserId();
        Specification<MeetingEntity> spec = Specification
                .where(MeetingSpecifications.hostUserIdEquals(userId))
                .and(MeetingSpecifications.statusEquals(status));

        Pageable resolvedPageable = PageUtils.withDefaultSort(pageable);

        Page<MeetingEntity> page = meetingRepository.findAll(spec, resolvedPageable);
        return PageResponse.of(page, MeetingResponse::from);
    }

    @Override
    @Transactional
    public MeetingResponse updateMeeting(UUID meetingId, UpdateMeetingRequest request) {
        MeetingEntity meeting = findMeetingOrThrow(meetingId);
        validateHostPermission(meeting);

        if (meeting.getStatus() == MeetingStatus.ENDED) {
            throw new BusinessException(MeetingErrorCode.MEETING_ENDED);
        }

        if (StringUtils.hasText(request.getTitle())) meeting.setTitle(request.getTitle().trim());
        if (request.getScheduledAt() != null) meeting.setScheduledAt(request.getScheduledAt());
        if (request.getDurationMinutes() != null) meeting.setDurationMinutes(request.getDurationMinutes());
        if (request.getWaitingRoomEnabled() != null) meeting.setWaitingRoomEnabled(request.getWaitingRoomEnabled());
        if (request.getJoinBeforeHost() != null) meeting.setJoinBeforeHost(request.getJoinBeforeHost());
        if (request.getMuteOnEntry() != null) meeting.setMuteOnEntry(request.getMuteOnEntry());
        if (request.getVideoOnEntry() != null) meeting.setVideoOnEntry(request.getVideoOnEntry());
        if (request.getAllowScreenShare() != null) meeting.setAllowScreenShare(request.getAllowScreenShare());
        if (request.getAllowRecording() != null) meeting.setAllowRecording(request.getAllowRecording());
        if (request.getMaxParticipants() != null) meeting.setMaxParticipants(request.getMaxParticipants());

        handlePasswordUpdate(meeting, request.getPassword());
        meeting.setUpdatedAt(OffsetDateTime.now());
        meetingRepository.save(meeting);

        return MeetingResponse.from(meeting);
    }

    @Override
    public void deleteMeeting(UUID meetingId) {
        MeetingEntity meeting = findMeetingOrThrow(meetingId);
        validateHostPermission(meeting);

        meetingRepository.delete(meeting);
        log.info("delete meeting: id={}", meetingId);
    }

    @Override
    @Transactional
    public MeetingResponse startMeeting(UUID meetingId) {
        MeetingEntity meeting = findMeetingOrThrow(meetingId);
        validateHostPermission(meeting);

        if (meeting.getStatus() == MeetingStatus.LIVE) {
            throw new BusinessException(MeetingErrorCode.MEETING_ALREADY_STARTED);
        }
        if (meeting.getStatus() == MeetingStatus.ENDED) {
            throw new BusinessException(MeetingErrorCode.MEETING_ENDED);
        }

        meeting.setStatus(MeetingStatus.LIVE);
        meeting.setStartedAt(OffsetDateTime.now());
        meeting.setUpdatedAt(OffsetDateTime.now());
        meetingRepository.save(meeting);

        log.info("Meeting start: id={}, code={}", meeting.getId(), meeting.getMeetingCode());
        return MeetingResponse.from(meeting);
    }

    @Override
    @Transactional
    public MeetingResponse endMeeting(UUID meetingId) {
        MeetingEntity meeting = findMeetingOrThrow(meetingId);
        validateHostPermission(meeting);

        if (meeting.getStatus() == MeetingStatus.ENDED) {
            throw new BusinessException(MeetingErrorCode.MEETING_ENDED);
        }

        meeting.setStatus(MeetingStatus.ENDED);
        meeting.setEndedAt(OffsetDateTime.now());
        meeting.setUpdatedAt(OffsetDateTime.now());
        meetingRepository.save(meeting);

        log.info("Meeting end: id={}, code={}", meeting.getId(), meeting.getMeetingCode());
        return MeetingResponse.from(meeting);
    }

    @Override
    @Transactional
    public MeetingResponse lockMeeting(UUID meetingId) {
        MeetingEntity meeting = findMeetingOrThrow(meetingId);
        validateHostPermission(meeting);

        meeting.setLocked(true);
        meeting.setUpdatedAt(OffsetDateTime.now());
        meetingRepository.save(meeting);

        return MeetingResponse.from(meeting);
    }

    @Override
    @Transactional
    public MeetingResponse unlockMeeting(UUID meetingId) {
        MeetingEntity meeting = findMeetingOrThrow(meetingId);
        validateHostPermission(meeting);

        meeting.setLocked(false);
        meeting.setUpdatedAt(OffsetDateTime.now());
        meetingRepository.save(meeting);

        return MeetingResponse.from(meeting);
    }

    private void handlePasswordUpdate(MeetingEntity meeting, String rawPassword) {
        if (rawPassword == null) return;
        meeting.setPasswordHash(StringUtils.hasText(rawPassword) ? passwordEncoder.encode(rawPassword.trim()) : null);
    }

    private MeetingEntity findMeetingOrThrow(UUID meetingId) {
        return meetingRepository.findById(meetingId)
                .orElseThrow(() -> new BusinessException(MeetingErrorCode.MEETING_NOT_FOUND));
    }

    private void validateHostPermission(MeetingEntity meeting) {
        UUID currentUserId = SecurityUtils.getCurrentUserId();
        if (!meeting.getHostUserId().equals(currentUserId)) {
            throw new BusinessException(MeetingErrorCode.PERMISSION_DENIED);
        }
    }

    private String generateUniqueMeetingCode() {
        String code;
        int attempts = 0;
        do {
            if (attempts++ > 10) {
                throw new BusinessException(MeetingErrorCode.MEETING_CODE_GENERATOR_ERROR);
            }
            code = meetingCodeGenerator.generateCode();
        } while (meetingRepository.existsByMeetingCode(code));
        return code;
    }
}
