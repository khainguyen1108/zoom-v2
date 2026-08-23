package com.zoomclone.meeting.specifications;

import com.zoomclone.meeting.entity.MeetingEntity;
import com.zoomclone.meeting.enums.MeetingStatus;
import org.springframework.data.jpa.domain.Specification;

import java.util.UUID;

public final class MeetingSpecifications {
    public static Specification<MeetingEntity> hostIdEquals(UUID userId) {
        return (root, query, cb) -> cb.equal(root.get("hostId"), userId);
    }

    public static Specification<MeetingEntity> statusEquals(MeetingStatus status) {
        if (status == null) {
            return null;
        }
        return (root, query, cb) -> cb.equal(root.get("status"), status);
    }
}
