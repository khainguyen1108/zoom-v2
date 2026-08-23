<template>
  <Modal :is-open="isOpen" title="Bắt đầu cuộc họp tức thì" max-width="md" @close="$emit('close')">
    <div class="space-y-4">
      <!-- Meeting Title -->
      <div>
        <label class="block text-xs font-semibold text-slate-300 uppercase tracking-wider mb-1.5">
          Tên cuộc họp
        </label>
        <input
          v-model="title"
          type="text"
          placeholder="Cuộc họp tức thì"
          class="w-full px-3.5 py-2.5 rounded-xl bg-slate-900/90 border border-slate-700 text-white placeholder-slate-500 focus:outline-none focus:border-blue-500 focus:ring-1 focus:ring-blue-500 text-sm transition-colors"
        />
      </div>

      <!-- Meeting Password (Raw Pass) -->
      <div>
        <label class="block text-xs font-semibold text-slate-300 uppercase tracking-wider mb-1.5">
          Mật khẩu phòng họp (tùy chọn)
        </label>
        <div class="relative">
          <input
            v-model="password"
            :type="showPassword ? 'text' : 'password'"
            placeholder="Để trống nếu không đặt mật khẩu"
            class="w-full pl-3.5 pr-10 py-2.5 rounded-xl bg-slate-900/90 border border-slate-700 text-white placeholder-slate-500 focus:outline-none focus:border-blue-500 focus:ring-1 focus:ring-blue-500 text-sm transition-colors"
          />
          <button
            type="button"
            @click="showPassword = !showPassword"
            class="absolute right-3 top-3 text-slate-500 hover:text-slate-300 transition-colors"
          >
            <EyeOff v-if="showPassword" class="w-4 h-4" />
            <Eye v-else class="w-4 h-4" />
          </button>
        </div>
      </div>

      <!-- Settings Toggles -->
      <div class="space-y-2 pt-2 border-t border-slate-800">
        <label class="flex items-center gap-2.5 cursor-pointer text-xs text-slate-300">
          <input
            type="checkbox"
            v-model="waitingRoom"
            class="w-4 h-4 rounded text-blue-600 bg-slate-800 border-slate-700 focus:ring-blue-500"
          />
          <span>Bật phòng chờ (Waiting Room)</span>
        </label>

        <label class="flex items-center gap-2.5 cursor-pointer text-xs text-slate-300">
          <input
            type="checkbox"
            v-model="mediaStore.isVideoEnabled"
            class="w-4 h-4 rounded text-blue-600 bg-slate-800 border-slate-700 focus:ring-blue-500"
          />
          <span>Bật camera của tôi khi vào</span>
        </label>

        <label class="flex items-center gap-2.5 cursor-pointer text-xs text-slate-300">
          <input
            type="checkbox"
            v-model="mediaStore.isAudioEnabled"
            class="w-4 h-4 rounded text-blue-600 bg-slate-800 border-slate-700 focus:ring-blue-500"
          />
          <span>Bật microphone của tôi khi vào</span>
        </label>
      </div>
    </div>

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
        :disabled="isCreating"
        @click="handleCreateInstant"
        class="inline-flex items-center gap-2 px-5 py-2 rounded-xl text-sm font-medium bg-blue-600 hover:bg-blue-500 text-white transition-all disabled:opacity-50"
      >
        <span v-if="isCreating" class="w-4 h-4 border-2 border-white/30 border-t-white rounded-full animate-spin"></span>
        <Video v-else class="w-4 h-4" />
        <span>Bắt đầu ngay</span>
      </button>
    </template>
  </Modal>
</template>

<script setup lang="ts">
import { ref } from 'vue'
import { useRouter } from 'vue-router'
import Modal from '@/components/common/Modal.vue'
import { useMeetingStore } from '@/stores/meeting'
import { useAuthStore } from '@/stores/auth'
import { useMediaStore } from '@/stores/media'
import { useToast } from '@/composables/useToast'
import { Video, Eye, EyeOff } from 'lucide-vue-next'

defineProps<{
  isOpen: boolean
}>()

const emit = defineEmits<{
  (e: 'close'): void
}>()

const router = useRouter()
const meetingStore = useMeetingStore()
const authStore = useAuthStore()
const mediaStore = useMediaStore()
const toast = useToast()

const title = ref('Cuộc họp của tôi')
const password = ref('')
const showPassword = ref(false)
const waitingRoom = ref(false)
const isCreating = ref(false)

const handleCreateInstant = async () => {
  try {
    isCreating.value = true
    const meeting = await meetingStore.createMeeting({
      title: title.value || 'Cuộc họp tức thì',
      password: password.value ? password.value.trim() : undefined,
      waitingRoomEnabled: waitingRoom.value,
      joinBeforeHost: true,
      muteOnEntry: false,
      videoOnEntry: true,
      allowScreenShare: true,
      allowRecording: true,
      maxParticipants: 100,
    })

    // Start meeting as host
    await meetingStore.startMeeting(meeting.id)

    toast.success('Cuộc họp đã được khởi tạo')
    emit('close')

    // Navigate to Join view with prefilled password for host
    router.push({
      path: `/join/${meeting.meetingCode}`,
      query: {
        name: authStore.user?.name || 'Chủ phòng',
        ...(password.value ? { pwd: password.value.trim() } : {}),
      },
    })
  } catch (err) {
    toast.error(err instanceof Error ? err.message : 'Không thể khởi tạo cuộc họp')
  } finally {
    isCreating.value = false
  }
}
</script>
