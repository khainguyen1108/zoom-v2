<template>
  <div
    class="relative w-full h-full bg-[#12161f] rounded-2xl overflow-hidden flex items-center justify-center border border-slate-800/80 transition-all select-none group"
    :class="{ 'video-speaking-glow border-emerald-500': isSpeaking }"
  >
    <!-- Video Element -->
    <video
      v-show="hasVideoTrack"
      ref="videoRef"
      autoplay
      playsinline
      :muted="isLocal"
      class="w-full h-full object-cover"
      :class="{ '-scale-x-100': isLocal && !isScreenShare }"
    ></video>

    <!-- Audio Element (for remote participants) -->
    <audio
      v-if="!isLocal"
      ref="audioRef"
      autoplay
    ></audio>

    <!-- Avatar Fallback when Camera is Off -->
    <div
      v-if="!hasVideoTrack"
      class="flex flex-col items-center justify-center gap-3 p-4 text-center"
    >
      <div
        class="w-20 h-20 sm:w-24 sm:h-24 rounded-full bg-gradient-to-tr from-blue-700 to-indigo-600 flex items-center justify-center text-white text-2xl sm:text-3xl font-bold uppercase shadow-2xl border-2 border-white/10"
        :class="{ 'animate-pulse ring-4 ring-emerald-500/50': isSpeaking }"
      >
        {{ userInitials }}
      </div>
      <p class="text-sm font-semibold text-slate-200 truncate max-w-[180px]">
        {{ displayName }} {{ isLocal ? '(Bạn)' : '' }}
      </p>
    </div>

    <!-- Top Status Bar: Role Badge & Screen Share Badge -->
    <div class="absolute top-3 left-3 flex items-center gap-2 z-10">
      <span
        v-if="isScreenShare"
        class="px-2 py-0.5 rounded-md bg-blue-600/90 text-white text-[10px] font-semibold flex items-center gap-1 backdrop-blur-md"
      >
        <Monitor class="w-3 h-3" />
        <span>Màn hình</span>
      </span>
      <span
        v-if="role === 'HOST'"
        class="px-2 py-0.5 rounded-md bg-amber-500/90 text-slate-950 text-[10px] font-bold uppercase tracking-wider backdrop-blur-md"
      >
        Host
      </span>
    </div>

    <!-- Bottom Status Bar: Name & Mic Status -->
    <div
      class="absolute bottom-3 left-3 right-3 flex items-center justify-between pointer-events-none z-10"
    >
      <div class="flex items-center gap-2 bg-black/60 backdrop-blur-md px-2.5 py-1 rounded-lg border border-white/10 max-w-[80%]">
        <span class="text-xs font-medium text-white truncate">
          {{ displayName }} {{ isLocal ? '(Bạn)' : '' }}
        </span>
      </div>

      <!-- Mic Status Indicator -->
      <div
        class="w-6 h-6 rounded-lg flex items-center justify-center text-white backdrop-blur-md border border-white/10"
        :class="isAudioMuted ? 'bg-red-600/80' : 'bg-black/60 text-emerald-400'"
      >
        <MicOff v-if="isAudioMuted" class="w-3.5 h-3.5" />
        <Mic v-else class="w-3.5 h-3.5" />
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, computed, watch, onMounted, nextTick } from 'vue'
import { Monitor, Mic, MicOff } from 'lucide-vue-next'
import type { ParticipantRole } from '@/types/meeting'

const props = defineProps<{
  displayName: string
  isLocal?: boolean
  isSpeaking?: boolean
  isAudioMuted?: boolean
  videoTrack?: MediaStreamTrack | null
  audioTrack?: MediaStreamTrack | null
  isScreenShare?: boolean
  role?: ParticipantRole
}>()

const videoRef = ref<HTMLVideoElement | null>(null)
const audioRef = ref<HTMLAudioElement | null>(null)

const hasVideoTrack = computed(() => {
  return !!props.videoTrack && props.videoTrack.readyState === 'live' && props.videoTrack.enabled
})

const userInitials = computed(() => {
  const name = props.displayName || ''
  if (!name) return '?'
  const parts = name.trim().split(' ')
  if (parts.length >= 2) {
    return (parts[0][0] + parts[parts.length - 1][0]).toUpperCase()
  }
  return name.slice(0, 2).toUpperCase()
})

const attachVideo = async () => {
  await nextTick()
  if (videoRef.value) {
    if (props.videoTrack && props.videoTrack.readyState === 'live') {
      const currentStream = videoRef.value.srcObject as MediaStream | null
      const currentTrack = currentStream?.getVideoTracks()[0]
      if (currentTrack?.id !== props.videoTrack.id) {
        const stream = new MediaStream([props.videoTrack])
        videoRef.value.srcObject = stream
      }
      videoRef.value.play().catch(() => {})
    } else {
      videoRef.value.srcObject = null
    }
  }
}

const attachAudio = async () => {
  await nextTick()
  if (audioRef.value && !props.isLocal) {
    if (props.audioTrack && props.audioTrack.readyState === 'live') {
      const currentStream = audioRef.value.srcObject as MediaStream | null
      const currentTrack = currentStream?.getAudioTracks()[0]
      if (currentTrack?.id !== props.audioTrack.id) {
        const stream = new MediaStream([props.audioTrack])
        audioRef.value.srcObject = stream
      }
      audioRef.value.play().catch(() => {})
    } else {
      audioRef.value.srcObject = null
    }
  }
}

watch(() => props.videoTrack, attachVideo, { immediate: true })
watch(() => props.audioTrack, attachAudio, { immediate: true })

onMounted(() => {
  attachVideo()
  attachAudio()
})
</script>
