package com.zoomclone.meeting.service.impl;

import com.zoomclone.common.security.context.SecurityUtils;
import com.zoomclone.common.security.principal.UserPrincipal;
import com.zoomclone.common.web.exception.BusinessException;
import com.zoomclone.meeting.dto.request.JoinMeetingRequest;
import com.zoomclone.meeting.dto.response.JoinMeetingResponse;
import com.zoomclone.meeting.dto.response.ParticipantResponse;
import com.zoomclone.meeting.entity.MeetingEntity;
import com.zoomclone.meeting.entity.MeetingParticipantEntity;
import com.zoomclone.meeting.enums.MeetingStatus;
import com.zoomclone.meeting.enums.ParticipantRole;
import com.zoomclone.meeting.enums.ParticipantStatus;
import com.zoomclone.meeting.exception.MeetingErrorCode;
import com.zoomclone.meeting.properties.LiveKitProperties;
import com.zoomclone.meeting.repository.MeetingParticipantRepository;
import com.zoomclone.meeting.repository.MeetingRepository;
import com.zoomclone.meeting.service.LiveKitTokenService;
import com.zoomclone.meeting.service.ParticipantService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class ParticipantServiceImpl implements ParticipantService {
    private final MeetingRepository meetingRepository;
    private final MeetingParticipantRepository participantRepository;
    private final LiveKitTokenService liveKitTokenService;
    private final LiveKitProperties liveKitProperties;
    private final PasswordEncoder passwordEncoder;

    @Override
    @Transactional
    public JoinMeetingResponse joinMeeting(String meetingCode, JoinMeetingRequest request) {
        MeetingEntity meeting = meetingRepository.findByMeetingCode(meetingCode)
                .orElseThrow(() -> new BusinessException(MeetingErrorCode.MEETING_NOT_FOUND));

        UUID currentUserId = SecurityUtils.getCurrentUserId();
        boolean isHost = currentUserId.equals(meeting.getHostUserId());
        validateMeetingStatus(request, meeting, isHost);
        ParticipantRole role = isHost ? ParticipantRole.HOST : ParticipantRole.PARTICIPANT;

        ParticipantStatus joinStatus;
        if (isHost) {
            joinStatus = ParticipantStatus.ADMITTED;
        } else if (Boolean.TRUE.equals(meeting.getLocked()) || Boolean.TRUE.equals(meeting.getWaitingRoomEnabled())) {
            joinStatus = ParticipantStatus.WAITING;
        } else {
            joinStatus = ParticipantStatus.ADMITTED;
        }

        OffsetDateTime now = OffsetDateTime.now();
        MeetingParticipantEntity participant = MeetingParticipantEntity.builder()
                .id(UUID.randomUUID())
                .meetingId(meeting.getId())
                .userId(currentUserId)
                .displayName(request.getDisplayName().trim())
                .role(role)
                .joinStatus(joinStatus)
                .joinedAt(joinStatus == ParticipantStatus.ADMITTED ? now : null)
                .createdAt(now)
                .updatedAt(now)
                .build();

        participantRepository.save(participant);

        String livekitToken = joinStatus == ParticipantStatus.ADMITTED ?
                                liveKitTokenService.generateToken(
                                        meetingCode,
                                        participant.getId(),
                                        participant.getDisplayName(),
                                        isHost) : null;

        log.info("User {} join meeting {}: status={}", participant.getDisplayName(), meetingCode, joinStatus);

        return JoinMeetingResponse.builder()
                .participantId(participant.getId())
                .role(role)
                .joinStatus(joinStatus)
                .livekitToken(livekitToken)
                .livekitUrl(liveKitProperties.getUrl())
                .meetingCode(meeting.getMeetingCode())
                .meetingTitle(meeting.getTitle())
                .build();
    }

    @Override
    @Transactional(readOnly = true)
    public List<ParticipantResponse> getWaitingParticipants(UUID meetingId) {
        validateHostPermission(meetingId);
        return participantRepository.findAllByMeetingIdAndJoinStatus(meetingId, ParticipantStatus.WAITING)
                .stream().map(ParticipantResponse::from).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<ParticipantResponse> getActiveParticipants(UUID meetingId) {
        return participantRepository.findAllByMeetingIdAndJoinStatus(meetingId, ParticipantStatus.ADMITTED)
                .stream().map(ParticipantResponse::from).toList();
    }

    @Override
    @Transactional
    public ParticipantResponse admitParticipant(UUID meetingId, UUID participantId) {
        validateHostPermission(meetingId);

        MeetingParticipantEntity participant = participantRepository.findById(participantId)
                .orElseThrow(() -> new BusinessException(MeetingErrorCode.MEETING_NOT_FOUND));

        participant.setJoinStatus(ParticipantStatus.ADMITTED);
        participant.setJoinedAt(OffsetDateTime.now());
        participant.setUpdatedAt(OffsetDateTime.now());
        participantRepository.save(participant);

        return ParticipantResponse.from(participant);
    }

    @Override
    @Transactional
    public void rejectParticipant(UUID meetingId, UUID participantId) {
        validateHostPermission(meetingId);

        MeetingParticipantEntity participant = participantRepository.findById(participantId)
                .orElseThrow(() -> new BusinessException(MeetingErrorCode.MEETING_NOT_FOUND));

        participant.setJoinStatus(ParticipantStatus.REJECTED);
        participant.setUpdatedAt(OffsetDateTime.now());
        participantRepository.save(participant);
    }

    @Override
    @Transactional
    public void kickParticipant(UUID meetingId, UUID participantId) {
        validateHostPermission(meetingId);

        MeetingParticipantEntity participant = participantRepository.findById(participantId)
                .orElseThrow(() -> new BusinessException(MeetingErrorCode.MEETING_NOT_FOUND));

        participant.setJoinStatus(ParticipantStatus.REMOVED);
        participant.setLeftAt(OffsetDateTime.now());
        participant.setUpdatedAt(OffsetDateTime.now());
        participantRepository.save(participant);
    }

    @Override
    @Transactional
    public void leaveMeeting(UUID meetingId) {
        UUID currentUserId = SecurityUtils.getCurrentUserId();
        participantRepository.findByMeetingIdAndUserId(meetingId, currentUserId).ifPresent(p -> {
            p.setJoinStatus(ParticipantStatus.LEFT);
            p.setLeftAt(OffsetDateTime.now());
            participantRepository.save(p);
        });
    }

    private void validateHostPermission(UUID meetingId) {
        MeetingEntity meeting = meetingRepository.findById(meetingId)
                .orElseThrow(() -> new BusinessException(MeetingErrorCode.MEETING_NOT_FOUND));

        UUID currentUserId = SecurityUtils.getCurrentUserId();
        if (!meeting.getHostUserId().equals(currentUserId)) {
            throw new BusinessException(MeetingErrorCode.PERMISSION_DENIED);
        }
    }

    private void validateMeetingStatus(JoinMeetingRequest request, MeetingEntity meeting, boolean isHost) {
        if (meeting.getStatus() == MeetingStatus.ENDED || meeting.getStatus() == MeetingStatus.CANCELLED) {
            throw new BusinessException(MeetingErrorCode.MEETING_ENDED);
        }


        if (meeting.getStatus() == MeetingStatus.SCHEDULED &&
                !isHost &&
                Boolean.FALSE.equals(meeting.getJoinBeforeHost())) {
            throw new BusinessException(MeetingErrorCode.MEETING_NOT_STARTED);
        }

        if (!passwordEncoder.matches(request.getPassword(), meeting.getPasswordHash())) {
            throw new BusinessException(MeetingErrorCode.INVALID_MEETING_PASSWORD);
        }

        long currentCount = participantRepository.countByMeetingIdAndJoinStatus(meeting.getId(), ParticipantStatus.ADMITTED);

        if (currentCount >= meeting.getMaxParticipants() && !isHost) {
            throw new BusinessException(MeetingErrorCode.MEETING_CAPACITY_REACHED);
        }
    }
}
