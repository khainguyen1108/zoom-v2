<template>
  <div class="w-80 h-full bg-[#161a22] border-l border-slate-800 flex flex-col z-30 select-none">
    <!-- Header -->
    <div class="p-4 border-b border-slate-800 flex items-center justify-between">
      <div class="flex items-center gap-2">
        <MessageSquare class="w-5 h-5 text-blue-400" />
        <h3 class="font-bold text-sm text-white">Tin nhắn cuộc họp</h3>
      </div>
      <button
        @click="$emit('close')"
        class="text-slate-400 hover:text-white p-1 rounded-lg hover:bg-slate-800 transition-colors"
      >
        <X class="w-4 h-4" />
      </button>
    </div>

    <!-- Messages Container -->
    <div ref="messagesContainerRef" class="flex-1 overflow-y-auto p-4 space-y-3">
      <div v-if="messages.length === 0" class="h-full flex flex-col items-center justify-center text-center text-slate-500">
        <MessageSquare class="w-8 h-8 mb-2 opacity-50" />
        <p class="text-xs">Chưa có tin nhắn nào</p>
        <p class="text-[11px] text-slate-600 mt-0.5">Gửi tin nhắn đầu tiên cho mọi người!</p>
      </div>

      <div
        v-for="msg in messages"
        :key="msg.id"
        class="flex flex-col text-xs"
        :class="msg.isLocal ? 'items-end' : 'items-start'"
      >
        <div class="flex items-center gap-1.5 mb-1 px-1">
          <span class="font-semibold text-slate-300">{{ msg.senderName }}</span>
          <span class="text-[10px] text-slate-500">{{ formatTime(msg.timestamp) }}</span>
        </div>
        <div
          class="p-3 rounded-2xl max-w-[85%] break-words leading-relaxed"
          :class="msg.isLocal ? 'bg-blue-600 text-white rounded-tr-sm' : 'bg-slate-800 text-slate-200 rounded-tl-sm border border-slate-700'"
        >
          {{ msg.message }}
        </div>
      </div>
    </div>

    <!-- Input Form -->
    <div class="p-3 border-t border-slate-800 bg-[#12161f]/60">
      <form @submit.prevent="handleSend" class="flex items-center gap-2">
        <input
          v-model="inputMessage"
          type="text"
          placeholder="Nhập tin nhắn..."
          class="flex-1 px-3.5 py-2 rounded-xl bg-slate-900 border border-slate-700 text-white text-xs placeholder-slate-500 focus:outline-none focus:border-blue-500 transition-colors"
        />
        <button
          type="submit"
          :disabled="!inputMessage.trim()"
          class="p-2 rounded-xl bg-blue-600 hover:bg-blue-500 text-white disabled:opacity-40 transition-all shrink-0"
        >
          <Send class="w-4 h-4" />
        </button>
      </form>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, watch, nextTick } from 'vue'
import type { ChatMessage } from '@/composables/useLiveKit'
import { MessageSquare, X, Send } from 'lucide-vue-next'

const props = defineProps<{
  messages: ChatMessage[]
}>()

const emit = defineEmits<{
  (e: 'close'): void
  (e: 'send', text: string): void
}>()

const inputMessage = ref('')
const messagesContainerRef = ref<HTMLElement | null>(null)

const scrollToBottom = () => {
  nextTick(() => {
    if (messagesContainerRef.value) {
      messagesContainerRef.value.scrollTop = messagesContainerRef.value.scrollHeight
    }
  })
}

watch(
  () => props.messages.length,
  () => {
    scrollToBottom()
  }
)

const formatTime = (ts: number) => {
  return new Date(ts).toLocaleTimeString('vi-VN', { hour: '2-digit', minute: '2-digit' })
}

const handleSend = () => {
  if (!inputMessage.value.trim()) return
  emit('send', inputMessage.value.trim())
  inputMessage.value = ''
  scrollToBottom()
}
</script>
