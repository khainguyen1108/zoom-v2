<template>
  <div class="min-h-screen bg-[#0e1217] flex flex-col">
    <Navbar
      @open-create="isInstantModalOpen = true"
      @open-join="isJoinModalOpen = true"
    />

    <main class="flex-1 max-w-7xl w-full mx-auto px-4 sm:px-6 lg:px-8 py-8 space-y-8">
      <!-- Welcome Banner & Clock -->
      <div class="relative overflow-hidden rounded-3xl bg-gradient-to-r from-blue-900/40 via-slate-900/60 to-slate-900/40 border border-blue-500/20 p-6 sm:p-8 backdrop-blur-xl">
        <div class="relative z-10 flex flex-col sm:flex-row sm:items-center justify-between gap-6">
          <div>
            <span class="text-xs font-semibold uppercase tracking-wider text-blue-400 bg-blue-500/10 px-3 py-1 rounded-full border border-blue-500/20">
              Không gian làm việc
            </span>
            <h1 class="text-2xl sm:text-3xl font-bold text-white mt-3 tracking-tight">
              Xin chào, {{ authStore.user?.name }}! 👋
            </h1>
            <p class="text-slate-400 text-sm mt-1 max-w-md">
              Sẵn sàng kết nối và làm việc cùng đồng nghiệp với âm thanh và hình ảnh HD.
            </p>
          </div>

          <!-- Time Widget -->
          <div class="flex items-center gap-4 bg-slate-950/50 border border-slate-800/80 px-6 py-4 rounded-2xl shrink-0 backdrop-blur-md">
            <Clock class="w-8 h-8 text-blue-400 shrink-0" />
            <div>
              <p class="text-2xl font-bold text-white tracking-wider font-mono">{{ currentTime }}</p>
              <p class="text-xs text-slate-400 font-medium">{{ currentDate }}</p>
            </div>
          </div>
        </div>
      </div>

      <!-- Quick Action Cards Grid (Zoom Desktop Look) -->
      <div class="grid grid-cols-2 lg:grid-cols-4 gap-4 sm:gap-6">
        <!-- 1. Instant New Meeting (Orange) -->
        <button
          @click="isInstantModalOpen = true"
          class="group p-6 rounded-3xl bg-gradient-to-br from-orange-500/20 to-orange-600/5 border border-orange-500/30 hover:border-orange-500/60 transition-all hover:scale-[1.02] active:scale-[0.98] text-left flex flex-col justify-between h-40 shadow-xl shadow-orange-950/20"
        >
          <div class="w-12 h-12 rounded-2xl bg-orange-500 flex items-center justify-center text-white shadow-lg shadow-orange-500/30 group-hover:bg-orange-400 transition-colors">
            <Video class="w-6 h-6" />
          </div>
          <div>
            <h3 class="font-bold text-base text-white">Cuộc họp mới</h3>
            <p class="text-xs text-slate-400 mt-0.5">Bắt đầu tức thì</p>
          </div>
        </button>

        <!-- 2. Join Meeting (Blue) -->
        <button
          @click="isJoinModalOpen = true"
          class="group p-6 rounded-3xl bg-gradient-to-br from-blue-500/20 to-blue-600/5 border border-blue-500/30 hover:border-blue-500/60 transition-all hover:scale-[1.02] active:scale-[0.98] text-left flex flex-col justify-between h-40 shadow-xl shadow-blue-950/20"
        >
          <div class="w-12 h-12 rounded-2xl bg-blue-600 flex items-center justify-center text-white shadow-lg shadow-blue-600/30 group-hover:bg-blue-500 transition-colors">
            <PlusCircle class="w-6 h-6" />
          </div>
          <div>
            <h3 class="font-bold text-base text-white">Tham gia</h3>
            <p class="text-xs text-slate-400 mt-0.5">Nhập mã ID cuộc họp</p>
          </div>
        </button>

        <!-- 3. Schedule Meeting (Indigo) -->
        <button
          @click="isScheduleModalOpen = true"
          class="group p-6 rounded-3xl bg-gradient-to-br from-indigo-500/20 to-indigo-600/5 border border-indigo-500/30 hover:border-indigo-500/60 transition-all hover:scale-[1.02] active:scale-[0.98] text-left flex flex-col justify-between h-40 shadow-xl shadow-indigo-950/20"
        >
          <div class="w-12 h-12 rounded-2xl bg-indigo-600 flex items-center justify-center text-white shadow-lg shadow-indigo-600/30 group-hover:bg-indigo-500 transition-colors">
            <Calendar class="w-6 h-6" />
          </div>
          <div>
            <h3 class="font-bold text-base text-white">Lên lịch họp</h3>
            <p class="text-xs text-slate-400 mt-0.5">Đặt lịch hẹn trước</p>
          </div>
        </button>

        <!-- 4. My Meetings List (Teal) -->
        <router-link
          to="/meetings"
          class="group p-6 rounded-3xl bg-gradient-to-br from-teal-500/20 to-teal-600/5 border border-teal-500/30 hover:border-teal-500/60 transition-all hover:scale-[1.02] active:scale-[0.98] text-left flex flex-col justify-between h-40 shadow-xl shadow-teal-950/20"
        >
          <div class="w-12 h-12 rounded-2xl bg-teal-600 flex items-center justify-center text-white shadow-lg shadow-teal-600/30 group-hover:bg-teal-500 transition-colors">
            <ListVideo class="w-6 h-6" />
          </div>
          <div>
            <h3 class="font-bold text-base text-white">Danh sách họp</h3>
            <p class="text-xs text-slate-400 mt-0.5">Xem tất cả {{ meetingStore.totalElements }} cuộc họp</p>
          </div>
        </router-link>
      </div>

      <!-- Upcoming Meetings Section -->
      <div class="space-y-4">
        <div class="flex items-center justify-between">
          <div class="flex items-center gap-2.5">
            <CalendarDays class="w-5 h-5 text-blue-400" />
            <h2 class="text-lg font-bold text-white">Cuộc họp sắp tới</h2>
          </div>
          <router-link to="/meetings" class="text-xs font-semibold text-blue-400 hover:text-blue-300 transition-colors flex items-center gap-1">
            <span>Xem tất cả</span>
            <ChevronRight class="w-4 h-4" />
          </router-link>
        </div>

        <!-- Loading State -->
        <div v-if="meetingStore.isLoading && meetingStore.meetings.length === 0" class="p-12 text-center text-slate-400">
          <div class="w-8 h-8 border-2 border-blue-500 border-t-transparent rounded-full animate-spin mx-auto mb-3"></div>
          <p class="text-sm">Đang tải cuộc họp...</p>
        </div>

        <!-- Empty State -->
        <div
          v-else-if="upcomingMeetings.length === 0"
          class="p-12 text-center rounded-3xl bg-slate-900/40 border border-slate-800/80 flex flex-col items-center"
        >
          <div class="w-12 h-12 rounded-2xl bg-slate-800 flex items-center justify-center text-slate-500 mb-3">
            <Calendar class="w-6 h-6" />
          </div>
          <h3 class="text-base font-semibold text-slate-300">Không có cuộc họp nào sắp tới</h3>
          <p class="text-xs text-slate-500 mt-1 max-w-sm">
            Bạn có thể bắt đầu cuộc họp mới ngay hoặc lên lịch họp cùng đồng nghiệp.
          </p>
          <div class="flex items-center gap-3 mt-5">
            <button
              @click="isInstantModalOpen = true"
              class="px-4 py-2 rounded-xl bg-blue-600 hover:bg-blue-500 text-white text-xs font-medium transition-colors"
            >
              Họp tức thì
            </button>
            <button
              @click="isScheduleModalOpen = true"
              class="px-4 py-2 rounded-xl bg-slate-800 hover:bg-slate-700 text-slate-300 text-xs font-medium transition-colors"
            >
              Lên lịch họp
            </button>
          </div>
        </div>

        <!-- Meeting Cards Grid -->
        <div v-else class="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-3 gap-4">
          <div
            v-for="meeting in upcomingMeetings"
            :key="meeting.id"
            class="p-5 rounded-2xl bg-slate-900/60 border border-slate-800/80 hover:border-slate-700 transition-all flex flex-col justify-between gap-4 group"
          >
            <div>
              <div class="flex items-start justify-between gap-2">
                <Badge :status="meeting.status" dot />
                <span class="text-xs font-mono text-slate-400 bg-slate-800 px-2 py-0.5 rounded-md">
                  {{ meeting.meetingCode }}
                </span>
              </div>

              <h4 class="text-base font-bold text-white mt-3 group-hover:text-blue-400 transition-colors line-clamp-1">
                {{ meeting.title }}
              </h4>

              <div class="mt-3 space-y-1 text-xs text-slate-400">
                <div class="flex items-center gap-2">
                  <Clock class="w-3.5 h-3.5 text-slate-500" />
                  <span>{{ formatDateTime(meeting.scheduledAt) }}</span>
                </div>
                <div class="flex items-center gap-2">
                  <Hourglass class="w-3.5 h-3.5 text-slate-500" />
                  <span>Thời lượng: {{ meeting.durationMinutes || 60 }} phút</span>
                </div>
                <div v-if="meeting.hasPassword" class="flex items-center gap-2 text-amber-400/90">
                  <Lock class="w-3.5 h-3.5" />
                  <span>Có mật khẩu phòng</span>
                </div>
              </div>
            </div>

            <!-- Action buttons -->
            <div class="pt-3 border-t border-slate-800 flex items-center justify-between gap-2">
              <button
                @click="openInvite(meeting)"
                class="p-2 rounded-xl text-slate-400 hover:text-slate-200 hover:bg-slate-800 transition-colors"
                title="Sao chép lời mời"
              >
                <Share2 class="w-4 h-4" />
              </button>

              <div class="flex items-center gap-2">
                <button
                  v-if="meeting.status === 'SCHEDULED'"
                  @click="handleStart(meeting)"
                  class="px-3.5 py-1.5 rounded-xl bg-emerald-600 hover:bg-emerald-500 text-white text-xs font-semibold transition-colors flex items-center gap-1.5"
                >
                  <Play class="w-3.5 h-3.5" />
                  <span>Bắt đầu</span>
                </button>
                <button
                  v-else-if="meeting.status === 'LIVE'"
                  @click="handleJoinRoom(meeting)"
                  class="px-3.5 py-1.5 rounded-xl bg-blue-600 hover:bg-blue-500 text-white text-xs font-semibold transition-colors flex items-center gap-1.5 animate-pulse"
                >
                  <Video class="w-3.5 h-3.5" />
                  <span>Vào phòng</span>
                </button>
                <button
                  v-else
                  @click="handleJoinRoom(meeting)"
                  class="px-3.5 py-1.5 rounded-xl bg-slate-800 hover:bg-slate-700 text-slate-300 text-xs font-medium transition-colors"
                >
                  Chi tiết
                </button>
              </div>
            </div>
          </div>
        </div>
      </div>
    </main>

    <!-- Modals -->
    <ScheduleMeetingModal
      :is-open="isScheduleModalOpen"
      @close="isScheduleModalOpen = false"
      @saved="refreshMeetings"
    />

    <JoinMeetingModal
      :is-open="isJoinModalOpen"
      @close="isJoinModalOpen = false"
    />

    <InstantMeetingModal
      :is-open="isInstantModalOpen"
      @close="isInstantModalOpen = false"
    />

    <InviteModal
      :is-open="isInviteModalOpen"
      :meeting="selectedMeetingForInvite"
      @close="isInviteModalOpen = false"
    />
  </div>
</template>

<script setup lang="ts">
import { ref, computed, onMounted, onUnmounted } from 'vue'
import { useRouter } from 'vue-router'
import Navbar from '@/components/common/Navbar.vue'
import Badge from '@/components/common/Badge.vue'
import ScheduleMeetingModal from './ScheduleMeetingModal.vue'
import JoinMeetingModal from './JoinMeetingModal.vue'
import InstantMeetingModal from './InstantMeetingModal.vue'
import InviteModal from './InviteModal.vue'
import { useAuthStore } from '@/stores/auth'
import { useMeetingStore } from '@/stores/meeting'
import { useToast } from '@/composables/useToast'
import type { MeetingResponse } from '@/types/meeting'
import {
  Video,
  PlusCircle,
  Calendar,
  ListVideo,
  Clock,
  CalendarDays,
  ChevronRight,
  Lock,
  Hourglass,
  Share2,
  Play,
} from 'lucide-vue-next'

const authStore = useAuthStore()
const meetingStore = useMeetingStore()
const router = useRouter()
const toast = useToast()

const isScheduleModalOpen = ref(false)
const isJoinModalOpen = ref(false)
const isInstantModalOpen = ref(false)
const isInviteModalOpen = ref(false)
const selectedMeetingForInvite = ref<MeetingResponse | null>(null)

// Clock widget
const currentTime = ref('')
const currentDate = ref('')
let timerInterval: number | null = null

const updateClock = () => {
  const now = new Date()
  currentTime.value = now.toLocaleTimeString('vi-VN', { hour: '2-digit', minute: '2-digit' })
  currentDate.value = now.toLocaleDateString('vi-VN', { weekday: 'long', day: '2-digit', month: '2-digit', year: 'numeric' })
}

onMounted(async () => {
  updateClock()
  timerInterval = window.setInterval(updateClock, 1000)
  await refreshMeetings()
})

onUnmounted(() => {
  if (timerInterval) clearInterval(timerInterval)
})

const refreshMeetings = async () => {
  await meetingStore.fetchMyMeetings()
}

const upcomingMeetings = computed(() => {
  return meetingStore.meetings.filter((m) => m.status === 'LIVE' || m.status === 'SCHEDULED').slice(0, 6)
})

const formatDateTime = (iso?: string) => {
  if (!iso) return 'Chưa ấn định'
  const date = new Date(iso)
  return date.toLocaleString('vi-VN', {
    hour: '2-digit',
    minute: '2-digit',
    day: '2-digit',
    month: '2-digit',
    year: 'numeric',
  })
}

const openInvite = (meeting: MeetingResponse) => {
  selectedMeetingForInvite.value = meeting
  isInviteModalOpen.value = true
}

const handleStart = async (meeting: MeetingResponse) => {
  try {
    await meetingStore.startMeeting(meeting.id)
    toast.success('Cuộc họp đã bắt đầu')
    router.push({
      path: `/join/${meeting.meetingCode}`,
      query: {
        name: authStore.user?.name || 'Host',
      },
    })
  } catch (err) {
    toast.error(err instanceof Error ? err.message : 'Không thể bắt đầu cuộc họp')
  }
}

const handleJoinRoom = (meeting: MeetingResponse) => {
  router.push({
    path: `/join/${meeting.meetingCode}`,
    query: {
      name: authStore.user?.name || '',
    },
  })
}
</script>
