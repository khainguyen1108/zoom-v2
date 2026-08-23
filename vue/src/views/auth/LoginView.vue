<template>
  <div class="min-h-screen flex items-center justify-center p-4 bg-gradient-to-br from-[#0c1015] via-[#12161f] to-[#0c1015]">
    <div class="w-full max-w-md">
      <!-- Logo Header -->
      <div class="text-center mb-8">
        <div class="inline-flex items-center justify-center w-14 h-14 rounded-2xl bg-blue-600 shadow-xl shadow-blue-500/25 mb-4 animate-scale-in">
          <Video class="w-7 h-7 text-white" />
        </div>
        <h1 class="text-2xl font-bold text-white tracking-tight">Đăng nhập vào Zoom</h1>
        <p class="text-sm text-slate-400 mt-1.5">Nền tảng họp trực tuyến an toàn & chất lượng cao</p>
      </div>

      <!-- Login Form Card -->
      <div class="glass-panel p-8 rounded-3xl shadow-2xl border border-slate-800 animate-fade-in">
        <form @submit.prevent="handleLogin" class="space-y-4">
          <div>
            <label class="block text-xs font-semibold text-slate-300 uppercase tracking-wider mb-1.5">
              Địa chỉ Email
            </label>
            <div class="relative">
              <input
                v-model="email"
                type="email"
                required
                autocomplete="email"
                placeholder="name@example.com"
                class="w-full pl-10 pr-4 py-2.5 rounded-xl bg-slate-900/80 border border-slate-700 text-white placeholder-slate-500 focus:outline-none focus:border-blue-500 focus:ring-1 focus:ring-blue-500 text-sm transition-colors"
              />
              <Mail class="w-4 h-4 text-slate-500 absolute left-3.5 top-3.5" />
            </div>
          </div>

          <div>
            <div class="flex items-center justify-between mb-1.5">
              <label class="block text-xs font-semibold text-slate-300 uppercase tracking-wider">
                Mật khẩu
              </label>
            </div>
            <div class="relative">
              <input
                v-model="password"
                :type="showPassword ? 'text' : 'password'"
                required
                autocomplete="current-password"
                placeholder="••••••••"
                class="w-full pl-10 pr-10 py-2.5 rounded-xl bg-slate-900/80 border border-slate-700 text-white placeholder-slate-500 focus:outline-none focus:border-blue-500 focus:ring-1 focus:ring-blue-500 text-sm transition-colors"
              />
              <Lock class="w-4 h-4 text-slate-500 absolute left-3.5 top-3.5" />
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

          <div v-if="errorMessage" class="p-3 rounded-xl bg-red-500/10 border border-red-500/30 text-red-400 text-xs flex items-center gap-2">
            <AlertCircle class="w-4 h-4 shrink-0" />
            <span>{{ errorMessage }}</span>
          </div>

          <button
            type="submit"
            :disabled="isLoading"
            class="w-full py-3 rounded-xl bg-blue-600 hover:bg-blue-500 text-white font-medium text-sm shadow-lg shadow-blue-600/25 transition-all hover:scale-[1.01] active:scale-[0.99] disabled:opacity-50 flex items-center justify-center gap-2 mt-2"
          >
            <span v-if="isLoading" class="w-4 h-4 border-2 border-white/30 border-t-white rounded-full animate-spin"></span>
            <span v-else>Đăng nhập</span>
          </button>
        </form>

        <div class="mt-6 pt-6 border-t border-slate-800 text-center">
          <p class="text-xs text-slate-400">
            Chưa có tài khoản?
            <router-link to="/register" class="text-blue-400 hover:text-blue-300 font-semibold ml-1">
              Đăng ký miễn phí
            </router-link>
          </p>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { useAuthStore } from '@/stores/auth'
import { useToast } from '@/composables/useToast'
import { Video, Mail, Lock, Eye, EyeOff, AlertCircle } from 'lucide-vue-next'

const authStore = useAuthStore()
const router = useRouter()
const route = useRoute()
const toast = useToast()

const email = ref('')
const password = ref('')
const showPassword = ref(false)
const isLoading = ref(false)
const errorMessage = ref('')

const handleLogin = async () => {
  try {
    isLoading.value = true
    errorMessage.value = ''
    await authStore.login({
      email: email.value.trim(),
      password: password.value,
    })
    toast.success('Đăng nhập thành công')
    const redirect = (route.query.redirect as string) || '/dashboard'
    router.push(redirect)
  } catch (err) {
    errorMessage.value = err instanceof Error ? err.message : 'Đăng nhập thất bại'
  } finally {
    isLoading.value = false
  }
}
</script>
