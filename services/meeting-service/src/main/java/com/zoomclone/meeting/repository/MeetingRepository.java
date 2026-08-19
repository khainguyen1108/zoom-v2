package com.zoomclone.meeting.repository;

import com.zoomclone.meeting.entity.MeetingEntity;
import com.zoomclone.meeting.enums.MeetingStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface MeetingRepository extends JpaRepository<MeetingEntity, UUID> {
    Optional<MeetingEntity> findByMeetingCode(String meetingCode);
    boolean existsByMeetingCode(String meetingCode);

    Page<MeetingEntity> findAllByHostUserId(UUID hostUserId, Pageable pageable);
    Page<MeetingEntity> findAllByHostUserIdAndStatus(UUID hostUserId, MeetingStatus status, Pageable pageable);
}
