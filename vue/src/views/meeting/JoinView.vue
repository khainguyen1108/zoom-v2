<template>
  <div class="min-h-screen bg-gradient-to-br from-[#0c1015] via-[#12161f] to-[#0c1015] flex flex-col items-center justify-center p-4 sm:p-6">
    <div class="w-full max-w-2xl space-y-6">
      <!-- Brand & Title -->
      <div class="text-center">
        <router-link to="/dashboard" class="inline-flex items-center gap-2 mb-3">
          <div class="w-10 h-10 rounded-xl bg-blue-600 flex items-center justify-center shadow-lg shadow-blue-500/25">
            <Video class="w-5 h-5 text-white" />
          </div>
          <span class="font-bold text-xl text-white tracking-tight">Zoom Workplace</span>
        </router-link>

        <h1 class="text-xl sm:text-2xl font-bold text-white tracking-tight">
          {{ meeting?.title || 'Đang chuẩn bị cuộc họp...' }}
        </h1>
        <p class="text-xs sm:text-sm text-slate-400 mt-1 font-mono">
          Mã cuộc họp: {{ meetingCode }}
        </p>
      </div>

      <!-- Main Card: Video Preview + Form -->
      <div class="glass-panel rounded-3xl p-6 sm:p-8 shadow-2xl border border-slate-800 space-y-6">
        <!-- Camera Preview Box -->
        <div class="relative w-full aspect-video bg-[#0b0e14] rounded-2xl overflow-hidden border border-slate-800 flex items-center justify-center shadow-inner">
          <video
            v-show="mediaStore.isVideoEnabled && mediaStore.previewStream"
            ref="previewVideoRef"
            autoplay
            playsinline
            muted
            class="w-full h-full object-cover -scale-x-100"
          ></video>

          <div
            v-if="!mediaStore.isVideoEnabled || !mediaStore.previewStream"
            class="flex flex-col items-center justify-center gap-2 text-slate-500"
          >
            <div class="w-16 h-16 rounded-full bg-slate-800 flex items-center justify-center text-slate-400">
              <CameraOff class="w-8 h-8" />
            </div>
            <p class="text-xs">Camera đang tắt</p>
          </div>

          <!-- Bottom Floating Preview Controls -->
          <div class="absolute bottom-4 left-1/2 -translate-x-1/2 flex items-center gap-3 bg-black/60 backdrop-blur-md px-4 py-2 rounded-2xl border border-white/10 shadow-lg">
            <button
              @click="toggleAudio"
              type="button"
              class="p-2.5 rounded-xl transition-all"
              :class="mediaStore.isAudioEnabled ? 'bg-slate-700/80 text-white hover:bg-slate-600' : 'bg-red-600 text-white shadow-lg shadow-red-600/30'"
              :title="mediaStore.isAudioEnabled ? 'Tắt mic' : 'Bật mic'"
            >
              <Mic v-if="mediaStore.isAudioEnabled" class="w-4 h-4" />
              <MicOff v-else class="w-4 h-4" />
            </button>

            <button
              @click="toggleVideo"
              type="button"
              class="p-2.5 rounded-xl transition-all"
              :class="mediaStore.isVideoEnabled ? 'bg-slate-700/80 text-white hover:bg-slate-600' : 'bg-red-600 text-white shadow-lg shadow-red-600/30'"
              :title="mediaStore.isVideoEnabled ? 'Tắt camera' : 'Bật camera'"
            >
              <Video v-if="mediaStore.isVideoEnabled" class="w-4 h-4" />
              <VideoOff v-else class="w-4 h-4" />
            </button>
          </div>
        </div>

        <!-- Join Form -->
        <form @submit.prevent="handleJoin" class="space-y-4">
          <div>
            <label class="block text-xs font-semibold text-slate-300 uppercase tracking-wider mb-1.5">
              Tên hiển thị của bạn <span class="text-red-400">*</span>
            </label>
            <input
              v-model="displayName"
              type="text"
              required
              placeholder="Nhập tên của bạn"
              class="w-full px-3.5 py-2.5 rounded-xl bg-slate-900/90 border border-slate-700 text-white placeholder-slate-500 focus:outline-none focus:border-blue-500 focus:ring-1 focus:ring-blue-500 text-sm transition-colors"
            />
          </div>

          <div v-if="meeting?.hasPassword">
            <label class="block text-xs font-semibold text-slate-300 uppercase tracking-wider mb-1.5">
              Mật khẩu cuộc họp <span class="text-red-400">*</span>
            </label>
            <input
              v-model="password"
              type="password"
              required
              placeholder="Cuộc họp yêu cầu mật khẩu"
              class="w-full px-3.5 py-2.5 rounded-xl bg-slate-900/90 border border-slate-700 text-white placeholder-slate-500 focus:outline-none focus:border-blue-500 focus:ring-1 focus:ring-blue-500 text-sm transition-colors"
            />
          </div>

          <!-- Locked Notice -->
          <div v-if="meeting?.locked && !isHost" class="p-3.5 rounded-xl bg-amber-500/10 border border-amber-500/30 text-amber-300 text-xs flex items-center gap-2.5">
            <Lock class="w-4 h-4 shrink-0 text-amber-400" />
            <span>Phòng họp đang khóa. Bạn sẽ vào <strong>Phòng chờ</strong> và cần được Host duyệt để vào phòng.</span>
          </div>

          <div v-if="errorMessage" class="p-3 rounded-xl bg-red-500/10 border border-red-500/30 text-red-400 text-xs flex items-center gap-2">
            <AlertCircle class="w-4 h-4 shrink-0" />
            <span>{{ errorMessage }}</span>
          </div>

          <button
            type="submit"
            :disabled="isJoining"
            class="w-full py-3.5 rounded-2xl bg-blue-600 hover:bg-blue-500 text-white font-semibold text-sm shadow-xl shadow-blue-600/30 transition-all hover:scale-[1.01] active:scale-[0.99] disabled:opacity-50 flex items-center justify-center gap-2"
          >
            <span v-if="isJoining" class="w-4 h-4 border-2 border-white/30 border-t-white rounded-full animate-spin"></span>
            <span v-else-if="meeting?.locked && !isHost">Yêu cầu tham gia (Chờ Host duyệt)</span>
            <span v-else>Tham gia cuộc họp</span>
          </button>
        </form>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, computed, onMounted, onUnmounted, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { useMeetingStore } from '@/stores/meeting'
import { useAuthStore } from '@/stores/auth'
import { useMediaStore } from '@/stores/media'
import { meetingService } from '@/services/meeting.service'
import { useToast } from '@/composables/useToast'
import type { MeetingResponse } from '@/types/meeting'
import { Video, VideoOff, Mic, MicOff, CameraOff, AlertCircle, Lock } from 'lucide-vue-next'

const route = useRoute()
const router = useRouter()
const meetingStore = useMeetingStore()
const authStore = useAuthStore()
const mediaStore = useMediaStore()
const toast = useToast()

const meetingCode = ref((route.params.meetingCode as string) || '')
const meeting = ref<MeetingResponse | null>(null)
const displayName = ref((route.query.name as string) || authStore.user?.name || '')
const password = ref((route.query.pwd as string) || '')
const isJoining = ref(false)
const errorMessage = ref('')
const previewVideoRef = ref<HTMLVideoElement | null>(null)

const isHost = computed(() => {
  if (!meeting.value || !authStore.user) return false
  return meeting.value.hostUserId === authStore.user.id
})

const attachStream = () => {
  if (previewVideoRef.value && mediaStore.previewStream) {
    previewVideoRef.value.srcObject = mediaStore.previewStream
  }
}

watch(() => mediaStore.previewStream, attachStream)

onMounted(async () => {
  if (!meetingCode.value) {
    router.push('/dashboard')
    return
  }

  try {
    const data = await meetingStore.getMeetingByCode(meetingCode.value)
    meeting.value = data
  } catch (err) {
    errorMessage.value = err instanceof Error ? err.message : 'Không tìm thấy cuộc họp'
  }

  await mediaStore.loadDevices()
  await mediaStore.startPreview()
  attachStream()
})

onUnmounted(() => {
  mediaStore.stopPreview()
})

const toggleAudio = () => {
  mediaStore.toggleAudio()
}

const toggleVideo = async () => {
  await mediaStore.toggleVideo()
  attachStream()
}

const handleJoin = async () => {
  if (!displayName.value.trim()) {
    errorMessage.value = 'Vui lòng nhập tên hiển thị'
    return
  }

  try {
    isJoining.value = true
    errorMessage.value = ''

    const response = await meetingService.joinMeeting(meetingCode.value, {
      displayName: displayName.value.trim(),
      password: password.value || undefined,
    })

    // Store participant join credentials in sessionStorage
    sessionStorage.setItem(`meeting_${meetingCode.value}`, JSON.stringify(response))

    mediaStore.stopPreview()

    if (response.joinStatus === 'WAITING') {
      toast.info('Bạn đang ở trong phòng chờ. Vui lòng đợi Host duyệt.')
      router.push({
        path: `/waiting-room/${meetingCode.value}`,
        query: { name: displayName.value.trim() },
      })
    } else {
      toast.success('Đang kết nối vào phòng họp...')
      router.push({
        path: `/room/${meetingCode.value}`,
      })
    }
  } catch (err) {
    errorMessage.value = err instanceof Error ? err.message : 'Tham gia cuộc họp thất bại'
  } finally {
    isJoining.value = false
  }
}
</script>
