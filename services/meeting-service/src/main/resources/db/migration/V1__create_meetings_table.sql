CREATE TABLE meetings (
    id UUID PRIMARY KEY,

    meeting_code VARCHAR(20) NOT NULL UNIQUE,
    host_user_id UUID NOT NULL,

    title VARCHAR(255),
    password_hash VARCHAR(255),

    status VARCHAR(30) NOT NULL,

    scheduled_at TIMESTAMPTZ,
    started_at TIMESTAMPTZ,
    ended_at TIMESTAMPTZ,

    duration_minutes INT,

    waiting_room_enabled BOOLEAN NOT NULL DEFAULT TRUE,
    join_before_host BOOLEAN NOT NULL DEFAULT FALSE,

    mute_on_entry BOOLEAN NOT NULL DEFAULT TRUE,
    video_on_entry BOOLEAN NOT NULL DEFAULT FALSE,

    allow_screen_share BOOLEAN NOT NULL DEFAULT TRUE,
    allow_recording BOOLEAN NOT NULL DEFAULT TRUE,

    locked BOOLEAN NOT NULL DEFAULT FALSE,

    max_participants INT NOT NULL DEFAULT 100,

    version BIGINT NOT NULL DEFAULT 0,

    created_at TIMESTAMPTZ NOT NULL,
    updated_at TIMESTAMPTZ NOT NULL
);

CREATE INDEX idx_meetings_host ON meetings(host_user_id);
CREATE INDEX idx_meetings_scheduled ON meetings(scheduled_at);
CREATE INDEX idx_meetings_status ON meetings(status);
CREATE INDEX idx_meetings_code ON meetings(meeting_code);
