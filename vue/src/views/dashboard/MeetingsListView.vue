<template>
  <div class="min-h-screen bg-[#0e1217] flex flex-col">
    <Navbar
      @open-create="isScheduleModalOpen = true"
      @open-join="isJoinModalOpen = true"
    />

    <main class="flex-1 max-w-7xl w-full mx-auto px-4 sm:px-6 lg:px-8 py-8 space-y-6">
      <!-- Header -->
      <div class="flex flex-col sm:flex-row sm:items-center justify-between gap-4">
        <div>
          <h1 class="text-2xl font-bold text-white tracking-tight">Danh sách cuộc họp</h1>
          <p class="text-xs text-slate-400 mt-1">Quản lý toàn bộ các cuộc họp đã tạo và lên lịch</p>
        </div>

        <button
          @click="openCreateModal"
          class="inline-flex items-center gap-2 px-4 py-2.5 rounded-xl bg-blue-600 hover:bg-blue-500 text-white font-medium text-sm transition-all shadow-lg shadow-blue-600/20 self-start sm:self-auto"
        >
          <CalendarPlus class="w-4 h-4" />
          <span>Lên lịch cuộc họp</span>
        </button>
      </div>

      <!-- Filters & Search -->
      <div class="flex flex-col md:flex-row md:items-center justify-between gap-4 p-4 rounded-2xl bg-slate-900/60 border border-slate-800">
        <!-- Status Tabs -->
        <div class="flex items-center gap-1 overflow-x-auto pb-1 md:pb-0">
          <button
            v-for="tab in statusTabs"
            :key="tab.value ?? 'ALL'"
            @click="selectTab(tab.value)"
            class="px-3.5 py-1.5 rounded-xl text-xs font-medium transition-colors shrink-0"
            :class="selectedStatus === tab.value ? 'bg-blue-600 text-white' : 'text-slate-400 hover:text-slate-200 hover:bg-slate-800'"
          >
            {{ tab.label }}
          </button>
        </div>

        <!-- Search Input -->
        <div class="relative max-w-xs w-full">
          <input
            v-model="searchQuery"
            type="text"
            placeholder="Tìm theo tên hoặc mã phòng..."
            class="w-full pl-9 pr-3.5 py-1.5 rounded-xl bg-slate-800/90 border border-slate-700 text-white text-xs placeholder-slate-500 focus:outline-none focus:border-blue-500"
          />
          <Search class="w-3.5 h-3.5 text-slate-500 absolute left-3 top-2.5" />
        </div>
      </div>

      <!-- Meetings Table / List -->
      <div class="rounded-2xl bg-slate-900/40 border border-slate-800/80 overflow-hidden shadow-xl">
        <!-- Loading State -->
        <div v-if="meetingStore.isLoading" class="p-12 text-center text-slate-400">
          <div class="w-8 h-8 border-2 border-blue-500 border-t-transparent rounded-full animate-spin mx-auto mb-3"></div>
          <p class="text-sm">Đang tải dữ liệu...</p>
        </div>

        <!-- Empty State -->
        <div v-else-if="filteredMeetings.length === 0" class="p-12 text-center text-slate-400">
          <CalendarX class="w-10 h-10 text-slate-600 mx-auto mb-3" />
          <p class="text-sm font-semibold text-slate-300">Không tìm thấy cuộc họp nào</p>
          <p class="text-xs text-slate-500 mt-1">Hãy tạo hoặc lên lịch cuộc họp mới ngay bây giờ</p>
        </div>

        <!-- Meetings Table -->
        <div v-else class="overflow-x-auto">
          <table class="w-full text-left text-xs text-slate-300">
            <thead class="bg-slate-900/90 text-slate-400 uppercase tracking-wider font-semibold border-b border-slate-800">
              <tr>
                <th class="px-6 py-3.5">Chủ đề & Trạng thái</th>
                <th class="px-6 py-3.5">Mã cuộc họp</th>
                <th class="px-6 py-3.5">Thời gian bắt đầu</th>
                <th class="px-6 py-3.5">Thời lượng</th>
                <th class="px-6 py-3.5">Bảo mật</th>
                <th class="px-6 py-3.5 text-right">Thao tác</th>
              </tr>
            </thead>
            <tbody class="divide-y divide-slate-800/60">
              <tr
                v-for="meeting in filteredMeetings"
                :key="meeting.id"
                class="hover:bg-slate-800/40 transition-colors group"
              >
                <!-- Title & Status -->
                <td class="px-6 py-4">
                  <div class="flex items-center gap-3">
                    <Badge :status="meeting.status" dot />
                    <div>
                      <p class="font-semibold text-white group-hover:text-blue-400 transition-colors text-sm">
                        {{ meeting.title }}
                      </p>
                      <p class="text-[11px] text-slate-500 mt-0.5">Tạo lúc: {{ formatDate(meeting.createdAt) }}</p>
                    </div>
                  </div>
                </td>

                <!-- Meeting Code -->
                <td class="px-6 py-4">
                  <div class="flex items-center gap-2">
                    <span class="font-mono font-bold text-blue-400 bg-blue-500/10 px-2.5 py-1 rounded-lg border border-blue-500/20">
                      {{ meeting.meetingCode }}
                    </span>
                    <button
                      @click="copyCode(meeting.meetingCode)"
                      class="text-slate-500 hover:text-slate-300 p-1 rounded hover:bg-slate-800"
                      title="Sao chép mã"
                    >
                      <Copy class="w-3.5 h-3.5" />
                    </button>
                  </div>
                </td>

                <!-- Time -->
                <td class="px-6 py-4 font-medium text-slate-200">
                  {{ formatDateTime(meeting.scheduledAt) }}
                </td>

                <!-- Duration -->
                <td class="px-6 py-4 text-slate-400">
                  {{ meeting.durationMinutes || 60 }} phút
                </td>

                <!-- Security details -->
                <td class="px-6 py-4">
                  <div class="flex items-center gap-2">
                    <span
                      v-if="meeting.hasPassword"
                      class="px-2 py-0.5 rounded bg-amber-500/10 text-amber-400 border border-amber-500/20 text-[10px]"
                      title="Có mật khẩu"
                    >
                      Mật khẩu
                    </span>
                    <span
                      v-if="meeting.waitingRoomEnabled"
                      class="px-2 py-0.5 rounded bg-purple-500/10 text-purple-400 border border-purple-500/20 text-[10px]"
                      title="Có phòng chờ"
                    >
                      Phòng chờ
                    </span>
                    <span
                      v-if="meeting.locked"
                      class="px-2 py-0.5 rounded bg-red-500/10 text-red-400 border border-red-500/20 text-[10px]"
                    >
                      Đã khóa
                    </span>
                  </div>
                </td>

                <!-- Actions -->
                <td class="px-6 py-4 text-right">
                  <div class="flex items-center justify-end gap-1.5">
                    <button
                      v-if="meeting.status === 'SCHEDULED'"
                      @click="handleStart(meeting)"
                      class="px-3 py-1.5 rounded-lg bg-emerald-600 hover:bg-emerald-500 text-white font-medium text-xs flex items-center gap-1 transition-colors"
                      title="Bắt đầu cuộc họp"
                    >
                      <Play class="w-3.5 h-3.5" />
                      <span>Bắt đầu</span>
                    </button>
                    <button
                      v-else-if="meeting.status === 'LIVE'"
                      @click="handleJoin(meeting)"
                      class="px-3 py-1.5 rounded-lg bg-blue-600 hover:bg-blue-500 text-white font-medium text-xs flex items-center gap-1 transition-colors animate-pulse"
                      title="Tham gia cuộc họp"
                    >
                      <Video class="w-3.5 h-3.5" />
                      <span>Vào phòng</span>
                    </button>

                    <button
                      @click="openInvite(meeting)"
                      class="p-1.5 rounded-lg text-slate-400 hover:text-white hover:bg-slate-800 transition-colors"
                      title="Mời người tham gia"
                    >
                      <Share2 class="w-4 h-4" />
                    </button>

                    <button
                      @click="openEditModal(meeting)"
                      class="p-1.5 rounded-lg text-slate-400 hover:text-white hover:bg-slate-800 transition-colors"
                      title="Chỉnh sửa"
                    >
                      <Edit3 class="w-4 h-4" />
                    </button>

                    <button
                      @click="handleDelete(meeting)"
                      class="p-1.5 rounded-lg text-slate-400 hover:text-red-400 hover:bg-red-500/10 transition-colors"
                      title="Xóa cuộc họp"
                    >
                      <Trash2 class="w-4 h-4" />
                    </button>
                  </div>
                </td>
              </tr>
            </tbody>
          </table>
        </div>
      </div>
    </main>

    <!-- Modals -->
    <ScheduleMeetingModal
      :is-open="isScheduleModalOpen"
      :edit-meeting="selectedMeetingForEdit"
      @close="isScheduleModalOpen = false"
      @saved="refreshMeetings"
    />

    <JoinMeetingModal
      :is-open="isJoinModalOpen"
      @close="isJoinModalOpen = false"
    />

    <InviteModal
      :is-open="isInviteModalOpen"
      :meeting="selectedMeetingForInvite"
      @close="isInviteModalOpen = false"
    />
  </div>
</template>

<script setup lang="ts">
import { ref, computed, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import Navbar from '@/components/common/Navbar.vue'
import Badge from '@/components/common/Badge.vue'
import ScheduleMeetingModal from './ScheduleMeetingModal.vue'
import JoinMeetingModal from './JoinMeetingModal.vue'
import InviteModal from './InviteModal.vue'
import { useMeetingStore } from '@/stores/meeting'
import { useAuthStore } from '@/stores/auth'
import { useToast } from '@/composables/useToast'
import type { MeetingResponse, MeetingStatus } from '@/types/meeting'
import {
  CalendarPlus,
  Search,
  CalendarX,
  Copy,
  Play,
  Video,
  Share2,
  Edit3,
  Trash2,
} from 'lucide-vue-next'

const meetingStore = useMeetingStore()
const authStore = useAuthStore()
const router = useRouter()
const toast = useToast()

const selectedStatus = ref<MeetingStatus | undefined>(undefined)
const searchQuery = ref('')

const isScheduleModalOpen = ref(false)
const isJoinModalOpen = ref(false)
const isInviteModalOpen = ref(false)
const selectedMeetingForEdit = ref<MeetingResponse | null>(null)
const selectedMeetingForInvite = ref<MeetingResponse | null>(null)

const statusTabs: Array<{ label: string; value?: MeetingStatus }> = [
  { label: 'Tất cả', value: undefined },
  { label: 'Đang diễn ra', value: 'LIVE' },
  { label: 'Đã lên lịch', value: 'SCHEDULED' },
  { label: 'Đã kết thúc', value: 'ENDED' },
]

onMounted(async () => {
  await refreshMeetings()
})

const selectTab = async (status?: MeetingStatus) => {
  selectedStatus.value = status
  await meetingStore.fetchMyMeetings(status)
}

const refreshMeetings = async () => {
  await meetingStore.fetchMyMeetings(selectedStatus.value)
}

const filteredMeetings = computed(() => {
  if (!searchQuery.value.trim()) {
    return meetingStore.meetings
  }
  const q = searchQuery.value.toLowerCase().trim()
  return meetingStore.meetings.filter(
    (m) => m.title.toLowerCase().includes(q) || m.meetingCode.toLowerCase().includes(q)
  )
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

const formatDate = (iso?: string) => {
  if (!iso) return ''
  return new Date(iso).toLocaleDateString('vi-VN')
}

const copyCode = async (code: string) => {
  try {
    await navigator.clipboard.writeText(code)
    toast.success(`Đã sao chép mã ${code}`)
  } catch {
    toast.error('Không thể sao chép')
  }
}

const openCreateModal = () => {
  selectedMeetingForEdit.value = null
  isScheduleModalOpen.value = true
}

const openEditModal = (meeting: MeetingResponse) => {
  selectedMeetingForEdit.value = meeting
  isScheduleModalOpen.value = true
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

const handleJoin = (meeting: MeetingResponse) => {
  router.push({
    path: `/join/${meeting.meetingCode}`,
    query: {
      name: authStore.user?.name || '',
    },
  })
}

const handleDelete = async (meeting: MeetingResponse) => {
  if (confirm(`Bạn có chắc muốn xóa cuộc họp "${meeting.title}"?`)) {
    try {
      await meetingStore.deleteMeeting(meeting.id)
      toast.success('Đã xóa cuộc họp')
    } catch (err) {
      toast.error(err instanceof Error ? err.message : 'Xóa thất bại')
    }
  }
}
</script>
