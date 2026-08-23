<template>
  <Modal :is-open="isOpen" title="Mời người tham gia" max-width="md" @close="$emit('close')">
    <div v-if="meeting" class="space-y-4 text-sm">
      <div class="p-3.5 rounded-xl bg-slate-900/80 border border-slate-800 space-y-2.5">
        <div>
          <span class="text-xs text-slate-400 font-medium">Chủ đề:</span>
          <p class="text-white font-semibold">{{ meeting.title }}</p>
        </div>

        <div>
          <span class="text-xs text-slate-400 font-medium">Mã ID cuộc họp:</span>
          <p class="text-blue-400 font-mono text-base font-bold">{{ meeting.meetingCode }}</p>
        </div>

        <div v-if="meeting.hasPassword">
          <span class="text-xs text-slate-400 font-medium">Mật khẩu phòng:</span>
          <p class="text-amber-400 font-mono font-semibold">Đã được thiết lập</p>
        </div>
      </div>

      <!-- Invite Link Box -->
      <div>
        <label class="block text-xs font-semibold text-slate-300 uppercase tracking-wider mb-1.5">
          Liên kết tham gia
        </label>
        <div class="flex items-center gap-2">
          <input
            :value="inviteUrl"
            readonly
            class="flex-1 px-3 py-2 rounded-xl bg-slate-900 border border-slate-700 text-slate-300 text-xs font-mono select-all focus:outline-none"
          />
          <button
            @click="copyInviteUrl"
            class="px-3.5 py-2 rounded-xl bg-blue-600 hover:bg-blue-500 text-white text-xs font-medium flex items-center gap-1.5 transition-colors"
          >
            <Copy class="w-3.5 h-3.5" />
            <span>Sao chép</span>
          </button>
        </div>
      </div>

      <!-- Copy Full Invitation -->
      <div class="pt-2 border-t border-slate-800">
        <button
          @click="copyFullInvitation"
          class="w-full py-2.5 rounded-xl bg-slate-800 hover:bg-slate-700 text-slate-200 text-xs font-medium flex items-center justify-center gap-2 border border-slate-700 transition-colors"
        >
          <ClipboardList class="w-4 h-4 text-blue-400" />
          <span>Sao chép toàn bộ lời mời họp</span>
        </button>
      </div>
    </div>
  </Modal>
</template>

<script setup lang="ts">
import { computed } from 'vue'
import Modal from '@/components/common/Modal.vue'
import { useToast } from '@/composables/useToast'
import type { MeetingResponse } from '@/types/meeting'
import { Copy, ClipboardList } from 'lucide-vue-next'

const props = defineProps<{
  isOpen: boolean
  meeting?: MeetingResponse | null
}>()

defineEmits<{
  (e: 'close'): void
}>()

const toast = useToast()

const inviteUrl = computed(() => {
  if (!props.meeting) return ''
  return `${window.location.origin}/join/${props.meeting.meetingCode}`
})

const copyInviteUrl = async () => {
  try {
    await navigator.clipboard.writeText(inviteUrl.value)
    toast.success('Đã sao chép liên kết tham gia vào clipboard')
  } catch {
    toast.error('Không thể sao chép liên kết')
  }
}

const copyFullInvitation = async () => {
  if (!props.meeting) return
  const text = `Bạn được mời tham gia cuộc họp Zoom Clone!

Chủ đề: ${props.meeting.title}
Mã cuộc họp: ${props.meeting.meetingCode}
Liên kết tham gia: ${inviteUrl.value}

Trân trọng!`

  try {
    await navigator.clipboard.writeText(text)
    toast.success('Đã sao chép toàn bộ thư mời họp vào clipboard')
  } catch {
    toast.error('Không thể sao chép thư mời')
  }
}
</script>
