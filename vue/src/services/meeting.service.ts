import { apiClient } from './api'
import type { ApiResponse, PageResponse } from '@/types/api'
import type {
  CreateMeetingRequest,
  JoinMeetingRequest,
  JoinMeetingResponse,
  MeetingResponse,
  MeetingStatus,
  ParticipantResponse,
  UpdateMeetingRequest,
} from '@/types/meeting'

export const meetingService = {
  async createMeeting(data: CreateMeetingRequest): Promise<MeetingResponse> {
    const res = await apiClient.post<ApiResponse<MeetingResponse>>('/api/v1/meetings', data)
    return res.data.data
  },

  async getMeetingById(id: string): Promise<MeetingResponse> {
    const res = await apiClient.get<ApiResponse<MeetingResponse>>(`/api/v1/meetings/${id}`)
    return res.data.data
  },

  async getMeetingByCode(code: string): Promise<MeetingResponse> {
    const res = await apiClient.get<ApiResponse<MeetingResponse>>(`/api/v1/meetings/code/${code}`)
    return res.data.data
  },

  async getMyMeetings(params?: {
    status?: MeetingStatus
    page?: number
    size?: number
    sort?: string
  }): Promise<PageResponse<MeetingResponse>> {
    const res = await apiClient.get<ApiResponse<PageResponse<MeetingResponse>>>('/api/v1/meetings', {
      params,
    })
    return res.data.data
  },

  async updateMeeting(id: string, data: UpdateMeetingRequest): Promise<MeetingResponse> {
    const res = await apiClient.patch<ApiResponse<MeetingResponse>>(`/api/v1/meetings/${id}`, data)
    return res.data.data
  },

  async deleteMeeting(id: string): Promise<void> {
    await apiClient.delete(`/api/v1/meetings/${id}`)
  },

  async startMeeting(id: string): Promise<MeetingResponse> {
    const res = await apiClient.post<ApiResponse<MeetingResponse>>(`/api/v1/meetings/${id}/start`)
    return res.data.data
  },

  async endMeeting(id: string): Promise<MeetingResponse> {
    const res = await apiClient.post<ApiResponse<MeetingResponse>>(`/api/v1/meetings/${id}/end`)
    return res.data.data
  },

  async lockMeeting(id: string): Promise<MeetingResponse> {
    const res = await apiClient.post<ApiResponse<MeetingResponse>>(`/api/v1/meetings/${id}/lock`)
    return res.data.data
  },

  async unlockMeeting(id: string): Promise<MeetingResponse> {
    const res = await apiClient.post<ApiResponse<MeetingResponse>>(`/api/v1/meetings/${id}/unlock`)
    return res.data.data
  },

  // Participant APIs
  async joinMeeting(meetingCode: string, data: JoinMeetingRequest): Promise<JoinMeetingResponse> {
    const res = await apiClient.post<ApiResponse<JoinMeetingResponse>>(
      `/api/v1/meetings/${meetingCode}/join`,
      data
    )
    return res.data.data
  },

  async getWaitingParticipants(meetingId: string): Promise<ParticipantResponse[]> {
    const res = await apiClient.get<ApiResponse<ParticipantResponse[]>>(
      `/api/v1/meetings/${meetingId}/participants/waiting`
    )
    return res.data.data
  },

  async getActiveParticipants(meetingId: string): Promise<ParticipantResponse[]> {
    const res = await apiClient.get<ApiResponse<ParticipantResponse[]>>(
      `/api/v1/meetings/${meetingId}/participants`
    )
    return res.data.data
  },

  async admitParticipant(meetingId: string, participantId: string): Promise<ParticipantResponse> {
    const res = await apiClient.post<ApiResponse<ParticipantResponse>>(
      `/api/v1/meetings/${meetingId}/participants/${participantId}/admit`
    )
    return res.data.data
  },

  async rejectParticipant(meetingId: string, participantId: string): Promise<void> {
    await apiClient.post(`/api/v1/meetings/${meetingId}/participants/${participantId}/reject`)
  },

  async kickParticipant(meetingId: string, participantId: string): Promise<void> {
    await apiClient.delete(`/api/v1/meetings/${meetingId}/participants/${participantId}`)
  },

  async leaveMeeting(meetingId: string): Promise<void> {
    await apiClient.post(`/api/v1/meetings/${meetingId}/leave`)
  },
}
