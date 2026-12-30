package com.bej.common.exception;

import com.bej.common.dto.ApiResponse;
import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.autoconfigure.condition.ConditionalOnWebApplication;
import org.springframework.dao.OptimisticLockingFailureException;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.time.Instant;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

@Slf4j
@RestControllerAdvice
@ConditionalOnWebApplication(type = ConditionalOnWebApplication.Type.SERVLET)
public class GlobalExceptionHandler {

    private String resolveCorrelationId(HttpServletRequest request) {
        String id = request.getHeader("X-Correlation-Id");
        return (id != null && !id.isBlank()) ? id : UUID.randomUUID().toString();
    }

    @ExceptionHandler(AppException.class)
    public ResponseEntity<ApiResponse<Void>> handleAppException(AppException ex, HttpServletRequest request) {
        BaseErrorCode errorCode = ex.getErrorCode();
        String correlationId = resolveCorrelationId(request);
        log.warn("[{}] Business error ({}): {}", correlationId, errorCode.getCode(), ex.getMessage());

        return ResponseEntity.status(errorCode.getHttpStatus())
                .body(ApiResponse.error(errorCode.getCode(), ex.getMessage(), correlationId));
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ApiResponse<Void>> handleValidation(MethodArgumentNotValidException ex, HttpServletRequest request) {
        String correlationId = resolveCorrelationId(request);
        Map<String, String> fieldErrors = new HashMap<>();
        for (FieldError error : ex.getBindingResult().getFieldErrors()) {
            fieldErrors.put(error.getField(), error.getDefaultMessage());
        }

        ApiResponse<Void> body = ApiResponse.<Void>builder()
                .code(CommonErrorCode.VALIDATION_ERROR.getCode())
                .message(CommonErrorCode.VALIDATION_ERROR.getMessage())
                .errors(fieldErrors)
                .correlationId(correlationId)
                .timestamp(Instant.now())
                .build();

        return ResponseEntity.badRequest().body(body);
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ApiResponse<Void>> handleUnreadable(HttpMessageNotReadableException ex, HttpServletRequest request) {
        String correlationId = resolveCorrelationId(request);
        log.warn("[{}] Malformed JSON request: {}", correlationId, ex.getMessage());
        return ResponseEntity.badRequest()
                .body(ApiResponse.error(CommonErrorCode.BAD_REQUEST.getCode(), "Malformed JSON request", correlationId));
    }

    @ExceptionHandler(OptimisticLockingFailureException.class)
    public ResponseEntity<ApiResponse<Void>> handleOptimisticLock(OptimisticLockingFailureException ex, HttpServletRequest request) {
        String correlationId = resolveCorrelationId(request);
        log.warn("[{}] Optimistic lock conflict: {}", correlationId, ex.getMessage());
        return ResponseEntity.status(CommonErrorCode.CONFLICT_ERROR.getHttpStatus())
                .body(ApiResponse.error(CommonErrorCode.CONFLICT_ERROR.getCode(),
                        "Concurrent update detected, please retry", correlationId));
    }

    @ExceptionHandler(AccessDeniedException.class)
    public ResponseEntity<ApiResponse<Void>> handleAccessDenied(AccessDeniedException ex, HttpServletRequest request) {
        String correlationId = resolveCorrelationId(request);
        return ResponseEntity.status(CommonErrorCode.FORBIDDEN.getHttpStatus())
                .body(ApiResponse.error(CommonErrorCode.FORBIDDEN.getCode(),
                        CommonErrorCode.FORBIDDEN.getMessage(), correlationId));
    }

    @ExceptionHandler(AuthenticationException.class)
    public ResponseEntity<ApiResponse<Void>> handleAuthentication(AuthenticationException ex, HttpServletRequest request) {
        String correlationId = resolveCorrelationId(request);
        return ResponseEntity.status(CommonErrorCode.UNAUTHENTICATED.getHttpStatus())
                .body(ApiResponse.error(CommonErrorCode.UNAUTHENTICATED.getCode(),
                        CommonErrorCode.UNAUTHENTICATED.getMessage(), correlationId));
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ApiResponse<Void>> handleUnhandled(Exception ex, HttpServletRequest request) {
        String correlationId = resolveCorrelationId(request);
        log.error("[{}] Unhandled exception: {}", correlationId, ex.getMessage(), ex);
        return ResponseEntity.status(CommonErrorCode.INTERNAL_ERROR.getHttpStatus())
                .body(ApiResponse.error(CommonErrorCode.INTERNAL_ERROR.getCode(),
                        CommonErrorCode.INTERNAL_ERROR.getMessage(), correlationId));
    }
}
