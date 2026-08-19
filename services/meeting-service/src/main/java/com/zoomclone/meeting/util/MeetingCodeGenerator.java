package com.zoomclone.meeting.util;

import org.springframework.stereotype.Component;

import java.security.SecureRandom;

@Component
public class MeetingCodeGenerator {

    private final SecureRandom secureRandom = new SecureRandom();

    public String generateCode() {
        int part1 = 100 + secureRandom.nextInt(900);
        int part2 = 100 + secureRandom.nextInt(900);
        int part3 = 100 + secureRandom.nextInt(900);
        return String.format("%03d-%03d-%03d", part1, part2, part3);
    }
}
