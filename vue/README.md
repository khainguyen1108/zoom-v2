# Zoom Clone — Vue 3 Frontend

Ứng dụng Frontend Zoom Clone xây dựng bằng **Vue 3**, **TypeScript**, **Vite**, **Pinia**, **Tailwind CSS** và **LiveKit Client SDK**, tích hợp toàn diện với hệ thống Microservices backend (Auth Service & Meeting Service).

---

## 🚀 Công Nghệ Sử Dụng

- **Vue 3** (Composition API, `<script setup>`)
- **TypeScript** (Strict mode, types matching Backend DTOs)
- **Vite 6** (Fast dev server with built-in proxy to Backend APIs)
- **Pinia** (State management cho Authentication, Meetings, Media Devices)
- **Vue Router 4** (Route navigation guards cho Auth & Meeting rooms)
- **LiveKit Client SDK (`livekit-client`)** (WebRTC SFU Audio/Video streaming, DataChannel chat, Track subscription, Active Speaker detection)
- **Tailwind CSS** (Dark theme hiện đại phong cách Zoom Workplace)
- **Lucide Icons** (`lucide-vue-next`)
- **Axios** (With credentials / cookie support, token rotation & interceptors)

---

## 📁 Cấu Trúc Thư Mục

```
vue/
├── src/
│   ├── assets/              # Static assets & icons
│   ├── components/
│   │   ├── common/          # Navbar, Modal, Badge, ToastContainer
│   │   └── meeting/         # VideoTile, ControlsBar, ParticipantsDrawer, ChatDrawer, SettingsModal
│   ├── composables/         # useLiveKit, useToast, useMediaDevices
│   ├── router/              # Vue Router configuration & Auth Guards
│   ├── services/            # Axios API client, authService, meetingService
│   ├── stores/              # Pinia Stores (auth, meeting, media)
│   ├── types/               # TypeScript interfaces (Auth, Meeting, API)
│   ├── views/
│   │   ├── auth/            # LoginView, RegisterView
│   │   ├── dashboard/       # DashboardView, MeetingsListView, Modals (Instant, Join, Schedule, Invite)
│   │   └── meeting/         # JoinView (Preview), WaitingRoomView, RoomView (In-Meeting Video)
│   ├── App.vue              # Root application component
│   ├── main.ts              # App entry point
│   └── style.css            # Tailwind & Custom CSS
├── index.html
├── package.json
├── tsconfig.json
├── tailwind.config.js
└── vite.config.ts           # Proxy to Auth Service (:8081) & Meeting Service (:8082)
```

---

## 🛠️ Hướng Dẫn Chạy

### 1. Cài đặt dependencies:
```bash
cd vue
npm install
```

### 2. Chạy môi trường phát triển (Dev Server):
```bash
npm run dev
```
Ứng dụng sẽ chạy tại: **`http://localhost:3000`**

### 3. Build Production:
```bash
npm run build
```

---

## 🔗 Tích Hợp Microservices Backend

Vite Dev Server đã được cấu hình Reverse Proxy tự động:
- `/api/v1/auth/*` ➔ Chuyển tiếp tới **Auth Service** (`http://localhost:8081`)
- `/api/v1/meetings/*` ➔ Chuyển tiếp tới **Meeting Service** (`http://localhost:8082`)
- **LiveKit Server** ➔ Kết nối WebRTC trực tiếp tới `ws://localhost:7880` qua token được cấp từ `meeting-service`.

---

## ✨ Các Tính Năng Đã Triển Khai

1. **Xác thực người dùng (Authentication):**
   - Đăng ký tài khoản mới (`/register`).
   - Đăng nhập bảo mật với JWT HttpOnly Cookies (`/login`).
   - Tự động Refresh Token khi hết hạn và Đăng xuất an toàn (`/logout`).
   - Bảo vệ route bằng Navigation Guards.

2. **Bảng điều khiển & Quản lý cuộc họp (Dashboard & Meetings):**
   - Bắt đầu cuộc họp tức thì (**New Meeting**).
   - Tham gia phòng họp bằng mã ID 9 số (**Join**).
   - Lên lịch cuộc họp với đầy đủ cấu hình (**Schedule Meeting**): mật khẩu, phòng chờ (waiting room), join before host, mute/video on entry, quyền chia sẻ màn hình.
   - Danh sách cuộc họp của tôi (Phân trang, tìm kiếm, lọc theo trạng thái `LIVE`, `SCHEDULED`, `ENDED`).
   - Sao chép liên kết mời họp và toàn bộ nội dung thư mời.
   - Khóa / Mở khóa phòng họp, Bắt đầu / Kết thúc cuộc họp.

3. **Phòng chờ & Tiền kiểm tra thiết bị (Pre-join & Waiting Room):**
   - Trang xem trước camera & mic trước khi vào phòng (`/join/:meetingCode`).
   - Chọn thiết bị Microphone, Camera, Loa.
   - Màn hình phòng chờ động (`/waiting-room/:meetingCode`) tự động vào phòng khi Host bấm Duyệt (Admit).

4. **Phòng họp Video trực tuyến (In-Meeting Video Room):**
   - Truyền video/audio thời gian thực qua LiveKit WebRTC SFU.
   - Lưới hiển thị video (Video Grid) tự động co giãn theo số lượng người tham gia.
   - Hiệu ứng phát sáng viền xanh khi có người đang nói (Active Speaker).
   - Chia sẻ màn hình (Screen Sharing).
   - Bảng điều khiển người tham gia (Duyệt/Từ chối người trong phòng chờ, Kick người vi phạm).
   - Chat tin nhắn thời gian thực trong cuộc họp.
   - Khóa phòng họp trực tiếp trong cuộc gọi.
