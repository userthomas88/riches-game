package com.riches.controller;

import com.riches.domain.dto.ErrorResponse;
import com.riches.service.ApiException;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.servlet.resource.NoResourceFoundException;

import java.util.UUID;

/** Converts every failure to the small, stable ErrorResponse contract. */
@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(ApiException.class)
    public ResponseEntity<ErrorResponse> handleApi(ApiException ex) {
        return jsonError(ex.getStatus(),
                new ErrorResponse(ex.getCode(), ex.getMessage(), ex.isRetryable(), newId()));
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErrorResponse> handleValidation(MethodArgumentNotValidException ex) {
        String message = ex.getBindingResult().getFieldErrors().stream()
                .findFirst()
                .map(e -> e.getField() + " " + e.getDefaultMessage())
                .orElse("请求参数不合法");
        return jsonError(HttpStatus.BAD_REQUEST,
                new ErrorResponse("VALIDATION_ERROR", message, false, newId()));
    }

    /**
     * Missing static resources must stay 404 (the static handler may have preset
     * a binary content type), never fall through to the generic 500 handler.
     */
    @ExceptionHandler(NoResourceFoundException.class)
    public ResponseEntity<ErrorResponse> handleMissingResource(NoResourceFoundException ex) {
        return jsonError(HttpStatus.NOT_FOUND,
                new ErrorResponse("RESOURCE_NOT_FOUND", "资源不存在", false, newId()));
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorResponse> handleUnexpected(Exception ex) {
        return jsonError(HttpStatus.INTERNAL_SERVER_ERROR,
                new ErrorResponse("INTERNAL_ERROR", "服务器内部错误", true, newId()));
    }

    private ResponseEntity<ErrorResponse> jsonError(HttpStatus status, ErrorResponse body) {
        return ResponseEntity.status(status).contentType(MediaType.APPLICATION_JSON).body(body);
    }

    private String newId() {
        return UUID.randomUUID().toString();
    }
}
