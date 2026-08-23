package com.zoomclone.meeting.service.impl;

import com.zoomclone.meeting.properties.LiveKitProperties;
import com.zoomclone.meeting.service.LiveKitTokenService;
import io.livekit.server.AccessToken;
import io.livekit.server.RoomJoin;
import io.livekit.server.RoomName;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
@RequiredArgsConstructor
public class LiveKitTokenServiceImpl implements LiveKitTokenService {

    private final LiveKitProperties liveKitProperties;

    @Override
    public String generateToken(String roomName, UUID participantId, String displayName, boolean isHost) {
        AccessToken token = new AccessToken(liveKitProperties.getApiKey(), liveKitProperties.getApiSecret());
        token.setName(displayName);
        token.setIdentity(participantId.toString());
        token.setMetadata(isHost ? "HOST" : "PARTICIPANT");

        token.addGrants(
                new RoomJoin(true),
                new RoomName(roomName)
        );
        return token.toJwt();
    }
}
