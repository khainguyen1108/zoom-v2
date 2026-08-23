<template>
  <header class="sticky top-0 z-40 w-full border-b border-slate-800/80 bg-[#12161a]/90 backdrop-blur-md">
    <div class="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8 h-16 flex items-center justify-between">
      <!-- Brand & Nav Links -->
      <div class="flex items-center gap-8">
        <router-link to="/dashboard" class="flex items-center gap-2.5 group">
          <div class="w-9 h-9 rounded-xl bg-blue-600 flex items-center justify-center shadow-lg shadow-blue-500/20 group-hover:bg-blue-500 transition-colors">
            <Video class="w-5 h-5 text-white" />
          </div>
          <span class="font-bold text-lg text-white tracking-tight flex items-center gap-1.5">
            Zoom <span class="text-xs font-medium px-1.5 py-0.5 rounded bg-blue-500/20 text-blue-400">Clone</span>
          </span>
        </router-link>

        <nav class="hidden md:flex items-center gap-1">
          <router-link
            to="/dashboard"
            class="px-3.5 py-2 rounded-lg text-sm font-medium transition-colors"
            :class="$route.path === '/dashboard' ? 'bg-slate-800 text-white' : 'text-slate-400 hover:text-slate-200 hover:bg-slate-800/50'"
          >
            Trang chủ
          </router-link>
          <router-link
            to="/meetings"
            class="px-3.5 py-2 rounded-lg text-sm font-medium transition-colors"
            :class="$route.path === '/meetings' ? 'bg-slate-800 text-white' : 'text-slate-400 hover:text-slate-200 hover:bg-slate-800/50'"
          >
            Cuộc họp của tôi
          </router-link>
        </nav>
      </div>

      <!-- Actions & User Profile -->
      <div class="flex items-center gap-3">
        <button
          @click="$emit('open-join')"
          class="hidden sm:inline-flex items-center gap-2 px-3.5 py-2 rounded-xl text-sm font-medium bg-slate-800 hover:bg-slate-700 text-slate-200 border border-slate-700 transition-all hover:border-slate-600"
        >
          <PlusCircle class="w-4 h-4 text-blue-400" />
          <span>Tham gia</span>
        </button>

        <button
          @click="$emit('open-create')"
          class="inline-flex items-center gap-2 px-4 py-2 rounded-xl text-sm font-medium bg-blue-600 hover:bg-blue-500 text-white shadow-lg shadow-blue-600/20 transition-all hover:scale-[1.02] active:scale-[0.98]"
        >
          <Video class="w-4 h-4" />
          <span>Cuộc họp mới</span>
        </button>

        <!-- User Menu -->
        <div class="relative ml-2" ref="menuRef">
          <button
            @click="isMenuOpen = !isMenuOpen"
            class="flex items-center gap-2.5 p-1.5 rounded-xl hover:bg-slate-800/70 border border-transparent hover:border-slate-700/60 transition-all"
          >
            <div class="w-8 h-8 rounded-lg bg-gradient-to-tr from-blue-600 to-indigo-500 flex items-center justify-center text-white font-semibold text-xs uppercase shadow-inner">
              {{ userInitials }}
            </div>
            <span class="hidden md:block text-sm font-medium text-slate-200 max-w-[120px] truncate">
              {{ authStore.user?.name || 'Tài khoản' }}
            </span>
            <ChevronDown class="w-4 h-4 text-slate-400 transition-transform" :class="{ 'rotate-180': isMenuOpen }" />
          </button>

          <!-- Dropdown -->
          <transition
            enter-active-class="transition duration-150 ease-out"
            enter-from-class="opacity-0 scale-95 translate-y-1"
            enter-to-class="opacity-100 scale-100 translate-y-0"
            leave-active-class="transition duration-100 ease-in"
            leave-from-class="opacity-100 scale-100 translate-y-0"
            leave-to-class="opacity-0 scale-95 translate-y-1"
          >
            <div
              v-if="isMenuOpen"
              class="absolute right-0 mt-2 w-64 rounded-2xl bg-[#1a1f26] border border-slate-700/70 shadow-2xl p-2 z-50 text-sm backdrop-blur-xl"
            >
              <div class="px-3 py-2.5 border-b border-slate-700/60">
                <p class="font-semibold text-white truncate">{{ authStore.user?.name }}</p>
                <p class="text-xs text-slate-400 truncate mt-0.5">{{ authStore.user?.email }}</p>
              </div>

              <div class="py-1">
                <router-link
                  to="/meetings"
                  @click="isMenuOpen = false"
                  class="flex items-center gap-2.5 px-3 py-2 rounded-xl text-slate-300 hover:text-white hover:bg-slate-800 transition-colors"
                >
                  <Calendar class="w-4 h-4 text-slate-400" />
                  <span>Lịch họp của tôi</span>
                </router-link>
              </div>

              <div class="pt-1 border-t border-slate-700/60">
                <button
                  @click="handleLogout"
                  class="w-full flex items-center gap-2.5 px-3 py-2 rounded-xl text-red-400 hover:text-red-300 hover:bg-red-500/10 transition-colors"
                >
                  <LogOut class="w-4 h-4" />
                  <span>Đăng xuất</span>
                </button>
              </div>
            </div>
          </transition>
        </div>
      </div>
    </div>
  </header>
</template>

<script setup lang="ts">
import { ref, computed, onMounted, onUnmounted } from 'vue'
import { useRouter } from 'vue-router'
import { useAuthStore } from '@/stores/auth'
import { useToast } from '@/composables/useToast'
import { Video, PlusCircle, ChevronDown, Calendar, LogOut } from 'lucide-vue-next'

defineEmits<{
  (e: 'open-create'): void
  (e: 'open-join'): void
}>()

const authStore = useAuthStore()
const router = useRouter()
const toast = useToast()

const isMenuOpen = ref(false)
const menuRef = ref<HTMLElement | null>(null)

const userInitials = computed(() => {
  const name = authStore.user?.name || ''
  if (!name) return 'U'
  const parts = name.trim().split(' ')
  if (parts.length >= 2) {
    return (parts[0][0] + parts[parts.length - 1][0]).toUpperCase()
  }
  return name.slice(0, 2).toUpperCase()
})

const handleClickOutside = (e: MouseEvent) => {
  if (menuRef.value && !menuRef.value.contains(e.target as Node)) {
    isMenuOpen.value = false
  }
}

onMounted(() => {
  document.addEventListener('click', handleClickOutside)
})

onUnmounted(() => {
  document.removeEventListener('click', handleClickOutside)
})

const handleLogout = async () => {
  isMenuOpen.value = false
  await authStore.logout()
  toast.success('Đã đăng xuất tài khoản')
  router.push('/login')
}
</script>
