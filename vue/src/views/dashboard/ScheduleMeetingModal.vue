<template>
  <Modal :is-open="isOpen" :title="editMeeting ? 'Chỉnh sửa cuộc họp' : 'Lên lịch cuộc họp'" max-width="lg" @close="$emit('close')">
    <form @submit.prevent="handleSubmit" class="space-y-4">
      <!-- Title -->
      <div>
        <label class="block text-xs font-semibold text-slate-300 uppercase tracking-wider mb-1.5">
          Chủ đề cuộc họp <span class="text-red-400">*</span>
        </label>
        <input
          v-model="form.title"
          type="text"
          required
          placeholder="Ví dụ: Họp báo cáo tiến độ tuần"
          class="w-full px-3.5 py-2.5 rounded-xl bg-slate-900/90 border border-slate-700 text-white placeholder-slate-500 focus:outline-none focus:border-blue-500 focus:ring-1 focus:ring-blue-500 text-sm transition-colors"
        />
      </div>

      <!-- Date & Time + Duration -->
      <div class="grid grid-cols-1 sm:grid-cols-2 gap-3">
        <div>
          <label class="block text-xs font-semibold text-slate-300 uppercase tracking-wider mb-1.5">
            Thời gian bắt đầu
          </label>
          <input
            v-model="form.scheduledAt"
            type="datetime-local"
            class="w-full px-3.5 py-2.5 rounded-xl bg-slate-900/90 border border-slate-700 text-white text-sm focus:outline-none focus:border-blue-500 focus:ring-1 focus:ring-blue-500 transition-colors"
          />
        </div>
        <div>
          <label class="block text-xs font-semibold text-slate-300 uppercase tracking-wider mb-1.5">
            Thời lượng (phút)
          </label>
          <input
            v-model.number="form.durationMinutes"
            type="number"
            min="15"
            max="1440"
            step="15"
            class="w-full px-3.5 py-2.5 rounded-xl bg-slate-900/90 border border-slate-700 text-white text-sm focus:outline-none focus:border-blue-500 focus:ring-1 focus:ring-blue-500 transition-colors"
          />
        </div>
      </div>

      <!-- Password -->
      <div>
        <label class="block text-xs font-semibold text-slate-300 uppercase tracking-wider mb-1.5">
          Mật khẩu phòng (tùy chọn)
        </label>
        <input
          v-model="form.password"
          type="text"
          placeholder="Để trống nếu không yêu cầu mật khẩu"
          class="w-full px-3.5 py-2.5 rounded-xl bg-slate-900/90 border border-slate-700 text-white placeholder-slate-500 focus:outline-none focus:border-blue-500 focus:ring-1 focus:ring-blue-500 text-sm transition-colors"
        />
      </div>

      <!-- Security & Permissions Settings Accordion/List -->
      <div class="pt-2 border-t border-slate-800 space-y-3">
        <h4 class="text-xs font-bold text-slate-400 uppercase tracking-wider">Cấu hình & Quyền hạn</h4>

        <div class="grid grid-cols-1 sm:grid-cols-2 gap-2.5">
          <!-- Waiting Room -->
          <label class="flex items-center gap-2.5 p-3 rounded-xl bg-slate-900/60 border border-slate-800 hover:border-slate-700 cursor-pointer transition-colors">
            <input
              type="checkbox"
              v-model="form.waitingRoomEnabled"
              class="w-4 h-4 rounded text-blue-600 bg-slate-800 border-slate-700 focus:ring-blue-500"
            />
            <div class="text-xs">
              <p class="font-medium text-slate-200">Phòng chờ (Waiting Room)</p>
              <p class="text-slate-400">Host duyệt trước khi vào</p>
            </div>
          </label>

          <!-- Join before Host -->
          <label class="flex items-center gap-2.5 p-3 rounded-xl bg-slate-900/60 border border-slate-800 hover:border-slate-700 cursor-pointer transition-colors">
            <input
              type="checkbox"
              v-model="form.joinBeforeHost"
              class="w-4 h-4 rounded text-blue-600 bg-slate-800 border-slate-700 focus:ring-blue-500"
            />
            <div class="text-xs">
              <p class="font-medium text-slate-200">Vào trước Host</p>
              <p class="text-slate-400">Cho phép vào trước khi Host mở</p>
            </div>
          </label>

          <!-- Mute on Entry -->
          <label class="flex items-center gap-2.5 p-3 rounded-xl bg-slate-900/60 border border-slate-800 hover:border-slate-700 cursor-pointer transition-colors">
            <input
              type="checkbox"
              v-model="form.muteOnEntry"
              class="w-4 h-4 rounded text-blue-600 bg-slate-800 border-slate-700 focus:ring-blue-500"
            />
            <div class="text-xs">
              <p class="font-medium text-slate-200">Tắt mic khi vào</p>
              <p class="text-slate-400">Mute microphone mặc định</p>
            </div>
          </label>

          <!-- Video on Entry -->
          <label class="flex items-center gap-2.5 p-3 rounded-xl bg-slate-900/60 border border-slate-800 hover:border-slate-700 cursor-pointer transition-colors">
            <input
              type="checkbox"
              v-model="form.videoOnEntry"
              class="w-4 h-4 rounded text-blue-600 bg-slate-800 border-slate-700 focus:ring-blue-500"
            />
            <div class="text-xs">
              <p class="font-medium text-slate-200">Bật camera khi vào</p>
              <p class="text-slate-400">Tự động bật camera</p>
            </div>
          </label>

          <!-- Screen share -->
          <label class="flex items-center gap-2.5 p-3 rounded-xl bg-slate-900/60 border border-slate-800 hover:border-slate-700 cursor-pointer transition-colors">
            <input
              type="checkbox"
              v-model="form.allowScreenShare"
              class="w-4 h-4 rounded text-blue-600 bg-slate-800 border-slate-700 focus:ring-blue-500"
            />
            <div class="text-xs">
              <p class="font-medium text-slate-200">Chia sẻ màn hình</p>
              <p class="text-slate-400">Cho phép người tham gia share</p>
            </div>
          </label>

          <!-- Max participants -->
          <div class="p-3 rounded-xl bg-slate-900/60 border border-slate-800">
            <label class="block text-xs font-medium text-slate-200 mb-1">Số lượng tối đa</label>
            <input
              v-model.number="form.maxParticipants"
              type="number"
              min="2"
              max="500"
              class="w-full px-2.5 py-1 rounded bg-slate-800 border border-slate-700 text-white text-xs"
            />
          </div>
        </div>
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
        :disabled="isSubmitting"
        @click="handleSubmit"
        class="inline-flex items-center gap-2 px-5 py-2 rounded-xl text-sm font-medium bg-blue-600 hover:bg-blue-500 text-white transition-all disabled:opacity-50"
      >
        <span v-if="isSubmitting" class="w-4 h-4 border-2 border-white/30 border-t-white rounded-full animate-spin"></span>
        <span>{{ editMeeting ? 'Lưu thay đổi' : 'Tạo lịch họp' }}</span>
      </button>
    </template>
  </Modal>
</template>

<script setup lang="ts">
import { ref, watch } from 'vue'
import Modal from '@/components/common/Modal.vue'
import { useMeetingStore } from '@/stores/meeting'
import { useToast } from '@/composables/useToast'
import type { CreateMeetingRequest, MeetingResponse } from '@/types/meeting'

const props = defineProps<{
  isOpen: boolean
  editMeeting?: MeetingResponse | null
}>()

const emit = defineEmits<{
  (e: 'close'): void
  (e: 'saved', meeting: MeetingResponse): void
}>()

const meetingStore = useMeetingStore()
const toast = useToast()
const isSubmitting = ref(false)

const getInitialForm = () => {
  const now = new Date()
  now.setMinutes(Math.ceil(now.getMinutes() / 15) * 15, 0, 0)
  const localIso = new Date(now.getTime() - now.getTimezoneOffset() * 60000).toISOString().slice(0, 16)

  return {
    title: '',
    scheduledAt: localIso,
    durationMinutes: 60,
    waitingRoomEnabled: true,
    joinBeforeHost: false,
    password: '',
    muteOnEntry: true,
    videoOnEntry: false,
    allowScreenShare: true,
    allowRecording: true,
    maxParticipants: 100,
  }
}

const form = ref(getInitialForm())

watch(
  () => props.isOpen,
  (open) => {
    if (open) {
      if (props.editMeeting) {
        const m = props.editMeeting
        form.value = {
          title: m.title,
          scheduledAt: m.scheduledAt ? new Date(new Date(m.scheduledAt).getTime() - new Date().getTimezoneOffset() * 60000).toISOString().slice(0, 16) : '',
          durationMinutes: m.durationMinutes || 60,
          waitingRoomEnabled: m.waitingRoomEnabled ?? true,
          joinBeforeHost: m.joinBeforeHost ?? false,
          password: '',
          muteOnEntry: m.muteOnEntry ?? true,
          videoOnEntry: m.videoOnEntry ?? false,
          allowScreenShare: m.allowScreenShare ?? true,
          allowRecording: m.allowRecording ?? true,
          maxParticipants: m.maxParticipants ?? 100,
        }
      } else {
        form.value = getInitialForm()
      }
    }
  }
)

const handleSubmit = async () => {
  if (!form.value.title.trim()) {
    toast.error('Vui lòng nhập chủ đề cuộc họp')
    return
  }

  try {
    isSubmitting.value = true
    const payload: CreateMeetingRequest = {
      title: form.value.title.trim(),
      scheduledAt: form.value.scheduledAt ? new Date(form.value.scheduledAt).toISOString() : new Date().toISOString(),
      durationMinutes: form.value.durationMinutes,
      waitingRoomEnabled: form.value.waitingRoomEnabled,
      joinBeforeHost: form.value.joinBeforeHost,
      password: form.value.password ? form.value.password.trim() : undefined,
      muteOnEntry: form.value.muteOnEntry,
      videoOnEntry: form.value.videoOnEntry,
      allowScreenShare: form.value.allowScreenShare,
      allowRecording: form.value.allowRecording,
      maxParticipants: form.value.maxParticipants,
    }

    let result: MeetingResponse
    if (props.editMeeting) {
      result = await meetingStore.updateMeeting(props.editMeeting.id, payload)
      toast.success('Đã cập nhật cuộc họp thành công')
    } else {
      result = await meetingStore.createMeeting(payload)
      toast.success('Đã lên lịch cuộc họp thành công')
    }

    emit('saved', result)
    emit('close')
  } catch (err) {
    toast.error(err instanceof Error ? err.message : 'Có lỗi xảy ra')
  } finally {
    isSubmitting.value = false
  }
}
</script>
