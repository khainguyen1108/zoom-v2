import { defineStore } from 'pinia'
import { ref, computed } from 'vue'
import { meetingService } from '@/services/meeting.service'
import type {
  CreateMeetingRequest,
  MeetingResponse,
  MeetingStatus,
  ParticipantResponse,
  UpdateMeetingRequest,
} from '@/types/meeting'
import { extractErrorMessage } from '@/services/api'
import { useAuthStore } from './auth'

export const useMeetingStore = defineStore('meeting', () => {
  const meetings = ref<MeetingResponse[]>([])
  const currentMeeting = ref<MeetingResponse | null>(null)
  const activeParticipants = ref<ParticipantResponse[]>([])
  const waitingParticipants = ref<ParticipantResponse[]>([])
  const isLoading = ref(false)
  const isFetchingParticipants = ref(false)
  const error = ref<string | null>(null)
  const totalPages = ref(0)
  const totalElements = ref(0)
  const currentPage = ref(0)

  const authStore = useAuthStore()

  const isHost = computed(() => {
    if (!currentMeeting.value || !authStore.user) return false
    return currentMeeting.value.hostUserId === authStore.user.id
  })

  const fetchMyMeetings = async (status?: MeetingStatus, page = 0, size = 20) => {
    try {
      isLoading.value = true
      error.value = null
      const res = await meetingService.getMyMeetings({ status, page, size, sort: 'createdAt,desc' })
      meetings.value = res.data
      totalPages.value = res.metadata.totalPages
      totalElements.value = res.metadata.totalElements
      currentPage.value = res.metadata.page
      return res
    } catch (err) {
      error.value = extractErrorMessage(err, 'Không thể tải danh sách cuộc họp')
      throw err
    } finally {
      isLoading.value = false
    }
  }

  const getMeetingByCode = async (code: string) => {
    try {
      isLoading.value = true
      error.value = null
      const meeting = await meetingService.getMeetingByCode(code)
      currentMeeting.value = meeting
      return meeting
    } catch (err) {
      error.value = extractErrorMessage(err, 'Không tìm thấy cuộc họp')
      throw err
    } finally {
      isLoading.value = false
    }
  }

  const getMeetingById = async (id: string) => {
    try {
      isLoading.value = true
      error.value = null
      const meeting = await meetingService.getMeetingById(id)
      currentMeeting.value = meeting
      return meeting
    } catch (err) {
      error.value = extractErrorMessage(err, 'Không tìm thấy cuộc họp')
      throw err
    } finally {
      isLoading.value = false
    }
  }

  const createMeeting = async (data: CreateMeetingRequest) => {
    try {
      isLoading.value = true
      error.value = null
      const newMeeting = await meetingService.createMeeting(data)
      meetings.value.unshift(newMeeting)
      return newMeeting
    } catch (err) {
      const msg = extractErrorMessage(err, 'Tạo cuộc họp thất bại')
      error.value = msg
      throw new Error(msg)
    } finally {
      isLoading.value = false
    }
  }

  const updateMeeting = async (id: string, data: UpdateMeetingRequest) => {
    try {
      isLoading.value = true
      const updated = await meetingService.updateMeeting(id, data)
      if (currentMeeting.value?.id === id) {
        currentMeeting.value = updated
      }
      const index = meetings.value.findIndex((m) => m.id === id)
      if (index !== -1) {
        meetings.value[index] = updated
      }
      return updated
    } catch (err) {
      const msg = extractErrorMessage(err, 'Cập nhật cuộc họp thất bại')
      error.value = msg
      throw new Error(msg)
    } finally {
      isLoading.value = false
    }
  }

  const deleteMeeting = async (id: string) => {
    try {
      isLoading.value = true
      await meetingService.deleteMeeting(id)
      meetings.value = meetings.value.filter((m) => m.id !== id)
      if (currentMeeting.value?.id === id) {
        currentMeeting.value = null
      }
    } catch (err) {
      const msg = extractErrorMessage(err, 'Xóa cuộc họp thất bại')
      error.value = msg
      throw new Error(msg)
    } finally {
      isLoading.value = false
    }
  }

  const startMeeting = async (id: string) => {
    try {
      const res = await meetingService.startMeeting(id)
      if (currentMeeting.value?.id === id) {
        currentMeeting.value = res
      }
      return res
    } catch (err) {
      const msg = extractErrorMessage(err, 'Không thể bắt đầu cuộc họp')
      throw new Error(msg)
    }
  }

  const endMeeting = async (id: string) => {
    try {
      const res = await meetingService.endMeeting(id)
      if (currentMeeting.value?.id === id) {
        currentMeeting.value = res
      }
      return res
    } catch (err) {
      const msg = extractErrorMessage(err, 'Không thể kết thúc cuộc họp')
      throw new Error(msg)
    }
  }

  const lockMeeting = async (id: string) => {
    try {
      const res = await meetingService.lockMeeting(id)
      if (currentMeeting.value?.id === id) {
        currentMeeting.value = res
      }
      const index = meetings.value.findIndex((m) => m.id === id)
      if (index !== -1) {
        meetings.value[index] = res
      }
      return res
    } catch (err) {
      const msg = extractErrorMessage(err, 'Không thể khóa phòng họp')
      throw new Error(msg)
    }
  }

  const unlockMeeting = async (id: string) => {
    try {
      const res = await meetingService.unlockMeeting(id)
      if (currentMeeting.value?.id === id) {
        currentMeeting.value = res
      }
      const index = meetings.value.findIndex((m) => m.id === id)
      if (index !== -1) {
        meetings.value[index] = res
      }
      return res
    } catch (err) {
      const msg = extractErrorMessage(err, 'Không thể mở khóa phòng họp')
      throw new Error(msg)
    }
  }

  const fetchWaitingParticipants = async (meetingId: string) => {
    try {
      const waiting = await meetingService.getWaitingParticipants(meetingId)
      waitingParticipants.value = waiting
    } catch {
      // ignore
    }
  }

  const fetchParticipants = async (meetingId: string) => {
    try {
      isFetchingParticipants.value = true
      const active = await meetingService.getActiveParticipants(meetingId)
      activeParticipants.value = active

      if (isHost.value) {
        const waiting = await meetingService.getWaitingParticipants(meetingId)
        waitingParticipants.value = waiting
      }
    } catch {
      // ignore
    } finally {
      isFetchingParticipants.value = false
    }
  }

  const admitParticipant = async (meetingId: string, participantId: string) => {
    try {
      const res = await meetingService.admitParticipant(meetingId, participantId)
      waitingParticipants.value = waitingParticipants.value.filter((p) => p.id !== participantId)
      activeParticipants.value.push(res)
      return res
    } catch (err) {
      throw new Error(extractErrorMessage(err, 'Duyệt người tham gia thất bại'))
    }
  }

  const rejectParticipant = async (meetingId: string, participantId: string) => {
    try {
      await meetingService.rejectParticipant(meetingId, participantId)
      waitingParticipants.value = waitingParticipants.value.filter((p) => p.id !== participantId)
    } catch (err) {
      throw new Error(extractErrorMessage(err, 'Từ chối người tham gia thất bại'))
    }
  }

  const kickParticipant = async (meetingId: string, participantId: string) => {
    try {
      await meetingService.kickParticipant(meetingId, participantId)
      activeParticipants.value = activeParticipants.value.filter((p) => p.id !== participantId)
    } catch (err) {
      throw new Error(extractErrorMessage(err, 'Mời người tham gia ra khỏi phòng thất bại'))
    }
  }

  const leaveMeeting = async (meetingId: string) => {
    try {
      await meetingService.leaveMeeting(meetingId)
    } catch {
      // ignore
    }
  }

  return {
    meetings,
    currentMeeting,
    activeParticipants,
    waitingParticipants,
    isLoading,
    isFetchingParticipants,
    error,
    totalPages,
    totalElements,
    currentPage,
    isHost,
    fetchMyMeetings,
    getMeetingByCode,
    getMeetingById,
    createMeeting,
    updateMeeting,
    deleteMeeting,
    startMeeting,
    endMeeting,
    lockMeeting,
    unlockMeeting,
    fetchParticipants,
    fetchWaitingParticipants,
    admitParticipant,
    rejectParticipant,
    kickParticipant,
    leaveMeeting,
  }
})
