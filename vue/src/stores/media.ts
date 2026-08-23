import { defineStore } from 'pinia'
import { ref } from 'vue'

export interface MediaDeviceInfoOption {
  deviceId: string
  label: string
}

export const useMediaStore = defineStore('media', () => {
  const isAudioEnabled = ref(true)
  const isVideoEnabled = ref(true)
  const isScreenSharing = ref(false)

  const selectedAudioInputId = ref<string>('')
  const selectedVideoInputId = ref<string>('')
  const selectedAudioOutputId = ref<string>('')

  const audioInputDevices = ref<MediaDeviceInfoOption[]>([])
  const videoInputDevices = ref<MediaDeviceInfoOption[]>([])
  const audioOutputDevices = ref<MediaDeviceInfoOption[]>([])

  const previewStream = ref<MediaStream | null>(null)
  const isPreviewLoading = ref(false)

  const loadDevices = async () => {
    try {
      // Request initial permissions to get device labels if not granted
      const devices = await navigator.mediaDevices.enumerateDevices()
      
      audioInputDevices.value = devices
        .filter((d) => d.kind === 'audioinput')
        .map((d, i) => ({ deviceId: d.deviceId, label: d.label || `Microphone ${i + 1}` }))

      videoInputDevices.value = devices
        .filter((d) => d.kind === 'videoinput')
        .map((d, i) => ({ deviceId: d.deviceId, label: d.label || `Camera ${i + 1}` }))

      audioOutputDevices.value = devices
        .filter((d) => d.kind === 'audiooutput')
        .map((d, i) => ({ deviceId: d.deviceId, label: d.label || `Speaker ${i + 1}` }))

      if (!selectedAudioInputId.value && audioInputDevices.value.length > 0) {
        selectedAudioInputId.value = audioInputDevices.value[0].deviceId
      }
      if (!selectedVideoInputId.value && videoInputDevices.value.length > 0) {
        selectedVideoInputId.value = videoInputDevices.value[0].deviceId
      }
      if (!selectedAudioOutputId.value && audioOutputDevices.value.length > 0) {
        selectedAudioOutputId.value = audioOutputDevices.value[0].deviceId
      }
    } catch (err) {
      console.warn('Error enumerating media devices:', err)
    }
  }

  const startPreview = async () => {
    stopPreview()
    try {
      isPreviewLoading.value = true
      const constraints: MediaStreamConstraints = {
        audio: isAudioEnabled.value
          ? selectedAudioInputId.value
            ? { deviceId: { exact: selectedAudioInputId.value } }
            : true
          : false,
        video: isVideoEnabled.value
          ? {
              deviceId: selectedVideoInputId.value ? { exact: selectedVideoInputId.value } : undefined,
              width: { ideal: 1280 },
              height: { ideal: 720 },
            }
          : false,
      }

      if (isAudioEnabled.value || isVideoEnabled.value) {
        previewStream.value = await navigator.mediaDevices.getUserMedia(constraints)
        // Refresh device list to populate labels now that permission is granted
        await loadDevices()
      }
    } catch (err) {
      console.error('Error starting preview stream:', err)
    } finally {
      isPreviewLoading.value = false
    }
  }

  const stopPreview = () => {
    if (previewStream.value) {
      previewStream.value.getTracks().forEach((track) => track.stop())
      previewStream.value = null
    }
  }

  const toggleAudio = async () => {
    isAudioEnabled.value = !isAudioEnabled.value
    if (previewStream.value) {
      const audioTracks = previewStream.value.getAudioTracks()
      if (audioTracks.length > 0) {
        audioTracks.forEach((t) => (t.enabled = isAudioEnabled.value))
      } else if (isAudioEnabled.value) {
        await startPreview()
      }
    }
  }

  const toggleVideo = async () => {
    isVideoEnabled.value = !isVideoEnabled.value
    if (previewStream.value) {
      const videoTracks = previewStream.value.getVideoTracks()
      if (videoTracks.length > 0) {
        videoTracks.forEach((t) => (t.enabled = isVideoEnabled.value))
      } else if (isVideoEnabled.value) {
        await startPreview()
      }
    }
  }

  return {
    isAudioEnabled,
    isVideoEnabled,
    isScreenSharing,
    selectedAudioInputId,
    selectedVideoInputId,
    selectedAudioOutputId,
    audioInputDevices,
    videoInputDevices,
    audioOutputDevices,
    previewStream,
    isPreviewLoading,
    loadDevices,
    startPreview,
    stopPreview,
    toggleAudio,
    toggleVideo,
  }
})
