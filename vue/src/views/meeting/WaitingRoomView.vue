<template>
  <div class="min-h-screen bg-gradient-to-br from-[#0c1015] via-[#12161f] to-[#0c1015] flex flex-col items-center justify-center p-4">
    <div class="glass-panel p-8 sm:p-10 rounded-3xl max-w-lg w-full text-center space-y-6 border border-slate-800 shadow-2xl animate-fade-in">
      <!-- Animated Hourglass/Clock Icon -->
      <div class="relative w-20 h-20 mx-auto">
        <div class="w-20 h-20 rounded-3xl bg-blue-600/10 border border-blue-500/30 flex items-center justify-center text-blue-400">
          <Hourglass class="w-10 h-10 animate-pulse" />
        </div>
        <div class="absolute -top-1 -right-1 w-5 h-5 bg-amber-500 rounded-full border-2 border-[#12161f] animate-ping"></div>
      </div>

      <div>
        <h2 class="text-xl sm:text-2xl font-bold text-white tracking-tight">
          Vui lòng đợi trong phòng chờ
        </h2>
        <p class="text-xs text-blue-400 font-mono mt-1 font-semibold">
          Cuộc họp: {{ meetingCode }}
        </p>
        <p class="text-sm text-slate-400 mt-3 leading-relaxed">
          Người chủ trì cuộc họp sẽ sớm cho phép bạn tham gia. Vui lòng giữ cửa sổ này mở.
        </p>
      </div>

      <!-- Spinner indicator -->
      <div class="flex items-center justify-center gap-2 text-xs text-slate-500">
        <span class="w-3.5 h-3.5 border-2 border-slate-500 border-t-blue-400 rounded-full animate-spin"></span>
        <span>Đang chờ người chủ trì phản hồi...</span>
      </div>

      <!-- Action Button -->
      <div class="pt-4 border-t border-slate-800">
        <button
          @click="handleLeave"
          class="px-6 py-2.5 rounded-xl bg-slate-800 hover:bg-slate-700 text-slate-300 hover:text-white text-xs font-semibold transition-colors"
        >
          Rời khỏi phòng chờ
        </button>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted, onUnmounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { meetingService } from '@/services/meeting.service'
import { useToast } from '@/composables/useToast'
import { Hourglass } from 'lucide-vue-next'

const route = useRoute()
const router = useRouter()
const toast = useToast()

const meetingCode = ref((route.params.meetingCode as string) || '')
const displayName = ref((route.query.name as string) || 'Người tham gia')
let pollInterval: number | null = null

const checkStatus = async () => {
  try {
    const response = await meetingService.joinMeeting(meetingCode.value, {
      displayName: displayName.value,
    })

    if (response.joinStatus === 'ADMITTED' && response.livekitToken) {
      sessionStorage.setItem(`meeting_${meetingCode.value}`, JSON.stringify(response))
      toast.success('Người chủ trì đã duyệt cho bạn vào phòng!')
      router.push(`/room/${meetingCode.value}`)
    }
  } catch {
    // Keep waiting
  }
}

onMounted(() => {
  pollInterval = window.setInterval(checkStatus, 3000)
})

onUnmounted(() => {
  if (pollInterval) clearInterval(pollInterval)
})

const handleLeave = () => {
  router.push('/dashboard')
}
</script>
