import { apiClient } from './api'
import type { ApiResponse } from '@/types/api'
import type { LoginRequest, RegisterRequest, UserInfo } from '@/types/auth'

export const authService = {
  async signup(data: RegisterRequest): Promise<UserInfo> {
    const res = await apiClient.post<ApiResponse<UserInfo>>('/api/v1/auth/signup', data)
    return res.data.data
  },

  async login(data: LoginRequest): Promise<UserInfo> {
    const res = await apiClient.post<ApiResponse<UserInfo>>('/api/v1/auth/login', data)
    return res.data.data
  },

  async refresh(): Promise<void> {
    await apiClient.post('/api/v1/auth/refresh')
  },

  async logout(): Promise<void> {
    await apiClient.post('/api/v1/auth/logout')
  },

  async getMe(): Promise<UserInfo> {
    const res = await apiClient.get<ApiResponse<UserInfo>>('/api/v1/auth/me')
    return res.data.data
  },

  async sendVerificationEmail(email: string): Promise<void> {
    await apiClient.post('/api/v1/auth/email/verification', { email })
  },

  async verifyEmail(email: string, verificationCode: string): Promise<void> {
    await apiClient.put('/api/v1/auth/email/verification', { email, verificationCode })
  },
}
