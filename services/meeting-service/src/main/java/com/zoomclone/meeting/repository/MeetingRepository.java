package com.zoomclone.meeting.repository;

import com.zoomclone.meeting.entity.MeetingEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface MeetingRepository extends JpaRepository<MeetingEntity, UUID>, JpaSpecificationExecutor<MeetingEntity> {
    Optional<MeetingEntity> findByMeetingCode(String meetingCode);
    boolean existsByMeetingCode(String meetingCode);
}
