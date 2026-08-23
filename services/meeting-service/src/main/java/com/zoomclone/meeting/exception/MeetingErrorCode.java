package com.zoomclone.meeting.exception;

import com.zoomclone.common.web.exception.ErrorCode;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;

@Getter
@RequiredArgsConstructor
public enum MeetingErrorCode implements ErrorCode {
    MEETING_NOT_FOUND("MEETING0001", "Không tìm thấy cuộc họp", HttpStatus.NOT_FOUND),
    MEETING_ENDED("MEETING0002", "Cuộc họp đã kết thúc", HttpStatus.BAD_REQUEST),
    MEETING_LOCKED("MEETING0003", "Cuộc họp đang bị khóa", HttpStatus.FORBIDDEN),
    MEETING_NOT_STARTED("MEETING0004", "Cuộc họp chưa bắt đầu", HttpStatus.BAD_REQUEST),
    MEETING_ALREADY_STARTED("MEETING0005", "Cuộc họp đã bắt đầu trước đó", HttpStatus.BAD_REQUEST),
    INVALID_MEETING_PASSWORD("MEETING0006", "Mật khẩu cuộc họp không chính xác", HttpStatus.UNAUTHORIZED),
    MEETING_CAPACITY_REACHED("MEETING0007", "Cuộc họp đã đạt giới hạn số người tham gia", HttpStatus.FORBIDDEN),
    PERMISSION_DENIED("MEETING0008", "Bạn không có quyền thực hiện hành động này", HttpStatus.FORBIDDEN),
    INVALID_STATE_TRANSITION("MEETING0009", "Trạng thái chuyển đổi cuộc họp không hợp lệ", HttpStatus.BAD_REQUEST),
    MEETING_CODE_GENERATOR_ERROR("MEETING0010", "meeting code generator error", HttpStatus.INTERNAL_SERVER_ERROR);

    private final String code;
    private final String message;
    private final HttpStatus httpStatus;
}
