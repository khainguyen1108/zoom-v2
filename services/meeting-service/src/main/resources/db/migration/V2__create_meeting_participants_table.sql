CREATE TABLE meeting_participants
(
    id           UUID PRIMARY KEY,
    meeting_id   UUID         NOT NULL,
    user_id      UUID,
    display_name VARCHAR(100) NOT NULL,
    role         VARCHAR(20)  NOT NULL, -- HOST, CO_HOST, PARTICIPANT
    join_status  VARCHAR(20)  NOT NULL, -- WAITING, ADMITTED, REJECTED, LEFT, REMOVED
    joined_at    TIMESTAMPTZ,
    left_at      TIMESTAMPTZ,
    created_at   TIMESTAMPTZ  NOT NULL,
    updated_at   TIMESTAMPTZ  NOT NULL,
    CONSTRAINT fk_participants_meeting FOREIGN KEY (meeting_id) REFERENCES meetings (id) ON DELETE CASCADE
);

CREATE INDEX idx_participants_meeting ON meeting_participants (meeting_id);
CREATE INDEX idx_participants_user ON meeting_participants (user_id);
CREATE INDEX idx_participants_status ON meeting_participants (join_status);