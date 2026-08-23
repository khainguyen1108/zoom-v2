package com.zoomclone.meeting;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication(scanBasePackages = "com.zoomclone")
public class MeetingServiceApplication {
    static void main(String[] args) {
        SpringApplication.run(MeetingServiceApplication.class, args);
    }
}
