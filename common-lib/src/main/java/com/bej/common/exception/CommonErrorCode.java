package com.bej.common.exception;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;

@Getter
@RequiredArgsConstructor
public enum CommonErrorCode implements BaseErrorCode {
    INTERNAL_ERROR(1001, "Internal server error", HttpStatus.INTERNAL_SERVER_ERROR),
    VALIDATION_ERROR(1002, "Validation failed", HttpStatus.BAD_REQUEST),
    UNAUTHENTICATED(1003, "Authentication is required", HttpStatus.UNAUTHORIZED),
    FORBIDDEN(1004, "You do not have permission to perform this action", HttpStatus.FORBIDDEN),
    RESOURCE_NOT_FOUND(1005, "Requested resource not found", HttpStatus.NOT_FOUND),
    CONFLICT_ERROR(1006, "Data conflict or concurrent modification", HttpStatus.CONFLICT),
    BAD_REQUEST(1007, "Invalid request payload", HttpStatus.BAD_REQUEST),
    SERVICE_UNAVAILABLE(1008, "Downstream service is temporarily unavailable", HttpStatus.SERVICE_UNAVAILABLE);

    private final int code;
    private final String message;
    private final HttpStatus httpStatus;
}
