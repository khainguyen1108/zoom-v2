export type MeetingStatus = 'SCHEDULED' | 'LIVE' | 'LOCKED' | 'ENDED' | 'CANCELLED'

export type ParticipantRole = 'HOST' | 'CO_HOST' | 'PARTICIPANT'

export type ParticipantStatus = 'WAITING' | 'ADMITTED' | 'REJECTED' | 'LEFT' | 'REMOVED'

export interface CreateMeetingRequest {
  title?: string
  scheduledAt?: string
  durationMinutes?: number
  waitingRoomEnabled?: boolean
  joinBeforeHost?: boolean
  password?: string
  muteOnEntry?: boolean
  videoOnEntry?: boolean
  allowScreenShare?: boolean
  allowRecording?: boolean
  maxParticipants?: number
}

export interface UpdateMeetingRequest {
  title?: string
  scheduledAt?: string
  durationMinutes?: number
  waitingRoomEnabled?: boolean
  joinBeforeHost?: boolean
  password?: string
  muteOnEntry?: boolean
  videoOnEntry?: boolean
  allowScreenShare?: boolean
  allowRecording?: boolean
  maxParticipants?: number
}

export interface MeetingResponse {
  id: string
  meetingCode: string
  hostUserId: string
  title: string
  hasPassword: boolean
  status: MeetingStatus
  scheduledAt: string
  startedAt?: string
  endedAt?: string
  durationMinutes: number
  waitingRoomEnabled: boolean
  joinBeforeHost: boolean
  muteOnEntry: boolean
  videoOnEntry: boolean
  allowScreenShare: boolean
  allowRecording: boolean
  locked: boolean
  maxParticipants: number
  joinUrl?: string
  createdAt: string
}

export interface JoinMeetingRequest {
  displayName: string
  password?: string
}

export interface JoinMeetingResponse {
  participantId: string
  role: ParticipantRole
  joinStatus: ParticipantStatus
  livekitToken?: string
  livekitUrl?: string
  meetingCode: string
  meetingTitle: string
}

export interface ParticipantResponse {
  id: string
  meetingId: string
  userId?: string
  displayName: string
  role: ParticipantRole
  joinStatus: ParticipantStatus
  joinedAt?: string
}
