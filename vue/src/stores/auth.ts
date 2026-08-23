import { defineStore } from 'pinia'
import { ref, computed } from 'vue'
import { authService } from '@/services/auth.service'
import type { LoginRequest, RegisterRequest, UserInfo } from '@/types/auth'
import { extractErrorMessage, hasActiveSession, setActiveSession } from '@/services/api'

export const useAuthStore = defineStore('auth', () => {
  const user = ref<UserInfo | null>(null)
  const isInitializing = ref(true)
  const isLoading = ref(false)
  const error = ref<string | null>(null)

  const isAuthenticated = computed(() => !!user.value)

  const fetchCurrentUser = async () => {
    // If no active session stored in localStorage, user is guest, don't send API requests
    if (!hasActiveSession()) {
      user.value = null
      isInitializing.value = false
      return null
    }

    try {
      isInitializing.value = true
      error.value = null
      const me = await authService.getMe()
      user.value = me
      setActiveSession(true)
      return me
    } catch {
      user.value = null
      setActiveSession(false)
      return null
    } finally {
      isInitializing.value = false
    }
  }

  const login = async (credentials: LoginRequest) => {
    try {
      isLoading.value = true
      error.value = null
      const userInfo = await authService.login(credentials)
      user.value = userInfo
      setActiveSession(true)
      return userInfo
    } catch (err) {
      const msg = extractErrorMessage(err, 'Đăng nhập không thành công')
      error.value = msg
      throw new Error(msg)
    } finally {
      isLoading.value = false
    }
  }

  const signup = async (data: RegisterRequest) => {
    try {
      isLoading.value = true
      error.value = null
      const userInfo = await authService.signup(data)
      return userInfo
    } catch (err) {
      const msg = extractErrorMessage(err, 'Đăng ký không thành công')
      error.value = msg
      throw new Error(msg)
    } finally {
      isLoading.value = false
    }
  }

  const logout = async () => {
    try {
      isLoading.value = true
      await authService.logout()
    } catch {
      // ignore
    } finally {
      user.value = null
      setActiveSession(false)
      isLoading.value = false
    }
  }

  const clearAuth = () => {
    user.value = null
    setActiveSession(false)
  }

  return {
    user,
    isInitializing,
    isLoading,
    error,
    isAuthenticated,
    fetchCurrentUser,
    login,
    signup,
    logout,
    clearAuth,
  }
})
