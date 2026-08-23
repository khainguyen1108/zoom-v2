<template>
  <div class="fixed top-5 right-5 z-50 flex flex-col gap-2 max-w-sm w-full pointer-events-none">
    <transition-group
      enter-active-class="transform ease-out duration-300 transition"
      enter-from-class="translate-y-2 opacity-0 sm:translate-y-0 sm:translate-x-2"
      enter-to-class="translate-y-0 opacity-100 sm:translate-x-0"
      leave-active-class="transition ease-in duration-100"
      leave-from-class="opacity-100"
      leave-to-class="opacity-0"
    >
      <div
        v-for="toast in toasts"
        :key="toast.id"
        class="pointer-events-auto p-4 rounded-xl shadow-2xl border flex items-start gap-3 text-sm backdrop-blur-md"
        :class="getToastClasses(toast.type)"
      >
        <div class="shrink-0 mt-0.5">
          <CheckCircle2 v-if="toast.type === 'success'" class="w-5 h-5 text-emerald-400" />
          <AlertCircle v-else-if="toast.type === 'error'" class="w-5 h-5 text-red-400" />
          <AlertTriangle v-else-if="toast.type === 'warning'" class="w-5 h-5 text-amber-400" />
          <Info v-else class="w-5 h-5 text-blue-400" />
        </div>
        <div class="flex-1 min-w-0">
          <p v-if="toast.title" class="font-semibold text-slate-100 mb-0.5">{{ toast.title }}</p>
          <p class="text-slate-300 text-xs leading-relaxed break-words">{{ toast.message }}</p>
        </div>
        <button
          @click="remove(toast.id)"
          class="shrink-0 text-slate-400 hover:text-slate-200 transition-colors p-0.5 rounded-lg hover:bg-white/10"
        >
          <X class="w-4 h-4" />
        </button>
      </div>
    </transition-group>
  </div>
</template>

<script setup lang="ts">
import { useToast, type ToastType } from '@/composables/useToast'
import { CheckCircle2, AlertCircle, AlertTriangle, Info, X } from 'lucide-vue-next'

const { toasts, remove } = useToast()

const getToastClasses = (type: ToastType) => {
  switch (type) {
    case 'success':
      return 'bg-emerald-950/90 border-emerald-500/40 text-emerald-100'
    case 'error':
      return 'bg-red-950/90 border-red-500/40 text-red-100'
    case 'warning':
      return 'bg-amber-950/90 border-amber-500/40 text-amber-100'
    case 'info':
    default:
      return 'bg-slate-900/90 border-blue-500/40 text-slate-100'
  }
}
</script>
