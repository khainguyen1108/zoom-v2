<template>
  <Modal :is-open="isOpen" title="Cài đặt cuộc họp" max-width="lg" @close="$emit('close')">
    <div class="space-y-6">
      <!-- Tabs -->
      <div class="flex border-b border-slate-800 gap-4">
        <button
          v-for="tab in tabs"
          :key="tab.id"
          @click="activeTab = tab.id"
          class="pb-2.5 text-xs font-semibold uppercase tracking-wider transition-colors relative"
          :class="activeTab === tab.id ? 'text-blue-400' : 'text-slate-400 hover:text-slate-200'"
        >
          {{ tab.label }}
          <span
            v-if="activeTab === tab.id"
            class="absolute bottom-0 left-0 right-0 h-0.5 bg-blue-500 rounded-full"
          ></span>
        </button>
      </div>

      <!-- Audio Tab -->
      <div v-if="activeTab === 'audio'" class="space-y-4 text-xs">
        <div>
          <label class="block font-semibold text-slate-300 mb-1.5">Microphone (Thiết bị thu âm)</label>
          <select
            v-model="mediaStore.selectedAudioInputId"
            class="w-full px-3 py-2 rounded-xl bg-slate-900 border border-slate-700 text-white focus:outline-none focus:border-blue-500"
          >
            <option
              v-for="d in mediaStore.audioInputDevices"
              :key="d.deviceId"
              :value="d.deviceId"
            >
              {{ d.label }}
            </option>
          </select>
        </div>

        <div>
          <label class="block font-semibold text-slate-300 mb-1.5">Loa / Tai nghe (Thiết bị phát âm)</label>
          <select
            v-model="mediaStore.selectedAudioOutputId"
            class="w-full px-3 py-2 rounded-xl bg-slate-900 border border-slate-700 text-white focus:outline-none focus:border-blue-500"
          >
            <option
              v-for="d in mediaStore.audioOutputDevices"
              :key="d.deviceId"
              :value="d.deviceId"
            >
              {{ d.label }}
            </option>
          </select>
        </div>
      </div>

      <!-- Video Tab -->
      <div v-else-if="activeTab === 'video'" class="space-y-4 text-xs">
        <div>
          <label class="block font-semibold text-slate-300 mb-1.5">Camera</label>
          <select
            v-model="mediaStore.selectedVideoInputId"
            class="w-full px-3 py-2 rounded-xl bg-slate-900 border border-slate-700 text-white focus:outline-none focus:border-blue-500"
          >
            <option
              v-for="d in mediaStore.videoInputDevices"
              :key="d.deviceId"
              :value="d.deviceId"
            >
              {{ d.label }}
            </option>
          </select>
        </div>
      </div>

      <!-- Meeting Info Tab -->
      <div v-else-if="activeTab === 'info'" class="space-y-3 text-xs">
        <div class="p-3 rounded-xl bg-slate-900/80 border border-slate-800 space-y-2">
          <div>
            <span class="text-slate-400">Tên phòng:</span>
            <p class="font-bold text-white text-sm mt-0.5">{{ meetingTitle }}</p>
          </div>
          <div>
            <span class="text-slate-400">Mã ID cuộc họp:</span>
            <p class="font-mono text-blue-400 font-bold text-sm mt-0.5">{{ meetingCode }}</p>
          </div>
        </div>
      </div>
    </div>

    <template #footer>
      <button
        type="button"
        @click="$emit('close')"
        class="px-5 py-2 rounded-xl bg-blue-600 hover:bg-blue-500 text-white text-xs font-semibold transition-colors"
      >
        Đóng
      </button>
    </template>
  </Modal>
</template>

<script setup lang="ts">
import { ref } from 'vue'
import Modal from '@/components/common/Modal.vue'
import { useMediaStore } from '@/stores/media'

defineProps<{
  isOpen: boolean
  meetingTitle?: string
  meetingCode?: string
}>()

defineEmits<{
  (e: 'close'): void
}>()

const mediaStore = useMediaStore()
const activeTab = ref<'audio' | 'video' | 'info'>('audio')

const tabs = [
  { id: 'audio' as const, label: 'Âm thanh' },
  { id: 'video' as const, label: 'Hình ảnh' },
  { id: 'info' as const, label: 'Thông tin phòng' },
]
</script>
