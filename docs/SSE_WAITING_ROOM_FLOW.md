# HƯỚNG DẪN TRIỂN KHAI SSE (SERVER-SENT EVENTS) CHO PHÒNG CHỜ (WAITING ROOM)

Tài liệu này hướng dẫn chi tiết từng bước cách chuyển đổi cơ chế **Polling (Hỏi định kỳ)** sang **SSE (Server-Sent Events)** thời gian thực cho tính năng **Phòng chờ (Waiting Room)** giữa Backend (Spring Boot) và Frontend (Vue 3).

---

## 1. Tổng Quan Kiến Trúc (Architecture Overview)

```mermaid
sequenceDiagram
    autonumber
    actor Host as Host (RoomView.vue)
    participant Server as meeting-service (Spring Boot)
    actor Guest as Khách (WaitingRoomView.vue)

    Note over Host,Server: Host mở kết nối SSE lắng nghe phòng chờ
    Host->>Server: GET /api/v1/meetings/{id}/waiting-room/stream (SSE)
    Server-->>Host: 200 OK (text/event-stream)

    Note over Guest,Server: Khách xin vào phòng (Bị rơi vào WAITING)
    Guest->>Server: POST /api/v1/meetings/{code}/join
    Server-->>Guest: Trả về joinStatus = WAITING, participantId

    Note over Guest,Server: Khách mở kết nối SSE lắng nghe trạng thái của chính mình
    Guest->>Server: GET /api/v1/meetings/{id}/participants/{pId}/stream (SSE)
    Server-->>Guest: 200 OK (text/event-stream)

    Note over Server,Host: Server tự động bắn event báo Host có người chờ
    Server-->>Host: Event: WAITING_USER_JOINED (Thông tin người chờ)
    Note over Host: UI Host nảy thông báo + hiện nút "Duyệt" ngay lập tức

    Note over Host,Server: Host bấm "Duyệt (Admit)"
    Host->>Server: POST /api/v1/meetings/{id}/participants/{pId}/admit
    Server-->>Host: 200 OK

    Note over Server,Guest: Server bắn event duyệt kèm LiveKit Token cho Khách
    Server-->>Guest: Event: PARTICIPANT_ADMITTED (kèm livekitToken)
    Note over Guest: Khách nhận Token -> Tự động chuyển vào RoomView.vue (0ms delay)
```

---

## 2. Triển Khai Phía Backend (`../services/meeting-service`)

### Bước 2.1: Tạo `WaitingRoomSseService.java`
Quản lý các `SseEmitter` của Host và Participant, xử lý timeout và ngắt kết nối an toàn.

**File:** `services/meeting-service/src/main/java/com/zoomclone/meeting/service/WaitingRoomSseService.java`

```java
package com.zoomclone.meeting.service;

import com.zoomclone.meeting.dto.response.ParticipantResponse;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;
import java.util.UUID;

public interface WaitingRoomSseService {
    // Host kết nối nhận danh sách người chờ
    SseEmitter createHostEmitter(UUID meetingId);

    // Participant kết nối nhận thông báo duyệt/từ chối của chính mình
    SseEmitter createParticipantEmitter(UUID meetingId, UUID participantId);

    // Bắn event khi có người mới vào phòng chờ
    void notifyWaitingUserJoined(UUID meetingId, ParticipantResponse participant);

    // Bắn event khi Host duyệt
    void notifyParticipantAdmitted(UUID meetingId, UUID participantId, String livekitToken);

    // Bắn event khi Host từ chối
    void notifyParticipantRejected(UUID meetingId, UUID participantId);
}
```

---

### Bước 2.2: Implement `WaitingRoomSseServiceImpl.java`

**File:** `services/meeting-service/src/main/java/com/zoomclone/meeting/service/impl/WaitingRoomSseServiceImpl.java`

```java
package com.zoomclone.meeting.service.impl;

import com.zoomclone.meeting.dto.response.ParticipantResponse;
import com.zoomclone.meeting.service.WaitingRoomSseService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import java.io.IOException;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.List;

@Slf4j
@Service
public class WaitingRoomSseServiceImpl implements WaitingRoomSseService {

    // Timeout: 30 phút (1800000ms)
    private static final Long SSE_TIMEOUT = 30 * 60 * 1000L;

    // Map lưu emitters của Host: meetingId -> List<SseEmitter>
    private final Map<UUID, List<SseEmitter>> hostEmitters = new ConcurrentHashMap<>();

    // Map lưu emitter của Participant: participantId -> SseEmitter
    private final Map<UUID, SseEmitter> participantEmitters = new ConcurrentHashMap<>();

    @Override
    public SseEmitter createHostEmitter(UUID meetingId) {
        SseEmitter emitter = new SseEmitter(SSE_TIMEOUT);
        hostEmitters.computeIfAbsent(meetingId, k -> new CopyOnWriteArrayList<>()).add(emitter);

        emitter.onCompletion(() -> removeHostEmitter(meetingId, emitter));
        emitter.onTimeout(() -> removeHostEmitter(meetingId, emitter));
        emitter.onError(e -> removeHostEmitter(meetingId, emitter));

        // Gửi tin nhắn init ban đầu để mở kết nối
        sendEvent(emitter, "INIT", "Connected to host waiting-room stream");
        return emitter;
    }

    @Override
    public SseEmitter createParticipantEmitter(UUID meetingId, UUID participantId) {
        SseEmitter emitter = new SseEmitter(SSE_TIMEOUT);
        participantEmitters.put(participantId, emitter);

        emitter.onCompletion(() -> participantEmitters.remove(participantId));
        emitter.onTimeout(() -> participantEmitters.remove(participantId));
        emitter.onError(e -> participantEmitters.remove(participantId));

        sendEvent(emitter, "INIT", "Connected to participant waiting-room stream");
        return emitter;
    }

    @Override
    public void notifyWaitingUserJoined(UUID meetingId, ParticipantResponse participant) {
        List<SseEmitter> emitters = hostEmitters.get(meetingId);
        if (emitters != null && !emitters.isEmpty()) {
            for (SseEmitter emitter : emitters) {
                sendEvent(emitter, "WAITING_USER_JOINED", participant);
            }
        }
    }

    @Override
    public void notifyParticipantAdmitted(UUID meetingId, UUID participantId, String livekitToken) {
        SseEmitter emitter = participantEmitters.get(participantId);
        if (emitter != null) {
            Map<String, Object> data = Map.of(
                "status", "ADMITTED",
                "livekitToken", livekitToken
            );
            sendEvent(emitter, "PARTICIPANT_ADMITTED", data);
            emitter.complete();
            participantEmitters.remove(participantId);
        }
    }

    @Override
    public void notifyParticipantRejected(UUID meetingId, UUID participantId) {
        SseEmitter emitter = participantEmitters.get(participantId);
        if (emitter != null) {
            Map<String, Object> data = Map.of("status", "REJECTED");
            sendEvent(emitter, "PARTICIPANT_REJECTED", data);
            emitter.complete();
            participantEmitters.remove(participantId);
        }
    }

    private void removeHostEmitter(UUID meetingId, SseEmitter emitter) {
        List<SseEmitter> list = hostEmitters.get(meetingId);
        if (list != null) {
            list.remove(emitter);
            if (list.isEmpty()) {
                hostEmitters.remove(meetingId);
            }
        }
    }

    private void sendEvent(SseEmitter emitter, String eventName, Object data) {
        try {
            emitter.send(SseEmitter.event().name(eventName).data(data));
        } catch (IOException e) {
            emitter.completeWithError(e);
        }
    }
}
```

---

### Bước 2.3: Thêm SSE Endpoints trong `MeetingParticipantController.java`

**File:** `../services/meeting-service/src/main/java/com/zoomclone/meeting/controller/MeetingParticipantController.java`

```java
    private final WaitingRoomSseService waitingRoomSseService;

    // SSE dành cho Host lắng nghe phòng chờ
    @GetMapping(value = "/{id}/waiting-room/stream", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public SseEmitter streamWaitingRoomForHost(@PathVariable("id") UUID meetingId) {
        return waitingRoomSseService.createHostEmitter(meetingId);
    }

    // SSE dành cho Người đang chờ lắng nghe kết quả duyệt
    @GetMapping(value = "/{id}/participants/{participantId}/stream", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public SseEmitter streamWaitingRoomForParticipant(
            @PathVariable("id") UUID meetingId,
            @PathVariable("participantId") UUID participantId
    ) {
        return waitingRoomSseService.createParticipantEmitter(meetingId, participantId);
    }
```

---

### Bước 2.4: Bắn Event trong `ParticipantServiceImpl.java`

1. **Khi người dùng join và rơi vào `WAITING`**:
   ```java
   if (joinStatus == ParticipantStatus.WAITING) {
       waitingRoomSseService.notifyWaitingUserJoined(meeting.getId(), ParticipantResponse.from(participant));
   }
   ```
2. **Khi Host duyệt `admitParticipant`**:
   ```java
   String token = liveKitTokenService.generateToken(meeting.getMeetingCode(), participant.getId(), participant.getDisplayName(), false);
   waitingRoomSseService.notifyParticipantAdmitted(meetingId, participantId, token);
   ```
3. **Khi Host từ chối `rejectParticipant`**:
   ```java
   waitingRoomSseService.notifyParticipantRejected(meetingId, participantId);
   ```

---

## 3. Triển Khai Phía Frontend (`vue`)

### Bước 3.1: Phía Khách ở Phòng Chờ ([`WaitingRoomView.vue`](file:///D:/zoom-/vue/src/views/meeting/WaitingRoomView.vue))

Thay thế `setInterval` polling bằng `EventSource`:

```typescript
let eventSource: EventSource | null = null

onMounted(async () => {
  // Lấy join credentials từ sessionStorage
  const stored = sessionStorage.getItem(`meeting_${meetingCode.value}`)
  if (!stored) {
    router.push(`/join/${meetingCode.value}`)
    return
  }
  const joinData = JSON.parse(stored)

  // Mở kết nối SSE
  const sseUrl = `/api/v1/meetings/${joinData.meetingId}/participants/${joinData.participantId}/stream`
  eventSource = new EventSource(sseUrl)

  // Lắng nghe khi được Host duyệt
  eventSource.addEventListener('PARTICIPANT_ADMITTED', (e) => {
    const data = JSON.parse(e.data)
    // Cập nhật token LiveKit
    joinData.livekitToken = data.livekitToken
    joinData.joinStatus = 'ADMITTED'
    sessionStorage.setItem(`meeting_${meetingCode.value}`, JSON.stringify(joinData))

    toast.success('Host đã duyệt bạn vào phòng!')
    eventSource?.close()
    router.push(`/room/${meetingCode.value}`)
  })

  // Lắng nghe khi bị Host từ chối
  eventSource.addEventListener('PARTICIPANT_REJECTED', () => {
    toast.error('Host đã từ chối yêu cầu tham gia của bạn.')
    eventSource?.close()
    router.push('/dashboard')
  })
})

onUnmounted(() => {
  eventSource?.close()
})
```

---

### Bước 3.2: Phía Host trong Phòng Họp ([`RoomView.vue`](file:///D:/zoom-/vue/src/views/meeting/RoomView.vue))

Host lắng nghe người mới vào phòng chờ qua SSE:

```typescript
let hostWaitingSse: EventSource | null = null

onMounted(async () => {
  if (isHost.value && currentMeeting.value) {
    // 1. Fetch danh sách ban đầu
    await meetingStore.fetchWaitingParticipants(currentMeeting.value.id)

    // 2. Mở SSE lắng nghe thời gian thực
    hostWaitingSse = new EventSource(`/api/v1/meetings/${currentMeeting.value.id}/waiting-room/stream`)

    hostWaitingSse.addEventListener('WAITING_USER_JOINED', (e) => {
      const newParticipant = JSON.parse(e.data)
      meetingStore.waitingParticipants.push(newParticipant)
      toast.info(`🔔 ${newParticipant.displayName} vừa vào phòng chờ`)
    })
  }
})

onUnmounted(() => {
  hostWaitingSse?.close()
})
```

---

## 4. Các Lưu Ý Kỹ Thuật (Production Best Practices)

1. **CORS & Proxy**:
   - Nếu qua Nginx hoặc Spring Cloud Gateway, cần tắt response buffering: `proxy_buffering off;` và `proxy_cache off;` để stream dữ liệu không bị chặn lại.
2. **Heartbeat / Ping**:
   - Để tránh router / firewall tự động ngắt kết nối sau 60s không có dữ liệu, có thể thiết lập Scheduled gửi tin nhắn `PING` định kỳ 20s qua `SseEmitter`.
3. **Multi-Instance / Microservices Cluster**:
   - Nếu triển khai nhiều instance `meeting-service`, sử dụng **Redis Pub/Sub** để broadcast event giữa các instance.
