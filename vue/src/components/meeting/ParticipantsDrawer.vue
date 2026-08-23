<template>
  <div class="w-80 h-full bg-[#161a22] border-l border-slate-800 flex flex-col z-30 select-none">
    <!-- Header -->
    <div class="p-4 border-b border-slate-800 flex items-center justify-between">
      <div class="flex items-center gap-2">
        <Users class="w-5 h-5 text-blue-400" />
        <h3 class="font-bold text-sm text-white">Người tham gia ({{ activeList.length }})</h3>
      </div>
      <button
        @click="$emit('close')"
        class="text-slate-400 hover:text-white p-1 rounded-lg hover:bg-slate-800 transition-colors"
      >
        <X class="w-4 h-4" />
      </button>
    </div>

    <!-- Waiting Room Section (Host only) -->
    <div v-if="isHost && waitingList.length > 0" class="p-3 border-b border-slate-800 bg-amber-500/5">
      <div class="flex items-center justify-between mb-2">
        <span class="text-xs font-bold text-amber-400 uppercase tracking-wider flex items-center gap-1.5">
          <Clock class="w-3.5 h-3.5" />
          Phòng chờ ({{ waitingList.length }})
        </span>
        <button
          @click="admitAll"
          class="text-xs font-semibold text-blue-400 hover:text-blue-300 hover:underline"
        >
          Duyệt tất cả
        </button>
      </div>

      <div class="space-y-2 max-h-40 overflow-y-auto pr-1">
        <div
          v-for="p in waitingList"
          :key="p.id"
          class="p-2.5 rounded-xl bg-slate-900/80 border border-slate-800 flex items-center justify-between text-xs"
        >
          <span class="font-medium text-slate-200 truncate max-w-[120px]">{{ p.displayName }}</span>
          <div class="flex items-center gap-1.5 shrink-0">
            <button
              @click="$emit('admit', p.id)"
              class="px-2.5 py-1 rounded-lg bg-emerald-600 hover:bg-emerald-500 text-white font-semibold transition-colors"
              title="Cho vào phòng"
            >
              Duyệt
            </button>
            <button
              @click="$emit('reject', p.id)"
              class="p-1 rounded-lg bg-slate-800 hover:bg-red-500/20 text-slate-400 hover:text-red-400 transition-colors"
              title="Từ chối"
            >
              <X class="w-3.5 h-3.5" />
            </button>
          </div>
        </div>
      </div>
    </div>

    <!-- Active Participants List -->
    <div class="flex-1 overflow-y-auto p-3 space-y-1.5">
      <div
        v-for="p in activeList"
        :key="p.id"
        class="p-2.5 rounded-xl hover:bg-slate-800/50 flex items-center justify-between group text-xs transition-colors"
      >
        <div class="flex items-center gap-2.5 min-w-0">
          <div class="w-7 h-7 rounded-full bg-blue-600 flex items-center justify-center text-white font-bold text-[11px] uppercase shrink-0">
            {{ p.displayName.slice(0, 2).toUpperCase() }}
          </div>
          <div class="min-w-0">
            <p class="font-medium text-slate-200 truncate">
              {{ p.displayName }} {{ p.id === currentParticipantId ? '(Tôi)' : '' }}
            </p>
            <span v-if="p.role === 'HOST'" class="text-[10px] text-amber-400 font-semibold">Chủ phòng</span>
            <span v-else class="text-[10px] text-slate-500">Tham gia</span>
          </div>
        </div>

        <div class="flex items-center gap-2">
          <!-- Kick button for host (except self) -->
          <button
            v-if="isHost && p.id !== currentParticipantId"
            @click="$emit('kick', p.id)"
            class="opacity-0 group-hover:opacity-100 p-1 rounded hover:bg-red-500/20 text-slate-400 hover:text-red-400 transition-all"
            title="Mời ra khỏi phòng"
          >
            <UserX class="w-4 h-4" />
          </button>
        </div>
      </div>
    </div>

    <!-- Footer: Copy Invite Link -->
    <div class="p-3 border-t border-slate-800 bg-[#12161f]/60">
      <button
        @click="$emit('copy-invite')"
        class="w-full py-2.5 rounded-xl bg-slate-800 hover:bg-slate-700 text-slate-200 text-xs font-medium flex items-center justify-center gap-2 border border-slate-700 transition-colors"
      >
        <Share2 class="w-3.5 h-3.5 text-blue-400" />
        <span>Sao chép liên kết mời</span>
      </button>
    </div>
  </div>
</template>

<script setup lang="ts">
import type { ParticipantResponse } from '@/types/meeting'
import { Users, X, Clock, UserX, Share2 } from 'lucide-vue-next'

const props = defineProps<{
  activeList: ParticipantResponse[]
  waitingList: ParticipantResponse[]
  isHost: boolean
  currentParticipantId?: string
}>()

const emit = defineEmits<{
  (e: 'close'): void
  (e: 'admit', id: string): void
  (e: 'reject', id: string): void
  (e: 'kick', id: string): void
  (e: 'copy-invite'): void
}>()

const admitAll = () => {
  props.waitingList.forEach((p) => {
    emit('admit', p.id)
  })
}
</script>
