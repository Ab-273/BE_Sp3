package com.bej.user.exception;

import com.bej.common.exception.BaseErrorCode;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;

@Getter
@RequiredArgsConstructor
public enum UserErrorCode implements BaseErrorCode {
    USER_NOT_FOUND(2001, "User profile not found", HttpStatus.NOT_FOUND),
    PHONE_ALREADY_EXISTS(2002, "Phone number is already registered", HttpStatus.CONFLICT),
    EMAIL_ALREADY_EXISTS(2003, "Email is already registered", HttpStatus.CONFLICT),
    ADDRESS_NOT_FOUND(2004, "Address not found", HttpStatus.NOT_FOUND),
    KEYCLOAK_CREATE_FAILED(2005, "Failed to create account in identity provider", HttpStatus.BAD_GATEWAY),
    ROLE_NOT_FOUND(2006, "Requested role does not exist in Keycloak", HttpStatus.BAD_REQUEST);

    private final int code;
    private final String message;
    private final HttpStatus httpStatus;
}
