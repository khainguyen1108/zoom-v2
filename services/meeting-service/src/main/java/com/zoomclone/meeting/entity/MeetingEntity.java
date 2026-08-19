package com.zoomclone.meeting.entity;

import com.zoomclone.meeting.enums.MeetingStatus;
import jakarta.persistence.*;
import lombok.*;

import java.time.OffsetDateTime;
import java.util.UUID;

@Entity
@Table(name = "meetings")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MeetingEntity {

    @Id
    private UUID id;

    @Column(name = "meeting_code", nullable = false, unique = true, length = 20)
    private String meetingCode;

    @Column(name = "host_user_id", nullable = false)
    private UUID hostUserId;

    @Column(length = 255)
    private String title;

    @Column(name = "password_hash", length = 255)
    private String passwordHash;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private MeetingStatus status;

    @Column(name = "scheduled_at")
    private OffsetDateTime scheduledAt;

    @Column(name = "started_at")
    private OffsetDateTime startedAt;

    @Column(name = "ended_at")
    private OffsetDateTime endedAt;

    @Column(name = "duration_minutes")
    private Integer durationMinutes;

    @Builder.Default
    @Column(name = "waiting_room_enabled", nullable = false)
    private Boolean waitingRoomEnabled = true;

    @Builder.Default
    @Column(name = "join_before_host", nullable = false)
    private Boolean joinBeforeHost = false;

    @Builder.Default
    @Column(name = "mute_on_entry", nullable = false)
    private Boolean muteOnEntry = true;

    @Builder.Default
    @Column(name = "video_on_entry", nullable = false)
    private Boolean videoOnEntry = false;

    @Builder.Default
    @Column(name = "allow_screen_share", nullable = false)
    private Boolean allowScreenShare = true;

    @Builder.Default
    @Column(name = "allow_recording", nullable = false)
    private Boolean allowRecording = true;

    @Builder.Default
    @Column(nullable = false)
    private Boolean locked = false;

    @Builder.Default
    @Column(name = "max_participants", nullable = false)
    private Integer maxParticipants = 100;

    @Version
    @Column(nullable = false)
    private Long version;

    @Column(name = "created_at", nullable = false)
    private OffsetDateTime createdAt;

    @Column(name = "updated_at", nullable = false)
    private OffsetDateTime updatedAt;
}
