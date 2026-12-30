package com.bej.staff.exception;

import com.bej.common.exception.BaseErrorCode;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;

@Getter
@RequiredArgsConstructor
public enum StaffErrorCode implements BaseErrorCode {
    EMPLOYEE_NOT_FOUND(5001, "Employee record not found", HttpStatus.NOT_FOUND),
    DEPARTMENT_NOT_FOUND(5002, "Department not found", HttpStatus.NOT_FOUND),
    SHIFT_NOT_FOUND(5003, "Work shift not found", HttpStatus.NOT_FOUND),
    SCHEDULE_NOT_FOUND(5004, "Work schedule not found", HttpStatus.NOT_FOUND),
    TASK_NOT_FOUND(5005, "Task not found", HttpStatus.NOT_FOUND),
    ATTENDANCE_NOT_FOUND(5006, "Active attendance session not found", HttpStatus.NOT_FOUND);

    private final int code;
    private final String message;
    private final HttpStatus httpStatus;
}
