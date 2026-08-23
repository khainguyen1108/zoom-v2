<template>
  <div class="h-screen w-screen bg-[#090c10] flex flex-col overflow-hidden select-none">
    <!-- Top Header Bar -->
    <header class="h-12 bg-[#12161f]/80 border-b border-slate-800/80 backdrop-blur-md px-4 flex items-center justify-between shrink-0 z-20">
      <div class="flex items-center gap-3">
        <div class="w-6 h-6 rounded-lg bg-blue-600 flex items-center justify-center text-white">
          <Video class="w-3.5 h-3.5" />
        </div>
        <span class="font-bold text-xs text-white truncate max-w-[200px]">
          {{ joinData?.meetingTitle || currentMeeting?.title || 'Phòng họp' }}
        </span>
        <span class="hidden sm:inline-block px-2 py-0.5 rounded bg-slate-800 text-[10px] font-mono text-slate-400">
          {{ meetingCode }}
        </span>
      </div>

      <!-- Center: Layout View Switcher (when participants > 1) -->
      <div v-if="remoteParticipants.length > 0" class="flex items-center bg-slate-900/90 border border-slate-800 rounded-xl p-1 gap-1">
        <button
          type="button"
          @click="layoutMode = 'grid'"
          class="px-2.5 py-1 rounded-lg text-xs font-medium flex items-center gap-1.5 transition-all"
          :class="layoutMode === 'grid' ? 'bg-blue-600 text-white shadow-sm' : 'text-slate-400 hover:text-slate-200'"
          title="Chế độ chia lưới (Gallery View)"
        >
          <LayoutGrid class="w-3.5 h-3.5" />
          <span class="hidden md:inline">Lưới</span>
        </button>

        <button
          type="button"
          @click="layoutMode = 'pip'"
          class="px-2.5 py-1 rounded-lg text-xs font-medium flex items-center gap-1.5 transition-all"
          :class="layoutMode === 'pip' ? 'bg-blue-600 text-white shadow-sm' : 'text-slate-400 hover:text-slate-200'"
          title="Chế độ xem góc (Picture-in-Picture / Speaker View)"
        >
          <Maximize2 class="w-3.5 h-3.5" />
          <span class="hidden md:inline">Góc (PiP)</span>
        </button>
      </div>

      <!-- Right: Live Duration & Connection Status -->
      <div class="flex items-center gap-3">
        <div class="flex items-center gap-1.5 px-2 py-0.5 rounded-full bg-emerald-500/10 border border-emerald-500/20 text-emerald-400 text-[11px] font-mono">
          <span class="w-2 h-2 rounded-full bg-emerald-400 animate-pulse"></span>
          <span>{{ callDurationFormatted }}</span>
        </div>

        <button
          @click="isInviteModalOpen = true"
          class="px-2.5 py-1 rounded-lg bg-slate-800 hover:bg-slate-700 text-slate-200 text-xs font-medium flex items-center gap-1.5 transition-colors"
        >
          <Share2 class="w-3.5 h-3.5 text-blue-400" />
          <span class="hidden sm:inline">Mời</span>
        </button>
      </div>
    </header>

    <!-- Main Content Area: Video Grid + Drawers -->
    <div class="flex-1 flex overflow-hidden relative">
      <!-- Video Container -->
      <div class="flex-1 p-3 sm:p-4 overflow-hidden flex flex-col justify-center items-center relative">
        <!-- Connecting Spinner Overlay -->
        <div
          v-if="isConnecting"
          class="flex flex-col items-center justify-center gap-3 text-slate-400"
        >
          <div class="w-10 h-10 border-3 border-blue-500 border-t-transparent rounded-full animate-spin"></div>
          <p class="text-sm font-medium">Đang kết nối tới LiveKit Media Server...</p>
        </div>

        <!-- 1. Picture-in-Picture / Corner Layout Mode -->
        <template v-else-if="layoutMode === 'pip' && remoteParticipants.length > 0">
          <!-- Main Speaker (Remote Participant) -->
          <div class="w-full h-full max-w-6xl rounded-2xl overflow-hidden shadow-2xl relative">
            <VideoTile
              :display-name="activeRemoteParticipant?.name || activeRemoteParticipant?.identity || 'Người tham gia'"
              :is-local="false"
              :is-speaking="activeSpeakers.includes(activeRemoteParticipant?.identity || '')"
              :is-audio-muted="activeRemoteParticipant ? isParticipantAudioMuted(activeRemoteParticipant) : true"
              :video-track="activeRemoteParticipant ? getParticipantVideoTrack(activeRemoteParticipant) : null"
              :audio-track="activeRemoteParticipant ? getParticipantAudioTrack(activeRemoteParticipant) : null"
            />
          </div>

          <!-- Floating Local User Video at Corner -->
          <div
            class="fixed bottom-24 right-6 w-44 sm:w-56 aspect-video rounded-2xl shadow-2xl border-2 border-slate-700/80 bg-[#12161f] overflow-hidden z-30 transition-all hover:scale-105 group"
            title="Video của bạn (Góc màn hình)"
          >
            <VideoTile
              :display-name="localDisplayName"
              :is-local="true"
              :is-speaking="activeSpeakers.includes(localIdentity)"
              :is-audio-muted="!isLocalAudioEnabled"
              :video-track="localVideoTrack"
              :role="isHost ? 'HOST' : 'PARTICIPANT'"
            />
          </div>
        </template>

        <!-- 2. Grid Layout Mode (Equal tiles) -->
        <div
          v-else-if="!isConnecting"
          class="w-full h-full grid gap-3 sm:gap-4 auto-rows-fr"
          :class="gridClasses"
        >
          <!-- Local Participant Video Tile -->
          <VideoTile
            :display-name="localDisplayName"
            :is-local="true"
            :is-speaking="activeSpeakers.includes(localIdentity)"
            :is-audio-muted="!isLocalAudioEnabled"
            :video-track="localVideoTrack"
            :role="isHost ? 'HOST' : 'PARTICIPANT'"
          />

          <!-- Remote Participants Video Tiles -->
          <VideoTile
            v-for="p in remoteParticipants"
            :key="p.identity"
            :display-name="p.name || p.identity"
            :is-local="false"
            :is-speaking="activeSpeakers.includes(p.identity)"
            :is-audio-muted="isParticipantAudioMuted(p)"
            :video-track="getParticipantVideoTrack(p)"
            :audio-track="getParticipantAudioTrack(p)"
          />
        </div>
      </div>

      <!-- Right Drawers: Participants / Chat -->
      <transition
        enter-active-class="transition duration-200 ease-out"
        enter-from-class="translate-x-full"
        enter-to-class="translate-x-0"
        leave-active-class="transition duration-150 ease-in"
        leave-from-class="translate-x-0"
        leave-to-class="translate-x-full"
      >
        <ParticipantsDrawer
          v-if="isParticipantsOpen"
          :active-list="meetingStore.activeParticipants"
          :waiting-list="meetingStore.waitingParticipants"
          :is-host="isHost"
          :current-participant-id="joinData?.participantId"
          @close="isParticipantsOpen = false"
          @admit="handleAdmit"
          @reject="handleReject"
          @kick="handleKick"
          @copy-invite="isInviteModalOpen = true"
        />
      </transition>

      <transition
        enter-active-class="transition duration-200 ease-out"
        enter-from-class="translate-x-full"
        enter-to-class="translate-x-0"
        leave-active-class="transition duration-150 ease-in"
        leave-from-class="translate-x-0"
        leave-to-class="translate-x-full"
      >
        <ChatDrawer
          v-if="isChatOpen"
          :messages="chatMessages"
          @close="isChatOpen = false"
          @send="sendChatMessage"
        />
      </transition>
    </div>

    <!-- Bottom Controls Bar -->
    <ControlsBar
      :meeting-title="joinData?.meetingTitle"
      :meeting-code="meetingCode"
      :is-audio-enabled="isLocalAudioEnabled"
      :is-video-enabled="isLocalVideoEnabled"
      :is-screen-sharing="isLocalScreenSharing"
      :is-participants-open="isParticipantsOpen"
      :is-chat-open="isChatOpen"
      :participants-count="totalParticipantsCount"
      :waiting-count="meetingStore.waitingParticipants.length"
      :unread-chat-count="0"
      :is-host="isHost"
      :is-locked="currentMeeting?.locked ?? false"
      @toggle-audio="toggleMicrophone"
      @toggle-video="toggleCamera"
      @toggle-screen="toggleScreenShare"
      @toggle-participants="toggleParticipantsDrawer"
      @toggle-chat="toggleChatDrawer"
      @open-settings="isSettingsOpen = true"
      @toggle-lock="handleToggleLock"
      @leave="handleLeaveConfirmation"
    />

    <!-- Settings Modal -->
    <SettingsModal
      :is-open="isSettingsOpen"
      :meeting-title="joinData?.meetingTitle"
      :meeting-code="meetingCode"
      @close="isSettingsOpen = false"
    />

    <!-- Leave Meeting Modal -->
    <LeaveMeetingModal
      :is-open="isLeaveModalOpen"
      :is-host="isHost"
      @close="isLeaveModalOpen = false"
      @end-all="handleEndMeetingForAll"
      @leave="handleJustLeaveMeeting"
    />

    <!-- Invite Modal -->
    <InviteModal
      :is-open="isInviteModalOpen"
      :meeting="currentMeeting"
      @close="isInviteModalOpen = false"
    />
  </div>
</template>

<script setup lang="ts">
import { ref, computed, onMounted, onUnmounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import VideoTile from '@/components/meeting/VideoTile.vue'
import ControlsBar from '@/components/meeting/ControlsBar.vue'
import ParticipantsDrawer from '@/components/meeting/ParticipantsDrawer.vue'
import ChatDrawer from '@/components/meeting/ChatDrawer.vue'
import SettingsModal from '@/components/meeting/SettingsModal.vue'
import InviteModal from '@/views/dashboard/InviteModal.vue'
import LeaveMeetingModal from '@/components/meeting/LeaveMeetingModal.vue'
import { useLiveKit } from '@/composables/useLiveKit'
import { useMeetingStore } from '@/stores/meeting'
import { useAuthStore } from '@/stores/auth'
import { useMediaStore } from '@/stores/media'
import { useToast } from '@/composables/useToast'
import type { JoinMeetingResponse, MeetingResponse } from '@/types/meeting'
import type { RemoteParticipant } from 'livekit-client'
import { Video, Share2, LayoutGrid, Maximize2 } from 'lucide-vue-next'

const route = useRoute()
const router = useRouter()
const meetingStore = useMeetingStore()
const authStore = useAuthStore()
const mediaStore = useMediaStore()
const toast = useToast()

const meetingCode = ref((route.params.meetingCode as string) || '')
const joinData = ref<JoinMeetingResponse | null>(null)
const currentMeeting = ref<MeetingResponse | null>(null)

const isParticipantsOpen = ref(false)
const isChatOpen = ref(false)
const isSettingsOpen = ref(false)
const isInviteModalOpen = ref(false)
const isLeaveModalOpen = ref(false)

const layoutMode = ref<'grid' | 'pip'>('grid')

const callSeconds = ref(0)
let durationInterval: number | null = null
let participantsPollInterval: number | null = null

const {
  room,
  isConnecting,
  remoteParticipants,
  activeSpeakers,
  chatMessages,
  isLocalAudioEnabled,
  isLocalVideoEnabled,
  isLocalScreenSharing,
  localVideoTrack,
  connectToRoom,
  toggleMicrophone,
  toggleCamera,
  toggleScreenShare,
  sendChatMessage,
  disconnect,
  getParticipantVideoTrack,
  getParticipantAudioTrack,
  isParticipantAudioMuted,
} = useLiveKit()

const isHost = computed(() => {
  if (joinData.value?.role === 'HOST') return true
  if (currentMeeting.value && authStore.user) {
    return currentMeeting.value.hostUserId === authStore.user.id
  }
  return false
})

const localDisplayName = computed(() => {
  return room.value?.localParticipant?.name || authStore.user?.name || 'Tôi'
})

const localIdentity = computed(() => {
  return room.value?.localParticipant?.identity || ''
})

const activeRemoteParticipant = computed(() => {
  if (remoteParticipants.value.length === 0) return null
  const speaker = remoteParticipants.value.find((p: RemoteParticipant) => activeSpeakers.value.includes(p.identity))
  return speaker || remoteParticipants.value[0]
})

const totalParticipantsCount = computed(() => {
  return 1 + remoteParticipants.value.length
})

const callDurationFormatted = computed(() => {
  const mins = Math.floor(callSeconds.value / 60)
  const secs = callSeconds.value % 60
  return `${mins.toString().padStart(2, '0')}:${secs.toString().padStart(2, '0')}`
})

const gridClasses = computed(() => {
  const count = totalParticipantsCount.value
  if (count <= 1) return 'grid-cols-1 max-w-4xl max-h-[85vh] mx-auto'
  if (count === 2) return 'grid-cols-1 md:grid-cols-2 max-w-6xl max-h-[85vh] mx-auto'
  if (count <= 4) return 'grid-cols-2 max-w-6xl'
  if (count <= 6) return 'grid-cols-2 lg:grid-cols-3'
  return 'grid-cols-3 lg:grid-cols-4'
})

onMounted(async () => {
  if (!meetingCode.value) {
    router.push('/dashboard')
    return
  }

  // Retrieve join credentials from session storage
  const stored = sessionStorage.getItem(`meeting_${meetingCode.value}`)
  if (stored) {
    joinData.value = JSON.parse(stored)
  }

  try {
    const meeting = await meetingStore.getMeetingByCode(meetingCode.value)
    currentMeeting.value = meeting
  } catch (err) {
    console.warn('Could not fetch meeting metadata:', err)
  }

  // Connect to LiveKit Room if token is available
  if (joinData.value?.livekitToken && joinData.value?.livekitUrl) {
    try {
      await connectToRoom(joinData.value.livekitUrl, joinData.value.livekitToken, {
        audio: mediaStore.isAudioEnabled,
        video: mediaStore.isVideoEnabled,
      })
      toast.success('Đã kết nối thành công vào phòng họp')
    } catch {
      toast.error('Không thể kết nối vào máy chủ WebRTC LiveKit')
    }
  } else {
    // If user refreshed directly on room page without token, redirect to join preview
    router.push(`/join/${meetingCode.value}`)
    return
  }

  // Start duration counter
  durationInterval = window.setInterval(() => {
    callSeconds.value++
  }, 1000)

  // Poll waiting room ONLY for HOST when waiting room or locked is active
  if (isHost.value && currentMeeting.value && (currentMeeting.value.waitingRoomEnabled || currentMeeting.value.locked)) {
    await meetingStore.fetchWaitingParticipants(currentMeeting.value.id)
    participantsPollInterval = window.setInterval(() => {
      if (currentMeeting.value && (currentMeeting.value.waitingRoomEnabled || currentMeeting.value.locked)) {
        meetingStore.fetchWaitingParticipants(currentMeeting.value.id)
      }
    }, 5000)
  }
})

onUnmounted(() => {
  if (durationInterval) clearInterval(durationInterval)
  if (participantsPollInterval) clearInterval(participantsPollInterval)
  disconnect()
})

const toggleParticipantsDrawer = () => {
  isParticipantsOpen.value = !isParticipantsOpen.value
  if (isParticipantsOpen.value) isChatOpen.value = false
}

const toggleChatDrawer = () => {
  isChatOpen.value = !isChatOpen.value
  if (isChatOpen.value) isParticipantsOpen.value = false
}

const handleAdmit = async (participantId: string) => {
  if (!currentMeeting.value) return
  try {
    await meetingStore.admitParticipant(currentMeeting.value.id, participantId)
    toast.success('Đã duyệt người tham gia vào phòng')
  } catch (err) {
    toast.error(err instanceof Error ? err.message : 'Duyệt thất bại')
  }
}

const handleReject = async (participantId: string) => {
  if (!currentMeeting.value) return
  try {
    await meetingStore.rejectParticipant(currentMeeting.value.id, participantId)
    toast.info('Đã từ chối người tham gia')
  } catch (err) {
    toast.error(err instanceof Error ? err.message : 'Từ chối thất bại')
  }
}

const handleKick = async (participantId: string) => {
  if (!currentMeeting.value) return
  if (confirm('Bạn có chắc muốn mời người này ra khỏi phòng?')) {
    try {
      await meetingStore.kickParticipant(currentMeeting.value.id, participantId)
      toast.info('Đã mời người tham gia ra khỏi phòng')
    } catch (err) {
      toast.error(err instanceof Error ? err.message : 'Mời ra thất bại')
    }
  }
}

const handleToggleLock = async () => {
  if (!currentMeeting.value) return
  try {
    if (currentMeeting.value.locked) {
      const res = await meetingStore.unlockMeeting(currentMeeting.value.id)
      currentMeeting.value = res
      toast.success('Đã mở khóa phòng họp')
    } else {
      const res = await meetingStore.lockMeeting(currentMeeting.value.id)
      currentMeeting.value = res
      toast.warning('Đã khóa phòng họp (Không cho phép người mới vào)')
    }
  } catch (err) {
    toast.error(err instanceof Error ? err.message : 'Thao tác thất bại')
  }
}

const handleLeaveConfirmation = () => {
  isLeaveModalOpen.value = true
}

const handleEndMeetingForAll = async () => {
  isLeaveModalOpen.value = false
  if (currentMeeting.value) {
    try {
      await meetingStore.endMeeting(currentMeeting.value.id)
      toast.info('Cuộc họp đã kết thúc cho tất cả mọi người')
    } catch {
      // ignore
    }
  }
  await disconnect()
  router.push('/dashboard')
}

const handleJustLeaveMeeting = async () => {
  isLeaveModalOpen.value = false
  if (currentMeeting.value) {
    try {
      await meetingStore.leaveMeeting(currentMeeting.value.id)
    } catch {
      // ignore
    }
  }
  await disconnect()
  router.push('/dashboard')
}
</script>
