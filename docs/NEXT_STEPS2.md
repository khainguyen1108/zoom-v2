# TỔNG HỢP ĐỀ XUẤT THAY ĐỔI & HƯỚNG DẪN TRIỂN KHAI DỰ ÁN ZOOM CLONE
> **Căn cứ tài liệu thiết kế:** `docs/zoom_clone_system_design_vi (1).md`  
> **Mục đích:** Tài liệu hóa toàn bộ đề xuất thay đổi, kiến trúc, schema database, API contracts và các bước triển khai chi tiết mà **không trực tiếp can thiệp code**.

---

## 1. BẢNG TỔNG HỢP CÁC THAY ĐỔI & ĐỀ XUẤT KỸ THUẬT

| Khu vực | Vấn đề hiện tại | Đề xuất thay đổi & Giải pháp kỹ thuật | Mức độ ưu tiên |
| :--- | :--- | :--- | :--- |
| **Hạ tầng (Docker)** | `docker-compose.yml` chỉ có Postgres đơn lẻ, thiếu Redis, Kafka, MinIO. | Thêm script `init-scripts/01-create-databases.sql` tạo 3 DB riêng (`zoom_auth`, `zoom_user`, `zoom_meeting`). Thêm Redis 7.4, Kafka KRaft 3.8, MinIO Server. | 🔥 **Cao (P0)** |
| **Database Schemas** | Chưa có migration cho `refresh_tokens`, `meetings`, `meeting_participants`, `participant_sessions`. | Viết Flyway migrations `V1__...` và `V2__...` theo đúng chuẩn ERD trong System Design Doc (Mục 30-40). | 🔥 **Cao (P0)** |
| **Bảo mật (common-security)** | Thư viện trống, chưa có JWT filter và Spring Security cấu hình dùng chung. | Cung cấp `JwtTokenProvider` (HMAC SHA-256), `JwtAuthenticationFilter`, `CommonSecurityConfig` (Stateless, BCrypt), `UserPrincipal`, `SecurityUtils`. | 🔥 **Cao (P0)** |
| **Auth Service** | Mới có Entity cơ bản, thiếu Controller, Service, DTOs, cơ chế Refresh Token Rotation. | Triển khai 4 endpoints: `/register`, `/login`, `/refresh`, `/logout`, `/me`. Lưu SHA-256 hash của refresh token trong DB. | 🔥 **Cao (P0)** |
| **Meeting Service** | Chưa có nghiệp vụ quản lý vòng đời cuộc họp (State Machine). | Triển khai State Machine: `SCHEDULED -> LIVE -> LOCKED -> ENDED / CANCELLED`. Sinh `meeting_code` ngẫu nhiên định dạng `XXX-XXX-XXX`. Hỗ trợ Optimistic Locking (`version`). | 🚀 **Cao (P1)** |
| **Participant & Waiting Room** | Chưa có cơ chế duyệt phòng chờ và phân quyền Host/Co-host. | Xây dựng API `/join`, kiểm tra password, lock, max capacity. Trả về `WAITING` nếu bật phòng chờ, hoặc `ADMITTED` + token kết nối WebSocket/SFU. | 🚀 **Cao (P1)** |
| **Signaling Service (WebSocket)** | Chưa có module WebSocket trao đổi SDP/ICE candidates và presence. | Xây dựng `signaling-service` lắng nghe WebSocket tại `/ws`. Sử dụng Redis để quản lý session mapping và heartbeat PING/PONG. | ⚡ **Trung bình (P2)** |
| **Media Plane (SFU LiveKit)** | Chưa có cơ chế video đa bên. | Tích hợp LiveKit Server qua Docker. Backend đóng vai trò cấp token LiveKit (SFU Token) cho client kết nối WebRTC trực tiếp tới LiveKit. | ⚡ **Trung bình (P2)** |

---

## 2. CHI TIẾT CÁC THAY ĐỔI THEO TỪNG COMPONENT

---

### A. HẠ TẦNG DOCKER & DATABASE

#### 1. Script khởi tạo đa Database (`../infrastructure/docker/init-scripts/01-create-databases.sql`):
```sql
CREATE DATABASE zoom_auth;
CREATE DATABASE zoom_user;
CREATE DATABASE zoom_meeting;
```

#### 2. Cấu hình `../infrastructure/docker/docker-compose.yml`:
- **PostgreSQL 17**: Chạy cổng `5432:5432`, mount thư mục `init-scripts` vào `/docker-entrypoint-initdb.d` để tự động tạo 3 DB trên.
- **Redis 7.4**: Chạy cổng `6379:6379`, bật `--appendonly yes` để lưu trữ presence, waiting room cache và socket mapping.
- **Kafka 3.8 (KRaft mode)**: Chạy cổng `9092:9092`, không cần Zookeeper.
- **MinIO**: Chạy cổng `9000` (API) và `9001` (Web Console) để lưu trữ recording video và avatar.

---

### B. THƯ VIỆN DÙNG CHUNG (`../libs`)

#### 1. `../libs/common-security`:
Cần bổ sung các thành phần:
- **`JwtTokenProvider`**:
  - Sinh Access Token (hạn 15 phút, chứa claims: `userId`, `email`).
  - Sinh Refresh Token (hạn 7 ngày).
  - Giải mã và xác thực token JWT.
- **`JwtAuthenticationFilter`**:
  - Đọc header `Authorization: Bearer <token>`, trích xuất `userId` và thiết lập `SecurityContextHolder`.
- **`CommonSecurityConfig`**:
  - Khai báo Bean `BCryptPasswordEncoder`.
  - Cấu hình `SecurityFilterChain` ở chế độ `SessionCreationPolicy.STATELESS`.
  - PermitAll các route public: `/api/v1/auth/**`, `/api/v1/meetings/*/join`, `/swagger-ui/**`, `/actuator/**`.
- **`SecurityUtils`**:
  - Hàm tĩnh `getCurrentUserId()`, `getCurrentUserEmail()` lấy thông tin user đang gọi API.

#### 2. `../libs/common-web`:
- `RequestIdFilter`: Gán header `X-Request-Id` và lưu vào request attribute.
- `ApiResponse<T>`: Chuẩn hóa định dạng response JSON:
  ```json
  {
    "success": true,
    "data": { ... },
    "metadata": { "requestId": "..." }
  }
  ```
- `GlobalExceptionHandler`: Bắt `BusinessException` và trả về `ApiErrorResponse` chuẩn.

---

### C. AUTH SERVICE (`../services/auth-service`)

#### 1. Database Migrations:
- **`V1__create_auth_users.sql`**:
  ```sql
  CREATE TABLE auth_users (
      id UUID PRIMARY KEY,
      email VARCHAR(255) NOT NULL UNIQUE,
      password_hash VARCHAR(255) NOT NULL,
      full_name VARCHAR(255) NOT NULL,
      avatar_url TEXT,
      status VARCHAR(30) NOT NULL,
      created_at TIMESTAMPTZ NOT NULL,
      updated_at TIMESTAMPTZ NOT NULL
  );
  CREATE INDEX idx_auth_users_email ON auth_users(email);
  ```
- **`V2__create_refresh_tokens.sql`**:
  ```sql
  CREATE TABLE refresh_tokens (
      id UUID PRIMARY KEY,
      user_id UUID NOT NULL REFERENCES auth_users(id) ON DELETE CASCADE,
      token_hash VARCHAR(255) NOT NULL UNIQUE,
      device_id VARCHAR(255),
      expires_at TIMESTAMPTZ NOT NULL,
      revoked_at TIMESTAMPTZ,
      created_at TIMESTAMPTZ NOT NULL
  );
  CREATE INDEX idx_refresh_tokens_user_id ON refresh_tokens(user_id);
  ```

#### 2. Danh sách APIs cần cung cấp:
- `POST /api/v1/auth/register`: Đăng ký tài khoản mới, mã hóa mật khẩu bằng BCrypt, trả về cặp Access Token + Refresh Token.
- `POST /api/v1/auth/login`: Xác thực email/password, cấp token mới.
- `POST /api/v1/auth/refresh`: Cơ chế **Token Rotation** (thu hồi refresh token cũ, phát hành cặp token mới).
- `POST /api/v1/auth/logout`: Thu hồi (`revoked_at`) refresh token tương ứng.
- `GET /api/v1/auth/me`: Lấy thông tin user profile đang đăng nhập qua token.

---

### D. MEETING SERVICE (`../services/meeting-service`)

#### 1. Database Migration `V1__create_meetings_table.sql`:
```sql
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
CREATE INDEX idx_meetings_code ON meetings(meeting_code);
CREATE INDEX idx_meetings_status ON meetings(status);
```

#### 2. Quy tắc State Machine của Cuộc họp:
- `SCHEDULED -> LIVE`: Khi Host bắt đầu cuộc họp (`/start`).
- `SCHEDULED -> CANCELLED`: Khi Host hủy cuộc họp đã lên lịch.
- `LIVE -> LOCKED`: Host khóa phòng, không cho người mới vào (`/lock`).
- `LOCKED -> LIVE`: Host mở khóa phòng (`/unlock`).
- `LIVE / LOCKED -> ENDED`: Host kết thúc cuộc họp cho tất cả mọi người (`/end`).
- *Cấm các chuyển đổi sai quy tắc* (ví dụ: `ENDED -> LIVE`, `CANCELLED -> SCHEDULED`).

#### 3. Danh sách APIs cần cung cấp:
- `POST /api/v1/meetings`: Tạo cuộc họp (tức thời hoặc lên lịch). Sinh mã ngẫu nhiên dạng `927-441-882`.
- `GET /api/v1/meetings/{id}`: Lấy thông tin cuộc họp.
- `GET /api/v1/meetings?page=0&size=20`: Danh sách cuộc họp của Host.
- `PATCH /api/v1/meetings/{id}`: Cập nhật cấu hình phòng họp.
- `DELETE /api/v1/meetings/{id}`: Xóa cuộc họp chưa diễn ra.
- `POST /api/v1/meetings/{id}/start`: Bắt đầu cuộc họp.
- `POST /api/v1/meetings/{id}/end`: Kết thúc cuộc họp.
- `POST /api/v1/meetings/{id}/lock` & `POST /api/v1/meetings/{id}/unlock`: Khóa / mở khóa cuộc họp.

---

### E. PARTICIPANT & WAITING ROOM MODULE

#### 1. Database Schema `meeting_participants`:
```sql
CREATE TABLE meeting_participants (
    id UUID PRIMARY KEY,
    meeting_id UUID NOT NULL REFERENCES meetings(id),
    user_id UUID,
    display_name VARCHAR(255) NOT NULL,
    role VARCHAR(30) NOT NULL,            -- HOST, CO_HOST, PARTICIPANT
    join_status VARCHAR(30) NOT NULL,     -- WAITING, ADMITTED, REJECTED, LEFT, REMOVED
    joined_at TIMESTAMPTZ,
    left_at TIMESTAMPTZ,
    audio_enabled BOOLEAN NOT NULL DEFAULT TRUE,
    video_enabled BOOLEAN NOT NULL DEFAULT FALSE,
    screen_sharing BOOLEAN NOT NULL DEFAULT FALSE,
    removed_by UUID,
    created_at TIMESTAMPTZ NOT NULL
);
CREATE INDEX idx_participants_meeting ON meeting_participants(meeting_id);
```

#### 2. Luồng Join Cuộc họp (`POST /api/v1/meetings/{meetingCode}/join`):
```text
Client gửi displayName, password (nếu có), audio/video status
                     │
                     ▼
             Meeting Service
                     │
       ┌─────────────┴─────────────┐
       ▼                           ▼
Kiểm tra phòng:              Kiểm tra mật khẩu:
- Tồn tại?                   - Hash matches?
- Đang LIVE?                 - Đạt max participants chưa?
- Đang bị LOCKED?
       │                           │
       └─────────────┬─────────────┘
                     ▼
       waiting_room_enabled == true?
       ├── YES & không phải Host ──► Trả về JoinStatus = WAITING (chờ Host duyệt)
       └── NO hoặc là Host ──────► Trả về JoinStatus = ADMITTED + WebSocket Token + SFU Token
```

---

### F. REALTIME SIGNALING & WEBRTC (CONTROL PLANE VS MEDIA PLANE)

```mermaid
sequenceDiagram
    participant Client as Web/Mobile Client
    participant Signal as Signaling Service (WebSocket)
    participant Redis as Redis (Presence & Pub/Sub)
    participant SFU as LiveKit SFU (Media Server)

    Client->>Signal: WebSocket Connect (với Session Token)
    Signal->>Redis: Lưu presence (participant:last_seen)
    Client->>Signal: Event JOIN_ROOM
    Signal-->>Client: Thông tin SFU Room & SFU Access Token
    Client->>SFU: Thiết lập WebRTC PeerConnection
    Note over Client,SFU: Luồng Audio/Video/ScreenShare chạy TRỰC TIẾP tới SFU (Không qua Spring Boot)
    Client->>Signal: PING (Mỗi 15-30s)
    Signal-->>Client: PONG (Cập nhật TTL trong Redis)
```

---

## 3. CHECKLIST CÁC BƯỚC ĐỂ BẠN TIẾP TỤC TRIỂN KHAI

Bạn có thể tự làm hoặc kiểm tra theo các mục sau:

- [ ] **Bước 1: Chạy hạ tầng Local**
  - Khởi động Docker containers: `docker compose -f infrastructure/docker/docker-compose.yml up -d`
  - Kiểm tra xem 3 databases `zoom_auth`, `zoom_user`, `zoom_meeting` đã được tạo thành công chưa.
- [ ] **Bước 2: Xây dựng Auth Service**
  - Hoàn thiện các class Controller, Service, DTO, Repository trong `../services/auth-service`.
  - Chạy `auth-service` và dùng Postman test API `/api/v1/auth/register`, `/api/v1/auth/login`.
- [ ] **Bước 3: Xây dựng Meeting Service**
  - Viết Entity, Migration, Code Generator, Controller, Service trong `../services/meeting-service`.
  - Chạy `meeting-service` và test tạo cuộc họp, lấy danh sách, chuyển trạng thái `start`/`end`/`lock`.
- [ ] **Bước 4: Xây dựng Luồng Tham Gia (Join & Waiting Room)**
  - Viết API `/api/v1/meetings/{code}/join`.
  - Viết các API cho Host duyệt người từ phòng chờ: `/admit`, `/reject`, `/mute`, `/remove`.
- [ ] **Bước 5: Xây dựng WebSocket Signaling**
  - Tạo service WebSocket trung gian quản lý PING/PONG, broadcast sự kiện phòng họp.
- [ ] **Bước 6: Tích hợp SFU LiveKit**
  - Tạo token LiveKit từ Backend gửi cho Client để thực hiện gọi video nhiều người.
