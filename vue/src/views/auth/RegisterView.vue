<template>
  <div class="min-h-screen flex items-center justify-center p-4 bg-gradient-to-br from-[#0c1015] via-[#12161f] to-[#0c1015]">
    <div class="w-full max-w-md">
      <!-- Logo Header -->
      <div class="text-center mb-8">
        <div class="inline-flex items-center justify-center w-14 h-14 rounded-2xl bg-blue-600 shadow-xl shadow-blue-500/25 mb-4 animate-scale-in">
          <Video class="w-7 h-7 text-white" />
        </div>
        <h1 class="text-2xl font-bold text-white tracking-tight">Tạo tài khoản Zoom mới</h1>
        <p class="text-sm text-slate-400 mt-1.5">Bắt đầu tổ chức các cuộc họp trực tuyến chuyên nghiệp</p>
      </div>

      <!-- Register Form Card -->
      <div class="glass-panel p-8 rounded-3xl shadow-2xl border border-slate-800 animate-fade-in">
        <form @submit.prevent="handleRegister" class="space-y-4">
          <!-- Full Name -->
          <div>
            <label class="block text-xs font-semibold text-slate-300 uppercase tracking-wider mb-1.5">
              Họ và tên <span class="text-red-400">*</span>
            </label>
            <div class="relative">
              <input
                v-model="fullName"
                type="text"
                required
                placeholder="Nguyễn Văn A"
                class="w-full pl-10 pr-4 py-2.5 rounded-xl bg-slate-900/80 border border-slate-700 text-white placeholder-slate-500 focus:outline-none focus:border-blue-500 focus:ring-1 focus:ring-blue-500 text-sm transition-colors"
              />
              <User class="w-4 h-4 text-slate-500 absolute left-3.5 top-3.5" />
            </div>
          </div>

          <!-- Email & Verification -->
          <div>
            <label class="block text-xs font-semibold text-slate-300 uppercase tracking-wider mb-1.5">
              Địa chỉ Email <span class="text-red-400">*</span>
            </label>
            <div class="flex items-center gap-2">
              <div class="relative flex-1">
                <input
                  v-model="email"
                  type="email"
                  required
                  :disabled="isEmailVerified"
                  autocomplete="email"
                  placeholder="name@example.com"
                  class="w-full pl-10 pr-4 py-2.5 rounded-xl bg-slate-900/80 border border-slate-700 text-white placeholder-slate-500 focus:outline-none focus:border-blue-500 focus:ring-1 focus:ring-blue-500 text-sm transition-colors disabled:opacity-60 disabled:cursor-not-allowed"
                />
                <Mail class="w-4 h-4 text-slate-500 absolute left-3.5 top-3.5" />
              </div>

              <!-- Send OTP Code Button -->
              <button
                v-if="!isEmailVerified"
                type="button"
                :disabled="isSendingCode || cooldownSeconds > 0 || !isValidEmail"
                @click="handleSendVerificationCode"
                class="px-3.5 py-2.5 rounded-xl text-xs font-semibold bg-blue-600 hover:bg-blue-500 text-white transition-all disabled:opacity-50 shrink-0 flex items-center gap-1.5"
              >
                <span v-if="isSendingCode" class="w-3.5 h-3.5 border-2 border-white/30 border-t-white rounded-full animate-spin"></span>
                <span v-else-if="cooldownSeconds > 0">{{ cooldownSeconds }}s</span>
                <span v-else>{{ codeSent ? 'Gửi lại mã' : 'Gửi mã' }}</span>
              </button>
            </div>

            <!-- Verified Status Badge -->
            <div v-if="isEmailVerified" class="mt-2 flex items-center justify-between p-2 rounded-xl bg-emerald-500/10 border border-emerald-500/20 text-emerald-400 text-xs">
              <div class="flex items-center gap-1.5">
                <CheckCircle2 class="w-4 h-4" />
                <span class="font-medium">Email đã được xác thực</span>
              </div>
              <button
                type="button"
                @click="resetEmailVerification"
                class="text-[11px] text-slate-400 hover:text-slate-200 underline ml-2"
              >
                Đổi email
              </button>
            </div>
          </div>

          <!-- OTP Code Input (Appears when code is sent and email not yet verified) -->
          <div v-if="codeSent && !isEmailVerified" class="p-3.5 rounded-2xl bg-slate-900/90 border border-blue-500/30 space-y-2.5 animate-fade-in">
            <div class="flex items-center justify-between">
              <label class="block text-xs font-semibold text-blue-400 uppercase tracking-wider">
                Mã xác thực (6 số)
              </label>
              <span class="text-[11px] text-slate-400">Kiểm tra hộp thư đến/spam</span>
            </div>

            <div class="flex items-center gap-2">
              <input
                v-model="verificationCode"
                type="text"
                maxlength="6"
                placeholder="123456"
                class="flex-1 px-3.5 py-2 rounded-xl bg-slate-800 border border-slate-700 text-white font-mono tracking-widest text-center text-base focus:outline-none focus:border-blue-500"
              />
              <button
                type="button"
                :disabled="isVerifyingCode || verificationCode.trim().length < 6"
                @click="handleVerifyCode"
                class="px-4 py-2 rounded-xl bg-emerald-600 hover:bg-emerald-500 text-white text-xs font-semibold transition-all disabled:opacity-40 flex items-center gap-1.5 shrink-0"
              >
                <span v-if="isVerifyingCode" class="w-3.5 h-3.5 border-2 border-white/30 border-t-white rounded-full animate-spin"></span>
                <span v-else>Xác thực</span>
              </button>
            </div>
          </div>

          <!-- Password -->
          <div>
            <label class="block text-xs font-semibold text-slate-300 uppercase tracking-wider mb-1.5">
              Mật khẩu <span class="text-red-400">*</span>
            </label>
            <div class="relative">
              <input
                v-model="password"
                :type="showPassword ? 'text' : 'password'"
                required
                minlength="6"
                placeholder="Ít nhất 6 ký tự (gồm chữ và số)"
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
            <p class="text-[11px] text-slate-400 mt-1">
              Mật khẩu từ 6 ký tự, phải bao gồm cả chữ cái và chữ số.
            </p>
          </div>

          <!-- Error Alert -->
          <div v-if="errorMessage" class="p-3 rounded-xl bg-red-500/10 border border-red-500/30 text-red-400 text-xs flex items-center gap-2">
            <AlertCircle class="w-4 h-4 shrink-0" />
            <span>{{ errorMessage }}</span>
          </div>

          <!-- Submit Button -->
          <button
            type="submit"
            :disabled="isLoading || !isEmailVerified"
            class="w-full py-3 rounded-xl bg-blue-600 hover:bg-blue-500 text-white font-semibold text-sm shadow-lg shadow-blue-600/25 transition-all hover:scale-[1.01] active:scale-[0.99] disabled:opacity-50 flex items-center justify-center gap-2 mt-2"
          >
            <span v-if="isLoading" class="w-4 h-4 border-2 border-white/30 border-t-white rounded-full animate-spin"></span>
            <span v-else>{{ isEmailVerified ? 'Đăng ký tài khoản' : 'Vui lòng xác thực Email trước' }}</span>
          </button>
        </form>

        <div class="mt-6 pt-6 border-t border-slate-800 text-center">
          <p class="text-xs text-slate-400">
            Đã có tài khoản?
            <router-link to="/login" class="text-blue-400 hover:text-blue-300 font-semibold ml-1">
              Đăng nhập ngay
            </router-link>
          </p>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, computed, onUnmounted } from 'vue'
import { useRouter } from 'vue-router'
import { useAuthStore } from '@/stores/auth'
import { authService } from '@/services/auth.service'
import { extractErrorMessage } from '@/services/api'
import { useToast } from '@/composables/useToast'
import { Video, Mail, Lock, User, Eye, EyeOff, AlertCircle, CheckCircle2 } from 'lucide-vue-next'

const authStore = useAuthStore()
const router = useRouter()
const toast = useToast()

const fullName = ref('')
const email = ref('')
const password = ref('')
const verificationCode = ref('')
const showPassword = ref(false)

const isEmailVerified = ref(false)
const codeSent = ref(false)
const isSendingCode = ref(false)
const isVerifyingCode = ref(false)
const cooldownSeconds = ref(0)
let timer: number | null = null

const isLoading = ref(false)
const errorMessage = ref('')

const isValidEmail = computed(() => {
  const re = /^[^\s@]+@[^\s@]+\.[^\s@]+$/
  return re.test(email.value.trim())
})

const startCooldown = (seconds = 60) => {
  cooldownSeconds.value = seconds
  if (timer) clearInterval(timer)
  timer = window.setInterval(() => {
    if (cooldownSeconds.value > 0) {
      cooldownSeconds.value--
    } else {
      if (timer) clearInterval(timer)
      timer = null
    }
  }, 1000)
}

onUnmounted(() => {
  if (timer) clearInterval(timer)
})

const handleSendVerificationCode = async () => {
  if (!isValidEmail.value) {
    errorMessage.value = 'Vui lòng nhập địa chỉ email hợp lệ'
    return
  }

  try {
    isSendingCode.value = true
    errorMessage.value = ''
    await authService.sendVerificationEmail(email.value.trim())
    codeSent.value = true
    startCooldown(60)
    toast.success(`Đã gửi mã xác thực 6 số đến ${email.value.trim()}`)
  } catch (err) {
    errorMessage.value = extractErrorMessage(err, 'Không thể gửi mã xác thực. Vui lòng thử lại.')
    toast.error(errorMessage.value)
  } finally {
    isSendingCode.value = false
  }
}

const handleVerifyCode = async () => {
  const code = verificationCode.value.trim()
  if (code.length < 6) {
    errorMessage.value = 'Mã xác thực phải gồm 6 chữ số'
    return
  }

  try {
    isVerifyingCode.value = true
    errorMessage.value = ''
    await authService.verifyEmail(email.value.trim(), code)
    isEmailVerified.value = true
    toast.success('Xác thực email thành công!')
  } catch (err) {
    errorMessage.value = extractErrorMessage(err, 'Mã xác thực không đúng hoặc đã hết hạn')
    toast.error(errorMessage.value)
  } finally {
    isVerifyingCode.value = false
  }
}

const resetEmailVerification = () => {
  isEmailVerified.value = false
  codeSent.value = false
  verificationCode.value = ''
}

const handleRegister = async () => {
  if (!isEmailVerified.value) {
    errorMessage.value = 'Vui lòng xác thực email trước khi đăng ký'
    return
  }

  // Password validation (min 6 chars, letters and digits)
  const passwordRegex = /^(?=.*[A-Za-z])(?=.*\d)[A-Za-z\d@$!%*?&#]+$/
  if (!passwordRegex.test(password.value)) {
    errorMessage.value = 'Mật khẩu phải chứa ít nhất 6 ký tự, gồm cả chữ cái và chữ số'
    return
  }

  try {
    isLoading.value = true
    errorMessage.value = ''
    await authStore.signup({
      fullName: fullName.value.trim(),
      email: email.value.trim(),
      password: password.value,
    })

    toast.success('Đăng ký tài khoản thành công! Vui lòng đăng nhập để tiếp tục.')
    router.push('/login')
  } catch (err) {
    errorMessage.value = extractErrorMessage(err, 'Đăng ký thất bại')
  } finally {
    isLoading.value = false
  }
}
</script>
