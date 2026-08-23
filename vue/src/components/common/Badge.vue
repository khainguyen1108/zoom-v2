<template>
  <span
    class="inline-flex items-center gap-1.5 px-2.5 py-0.5 rounded-full text-xs font-medium"
    :class="variantClasses"
  >
    <span v-if="dot" class="w-1.5 h-1.5 rounded-full" :class="dotClass"></span>
    <slot>{{ label }}</slot>
  </span>
</template>

<script setup lang="ts">
import { computed } from 'vue'
import type { MeetingStatus } from '@/types/meeting'

const props = defineProps<{
  status?: MeetingStatus
  variant?: 'primary' | 'success' | 'warning' | 'danger' | 'neutral'
  label?: string
  dot?: boolean
}>()

const computedVariant = computed(() => {
  if (props.variant) return props.variant
  if (props.status) {
    switch (props.status) {
      case 'LIVE':
        return 'success'
      case 'SCHEDULED':
        return 'primary'
      case 'LOCKED':
        return 'warning'
      case 'ENDED':
      case 'CANCELLED':
        return 'neutral'
    }
  }
  return 'neutral'
})

const variantClasses = computed(() => {
  switch (computedVariant.value) {
    case 'success':
      return 'bg-emerald-500/10 text-emerald-400 border border-emerald-500/20'
    case 'primary':
      return 'bg-blue-500/10 text-blue-400 border border-blue-500/20'
    case 'warning':
      return 'bg-amber-500/10 text-amber-400 border border-amber-500/20'
    case 'danger':
      return 'bg-red-500/10 text-red-400 border border-red-500/20'
    case 'neutral':
    default:
      return 'bg-slate-800 text-slate-400 border border-slate-700'
  }
})

const dotClass = computed(() => {
  switch (computedVariant.value) {
    case 'success':
      return 'bg-emerald-400 animate-pulse'
    case 'primary':
      return 'bg-blue-400'
    case 'warning':
      return 'bg-amber-400'
    case 'danger':
      return 'bg-red-400'
    case 'neutral':
    default:
      return 'bg-slate-400'
  }
})
</script>
