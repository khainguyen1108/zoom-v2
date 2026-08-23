export interface UserInfo {
  id: string
  email: string
  name: string
}

export interface RegisterRequest {
  email: string
  password: string
  fullName: string
}

export interface LoginRequest {
  email: string
  password: string
  deviceId?: string
}

export interface EmailSendRequest {
  email: string
}

export interface EmailVerifyRequest {
  email: string
  verificationCode: string
}
