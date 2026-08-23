package com.zoomclone.meeting.service;

import java.util.UUID;

public interface LiveKitTokenService {
    String generateToken(String roomName, UUID participantId, String displayName, boolean isHost);
}
