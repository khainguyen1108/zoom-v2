# KẾ HOẠCH HÀNH ĐỘNG & LỘ TRÌNH TRIỂN KHAI DỰ ÁN ZOOM CLONE
> **Dựa trên tài liệu thiết kế hệ thống:** `docs/zoom_clone_system_design_vi (1).md`  
> **Ngày lập:** 19/08/2026

---

## 1. ĐÁNH GIÁ HIỆN TRẠNG CODEBASE HIỆN TẠI

So sánh giữa **Tài liệu thiết kế kiến trúc (System Design)** và **Mã nguồn thực tế trong thư mục**:

| Hạng mục / Module | Thiết kế theo Tài liệu | Hiện trạng thực tế Codebase | Mức độ hoàn thiện |
| :--- | :--- | :--- | :--- |
| **Infrastructure** | PostgreSQL (multi-db/schemas), Redis 7 (Presence/Cache), Kafka (Event stream), Coturn (STUN/TURN), LiveKit SFU, MinIO | `../infrastructure/docker/docker-compose.yml` mới chỉ có PostgreSQL cơ bản | **10%** |
| **Libs / common-web** | Response wrapper chuẩn (`ApiResponse`, `ApiErrorResponse`, `PageResponse`), Global Exception Handler, RequestId Filter | Đã có `ApiResponse`, `ErrorCode`, `BusinessException`, `GlobalExceptionHandler`, `RequestIdFilter` | **80%** |
| **Libs / common-security** | JWT validation, Token Parsing, Security Filter Chain, Context User Provider | Mới chỉ có `../pom.xml` trống | **0%** |
| **Libs / common-events** | Event models (`MeetingCreatedEvent`, `ParticipantJoinedEvent`, `OutboxEvent`, ...) | Mới chỉ có `../pom.xml` trống | **0%** |
| **Libs / common-observability**| Actuator config, Micrometer, Tracing filter, OpenTelemetry | Mới chỉ có `../pom.xml` trống | **0%** |
| **Auth Service** | Register, Login, Refresh Token, BCrypt/Argon2id, Device Sessions, Flyway | Có `AuthUserEntity`, `AuthUserRepository`, `V1_create_auth_users.sql`. Chưa có Service, Controller, Security, JWT, Refresh Token | **20%** |
| **User Service** | User profile, Avatar, Settings, Preferences | Mới chỉ có file khởi chạy `UserServiceApplication` | **5%** |
| **Meeting Service** | Meeting CRUD, Code Generator (`xxx-xxx-xxx`), State Machine, Schedule, Lock/Unlock, Start/End | Mới chỉ có file khởi chạy `MeetingServiceApplication` | **5%** |
| **Participant Module** | Join request, Waiting room, Role management, Presence | Chưa triển khai | **0%** |
| **Signaling Service** | WebSocket, PING/PONG heartbeat, SDP Offer/Answer, ICE candidates | Chưa triển khai | **0%** |
| **SFU & WebRTC** | LiveKit integration, Room mapping, Token issuance | Chưa triển khai | **0%** |

### ⚠️ Các điểm bất cập cần khắc phục ngay:
1. **Lệch cấu hình Database giữa Docker và Auth Service:**
   - Trong `docker-compose.yml`, PostgreSQL chỉ tạo database mặc định là `zoom`.
   - Trong `auth-service/src/main/resources/application.yml`, URL kết nối lại là `jdbc:postgresql://localhost:5432/zoom_auth`.
   - *Hệ quả:* Khi chạy `auth-service`, Flyway và Hibernate sẽ lỗi ngay do database `zoom_auth` chưa tồn tại.
2. **Thiếu Redis và Kafka trong môi trường Local Dev:**
   - Hệ thống Zoom Clone phụ thuộc trực tiếp vào Redis (Presence, Session, Waiting room) và Kafka (Async business events). Cần bổ sung ngay vào `docker-compose.yml`.
3. **Thư viện dùng chung (`../libs`) chưa hoàn thiện:**
   - `common-security` chưa có JWT parser và Auth context để các service downstream (`meeting-service`, `user-service`) xác thực request.

---

## 2. LỘ TRÌNH 10 GIAI ĐOẠN (BÁM SÁT MỤC 77 CỦA TÀI LIỆU THIẾT KẾ)

```mermaid
graph TD
    P1["Phase 1: Nền tảng Backend (Auth & Meeting REST)"] --> P2["Phase 2: Participant & Waiting Room"]
    P2 --> P3["Phase 3: Realtime Signaling (WebSocket & Redis Presence)"]
    P3 --> P4["Phase 4: WebRTC 1-1 (STUN/TURN với Coturn)"]
    P4 --> P5["Phase 5: SFU Multi-party (Tích hợp LiveKit)"]
    P5 --> P6["Phase 6: In-Meeting Controls (Mute, Kick, Hand, Chat)"]
    P6 --> P7["Phase 7: Distributed Signaling & Kafka Event Bus"]
    P7 --> P8["Phase 8: Recording & Object Storage (MinIO/S3)"]
    P8 --> P9["Phase 9: Production Hardening (Rate Limit, Outbox, Monitoring)"]
    P9 --> P10["Phase 10: Kubernetes Deployment & CI/CD"]
```

---

## 3. CHI TIẾT CÁC BƯỚC CẦN THỰC HIỆN TIẾP THEO (ACTION PLAN)

---

### BƯỚC 1: Hoàn thiện Hạ tầng Local Development & Common Libraries (CẦN LÀM NGAY)

#### 1.1 Nâng cấp `../infrastructure/docker/docker-compose.yml`
- Bổ sung script khởi tạo đa database cho PostgreSQL (`zoom_auth`, `zoom_user`, `zoom_meeting`).
- Thêm **Redis 7** (port 6379) phục vụ presence & cache.
- Thêm **Kafka (Kraft mode)** (port 9092) phục vụ event streaming.
- Thêm **MinIO** (port 9000/9001) phục vụ lưu trữ avatar & recording sau này.

#### 1.2 Xây dựng `../libs/common-security`
- Thêm dependencies: `spring-boot-starter-security`, `jjwt-api`, `jjwt-impl`, `jjwt-jackson`.
- Cung cấp:
  - `JwtTokenProvider`: Tạo và giải mã JWT (Claims: `userId`, `email`, `role`).
  - `JwtAuthenticationFilter`: Filter bắt `Authorization: Bearer <token>`, trích xuất thông tin user đưa vào `SecurityContext`.
  - `SecurityConfig`: Cấu hình stateless security, permit các endpoint public `/api/v1/auth/**`, `/api/v1/meetings/*/join` và authenticate các endpoint còn lại.
  - `UserPrincipal`: Class đại diện cho user đang đăng nhập.

#### 1.3 Xây dựng `../libs/common-events`
- Định nghĩa các Base Event DTOs:
  - `MeetingCreatedEvent`, `MeetingStartedEvent`, `MeetingEndedEvent`
  - `ParticipantJoinedEvent`, `ParticipantLeftEvent`
  - `OutboxEvent` entity & model.

---

### BƯỚC 2: Hoàn thiện Auth Service (Phase 1.1)

Xây dựng trọn vẹn nghiệp vụ xác thực người dùng trong `../services/auth-service`:

1. **Database & Migration:**
   - Hoàn thiện Flyway script tạo bảng: `auth_users` và `refresh_tokens` (theo mục 31, 32 của tài liệu).
2. **DTOs:**
   - Request: `RegisterRequest` (email, password, fullName), `LoginRequest`, `RefreshTokenRequest`.
   - Response: `AuthResponse` (accessToken, refreshToken, expiresIn, user profile summary).
3. **Business Logic (`AuthService`):**
   - Hashing mật khẩu bằng `BCryptPasswordEncoder` hoặc `Argon2id`.
   - Đăng ký tài khoản: Validate trùng email -> Mã hóa mật khẩu -> Lưu User -> Trả về token.
   - Đăng nhập: Kiểm tra credentials -> Sinh Access Token (15 phút) & Refresh Token (7 ngày) -> Lưu Refresh Token hash vào DB.
   - Refresh token flow: Validate refresh token trong DB -> Cấp mới cặp token (Token Rotation chống đánh cắp).
   - Đăng xuất: Revoke refresh token.
4. **API Controller:**
   - `POST /api/v1/auth/register`
   - `POST /api/v1/auth/login`
   - `POST /api/v1/auth/refresh`
   - `POST /api/v1/auth/logout`

---

### BƯỚC 3: Xây dựng Meeting Service cơ bản (Phase 1.2)

Xây dựng nghiệp vụ tạo, quản lý vòng đời cuộc họp trong `../services/meeting-service`:

1. **Dependencies & Cấu hình:**
   - Kế thừa `common-web`, `common-security`, `spring-boot-starter-data-jpa`, `postgresql`, `flyway-core`.
2. **Database & Migration (Mục 33 trong tài liệu):**
   - Tạo bảng `meetings`:
     - `id` (UUID), `meeting_code` (VARCHAR 20 UNIQUE - dạng `927-441-882`), `host_user_id` (UUID).
     - `title`, `password_hash` (nullable), `status` (`SCHEDULED`, `LIVE`, `LOCKED`, `ENDED`, `CANCELLED`).
     - `scheduled_at`, `started_at`, `ended_at`, `duration_minutes`.
     - `waiting_room_enabled`, `join_before_host`, `mute_on_entry`, `video_on_entry`, `allow_screen_share`, `allow_recording`, `locked`, `max_participants`, `version` (Optimistic Locking).
3. **Meeting Code Generator:**
   - Viết hàm sinh `meeting_code` ngẫu nhiên định dạng `XXX-XXX-XXX` (9 chữ số phân tách bởi dấu gạch ngang, đảm bảo duy nhất, chống đoán tuần tự).
4. **State Machine & Service Logic:**
   - `createMeeting`: Tạo meeting tức thời hoặc lên lịch.
   - `getMeetingById` / `getMeetingByCode`: Lấy chi tiết cuộc họp.
   - `listMyMeetings`: Phân trang danh sách cuộc họp của Host.
   - `startMeeting`: Chuyển trạng thái `SCHEDULED -> LIVE` (chỉ Host/Co-host được gọi).
   - `endMeeting`: Chuyển trạng thái `LIVE/LOCKED -> ENDED` (kick toàn bộ participant, đóng phòng).
   - `lockMeeting` / `unlockMeeting`: Khóa không cho người mới vào.
5. **API Controller (Mục 18 trong tài liệu):**
   - `POST /api/v1/meetings`
   - `GET /api/v1/meetings/{id}`
   - `GET /api/v1/meetings?page=0&size=20`
   - `PATCH /api/v1/meetings/{id}`
   - `DELETE /api/v1/meetings/{id}`
   - `POST /api/v1/meetings/{id}/start`
   - `POST /api/v1/meetings/{id}/end`
   - `POST /api/v1/meetings/{id}/lock`
   - `POST /api/v1/meetings/{id}/unlock`

---

### BƯỚC 4: Quản lý Tham gia & Phòng chờ (Phase 2 - Participant & Waiting Room)

1. **Database Schema (Mục 34, 35 trong tài liệu):**
   - Bảng `meeting_participants`: `id`, `meeting_id`, `user_id`, `display_name`, `role` (`HOST`, `CO_HOST`, `PARTICIPANT`), `join_status` (`WAITING`, `ADMITTED`, `REJECTED`, `LEFT`, `REMOVED`), `audio_enabled`, `video_enabled`, `screen_sharing`.
   - Bảng `participant_sessions`: Quản lý các phiên kết nối / reconnect.
2. **Logic Join Meeting:**
   - Kiểm tra `status == LIVE` (hoặc `join_before_host == true`).
   - Kiểm tra `locked == false`.
   - Kiểm tra số lượng người tham gia chưa vượt quá `max_participants`.
   - Kiểm tra mật khẩu cuộc họp (nếu có yêu cầu).
   - Nếu `waiting_room_enabled == true` và không phải Host -> Trạng thái `WAITING`.
   - Nếu không có phòng chờ -> Trạng thái `ADMITTED`, cấp WebSocket token & thông tin SFU.
3. **Host Controls APIs (Mục 20 trong tài liệu):**
   - Admit / Reject người trong phòng chờ.
   - Mute / Request unmute / Remove participant / Promote co-host.

---

### BƯỚC 5: Xây dựng Realtime Signaling với WebSocket & Redis (Phase 3 & 4)

1. **Tạo Service `services/signaling-service`:**
   - Cấu hình Spring WebSocket (`@EnableWebSocketMessageBroker` hoặc raw WebSocketHandler + Netty cho hiệu năng cao).
   - Endpoint: `ws://localhost:8083/ws`.
2. **Xác thực kết nối WebSocket:**
   - Dùng Session Token tạm thời (TTL 5 phút lưu trong Redis), không dùng directly JWT dài hạn.
3. **Xử lý sự kiện Realtime (Mục 24, 25 trong tài liệu):**
   - `AUTH`, `JOIN_ROOM`, `LEAVE_ROOM`.
   - Trao đổi WebRTC: `WEBRTC_OFFER`, `WEBRTC_ANSWER`, `ICE_CANDIDATE`.
   - In-meeting states: `MUTE_SELF`, `UNMUTE_SELF`, `VIDEO_ON`, `VIDEO_OFF`, `RAISE_HAND`, `CHAT_MESSAGE`.
   - Heartbeat `PING` / `PONG` để cập nhật `participant:last_seen:{participantId}` trong Redis.
4. **Cấu hình Coturn (STUN / TURN):**
   - Bật container Coturn hỗ trợ NAT traversal khi test gọi video.

---

### BƯỚC 6: Tích hợp SFU LiveKit (Phase 5 - Hội nghị đa bên)

1. **Khởi chạy LiveKit Server trong Docker:**
   - Cung cấp `API_KEY` và `API_SECRET`.
2. **Tích hợp LiveKit Java SDK trong backend:**
   - Khi Meeting bắt đầu, backend tạo phòng trên LiveKit: `RoomServiceClient`.
   - Khi Participant được `ADMITTED`, backend sinh token LiveKit (chứa room name, participant identity, permissions: canPublish, canSubscribe).
   - Client WebRTC kết nối trực tiếp đến LiveKit SFU để truyền nhận Audio/Video/ScreenShare (không đi qua Spring Boot).

---

### BƯỚC 7: Nâng cấp Hệ Thống (Phases 6 -> 10)

- **Phase 6:** In-Meeting Chat (PostgreSQL persistence + WebSocket broadcast) & Controls.
- **Phase 7:** Distributed Signaling với Redis Pub/Sub và Kafka Events (`Transactional Outbox Pattern`).
- **Phase 8:** Recording Service tích hợp LiveKit Egress xuất file MP4 lên MinIO / AWS S3.
- **Phase 9:** Rate Limiting (Redis Token Bucket), Idempotency Key Filter (`Idempotency-Key` header), Prometheus & Grafana metrics, OpenTelemetry tracing.
- **Phase 10:** Container hóa toàn bộ service với Dockerfile & Kubernetes Helm chart.

---

## 4. BẢNG CHECKLIST NHIỆM VỤ CỤ THỂ BẮT ĐẦU NGAY (PHASE 1)

Bạn có thể thực hiện tuần tự theo thứ tự sau:

- [ ] **Task 1: Cấu hình Hạ tầng Docker**
  - Cập nhật `../infrastructure/docker/docker-compose.yml` gồm: PostgreSQL, Redis 7, Kafka.
  - Tạo script `init-databases.sql` để tự động tạo `zoom_auth`, `zoom_user`, `zoom_meeting`.
- [ ] **Task 2: Hoàn thiện `../libs/common-security`**
  - Thêm dependencies JWT & Spring Security vào `../pom.xml`.
  - Tạo `JwtTokenProvider`, `JwtAuthenticationFilter`, `SecurityConfig`.
- [ ] **Task 3: Hoàn thiện `../services/auth-service`**
  - Cập nhật Flyway migration cho `auth_users` và `refresh_tokens`.
  - Tạo `AuthDTOs` (RegisterRequest, LoginRequest, AuthResponse, RefreshRequest).
  - Viết `AuthService` (Register, Login với BCrypt, Refresh Token rotation, Logout).
  - Viết `AuthController` test toàn bộ luồng qua Postman/cURL.
- [ ] **Task 4: Xây dựng `../services/meeting-service` (Phần 1 - REST & Lifecycle)**
  - Cấu hình `../pom.xml` của `meeting-service` (JPA, Postgres, Flyway, common-web, common-security).
  - Viết Flyway migration `V1_create_meetings_table.sql`.
  - Viết `MeetingEntity`, `MeetingCodeGenerator` (xxx-xxx-xxx).
  - Viết `MeetingService` & `MeetingController` (Create, Get, List, Start, End, Lock, Unlock).
- [ ] **Task 5: Xây dựng Participant & Join Flow**
  - Viết Flyway migration `V2_create_participants_table.sql`.
  - Viết logic `POST /api/v1/meetings/{code}/join` kiểm tra password, lock, capacity, waiting room.
