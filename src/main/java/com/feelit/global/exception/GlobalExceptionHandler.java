
package com.feelit.global.exception;

import com.feelit.global.response.ApiResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.ErrorResponse;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;

import java.util.Arrays;

@RestControllerAdvice
public class GlobalExceptionHandler
        extends ResponseEntityExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    @ExceptionHandler(CustomException.class)
    public ResponseEntity<ApiResponse<Void>> handleCustomException(
            CustomException exception) {
        ErrorCode errorCode = exception.getErrorCode();

        return ResponseEntity
                .status(errorCode.getHttpStatus())
                .body(ApiResponse.failure(
                        errorCode.getCode(),
                        errorCode.getMessage()));
    }

    @Override
    protected ResponseEntity<Object> createResponseEntity(
            Object body,
            HttpHeaders headers,
            HttpStatusCode statusCode,
            WebRequest request) {
        return ResponseEntity
                .status(statusCode)
                .headers(headers)
                .contentType(MediaType.APPLICATION_JSON)
                .body(toErrorResponse(statusCode));
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ApiResponse<Void>> handleUnexpectedException(
            Exception exception) {
        if (exception instanceof ErrorResponse errorResponse) {
            HttpStatusCode statusCode = errorResponse.getStatusCode();

            return ResponseEntity
                    .status(statusCode)
                    .headers(errorResponse.getHeaders())
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(toErrorResponse(statusCode));
        }

        log.error("Unexpected server error", exception);

        CommonErrorCode errorCode = CommonErrorCode.INTERNAL_SERVER_ERROR;

        return ResponseEntity
                .status(errorCode.getHttpStatus())
                .body(ApiResponse.failure(
                        errorCode.getCode(),
                        errorCode.getMessage()));
    }

    private ApiResponse<Void> toErrorResponse(
            HttpStatusCode statusCode) {
        return Arrays.stream(CommonErrorCode.values())
                .filter(errorCode -> errorCode.getHttpStatus().value() == statusCode.value())
                .findFirst()
                .map(errorCode -> ApiResponse.failure(
                        errorCode.getCode(),
                        errorCode.getMessage()))
                .orElseGet(() -> ApiResponse.failure(
                        "COMMON_" + statusCode.value(),
                        statusCode.is5xxServerError()
                                ? "서버 오류가 발생했습니다."
                                : "요청을 처리할 수 없습니다."));
    }
}
