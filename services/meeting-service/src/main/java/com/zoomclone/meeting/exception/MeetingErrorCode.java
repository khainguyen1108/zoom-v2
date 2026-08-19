package com.zoomclone.meeting.exception;

import com.zoomclone.common.web.exception.ErrorCode;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;

@Getter
@RequiredArgsConstructor
public enum MeetingErrorCode implements ErrorCode {
    MEETING_NOT_FOUND("MEETING_NOT_FOUND", "Không tìm thấy cuộc họp", HttpStatus.NOT_FOUND),
    MEETING_ENDED("MEETING_ENDED", "Cuộc họp đã kết thúc", HttpStatus.BAD_REQUEST),
    MEETING_LOCKED("MEETING_LOCKED", "Cuộc họp đang bị khóa", HttpStatus.FORBIDDEN),
    MEETING_NOT_STARTED("MEETING_NOT_STARTED", "Cuộc họp chưa bắt đầu", HttpStatus.BAD_REQUEST),
    MEETING_ALREADY_STARTED("MEETING_ALREADY_STARTED", "Cuộc họp đã bắt đầu trước đó", HttpStatus.BAD_REQUEST),
    INVALID_MEETING_PASSWORD("INVALID_MEETING_PASSWORD", "Mật khẩu cuộc họp không chính xác", HttpStatus.UNAUTHORIZED),
    MEETING_CAPACITY_REACHED("MEETING_CAPACITY_REACHED", "Cuộc họp đã đạt giới hạn số người tham gia", HttpStatus.FORBIDDEN),
    PERMISSION_DENIED("PERMISSION_DENIED", "Bạn không có quyền thực hiện hành động này", HttpStatus.FORBIDDEN),
    INVALID_STATE_TRANSITION("INVALID_STATE_TRANSITION", "Trạng thái chuyển đổi cuộc họp không hợp lệ", HttpStatus.BAD_REQUEST);

    private final String code;
    private final String message;
    private final HttpStatus httpStatus;
}
