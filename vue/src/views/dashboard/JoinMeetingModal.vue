<template>
  <Modal :is-open="isOpen" title="Tham gia cuộc họp" max-width="md" @close="$emit('close')">
    <form @submit.prevent="handleJoin" class="space-y-4">
      <div>
        <label class="block text-xs font-semibold text-slate-300 uppercase tracking-wider mb-1.5">
          ID cuộc họp hoặc liên kết cá nhân <span class="text-red-400">*</span>
        </label>
        <input
          v-model="meetingCode"
          type="text"
          required
          placeholder="Nhập ID cuộc họp (ví dụ: 123-456-789)"
          class="w-full px-3.5 py-2.5 rounded-xl bg-slate-900/90 border border-slate-700 text-white placeholder-slate-500 focus:outline-none focus:border-blue-500 focus:ring-1 focus:ring-blue-500 text-sm transition-colors uppercase font-mono tracking-wider"
        />
      </div>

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

      <div>
        <label class="block text-xs font-semibold text-slate-300 uppercase tracking-wider mb-1.5">
          Mật mã cuộc họp (nếu có)
        </label>
        <input
          v-model="password"
          type="password"
          placeholder="Nhập mật mã nếu cuộc họp yêu cầu"
          class="w-full px-3.5 py-2.5 rounded-xl bg-slate-900/90 border border-slate-700 text-white placeholder-slate-500 focus:outline-none focus:border-blue-500 focus:ring-1 focus:ring-blue-500 text-sm transition-colors"
        />
      </div>

      <div class="pt-2 border-t border-slate-800 space-y-2">
        <label class="flex items-center gap-2.5 cursor-pointer text-xs text-slate-300">
          <input
            type="checkbox"
            v-model="mediaStore.isAudioEnabled"
            class="w-4 h-4 rounded text-blue-600 bg-slate-800 border-slate-700 focus:ring-blue-500"
          />
          <span>Bật microphone khi vào phòng</span>
        </label>

        <label class="flex items-center gap-2.5 cursor-pointer text-xs text-slate-300">
          <input
            type="checkbox"
            v-model="mediaStore.isVideoEnabled"
            class="w-4 h-4 rounded text-blue-600 bg-slate-800 border-slate-700 focus:ring-blue-500"
          />
          <span>Bật camera khi vào phòng</span>
        </label>
      </div>
    </form>

    <template #footer>
      <button
        type="button"
        @click="$emit('close')"
        class="px-4 py-2 rounded-xl text-sm font-medium text-slate-300 hover:bg-slate-800 transition-colors"
      >
        Hủy
      </button>
      <button
        type="button"
        @click="handleJoin"
        class="inline-flex items-center gap-2 px-5 py-2 rounded-xl text-sm font-medium bg-blue-600 hover:bg-blue-500 text-white transition-all"
      >
        <span>Tham gia</span>
      </button>
    </template>
  </Modal>
</template>

<script setup lang="ts">
import { ref, watch } from 'vue'
import { useRouter } from 'vue-router'
import Modal from '@/components/common/Modal.vue'
import { useAuthStore } from '@/stores/auth'
import { useMediaStore } from '@/stores/media'
import { useToast } from '@/composables/useToast'

const props = defineProps<{
  isOpen: boolean
  initialCode?: string
}>()

const emit = defineEmits<{
  (e: 'close'): void
}>()

const router = useRouter()
const authStore = useAuthStore()
const mediaStore = useMediaStore()
const toast = useToast()

const meetingCode = ref('')
const displayName = ref('')
const password = ref('')

watch(
  () => props.isOpen,
  (open) => {
    if (open) {
      meetingCode.value = props.initialCode || ''
      displayName.value = authStore.user?.name || ''
      password.value = ''
    }
  }
)

const handleJoin = () => {
  const code = meetingCode.value.trim()
  if (!code) {
    toast.error('Vui lòng nhập ID hoặc mã cuộc họp')
    return
  }
  if (!displayName.value.trim()) {
    toast.error('Vui lòng nhập tên hiển thị')
    return
  }

  emit('close')
  // Navigate to join preview page with query params
  router.push({
    path: `/join/${encodeURIComponent(code)}`,
    query: {
      name: displayName.value.trim(),
      ...(password.value ? { pwd: password.value } : {}),
    },
  })
}
</script>
