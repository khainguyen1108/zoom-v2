<template>
  <div class="h-20 bg-[#12161f]/95 border-t border-slate-800/80 backdrop-blur-xl px-4 sm:px-6 flex items-center justify-between z-40 select-none">
    <!-- Left: Meeting Info / Security -->
    <div class="flex items-center gap-3 min-w-0">
      <div class="hidden sm:flex flex-col">
        <h4 class="text-sm font-semibold text-white truncate max-w-[200px]">
          {{ meetingTitle || 'Cuộc họp' }}
        </h4>
        <span class="text-xs font-mono text-slate-400">ID: {{ meetingCode }}</span>
      </div>

      <!-- Host Lock Control -->
      <button
        v-if="isHost"
        type="button"
        @click="$emit('toggle-lock')"
        class="px-3 py-1.5 rounded-xl text-xs font-medium border flex items-center gap-1.5 transition-all shadow-sm"
        :class="isLocked ? 'bg-amber-500/20 border-amber-500/50 text-amber-300 ring-1 ring-amber-500/30 font-semibold' : 'bg-slate-800/80 border-slate-700 text-slate-300 hover:bg-slate-700 hover:text-white'"
        :title="isLocked ? 'Phòng đang khóa (Người mới vào cần được Host duyệt). Nhấn để Mở khóa' : 'Khóa phòng (Bắt buộc người mới vào phải qua phòng chờ để Host duyệt)'"
      >
        <Lock v-if="isLocked" class="w-3.5 h-3.5 text-amber-400" />
        <Unlock v-else class="w-3.5 h-3.5 text-slate-400" />
        <span class="font-semibold">{{ isLocked ? 'Đã khóa' : 'Khóa phòng' }}</span>
      </button>
    </div>

    <!-- Center: Main Meeting Controls -->
    <div class="flex items-center gap-1.5 sm:gap-2">
      <!-- 1. Microphone Button -->
      <div class="flex items-center rounded-2xl p-1 bg-slate-800/80 border border-slate-700/60">
        <button
          @click="$emit('toggle-audio')"
          class="flex flex-col items-center justify-center w-12 h-11 rounded-xl transition-all"
          :class="isAudioEnabled ? 'text-slate-200 hover:bg-slate-700/60' : 'bg-red-600 text-white shadow-lg shadow-red-600/30'"
          :title="isAudioEnabled ? 'Tắt tiếng' : 'Bật tiếng'"
        >
          <Mic v-if="isAudioEnabled" class="w-5 h-5" />
          <MicOff v-else class="w-5 h-5" />
          <span class="text-[9px] font-medium mt-0.5">{{ isAudioEnabled ? 'Tắt mic' : 'Bật mic' }}</span>
        </button>
      </div>

      <!-- 2. Camera Button -->
      <div class="flex items-center rounded-2xl p-1 bg-slate-800/80 border border-slate-700/60">
        <button
          @click="$emit('toggle-video')"
          class="flex flex-col items-center justify-center w-12 h-11 rounded-xl transition-all"
          :class="isVideoEnabled ? 'text-slate-200 hover:bg-slate-700/60' : 'bg-red-600 text-white shadow-lg shadow-red-600/30'"
          :title="isVideoEnabled ? 'Tắt camera' : 'Bật camera'"
        >
          <Video v-if="isVideoEnabled" class="w-5 h-5" />
          <VideoOff v-else class="w-5 h-5" />
          <span class="text-[9px] font-medium mt-0.5">{{ isVideoEnabled ? 'Tắt video' : 'Bật video' }}</span>
        </button>
      </div>

      <!-- 3. Screen Share Button -->
      <button
        @click="$emit('toggle-screen')"
        class="flex flex-col items-center justify-center w-14 h-13 p-2 rounded-2xl border transition-all"
        :class="isScreenSharing ? 'bg-emerald-600 text-white border-emerald-500' : 'bg-slate-800/80 border-slate-700/60 text-slate-200 hover:bg-slate-700/60'"
        title="Chia sẻ màn hình"
      >
        <Share2 class="w-5 h-5 text-emerald-400" :class="{ 'text-white': isScreenSharing }" />
        <span class="text-[9px] font-medium mt-0.5">Chia sẻ</span>
      </button>

      <!-- 4. Participants Button -->
      <button
        @click="$emit('toggle-participants')"
        class="relative flex flex-col items-center justify-center w-14 h-13 p-2 rounded-2xl border transition-all"
        :class="isParticipantsOpen ? 'bg-blue-600 text-white border-blue-500' : 'bg-slate-800/80 border-slate-700/60 text-slate-200 hover:bg-slate-700/60'"
        title="Người tham gia"
      >
        <Users class="w-5 h-5" />
        <span class="text-[9px] font-medium mt-0.5">Người tham gia</span>

        <!-- Badge count -->
        <span
          v-if="participantsCount > 0"
          class="absolute -top-1 -right-1 px-1.5 py-0.2 rounded-full bg-blue-500 text-white text-[10px] font-bold border border-slate-900"
        >
          {{ participantsCount }}
        </span>

        <!-- Waiting room alert badge -->
        <span
          v-if="waitingCount > 0"
          class="absolute -top-1 -left-1 px-1.5 py-0.2 rounded-full bg-amber-500 text-slate-950 text-[10px] font-bold border border-slate-900 animate-bounce"
        >
          +{{ waitingCount }}
        </span>
      </button>

      <!-- 5. Chat Button -->
      <button
        @click="$emit('toggle-chat')"
        class="relative flex flex-col items-center justify-center w-14 h-13 p-2 rounded-2xl border transition-all"
        :class="isChatOpen ? 'bg-blue-600 text-white border-blue-500' : 'bg-slate-800/80 border-slate-700/60 text-slate-200 hover:bg-slate-700/60'"
        title="Trò chuyện"
      >
        <MessageSquare class="w-5 h-5" />
        <span class="text-[9px] font-medium mt-0.5">Trò chuyện</span>

        <span
          v-if="unreadChatCount > 0 && !isChatOpen"
          class="absolute -top-1 -right-1 px-1.5 py-0.2 rounded-full bg-red-500 text-white text-[10px] font-bold border border-slate-900"
        >
          {{ unreadChatCount }}
        </span>
      </button>

      <!-- 6. Settings Button -->
      <button
        @click="$emit('open-settings')"
        class="hidden sm:flex flex-col items-center justify-center w-12 h-13 p-2 rounded-2xl bg-slate-800/80 border border-slate-700/60 text-slate-300 hover:bg-slate-700/60 transition-all"
        title="Cài đặt"
      >
        <Settings class="w-5 h-5" />
        <span class="text-[9px] font-medium mt-0.5">Cài đặt</span>
      </button>
    </div>

    <!-- Right: Leave / End Meeting Button -->
    <div class="flex items-center gap-2">
      <button
        @click="$emit('leave')"
        class="px-4 py-2.5 rounded-2xl bg-red-600 hover:bg-red-500 text-white text-xs font-semibold shadow-lg shadow-red-600/25 transition-all hover:scale-[1.02] active:scale-[0.98] flex items-center gap-1.5"
      >
        <PhoneOff class="w-4 h-4" />
        <span>{{ isHost ? 'Kết thúc' : 'Rời phòng' }}</span>
      </button>
    </div>
  </div>
</template>

<script setup lang="ts">
import {
  Mic,
  MicOff,
  Video,
  VideoOff,
  Share2,
  Users,
  MessageSquare,
  Settings,
  PhoneOff,
  Lock,
  Unlock,
} from 'lucide-vue-next'

defineProps<{
  meetingTitle?: string
  meetingCode?: string
  isAudioEnabled: boolean
  isVideoEnabled: boolean
  isScreenSharing: boolean
  isParticipantsOpen: boolean
  isChatOpen: boolean
  participantsCount: number
  waitingCount: number
  unreadChatCount: number
  isHost: boolean
  isLocked: boolean
}>()

defineEmits<{
  (e: 'toggle-audio'): void
  (e: 'toggle-video'): void
  (e: 'toggle-screen'): void
  (e: 'toggle-participants'): void
  (e: 'toggle-chat'): void
  (e: 'open-settings'): void
  (e: 'toggle-lock'): void
  (e: 'leave'): void
}>()
</script>
