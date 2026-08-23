package com.zoomclone.meeting.repository;

import com.zoomclone.meeting.entity.MeetingParticipantEntity;
import com.zoomclone.meeting.enums.ParticipantStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface MeetingParticipantRepository extends JpaRepository<MeetingParticipantEntity, UUID> {
    long countByMeetingIdAndJoinStatus(UUID id, ParticipantStatus participantStatus);

    Optional<MeetingParticipantEntity> findByMeetingIdAndUserId(UUID meetingId, UUID currentUserId);

    List<MeetingParticipantEntity> findAllByMeetingIdAndJoinStatus(UUID meetingId, ParticipantStatus participantStatus);
}
