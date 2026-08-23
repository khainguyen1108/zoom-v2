<template>
  <Modal :is-open="isOpen" title="Rời khỏi cuộc họp" max-width="sm" @close="$emit('close')">
    <div class="space-y-4 text-slate-300 text-sm">
      <!-- For Host -->
      <div v-if="isHost" class="space-y-3">
        <p class="text-slate-300 text-sm leading-relaxed">
          Bạn là <span class="text-amber-400 font-semibold">Chủ phòng (Host)</span>. Bạn muốn kết thúc cuộc họp cho tất cả mọi người hay chỉ tự mình rời phòng?
        </p>

        <div class="space-y-2.5 pt-2">
          <!-- Button 1: End Meeting for All -->
          <button
            type="button"
            @click="$emit('end-all')"
            class="w-full py-3 px-4 rounded-xl bg-red-600 hover:bg-red-500 text-white font-semibold text-sm transition-all flex items-center justify-center gap-2 shadow-lg shadow-red-600/30 active:scale-[0.98]"
          >
            <Power class="w-4 h-4" />
            <span>Kết thúc cuộc họp cho tất cả</span>
          </button>

          <!-- Button 2: Just Leave -->
          <button
            type="button"
            @click="$emit('leave')"
            class="w-full py-3 px-4 rounded-xl bg-slate-800 hover:bg-slate-700 text-slate-200 font-semibold text-sm transition-all flex items-center justify-center gap-2 border border-slate-700 active:scale-[0.98]"
          >
            <LogOut class="w-4 h-4" />
            <span>Chỉ rời cuộc họp</span>
          </button>
        </div>
      </div>

      <!-- For Regular Participant -->
      <div v-else class="space-y-3">
        <p class="text-slate-300 text-sm leading-relaxed">
          Bạn có chắc chắn muốn rời khỏi cuộc họp này không?
        </p>

        <div class="pt-2">
          <button
            type="button"
            @click="$emit('leave')"
            class="w-full py-3 px-4 rounded-xl bg-red-600 hover:bg-red-500 text-white font-semibold text-sm transition-all flex items-center justify-center gap-2 shadow-lg shadow-red-600/30 active:scale-[0.98]"
          >
            <LogOut class="w-4 h-4" />
            <span>Rời cuộc họp</span>
          </button>
        </div>
      </div>
    </div>

    <template #footer>
      <button
        type="button"
        @click="$emit('close')"
        class="w-full py-2.5 rounded-xl bg-slate-800/80 hover:bg-slate-700 text-slate-400 hover:text-white text-sm font-medium transition-colors"
      >
        Hủy bỏ
      </button>
    </template>
  </Modal>
</template>

<script setup lang="ts">
import Modal from '@/components/common/Modal.vue'
import { Power, LogOut } from 'lucide-vue-next'

defineProps<{
  isOpen: boolean
  isHost: boolean
}>()

defineEmits<{
  (e: 'close'): void
  (e: 'end-all'): void
  (e: 'leave'): void
}>()
</script>
