package com.lottomate.common.error;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.method.annotation.HandlerMethodValidationException;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;

/** 모든 오류를 docs/api-draft.md의 실패 응답 형식으로 바꾼다. */
@RestControllerAdvice
public class GlobalExceptionHandler extends ResponseEntityExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    @ExceptionHandler(BusinessException.class)
    ResponseEntity<ErrorResponse> handleBusiness(BusinessException ex) {
        ErrorCode code = ex.errorCode();
        if (code.status().is5xxServerError()) {
            log.error("요청 처리 실패: {}", code, ex);
        }
        return ResponseEntity.status(code.status()).body(ErrorResponse.of(code));
    }

    @ExceptionHandler(Exception.class)
    ResponseEntity<ErrorResponse> handleUnexpected(Exception ex) {
        log.error("예상하지 못한 오류", ex);
        ErrorCode code = ErrorCode.COMMON_INTERNAL_ERROR;
        return ResponseEntity.status(code.status()).body(ErrorResponse.of(code));
    }

    /** 스프링이 던지는 예외(없는 주소, 잘못된 파라미터 등). HTTP 상태는 그대로 두고 본문만 바꾼다. */
    @Override
    protected ResponseEntity<Object> handleExceptionInternal(Exception ex, Object body, HttpHeaders headers,
            HttpStatusCode status, WebRequest request) {
        return ResponseEntity.status(status).headers(headers).body(ErrorResponse.of(toErrorCode(ex, status)));
    }

    private static ErrorCode toErrorCode(Exception ex, HttpStatusCode status) {
        if (status.is5xxServerError()) {
            log.error("요청 처리 실패", ex);
            return ErrorCode.COMMON_INTERNAL_ERROR;
        }
        if (ex instanceof HandlerMethodValidationException || ex instanceof MethodArgumentNotValidException) {
            return ErrorCode.COMMON_VALIDATION_ERROR;
        }
        return status.isSameCodeAs(HttpStatus.NOT_FOUND) ? ErrorCode.COMMON_NOT_FOUND : ErrorCode.COMMON_INVALID_REQUEST;
    }
}
