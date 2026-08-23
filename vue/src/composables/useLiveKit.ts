import { ref, shallowRef, onUnmounted, computed } from 'vue'
import {
  Room,
  RoomEvent,
  Track,
  type RemoteParticipant,
  type Participant,
  ConnectionState,
} from 'livekit-client'

export interface ChatMessage {
  id: string
  senderId: string
  senderName: string
  message: string
  timestamp: number
  isLocal: boolean
}

export function useLiveKit() {
  const room = shallowRef<Room | null>(null)
  const isConnected = ref(false)
  const isConnecting = ref(false)
  const connectionState = ref<ConnectionState>(ConnectionState.Disconnected)
  const error = ref<string | null>(null)

  const participants = ref<Participant[]>([])
  const activeSpeakers = ref<string[]>([])
  const chatMessages = ref<ChatMessage[]>([])

  const isLocalAudioEnabled = ref(true)
  const isLocalVideoEnabled = ref(true)
  const isLocalScreenSharing = ref(false)

  // Reactive MediaStreamTracks for local participant
  const localVideoTrack = ref<MediaStreamTrack | null>(null)
  const localAudioTrack = ref<MediaStreamTrack | null>(null)
  const localScreenTrack = ref<MediaStreamTrack | null>(null)

  // Track version counter to trigger reactivity for remote participant tracks
  const trackVersion = ref(0)

  const updateLocalTracks = () => {
    const local = room.value?.localParticipant
    if (!local) {
      localVideoTrack.value = null
      localAudioTrack.value = null
      localScreenTrack.value = null
      return
    }

    const videoPub = local.getTrackPublication(Track.Source.Camera)
    if (videoPub?.track?.mediaStreamTrack && !videoPub.isMuted) {
      localVideoTrack.value = videoPub.track.mediaStreamTrack
    } else {
      localVideoTrack.value = null
    }

    const audioPub = local.getTrackPublication(Track.Source.Microphone)
    if (audioPub?.track?.mediaStreamTrack && !audioPub.isMuted) {
      localAudioTrack.value = audioPub.track.mediaStreamTrack
    } else {
      localAudioTrack.value = null
    }

    const screenPub = local.getTrackPublication(Track.Source.ScreenShare)
    if (screenPub?.track?.mediaStreamTrack && !screenPub.isMuted) {
      localScreenTrack.value = screenPub.track.mediaStreamTrack
    } else {
      localScreenTrack.value = null
    }

    isLocalVideoEnabled.value = !!localVideoTrack.value
    isLocalAudioEnabled.value = !!audioPub && !audioPub.isMuted
    isLocalScreenSharing.value = !!localScreenTrack.value

    trackVersion.value++
  }

  const updateParticipants = () => {
    if (!room.value) return
    const list: Participant[] = []
    if (room.value.localParticipant) {
      list.push(room.value.localParticipant)
    }
    room.value.remoteParticipants.forEach((p) => {
      list.push(p)
    })
    participants.value = list
    updateLocalTracks()
    trackVersion.value++
  }

  const connectToRoom = async (url: string, token: string, options?: { audio?: boolean; video?: boolean }) => {
    try {
      isConnecting.value = true
      error.value = null

      const newRoom = new Room({
        adaptiveStream: true,
        dynacast: true,
        publishDefaults: {
          simulcast: true,
        },
      })

      room.value = newRoom

      // Setup room event listeners
      newRoom.on(RoomEvent.Connected, () => {
        isConnected.value = true
        isConnecting.value = false
        connectionState.value = newRoom.state
        updateParticipants()
      })

      newRoom.on(RoomEvent.Disconnected, () => {
        isConnected.value = false
        isConnecting.value = false
        connectionState.value = ConnectionState.Disconnected
        participants.value = []
        activeSpeakers.value = []
        localVideoTrack.value = null
        localAudioTrack.value = null
        localScreenTrack.value = null
      })

      newRoom.on(RoomEvent.ConnectionStateChanged, (state) => {
        connectionState.value = state
      })

      newRoom.on(RoomEvent.ParticipantConnected, () => {
        updateParticipants()
      })

      newRoom.on(RoomEvent.ParticipantDisconnected, () => {
        updateParticipants()
      })

      newRoom.on(RoomEvent.TrackSubscribed, () => {
        updateParticipants()
      })

      newRoom.on(RoomEvent.TrackUnsubscribed, () => {
        updateParticipants()
      })

      newRoom.on(RoomEvent.TrackMuted, () => {
        updateParticipants()
      })

      newRoom.on(RoomEvent.TrackUnmuted, () => {
        updateParticipants()
      })

      newRoom.on(RoomEvent.LocalTrackPublished, () => {
        updateParticipants()
      })

      newRoom.on(RoomEvent.LocalTrackUnpublished, () => {
        updateParticipants()
      })

      newRoom.on(RoomEvent.ActiveSpeakersChanged, (speakers) => {
        activeSpeakers.value = speakers.map((s) => s.identity)
      })

      newRoom.on(RoomEvent.DataReceived, (payload: Uint8Array, participant?: RemoteParticipant) => {
        try {
          const str = new TextDecoder().decode(payload)
          const data = JSON.parse(str)
          if (data.type === 'chat') {
            chatMessages.value.push({
              id: `${Date.now()}-${Math.random()}`,
              senderId: participant?.identity || 'unknown',
              senderName: participant?.name || participant?.identity || 'Người tham gia',
              message: data.text,
              timestamp: Date.now(),
              isLocal: false,
            })
          }
        } catch (e) {
          console.warn('Error parsing incoming data packet:', e)
        }
      })

      // Connect to LiveKit SFU server
      await newRoom.connect(url, token)

      // Publish initial tracks according to preferences
      if (options?.audio !== false) {
        try {
          await newRoom.localParticipant.setMicrophoneEnabled(true)
        } catch (err) {
          console.warn('Could not enable microphone:', err)
        }
      }

      if (options?.video !== false) {
        try {
          await newRoom.localParticipant.setCameraEnabled(true)
        } catch (err) {
          console.warn('Could not enable camera:', err)
        }
      }

      updateParticipants()
    } catch (err) {
      isConnecting.value = false
      isConnected.value = false
      error.value = err instanceof Error ? err.message : 'Không thể kết nối tới phòng họp LiveKit'
      throw err
    }
  }

  const toggleMicrophone = async () => {
    if (!room.value?.localParticipant) return
    const nextState = !isLocalAudioEnabled.value
    await room.value.localParticipant.setMicrophoneEnabled(nextState)
    isLocalAudioEnabled.value = nextState
    updateLocalTracks()
  }

  const toggleCamera = async () => {
    if (!room.value?.localParticipant) return
    const nextState = !isLocalVideoEnabled.value
    await room.value.localParticipant.setCameraEnabled(nextState)
    isLocalVideoEnabled.value = nextState
    updateLocalTracks()
  }

  const toggleScreenShare = async () => {
    if (!room.value?.localParticipant) return
    try {
      const nextState = !isLocalScreenSharing.value
      await room.value.localParticipant.setScreenShareEnabled(nextState)
      isLocalScreenSharing.value = nextState
      updateLocalTracks()
    } catch (err) {
      console.warn('Could not toggle screen share:', err)
      isLocalScreenSharing.value = false
      updateLocalTracks()
    }
  }

  const sendChatMessage = async (text: string) => {
    if (!room.value?.localParticipant || !text.trim()) return
    const payload = JSON.stringify({
      type: 'chat',
      text: text.trim(),
    })
    const encoder = new TextEncoder()
    const data = encoder.encode(payload)

    await room.value.localParticipant.publishData(data, { reliable: true })

    chatMessages.value.push({
      id: `${Date.now()}-${Math.random()}`,
      senderId: room.value.localParticipant.identity,
      senderName: room.value.localParticipant.name || 'Tôi',
      message: text.trim(),
      timestamp: Date.now(),
      isLocal: true,
    })
  }

  const disconnect = async () => {
    if (room.value) {
      await room.value.disconnect()
      room.value = null
    }
    isConnected.value = false
    participants.value = []
    activeSpeakers.value = []
    localVideoTrack.value = null
    localAudioTrack.value = null
    localScreenTrack.value = null
  }

  const getParticipantVideoTrack = (p: RemoteParticipant): MediaStreamTrack | null => {
    // Read trackVersion to create reactive dependency
    void trackVersion.value
    const pub = p.getTrackPublication(Track.Source.Camera)
    if (pub?.track?.mediaStreamTrack && !pub.isMuted) {
      return pub.track.mediaStreamTrack
    }
    return null
  }

  const getParticipantAudioTrack = (p: RemoteParticipant): MediaStreamTrack | null => {
    void trackVersion.value
    const pub = p.getTrackPublication(Track.Source.Microphone)
    if (pub?.track?.mediaStreamTrack && !pub.isMuted) {
      return pub.track.mediaStreamTrack
    }
    return null
  }

  const isParticipantAudioMuted = (p: RemoteParticipant): boolean => {
    void trackVersion.value
    const pub = p.getTrackPublication(Track.Source.Microphone)
    return !pub || pub.isMuted
  }

  const remoteParticipants = computed<RemoteParticipant[]>(() => {
    void trackVersion.value
    return participants.value.filter((p) => !p.isLocal) as RemoteParticipant[]
  })

  onUnmounted(() => {
    disconnect()
  })

  return {
    room,
    isConnected,
    isConnecting,
    connectionState,
    error,
    participants,
    remoteParticipants,
    activeSpeakers,
    chatMessages,
    isLocalAudioEnabled,
    isLocalVideoEnabled,
    isLocalScreenSharing,
    localVideoTrack,
    localAudioTrack,
    localScreenTrack,
    trackVersion,
    connectToRoom,
    toggleMicrophone,
    toggleCamera,
    toggleScreenShare,
    sendChatMessage,
    disconnect,
    getParticipantVideoTrack,
    getParticipantAudioTrack,
    isParticipantAudioMuted,
  }
}
