package com.oow.todowithspirit.common.exception;

import com.oow.todowithspirit.common.response.ApiResponse;
import com.oow.todowithspirit.common.response.ErrorDetail;
import com.oow.todowithspirit.common.response.FieldErrorInfo;
import jakarta.validation.ConstraintViolationException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.HttpMediaTypeNotSupportedException;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.servlet.resource.NoResourceFoundException;

import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(ApiException.class)
    public ResponseEntity<ApiResponse<ErrorDetail>> handleApiException(ApiException e) {
        ErrorCode errorCode = e.getErrorCode();
        return ResponseEntity
                .status(errorCode.getHttpStatus())
                .body(ApiResponse.fail(
                        ErrorDetail.of(errorCode.getHttpStatus().value(), errorCode.getCode(), e.getDescription())
                ));
    }

    // @Valid, @Validated 검증 실패
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ApiResponse<ErrorDetail>> handleMethodArgumentNotValid(MethodArgumentNotValidException e) {
        List<FieldErrorInfo> errors = e.getBindingResult().getFieldErrors().stream()
                .map(fe -> FieldErrorInfo.of(fe.getField(), fe.getDefaultMessage()))
                .collect(Collectors.toList());

        return ResponseEntity
                .badRequest()
                .body(ApiResponse.fail(
                        ErrorDetail.of(400, ErrorCode.INVALID_PARAMETER.getCode(), errors)
                ));
    }

    // 요청 body 파싱 실패 (JSON 문법 오류, enum에 없는 값 등)
    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ApiResponse<ErrorDetail>> handleHttpMessageNotReadable(HttpMessageNotReadableException e) {
        List<FieldErrorInfo> errors = List.of(
                FieldErrorInfo.of("Request body is missing or contains an invalid value")
        );

        return ResponseEntity
                .badRequest()
                .body(ApiResponse.fail(
                        ErrorDetail.of(400, ErrorCode.INVALID_PARAMETER.getCode(), errors)
                ));
    }

    // @Validated 붙은 @RequestParam/@PathVariable 검증 실패
    @ExceptionHandler(ConstraintViolationException.class)
    public ResponseEntity<ApiResponse<ErrorDetail>> handleConstraintViolation(ConstraintViolationException e) {
        List<FieldErrorInfo> errors = e.getConstraintViolations().stream()
                .map(cv -> FieldErrorInfo.of(cv.getPropertyPath().toString(), cv.getMessage()))
                .collect(Collectors.toList());

        return ResponseEntity
                .badRequest()
                .body(ApiResponse.fail(
                        ErrorDetail.of(400, ErrorCode.INVALID_PARAMETER.getCode(), errors)
                ));
    }

    // @RequestParam 누락
    @ExceptionHandler(MissingServletRequestParameterException.class)
    public ResponseEntity<ApiResponse<ErrorDetail>> handleMissingParameter(MissingServletRequestParameterException e) {
        List<FieldErrorInfo> errors = List.of(
                FieldErrorInfo.of(e.getParameterName(), e.getParameterName() + " is required")
        );

        return ResponseEntity
                .badRequest()
                .body(ApiResponse.fail(
                        ErrorDetail.of(400, ErrorCode.MISSING_PARAMETER.getCode(), errors)
                ));
    }

    // @RequestParam/@PathVariable 형식 오류 (날짜 형식, enum에 없는 값, 숫자가 아닌 id 등)
    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<ApiResponse<ErrorDetail>> handleTypeMismatch(MethodArgumentTypeMismatchException e) {
        List<FieldErrorInfo> errors = List.of(FieldErrorInfo.of(e.getName(), "Invalid value"));
        return ResponseEntity
                .badRequest()
                .body(ApiResponse.fail(
                        ErrorDetail.of(400, ErrorCode.INVALID_PARAMETER.getCode(), errors)
                ));
    }

    // 존재하지 않는 경로 (로그인 상태이거나 공개 경로 아래에서 틀린 경우)
    @ExceptionHandler(NoResourceFoundException.class)
    public ResponseEntity<ApiResponse<ErrorDetail>> handleNoResourceFound(NoResourceFoundException e) {
        return fail(ErrorCode.NOT_FOUND, "Resource not found");
    }

    @ExceptionHandler(HttpRequestMethodNotSupportedException.class)
    public ResponseEntity<ApiResponse<ErrorDetail>> handleMethodNotSupported(HttpRequestMethodNotSupportedException e) {
        return fail(ErrorCode.METHOD_NOT_ALLOWED, "Request method '" + e.getMethod() + "' is not supported");
    }

    @ExceptionHandler(HttpMediaTypeNotSupportedException.class)
    public ResponseEntity<ApiResponse<ErrorDetail>> handleMediaTypeNotSupported(HttpMediaTypeNotSupportedException e) {
        return fail(ErrorCode.UNSUPPORTED_MEDIA_TYPE, "Content-Type must be application/json");
    }

    // 예상하지 못한 오류: 내부 메시지(SQL, 클래스명 등)가 응답에 노출되지 않도록 서버 로그에만 남김
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ApiResponse<ErrorDetail>> handleException(Exception e) {
        log.error("[handleException] Unexpected error", e);
        return fail(ErrorCode.INTERNAL_SERVER_ERROR, "Internal server error");
    }

    private ResponseEntity<ApiResponse<ErrorDetail>> fail(ErrorCode errorCode, String message) {
        return ResponseEntity
                .status(errorCode.getHttpStatus())
                .body(ApiResponse.fail(
                        ErrorDetail.of(errorCode.getHttpStatus().value(), errorCode.getCode(), List.of(FieldErrorInfo.of(message)))
                ));
    }
}