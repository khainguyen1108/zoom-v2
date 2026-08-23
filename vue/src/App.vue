<template>
  <div class="min-h-screen bg-[#0e1217] text-slate-100 font-sans antialiased">
    <router-view />
    <ToastContainer />
  </div>
</template>

<script setup lang="ts">
import { onMounted } from 'vue'
import { useRouter } from 'vue-router'
import ToastContainer from '@/components/common/ToastContainer.vue'
import { useAuthStore } from '@/stores/auth'
import { useToast } from '@/composables/useToast'

const router = useRouter()
const authStore = useAuthStore()
const toast = useToast()

onMounted(() => {
  window.addEventListener('auth:expired', () => {
    authStore.clearAuth()
    toast.warning('Phiên đăng nhập đã hết hạn. Vui lòng đăng nhập lại.')
    router.push('/login')
  })
})
</script>
