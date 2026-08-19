# Zoom Clone — Tài Liệu Thiết Kế Hệ Thống Chi Tiết

> **Phiên bản:** 1.0.0  
> **Loại tài liệu:** System Design / Backend Architecture  
> **Backend chính:** Java 21 + Spring Boot 3.x  
> **Hạ tầng chính:** PostgreSQL, Redis, Kafka, WebSocket, WebRTC, Coturn, SFU  
> **Mục tiêu:** Xây dựng một nền tảng họp video thời gian thực kiểu Zoom, có khả năng mở rộng và đủ gần với hệ thống production để học backend/distributed systems.

---

# 1. Tổng Quan

## 1.1 Mục tiêu

Hệ thống cho phép người dùng:

- Đăng ký / đăng nhập.
- Tạo cuộc họp tức thời.
- Lên lịch cuộc họp.
- Tham gia bằng meeting code hoặc link.
- Host / Co-host / Participant.
- Waiting Room.
- Meeting password.
- Audio / Video.
- Screen sharing.
- Chat thời gian thực.
- Mute / unmute.
- Kick participant.
- Lock meeting.
- Recording.
- Meeting history.
- Reconnect khi mất mạng.
- Chạy nhiều backend node.
- WebRTC signaling.
- STUN / TURN.
- SFU cho cuộc họp nhiều người.
- Notification.
- Audit log.
- Monitoring và tracing.

Hệ thống **không tự viết codec audio/video**. Media được truyền bằng WebRTC và một SFU có sẵn như LiveKit, Janus hoặc mediasoup.

---

# 2. Phạm Vi Hệ Thống

## 2.1 Có trong scope

- Authentication.
- User profile.
- Meeting management.
- Participant management.
- Waiting room.
- Real-time signaling.
- WebRTC integration.
- STUN/TURN.
- SFU.
- Meeting chat.
- Screen sharing.
- Recording metadata.
- Notification.
- Audit.
- Monitoring.
- Horizontal scaling.
- Kubernetes deployment.

## 2.2 Chưa làm ở phiên bản đầu

- Tự implement video codec.
- Tự implement SFU từ đầu.
- Webinar hàng chục nghìn người.
- Live streaming ra YouTube/Facebook.
- AI transcription.
- AI meeting summary.
- Phone dial-in PSTN.
- E2EE nâng cao theo mô hình Zoom.

---

# 3. Functional Requirements

## 3.1 Authentication

Người dùng có thể:

- Register.
- Login.
- Logout.
- Refresh access token.
- Forgot password.
- Reset password.
- Quản lý device session.
- Bật 2FA nếu cần.

## 3.2 Meeting

Người dùng có thể:

- Tạo meeting.
- Schedule meeting.
- Update meeting.
- Cancel meeting.
- Start meeting.
- End meeting.
- Join meeting.
- Leave meeting.
- Rejoin sau disconnect.

Meeting có cấu hình:

- Password.
- Waiting room.
- Join before host.
- Max participants.
- Mute on entry.
- Camera off on entry.
- Screen share permission.
- Recording permission.
- Meeting lock.

## 3.3 Participant

Host / Co-host có thể:

- Admit participant.
- Reject participant.
- Mute participant.
- Request unmute.
- Disable video.
- Remove participant.
- Promote thành co-host.
- Revoke co-host.
- Lock meeting.
- Unlock meeting.
- End meeting for all.

Participant có thể:

- Mute/unmute bản thân.
- Bật/tắt video.
- Raise hand.
- Reaction.
- Chat.
- Screen share nếu được phép.
- Leave meeting.

---

# 4. Non-Functional Requirements

## 4.1 Scalability

Ví dụ mục tiêu thiết kế:

- 1 triệu registered users.
- 100.000 concurrent users.
- 10.000 concurrent meetings.
- 10–500 participant cho meeting thông thường.

## 4.2 Availability

Mục tiêu:

- REST API: 99.95%.
- Signaling: 99.95%.
- Media plane không phụ thuộc trực tiếp vào REST API sau khi WebRTC đã establish.
- Client có cơ chế reconnect.

## 4.3 Latency

Mục tiêu tham khảo:

- REST API p95 < 300 ms.
- WebSocket event p95 < 150 ms.
- Control-plane join flow < 2 giây.
- Media latency phụ thuộc network, TURN/SFU region và packet loss.

## 4.4 Consistency

Strong consistency cho:

- Meeting owner.
- Meeting lifecycle.
- Host/co-host role.
- Meeting lock.
- Participant permission.

Eventual consistency chấp nhận được cho:

- Analytics.
- Notification.
- Dashboard counter.
- Meeting statistics.

---

# 5. Kiến Trúc Tổng Thể

```mermaid
graph TB

    CLIENT["Web / Mobile Client"]

    GW["API Gateway / Load Balancer"]

    AUTH["Auth Service"]
    USER["User Service"]
    MEETING["Meeting Service"]
    PARTICIPANT["Participant Service"]
    SIGNALING["Signaling Service"]
    CHAT["Chat Service"]
    RECORDING["Recording Service"]
    NOTI["Notification Service"]
    ANALYTICS["Analytics Service"]

    PG["PostgreSQL"]
    REDIS["Redis Cluster"]
    KAFKA["Kafka"]

    STUN["STUN"]
    TURN["TURN / Coturn"]
    SFU["SFU Cluster"]
    STORAGE["S3 / MinIO"]

    CLIENT --> GW

    GW --> AUTH
    GW --> USER
    GW --> MEETING
    GW --> PARTICIPANT
    GW --> CHAT

    CLIENT <--> SIGNALING

    AUTH --> PG
    USER --> PG
    MEETING --> PG
    PARTICIPANT --> PG
    CHAT --> PG

    MEETING --> REDIS
    PARTICIPANT --> REDIS
    SIGNALING --> REDIS

    MEETING --> KAFKA
    PARTICIPANT --> KAFKA
    SIGNALING --> KAFKA
    CHAT --> KAFKA

    KAFKA --> NOTI
    KAFKA --> ANALYTICS
    KAFKA --> RECORDING

    CLIENT --> STUN
    CLIENT --> TURN
    CLIENT <--> SFU

    SFU --> RECORDING
    RECORDING --> STORAGE
```

---

# 6. Control Plane và Media Plane

Đây là nguyên tắc kiến trúc quan trọng nhất của hệ thống.

## 6.1 Control Plane

Control Plane xử lý nghiệp vụ:

- Authentication.
- Meeting metadata.
- Meeting lifecycle.
- Participant permission.
- Waiting room.
- Signaling.
- Chat.
- Notification.
- Scheduling.
- Audit.

Công nghệ:

```text
Spring Boot
PostgreSQL
Redis
Kafka
WebSocket
```

## 6.2 Media Plane

Media Plane xử lý:

- Audio stream.
- Video stream.
- Screen sharing.
- RTP/RTCP.
- Bandwidth adaptation.
- Simulcast.
- Media routing.

Công nghệ:

```text
WebRTC
STUN
TURN
SFU
```

**Không truyền video qua Spring Boot.**

Spring Boot chỉ điều khiển cuộc họp, không forward media.

---

# 7. Phân Rã Service

## 7.1 Auth Service

Trách nhiệm:

- Register.
- Login.
- JWT.
- Refresh token.
- Device sessions.
- Password.
- 2FA.

## 7.2 User Service

Trách nhiệm:

- User profile.
- Avatar.
- User settings.
- Timezone.
- Preferences.

## 7.3 Meeting Service

Trách nhiệm:

- Meeting CRUD.
- Schedule.
- Meeting code.
- Password verification.
- Start/end meeting.
- Meeting state machine.
- Lock/unlock.
- Meeting settings.

## 7.4 Participant Service

Trách nhiệm:

- Join request.
- Waiting room.
- Participant role.
- Admit/reject.
- Mute state.
- Video state.
- Raise hand.
- Kick participant.
- Co-host promotion.

## 7.5 Signaling Service

Trách nhiệm:

- WebSocket connection.
- WebRTC offer.
- WebRTC answer.
- ICE candidate.
- Presence.
- Reconnect.
- Distributed signaling.
- Realtime control event.

## 7.6 Chat Service

Trách nhiệm:

- Public meeting chat.
- Private chat.
- Message persistence.
- Chat moderation.

## 7.7 Recording Service

Trách nhiệm:

- Start recording.
- Stop recording.
- Recording state.
- Tích hợp SFU.
- Lưu metadata.
- Lưu file vào object storage.

## 7.8 Notification Service

Trách nhiệm:

- Meeting invitation.
- Reminder.
- Schedule changed.
- Recording ready.
- Host notification.

## 7.9 Analytics Service

Trách nhiệm:

- Meeting duration.
- Join/leave statistics.
- Concurrent participants.
- Connection quality.
- Packet loss.
- RTT.
- Jitter.

---

# 8. Meeting Lifecycle

```mermaid
stateDiagram-v2

    [*] --> SCHEDULED

    SCHEDULED --> LIVE: host start
    SCHEDULED --> CANCELLED: owner cancel

    LIVE --> LOCKED: host lock
    LOCKED --> LIVE: host unlock

    LIVE --> ENDED: host end
    LOCKED --> ENDED: host end

    ENDED --> [*]
    CANCELLED --> [*]
```

Các trạng thái:

```text
SCHEDULED
LIVE
LOCKED
ENDED
CANCELLED
```

Không cho phép transition tùy ý.

Ví dụ:

```text
ENDED -> LIVE
```

là không hợp lệ.

---

# 9. Luồng Tạo Meeting

```mermaid
sequenceDiagram

    participant U as User
    participant API as API Gateway
    participant M as Meeting Service
    participant DB as PostgreSQL
    participant K as Kafka

    U->>API: POST /api/v1/meetings
    API->>M: createMeeting()
    M->>M: validate request
    M->>M: generate meeting code
    M->>DB: INSERT meeting
    M->>K: meeting.created
    M-->>U: MeetingResponse
```

---

# 10. Luồng Join Meeting

```mermaid
sequenceDiagram

    participant C as Client
    participant API as API Gateway
    participant M as Meeting Service
    participant P as Participant Service
    participant R as Redis
    participant S as Signaling Service
    participant SFU as SFU

    C->>API: POST /meetings/{code}/join
    API->>M: validate meeting
    M->>M: check status/password/lock
    M->>P: create participant session
    P->>R: store presence/session

    alt waiting room enabled
        P-->>C: WAITING
    else direct admission
        P-->>C: ADMITTED + websocket token
    end

    C->>S: WebSocket connect
    S->>R: register signaling node
    C->>S: JOIN_ROOM
    S-->>C: SFU information

    C->>SFU: establish WebRTC
```

---

# 11. Waiting Room Flow

```text
User
 ↓
POST /join
 ↓
Validate meeting
 ↓
waitingRoomEnabled?
 ├── No  -> ADMITTED
 └── Yes -> WAITING
             ↓
         notify Host
             ↓
       Host admit/reject
```

Redis có thể giữ waiting participant:

```text
meeting:{meetingId}:waiting
```

PostgreSQL vẫn lưu participant record để audit.

---

# 12. WebRTC Overview

WebRTC cung cấp realtime media communication.

Các thành phần quan trọng:

```text
SDP
ICE
STUN
TURN
DTLS
SRTP
RTP
RTCP
```

## 12.1 SDP

SDP mô tả media capability:

- Codec.
- Audio/video track.
- ICE information.
- Encryption fingerprint.

## 12.2 ICE

ICE tìm đường kết nối tốt nhất giữa client và media server.

Candidate có thể là:

```text
host
server reflexive
relay
```

## 12.3 STUN

STUN giúp client biết public IP + port.

```text
Client
  |
  | STUN Binding Request
  v
STUN Server
  |
  v
Public IP + Port
```

## 12.4 TURN

Khi firewall/NAT không cho kết nối trực tiếp:

```text
Client
   |
   v
TURN Server
   |
   v
SFU
```

TURN relay toàn bộ traffic, vì vậy bandwidth cost cao.

## 12.5 SFU

SFU = Selective Forwarding Unit.

Client upload stream lên SFU.

SFU forward stream cho participant khác.

```mermaid
graph TD

    A["Client A"] --> SFU["SFU"]
    B["Client B"] --> SFU
    C["Client C"] --> SFU
    D["Client D"] --> SFU

    SFU --> A
    SFU --> B
    SFU --> C
    SFU --> D
```

---

# 13. Vì Sao Không Dùng Mesh Cho Meeting Lớn?

Với mesh:

```text
A <-> B
A <-> C
A <-> D
B <-> C
B <-> D
C <-> D
```

Nếu có N participant, số connection tăng rất nhanh.

Client phải upload nhiều bản stream.

Với SFU:

```text
Client
  |
  | upload 1 stream
  v
SFU
  |
  +--> participant 1
  +--> participant 2
  +--> participant 3
```

Phù hợp hơn cho Zoom clone.

---

# 14. SFU Recommendation

Không nên tự viết SFU bằng Java trong project này.

Các lựa chọn:

## LiveKit

Ưu điểm:

- Dễ tích hợp.
- SDK tốt.
- Built-in room abstraction.
- Production-friendly.

## Janus

Ưu điểm:

- Mature.
- Nhẹ.
- WebRTC gateway mạnh.

## mediasoup

Ưu điểm:

- Linh hoạt.
- Control thấp-level hơn.

Khuyến nghị cho project học backend:

```text
LiveKit
```

vì giảm phần media implementation để tập trung vào backend architecture.

---

# 15. SFU Room Mapping

Một meeting active map tới một SFU room.

```text
meetingId
   ↓
region
   ↓
sfuNode
   ↓
roomId
```

Redis key:

```text
meeting:sfu:{meetingId}
```

Value:

```json
{
  "region": "ap-southeast-1",
  "nodeId": "sfu-17",
  "roomId": "room_019123"
}
```

---

# 16. REST API Design

Base URL:

```text
/api/v1
```

Response chuẩn:

```json
{
  "success": true,
  "data": {},
  "metadata": {
    "requestId": "req_01J..."
  }
}
```

Error:

```json
{
  "success": false,
  "error": {
    "code": "MEETING_LOCKED",
    "message": "Cuộc họp đang bị khóa",
    "requestId": "req_01J..."
  }
}
```

---

# 17. Auth APIs

## 17.1 Register

```http
POST /api/v1/auth/register
```

Request:

```json
{
  "email": "user@example.com",
  "password": "StrongPassword123!",
  "fullName": "Robin"
}
```

## 17.2 Login

```http
POST /api/v1/auth/login
```

Request:

```json
{
  "email": "user@example.com",
  "password": "StrongPassword123!"
}
```

Response:

```json
{
  "accessToken": "...",
  "refreshToken": "...",
  "expiresIn": 900
}
```

## 17.3 Refresh Token

```http
POST /api/v1/auth/refresh
```

## 17.4 Logout

```http
POST /api/v1/auth/logout
```

---

# 18. Meeting APIs

## 18.1 Create Meeting

```http
POST /api/v1/meetings
Authorization: Bearer <token>
Idempotency-Key: <uuid>
```

Request:

```json
{
  "title": "Backend Weekly",
  "scheduledAt": "2026-08-16T10:00:00+07:00",
  "durationMinutes": 60,
  "waitingRoomEnabled": true,
  "password": "123456",
  "muteOnEntry": true,
  "allowScreenShare": true
}
```

Response:

```json
{
  "id": "01J...",
  "meetingCode": "927-441-882",
  "status": "SCHEDULED",
  "joinUrl": "https://meet.example.com/j/927441882"
}
```

## 18.2 Get Meeting

```http
GET /api/v1/meetings/{meetingId}
```

## 18.3 List My Meetings

```http
GET /api/v1/meetings?page=0&size=20&status=SCHEDULED
```

## 18.4 Update Meeting

```http
PATCH /api/v1/meetings/{meetingId}
```

## 18.5 Delete Meeting

```http
DELETE /api/v1/meetings/{meetingId}
```

## 18.6 Start Meeting

```http
POST /api/v1/meetings/{meetingId}/start
```

## 18.7 End Meeting

```http
POST /api/v1/meetings/{meetingId}/end
```

## 18.8 Lock Meeting

```http
POST /api/v1/meetings/{meetingId}/lock
```

## 18.9 Unlock Meeting

```http
POST /api/v1/meetings/{meetingId}/unlock
```

---

# 19. Join APIs

## Join bằng meeting code

```http
POST /api/v1/meetings/{meetingCode}/join
```

Request:

```json
{
  "displayName": "Robin",
  "password": "123456",
  "audioEnabled": true,
  "videoEnabled": false
}
```

Response khi được admit:

```json
{
  "participantId": "01J...",
  "joinStatus": "ADMITTED",
  "websocketToken": "...",
  "websocketUrl": "wss://signal.example.com/ws",
  "sfu": {
    "room": "room_01J...",
    "token": "...",
    "endpoint": "wss://sfu-sg-01.example.com"
  }
}
```

Response khi vào waiting room:

```json
{
  "participantId": "01J...",
  "joinStatus": "WAITING"
}
```

---

# 20. Participant APIs

Danh sách participant:

```http
GET /api/v1/meetings/{meetingId}/participants
```

Admit:

```http
POST /api/v1/meetings/{meetingId}/participants/{participantId}/admit
```

Reject:

```http
POST /api/v1/meetings/{meetingId}/participants/{participantId}/reject
```

Mute:

```http
POST /api/v1/meetings/{meetingId}/participants/{participantId}/mute
```

Request unmute:

```http
POST /api/v1/meetings/{meetingId}/participants/{participantId}/request-unmute
```

Remove:

```http
DELETE /api/v1/meetings/{meetingId}/participants/{participantId}
```

Promote:

```http
POST /api/v1/meetings/{meetingId}/participants/{participantId}/promote
```

Revoke co-host:

```http
POST /api/v1/meetings/{meetingId}/participants/{participantId}/revoke-cohost
```

---

# 21. Recording APIs

Start:

```http
POST /api/v1/meetings/{meetingId}/recordings
```

Stop:

```http
POST /api/v1/meetings/{meetingId}/recordings/{recordingId}/stop
```

Get:

```http
GET /api/v1/meetings/{meetingId}/recordings
```

Download metadata:

```http
GET /api/v1/recordings/{recordingId}
```

---

# 22. Chat APIs

Lịch sử chat:

```http
GET /api/v1/meetings/{meetingId}/messages
```

Gửi realtime chat nên đi qua WebSocket.

Persistence xuống PostgreSQL có thể xử lý async.

---

# 23. WebSocket Design

Endpoint:

```text
wss://signal.example.com/ws
```

Client authenticate:

```json
{
  "type": "AUTH",
  "token": "websocket-session-token"
}
```

Không dùng access token lâu dài trực tiếp cho mọi signaling operation.

---

# 24. Client → Server Events

```text
AUTH
JOIN_ROOM
LEAVE_ROOM

WEBRTC_OFFER
WEBRTC_ANSWER
ICE_CANDIDATE

MUTE_SELF
UNMUTE_SELF

VIDEO_ON
VIDEO_OFF

SCREEN_SHARE_START
SCREEN_SHARE_STOP

RAISE_HAND
LOWER_HAND

CHAT_MESSAGE

REACTION

PING
```

---

# 25. Server → Client Events

```text
AUTHENTICATED

PARTICIPANT_JOINED
PARTICIPANT_LEFT

PARTICIPANT_ADMITTED
PARTICIPANT_REJECTED
PARTICIPANT_REMOVED

PARTICIPANT_MUTED
PARTICIPANT_UNMUTED

VIDEO_STATE_CHANGED

SCREEN_SHARE_STARTED
SCREEN_SHARE_STOPPED

ROLE_CHANGED

MEETING_LOCKED
MEETING_UNLOCKED
MEETING_ENDED

WEBRTC_OFFER
WEBRTC_ANSWER
ICE_CANDIDATE

CHAT_MESSAGE
REACTION

PONG
```

---

# 26. WebSocket Message Format

```json
{
  "eventId": "evt_01J...",
  "type": "PARTICIPANT_JOINED",
  "meetingId": "01J...",
  "timestamp": "2026-08-15T07:00:00Z",
  "payload": {
    "participantId": "01J...",
    "displayName": "Robin"
  }
}
```

Mỗi event nên có:

- eventId.
- type.
- meetingId.
- timestamp.
- payload.

---

# 27. Heartbeat

Client gửi:

```json
{
  "type": "PING",
  "timestamp": 1786777200000
}
```

Server:

```json
{
  "type": "PONG",
  "timestamp": 1786777200015
}
```

Redis cập nhật:

```text
participant:last_seen:{participantId}
```

TTL dùng để phát hiện stale connection.

---

# 28. Distributed Signaling

Giả sử:

```text
User A -> Signaling Node 1
User B -> Signaling Node 2
```

Node 1 không giữ WebSocket của B.

Redis lưu mapping:

```text
signal:participant:{participantId}
```

Value:

```json
{
  "nodeId": "signal-2",
  "connectionId": "ws_abc123"
}
```

Cross-node propagation:

```mermaid
sequenceDiagram

    participant A as User A
    participant N1 as Signal Node 1
    participant Bus as Redis PubSub / Kafka
    participant N2 as Signal Node 2
    participant B as User B

    A->>N1: realtime event
    N1->>Bus: publish
    Bus->>N2: consume
    N2->>B: WebSocket push
```

---

# 29. Redis Pub/Sub hay Kafka?

## Redis Pub/Sub

Dùng cho:

- Ephemeral realtime event.
- Mute state.
- Raise hand.
- Reaction.
- Presence notification.

Ưu điểm:

- Latency thấp.

Nhược điểm:

- Không durable.

## Kafka

Dùng cho:

- meeting.started.
- meeting.ended.
- participant.joined.
- audit.
- analytics.
- notification.
- recording lifecycle.

Ưu điểm:

- Durable.
- Replay được.
- Consumer độc lập.

---

# 30. Database Design

Primary database:

```text
PostgreSQL 16
```

Primary key:

```text
UUID
```

hoặc ULID nếu muốn sortable identifier.

---

# 31. users

```sql
CREATE TABLE users (
    id UUID PRIMARY KEY,

    email VARCHAR(255) NOT NULL UNIQUE,
    password_hash VARCHAR(255) NOT NULL,

    full_name VARCHAR(255) NOT NULL,
    avatar_url TEXT,

    status VARCHAR(30) NOT NULL,

    created_at TIMESTAMPTZ NOT NULL,
    updated_at TIMESTAMPTZ NOT NULL
);
```

Status:

```text
ACTIVE
LOCKED
SUSPENDED
DEACTIVATED
```

---

# 32. refresh_tokens

```sql
CREATE TABLE refresh_tokens (
    id UUID PRIMARY KEY,
    user_id UUID NOT NULL REFERENCES users(id),

    token_hash VARCHAR(255) NOT NULL UNIQUE,

    device_id VARCHAR(255),

    expires_at TIMESTAMPTZ NOT NULL,
    revoked_at TIMESTAMPTZ,

    created_at TIMESTAMPTZ NOT NULL
);
```

---

# 33. meetings

```sql
CREATE TABLE meetings (
    id UUID PRIMARY KEY,

    meeting_code VARCHAR(20) NOT NULL UNIQUE,
    host_user_id UUID NOT NULL REFERENCES users(id),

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
```

Indexes:

```sql
CREATE INDEX idx_meetings_host
ON meetings(host_user_id);

CREATE INDEX idx_meetings_scheduled
ON meetings(scheduled_at);

CREATE INDEX idx_meetings_status
ON meetings(status);
```

---

# 34. meeting_participants

```sql
CREATE TABLE meeting_participants (
    id UUID PRIMARY KEY,

    meeting_id UUID NOT NULL REFERENCES meetings(id),
    user_id UUID REFERENCES users(id),

    display_name VARCHAR(255) NOT NULL,

    role VARCHAR(30) NOT NULL,
    join_status VARCHAR(30) NOT NULL,

    joined_at TIMESTAMPTZ,
    left_at TIMESTAMPTZ,

    audio_enabled BOOLEAN NOT NULL DEFAULT TRUE,
    video_enabled BOOLEAN NOT NULL DEFAULT FALSE,
    screen_sharing BOOLEAN NOT NULL DEFAULT FALSE,

    removed_by UUID REFERENCES users(id),

    created_at TIMESTAMPTZ NOT NULL
);
```

Role:

```text
HOST
CO_HOST
PARTICIPANT
```

JoinStatus:

```text
WAITING
ADMITTED
REJECTED
LEFT
REMOVED
```

Indexes:

```sql
CREATE INDEX idx_participants_meeting
ON meeting_participants(meeting_id);

CREATE INDEX idx_participants_user
ON meeting_participants(user_id);
```

---

# 35. participant_sessions

```sql
CREATE TABLE participant_sessions (
    id UUID PRIMARY KEY,

    participant_id UUID NOT NULL
        REFERENCES meeting_participants(id),

    session_token_hash VARCHAR(255) NOT NULL,

    signaling_node VARCHAR(100),
    connection_id VARCHAR(255),

    connected_at TIMESTAMPTZ,
    disconnected_at TIMESTAMPTZ,

    last_heartbeat_at TIMESTAMPTZ,

    client_ip INET,
    user_agent TEXT,

    created_at TIMESTAMPTZ NOT NULL
);
```

Một participant có thể có nhiều session do reconnect.

---

# 36. meeting_messages

```sql
CREATE TABLE meeting_messages (
    id UUID PRIMARY KEY,

    meeting_id UUID NOT NULL REFERENCES meetings(id),
    participant_id UUID NOT NULL
        REFERENCES meeting_participants(id),

    receiver_participant_id UUID,

    type VARCHAR(30) NOT NULL,

    content TEXT NOT NULL,

    created_at TIMESTAMPTZ NOT NULL
);
```

Type:

```text
PUBLIC
PRIVATE
SYSTEM
```

---

# 37. meeting_recordings

```sql
CREATE TABLE meeting_recordings (
    id UUID PRIMARY KEY,

    meeting_id UUID NOT NULL REFERENCES meetings(id),

    status VARCHAR(30) NOT NULL,

    storage_key TEXT,

    file_size BIGINT,
    duration_seconds BIGINT,

    started_at TIMESTAMPTZ,
    ended_at TIMESTAMPTZ,

    created_at TIMESTAMPTZ NOT NULL
);
```

Status:

```text
STARTING
RECORDING
PROCESSING
READY
FAILED
```

---

# 38. meeting_events

```sql
CREATE TABLE meeting_events (
    id UUID PRIMARY KEY,

    meeting_id UUID NOT NULL REFERENCES meetings(id),

    participant_id UUID,

    event_type VARCHAR(100) NOT NULL,

    payload JSONB,

    created_at TIMESTAMPTZ NOT NULL
);
```

Dùng cho:

- Audit.
- Debug.
- Analytics ingestion.

---

# 39. outbox_events

```sql
CREATE TABLE outbox_events (
    id UUID PRIMARY KEY,

    aggregate_type VARCHAR(100) NOT NULL,
    aggregate_id UUID NOT NULL,

    event_type VARCHAR(100) NOT NULL,

    payload JSONB NOT NULL,

    status VARCHAR(30) NOT NULL DEFAULT 'PENDING',

    created_at TIMESTAMPTZ NOT NULL,
    published_at TIMESTAMPTZ
);
```

---

# 40. ER Diagram

```mermaid
erDiagram

    USERS ||--o{ MEETINGS : hosts

    USERS ||--o{ MEETING_PARTICIPANTS : participates

    MEETINGS ||--o{ MEETING_PARTICIPANTS : contains

    MEETINGS ||--o{ MEETING_MESSAGES : contains

    MEETINGS ||--o{ MEETING_RECORDINGS : contains

    MEETINGS ||--o{ MEETING_EVENTS : generates

    MEETING_PARTICIPANTS ||--o{ PARTICIPANT_SESSIONS : has

    MEETING_PARTICIPANTS ||--o{ MEETING_MESSAGES : sends
```

---

# 41. Redis Design

Redis chỉ lưu **ephemeral state**, không phải source of truth lâu dài.

## Active Meeting

```text
meeting:active:{meetingId}
```

## Participants

```text
meeting:{meetingId}:participants
```

Redis Set:

```text
participant_1
participant_2
participant_3
```

## Waiting Room

```text
meeting:{meetingId}:waiting
```

## Signaling Connection

```text
signal:participant:{participantId}
```

## Meeting → SFU

```text
meeting:sfu:{meetingId}
```

## Join Token

```text
join-token:{token}
```

TTL:

```text
5 minutes
```

## Rate Limit

```text
rate:login:{ip}
rate:join:{userId}
rate:meeting-create:{userId}
```

---

# 42. Kafka Design

Topics đề xuất:

```text
meeting.created
meeting.updated
meeting.started
meeting.ended

participant.joined
participant.left
participant.removed

recording.started
recording.completed
recording.failed

notification.requested

analytics.meeting-event

audit.event
```

Event example:

```json
{
  "eventId": "01J...",
  "eventType": "PARTICIPANT_JOINED",
  "meetingId": "01J...",
  "participantId": "01J...",
  "timestamp": "2026-08-15T07:00:00Z"
}
```

---

# 43. Transactional Outbox

Không nên:

```text
DB commit
   ↓
Kafka publish
```

vì DB có thể success nhưng Kafka fail.

Dùng outbox:

```sql
BEGIN;

UPDATE meetings
SET status = 'ENDED'
WHERE id = ?;

INSERT INTO outbox_events (
    id,
    aggregate_type,
    aggregate_id,
    event_type,
    payload,
    created_at
)
VALUES (...);

COMMIT;
```

Outbox publisher:

```text
outbox_events
    ↓
poll / CDC
    ↓
Kafka
```

---

# 44. Infrastructure Architecture

```mermaid
graph TB

    DNS["DNS"]
    CDN["CDN"]
    LB["Global / Regional Load Balancer"]

    API1["API Node 1"]
    API2["API Node 2"]

    SIG1["Signal Node 1"]
    SIG2["Signal Node 2"]

    REDIS["Redis Cluster"]
    KAFKA["Kafka Cluster"]

    PG["PostgreSQL Primary"]
    REP["PostgreSQL Replica"]

    TURN1["TURN Node 1"]
    TURN2["TURN Node 2"]

    SFU1["SFU Node 1"]
    SFU2["SFU Node 2"]
    SFU3["SFU Node 3"]

    OBJ["Object Storage"]

    DNS --> CDN
    CDN --> LB

    LB --> API1
    LB --> API2

    LB --> SIG1
    LB --> SIG2

    API1 --> PG
    API2 --> PG

    PG --> REP

    API1 --> REDIS
    API2 --> REDIS

    SIG1 --> REDIS
    SIG2 --> REDIS

    API1 --> KAFKA
    API2 --> KAFKA

    SIG1 --> KAFKA
    SIG2 --> KAFKA

    SFU1 --> OBJ
    SFU2 --> OBJ
    SFU3 --> OBJ
```

---

# 45. Multi-Region

Media cần gần user.

Ví dụ region:

```text
Singapore
Tokyo
Mumbai
Frankfurt
Virginia
```

User Việt Nam thường ưu tiên:

```text
Singapore
```

Flow:

```text
Vietnam User
    ↓
Regional API
    ↓
Singapore SFU
```

Control plane có thể multi-region sau.

Media plane nên region-aware ngay từ đầu.

---

# 46. SFU Load Balancing

Khi meeting start:

```text
List healthy SFU
    ↓
Filter region
    ↓
Check capacity
    ↓
Check bandwidth
    ↓
Weighted least-loaded
    ↓
Assign meeting
```

Metric:

```text
CPU
Memory
Active rooms
Publishers
Subscribers
Ingress bandwidth
Egress bandwidth
Packet loss
RTT
```

Redis lưu assignment:

```text
meeting:sfu:{meetingId}
```

---

# 47. TURN Infrastructure

Coturn node:

```text
turn-sg-01
turn-sg-02
turn-jp-01
turn-us-01
```

Port thường dùng:

```text
3478 UDP/TCP
5349 TLS
49152-65535 UDP relay range
```

TURN dùng bandwidth rất lớn nên scale riêng khỏi backend API.

---

# 48. Load Balancer

REST:

```text
HTTPS
```

Signaling:

```text
WebSocket Secure (WSS)
```

Load balancer phải hỗ trợ:

- WebSocket upgrade.
- Long-lived connection.
- Idle timeout đủ lớn.
- Health check.

Không nhất thiết cần sticky session nếu signaling state được quản lý đúng.

---

# 49. Kubernetes Design

Namespaces:

```text
zoom-api
zoom-realtime
zoom-media
zoom-monitoring
```

Deployments:

```text
auth-service
user-service
meeting-service
participant-service
signaling-service
chat-service
recording-service
notification-service
analytics-service
```

Managed services được ưu tiên cho:

```text
PostgreSQL
Redis
Kafka
Object Storage
```

TURN/SFU cần lưu ý UDP networking.

---

# 50. Autoscaling

REST service:

```text
CPU
memory
request rate
```

Signaling service:

```text
active websocket connections
events / second
CPU
memory
```

SFU:

```text
network bandwidth
publisher count
subscriber count
CPU
packet forwarding load
```

Không scale SFU chỉ dựa vào CPU.

---

# 51. Docker Compose Local

```yaml
services:

  postgres:
    image: postgres:16

  redis:
    image: redis:7

  kafka:
    image: bitnami/kafka:latest

  coturn:
    image: coturn/coturn

  meeting-service:
    build: ./services/meeting-service

  signaling-service:
    build: ./services/signaling-service
```

Có thể bổ sung LiveKit container cho local development.

---

# 52. Security

## 52.1 Authentication

Dùng:

```text
JWT access token
Refresh token
WebSocket session token
SFU token
```

Không reuse một token cho mọi subsystem.

## 52.2 Password

Password:

```text
Argon2id
```

hoặc BCrypt.

## 52.3 Meeting Password

Không lưu plaintext.

```text
password_hash
```

## 52.4 Authorization

Server luôn verify:

```text
meeting.host_user_id
participant.role
participant.join_status
meeting.status
```

Không tin client gửi:

```json
{
  "role": "HOST"
}
```

---

# 53. Meeting Code Security

Meeting code không dùng database ID.

Ví dụ:

```text
927-441-882
```

Yêu cầu:

- Random.
- Khó enumerate.
- Unique.
- Dễ đọc.

Rate limit khi join để chống brute force.

---

# 54. Abuse Protection

Áp dụng:

- Login rate limit.
- Join rate limit.
- Meeting creation rate limit.
- Chat spam rate limit.
- Meeting-code brute force protection.
- Kick user.
- Lock meeting.
- Waiting room.
- Audit log.

---

# 55. Idempotency

Nên áp dụng cho:

```text
POST /meetings
POST /meetings/{id}/start
POST /meetings/{id}/end
POST /recordings
```

Header:

```http
Idempotency-Key: 26e76146-18d6-47ef-9654-e64bb91b61dd
```

DB:

```text
idempotency_key
request_hash
response_status
response_body
expires_at
```

Không chỉ cache Redis nếu operation quan trọng.

---

# 56. Concurrency Control

Các operation dễ race:

```text
start meeting
end meeting
admit participant
promote co-host
remove participant
lock meeting
```

Có thể dùng:

```sql
SELECT *
FROM meetings
WHERE id = ?
FOR UPDATE;
```

hoặc optimistic lock:

```java
@Version
private Long version;
```

---

# 57. Deadlock Prevention

Nếu một transaction cần lock nhiều participant:

```text
ORDER BY participant_id
```

Lock theo cùng một thứ tự.

Ví dụ:

```sql
SELECT *
FROM meeting_participants
WHERE id IN (?, ?)
ORDER BY id
FOR UPDATE;
```

---

# 58. Signaling Node Failure

Client:

```text
WebSocket disconnected
        ↓
Exponential backoff
        ↓
Connect LB again
        ↓
New signaling node
        ↓
Validate session
        ↓
Restore participant presence
```

Media có thể tiếp tục trong thời gian ngắn nếu signaling mất nhưng WebRTC connection vẫn còn.

---

# 59. SFU Failure

SFU failure khó hơn.

Flow:

```text
Health check detects SFU down
        ↓
Mark node unhealthy
        ↓
Allocate replacement SFU
        ↓
Send MEDIA_RECONNECT
        ↓
Clients reconnect
        ↓
Renegotiate WebRTC
```

Meeting sẽ có gián đoạn media.

---

# 60. Redis Failure

Redis không được là nguồn duy nhất của:

```text
meeting status
host
meeting ownership
meeting configuration
```

Các dữ liệu durable nằm ở PostgreSQL.

Redis chỉ cache / presence / ephemeral state.

---

# 61. Kafka Failure

Business transaction vẫn commit vào PostgreSQL.

Outbox giữ event để publish sau.

```text
PostgreSQL
   ↓
Outbox
   ↓
Kafka recover
   ↓
Publish event
```

---

# 62. Recording Architecture

```mermaid
graph LR

    CLIENT["Participants"]
        --> SFU["SFU"]

    SFU
        --> REC["Recording Worker"]

    REC
        --> OBJ["S3 / MinIO"]

    REC
        --> DB["Recording Metadata"]
```

Recording worker không chạy trong Meeting Service.

---

# 63. Recording Flow

```text
Host
 ↓
POST /recordings
 ↓
Recording Service
 ↓
Create recording row STARTING
 ↓
Request SFU recording
 ↓
RECORDING
 ↓
Stop
 ↓
PROCESSING
 ↓
Upload S3
 ↓
READY
```

Kafka:

```text
recording.ready
```

Notification Service gửi thông báo cho host.

---

# 64. Observability

Stack:

```text
Spring Boot Actuator
Micrometer
Prometheus
Grafana
OpenTelemetry
Loki
Tempo / Jaeger
```

---

# 65. Metrics

Backend:

```text
http_requests_total
http_request_duration

active_meetings
active_participants

join_requests_total
join_failures_total

websocket_connections
websocket_disconnects

signaling_events_total
signaling_event_latency
```

Media:

```text
active_sfu_rooms
active_publishers
active_subscribers

packet_loss
jitter
rtt
bitrate

turn_sessions
turn_bandwidth
```

---

# 66. Logging

Structured JSON log:

```json
{
  "timestamp": "2026-08-15T07:00:00Z",
  "level": "INFO",
  "service": "meeting-service",
  "traceId": "31b...",
  "requestId": "req_...",
  "meetingId": "01J...",
  "participantId": "01J...",
  "event": "PARTICIPANT_JOINED"
}
```

Không log:

```text
password
JWT
refresh token
SFU token
TURN password
```

---

# 67. Distributed Tracing

Trace:

```text
API Gateway
   ↓
Meeting Service
   ↓
Participant Service
   ↓
Redis
   ↓
Kafka
```

Sử dụng:

```text
OpenTelemetry
W3C Trace Context
```

---

# 68. Alerting

Alert khi:

```text
API 5xx tăng cao
Join failure rate tăng
WebSocket disconnect tăng
Redis unavailable
Kafka consumer lag cao
PostgreSQL connection pool exhausted
SFU packet loss cao
TURN bandwidth gần limit
Recording failure rate tăng
```

---

# 69. Folder Structure

```text
zoom-clone/
│
├── services/
│   ├── auth-service/
│   ├── user-service/
│   ├── meeting-service/
│   ├── participant-service/
│   ├── signaling-service/
│   ├── chat-service/
│   ├── recording-service/
│   ├── notification-service/
│   └── analytics-service/
│
├── libs/
│   ├── common-security/
│   ├── common-events/
│   ├── common-web/
│   └── common-observability/
│
├── infra/
│   ├── docker/
│   ├── kafka/
│   ├── redis/
│   ├── postgres/
│   ├── coturn/
│   ├── sfu/
│   └── kubernetes/
│
├── docs/
│   ├── architecture/
│   ├── api/
│   ├── websocket/
│   ├── database/
│   └── runbooks/
│
└── README.md
```

---

# 70. Spring Boot Module Structure

```text
src/main/java/com/zoomclone/meeting/

controller/

dto/
  request/
  response/

service/

domain/

entity/

repository/

event/

validator/

config/

security/

exception/

infrastructure/
  redis/
  kafka/
  signaling/
  sfu/
```

---

# 71. Coding Convention

Package theo domain.

Không viết controller chứa business logic.

Controller:

```text
validate HTTP request
    ↓
call service
    ↓
map response
```

Service:

```text
business logic
transaction
authorization
event creation
```

Repository:

```text
persistence only
```

---

# 72. Testing Strategy

## Unit Test

Test:

- Meeting transition.
- Waiting room.
- Join permission.
- Host authorization.
- Meeting password.
- Lock/unlock.
- Participant role.
- Meeting capacity.

## Integration Test

Testcontainers:

```text
PostgreSQL
Redis
Kafka
```

## WebSocket Test

Test:

```text
connect
authentication
join
disconnect
reconnect
cross-node propagation
meeting ended
invalid token
```

## E2E

Flow:

```text
Create User A
Create User B

A creates meeting
A starts meeting

B joins
A admits B

B enables video
B sends chat

A removes B

A ends meeting
```

---

# 73. Load Testing

Tools:

```text
k6
Gatling
```

Control plane scenarios:

```text
1K create meeting / minute
10K concurrent WebSocket
rapid join/leave
chat burst
meeting start burst
```

Media plane cần benchmark riêng với SFU.

---

# 74. CI/CD

Pipeline:

```text
Commit
 ↓
Format / Lint
 ↓
Static Analysis
 ↓
Unit Test
 ↓
Integration Test
 ↓
Build
 ↓
Docker Image
 ↓
Security Scan
 ↓
Push Registry
 ↓
Deploy Staging
 ↓
E2E
 ↓
Production Approval
 ↓
Canary Deployment
```

Tools:

```text
GitHub Actions / GitLab CI
SonarQube
Trivy
Docker
Kubernetes
Helm
ArgoCD
```

---

# 75. Deployment Strategy

REST:

```text
Rolling Update
```

Signaling service cần connection draining.

Flow:

```text
Pod marked NOT_READY
    ↓
No new websocket
    ↓
Existing connection continues
    ↓
Grace period
    ↓
Client reconnect
    ↓
Pod terminate
```

SFU:

```text
Mark DRAINING
    ↓
Do not assign new rooms
    ↓
Wait active meetings end
    ↓
Shutdown node
```

---

# 76. API Error Codes

```text
AUTH_INVALID_CREDENTIALS
AUTH_TOKEN_EXPIRED

MEETING_NOT_FOUND
MEETING_ENDED
MEETING_LOCKED
MEETING_NOT_STARTED
INVALID_MEETING_PASSWORD
MEETING_CAPACITY_REACHED

WAITING_FOR_HOST
WAITING_ROOM_REQUIRED

PARTICIPANT_NOT_FOUND
PARTICIPANT_REMOVED

PERMISSION_DENIED

SIGNALING_SESSION_EXPIRED

RECORDING_NOT_ALLOWED
RECORDING_ALREADY_STARTED
```

---

# 77. Implementation Roadmap

## Phase 1 — Basic Backend

Xây:

- Register.
- Login.
- JWT.
- User.
- Create meeting.
- Get meeting.
- Start meeting.
- End meeting.
- PostgreSQL.

Mục tiêu:

```text
REST meeting backend chạy hoàn chỉnh.
```

## Phase 2 — Participant

Xây:

- Join meeting.
- Leave meeting.
- Participant table.
- Meeting capacity.
- Host role.
- Waiting room.

## Phase 3 — Realtime Signaling

Xây:

- Spring WebSocket.
- Connection registry.
- Participant join event.
- Leave event.
- Redis presence.
- Heartbeat.

## Phase 4 — WebRTC 1-to-1

Xây:

```text
Offer
Answer
ICE Candidate
STUN
TURN
```

Hiểu rõ signaling trước khi làm SFU.

## Phase 5 — SFU

Integrate:

```text
LiveKit
```

hoặc Janus / mediasoup.

Xây:

- Room creation.
- SFU token.
- Publish media.
- Subscribe media.
- Multi-party meeting.

## Phase 6 — Meeting Controls

Xây:

- Mute.
- Request unmute.
- Kick.
- Co-host.
- Lock.
- Screen share.
- Raise hand.
- Reaction.

## Phase 7 — Distributed Signaling

Chạy:

```text
2+ signaling node
```

Bổ sung:

- Redis node mapping.
- Redis Pub/Sub.
- Kafka business event.
- Reconnect.

## Phase 8 — Recording

Xây:

- Recording metadata.
- Start/stop.
- SFU recording.
- MinIO local.
- S3 production.

## Phase 9 — Production Hardening

Xây:

- Rate limit.
- Idempotency.
- Outbox.
- Audit.
- Monitoring.
- Tracing.
- Alerting.

## Phase 10 — Kubernetes

Deploy:

```text
Spring services
Redis
Kafka
PostgreSQL
Coturn
SFU
Prometheus
Grafana
```

---

# 78. Recommended Tech Stack

## Backend

```text
Java 21
Spring Boot 3.x
Spring Security
Spring Web
Spring WebSocket
Spring Data JPA
Hibernate
Flyway
```

## Database

```text
PostgreSQL 16
```

## Cache / Presence

```text
Redis 7
```

## Messaging

```text
Kafka
```

## Media

```text
WebRTC
Coturn
LiveKit
```

## Object Storage

Local:

```text
MinIO
```

Production:

```text
S3
```

## Monitoring

```text
Prometheus
Grafana
OpenTelemetry
Loki
Tempo
```

## Deployment

```text
Docker
Kubernetes
Helm
ArgoCD
```

---

# 79. Kiến Trúc Local Development Đề Xuất

Ban đầu không cần microservice toàn bộ.

Có thể dùng modular monolith:

```text
zoom-backend
  ├── auth
  ├── user
  ├── meeting
  ├── participant
  ├── chat
  └── notification
```

Tách riêng:

```text
signaling-service
```

và media:

```text
coturn
livekit
```

Infrastructure:

```text
PostgreSQL
Redis
Kafka
MinIO
```

Kiến trúc này dễ code hơn nhưng vẫn học được các bài toán quan trọng.

---

# 80. Kiến Trúc Production Sau Khi Scale

```text
                       ┌──────────────────┐
                       │   Web / Mobile   │
                       └────────┬─────────┘
                                │
                           HTTPS / WSS
                                │
                    ┌───────────▼───────────┐
                    │   Load Balancer       │
                    └───────────┬───────────┘
                                │
          ┌─────────────────────┼─────────────────────┐
          │                     │                     │
          ▼                     ▼                     ▼
     Auth Service        Meeting Service       Signaling Cluster
          │                     │                     │
          │                     ▼                     ▼
          │                PostgreSQL              Redis
          │                     │                     │
          └───────────────┬─────┴───────┬────────────┘
                          │             │
                          ▼             ▼
                        Kafka       Analytics
                          │
                          ▼
                    Notification


MEDIA PATH

Client
  │
  ├──── STUN
  │
  ├──── TURN fallback
  │
  └──── WebRTC ─────► SFU Cluster
                         │
                         ├── Participant streams
                         │
                         └── Recording Worker
                                   │
                                   ▼
                                  S3
```

---

# 81. Nguyên Tắc Thiết Kế Quan Trọng

## 81.1 Không đưa media qua Spring Boot

Sai:

```text
Client
 ↓
Spring Boot
 ↓
Video
```

Đúng:

```text
Client
 ↓
WebRTC
 ↓
SFU
```

Spring Boot chỉ quản lý control plane.

## 81.2 PostgreSQL là durable source of truth

Dữ liệu:

```text
meeting
participant
recording
chat persistence
```

nằm ở PostgreSQL.

## 81.3 Redis cho realtime state

Dữ liệu:

```text
presence
socket mapping
waiting room cache
join token
rate limit
```

nằm Redis.

## 81.4 Kafka cho event async

```text
meeting.started
meeting.ended
participant.joined
recording.ready
```

được publish Kafka.

## 81.5 SFU scale độc lập

Media bandwidth khác hoàn toàn REST workload.

Không scale SFU cùng cách với API server.

---

# 82. Thứ Tự Học Khuyến Nghị

Nếu bạn tự làm project này:

```text
1. REST + PostgreSQL

2. Meeting lifecycle

3. WebSocket

4. Redis

5. WebRTC 1-to-1

6. STUN / TURN

7. SFU

8. Distributed signaling

9. Kafka

10. Recording

11. Monitoring

12. Kubernetes
```

Đừng bắt đầu bằng Kubernetes hoặc microservices ngay.

---

# 83. Kết Luận

Kiến trúc cốt lõi:

```text
Spring Boot
     │
     ├── Auth
     ├── Meeting
     ├── Participant
     ├── Chat
     └── Business logic

PostgreSQL
     │
     └── Durable state

Redis
     │
     └── Realtime / ephemeral state

Kafka
     │
     └── Async business events

WebSocket
     │
     └── Signaling

WebRTC
     │
     └── Media transport

Coturn
     │
     └── STUN / TURN

SFU
     │
     └── Multi-party media forwarding
```

Tư tưởng quan trọng nhất:

> **Spring Boot quản lý cuộc họp; WebSocket xử lý signaling; WebRTC truyền media; SFU forward media; Redis giữ trạng thái realtime; PostgreSQL lưu trạng thái bền vững; Kafka phân phối event bất đồng bộ.**

Nếu triển khai đúng theo thứ tự trên, project này đủ để học sâu:

- REST API design.
- Database design.
- Transaction.
- Concurrency.
- WebSocket.
- Networking.
- WebRTC.
- Redis.
- Kafka.
- Distributed system.
- Horizontal scaling.
- Fault tolerance.
- Observability.
- Infrastructure.
