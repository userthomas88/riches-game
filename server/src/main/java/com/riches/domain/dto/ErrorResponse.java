package com.riches.domain.dto;

/** Stable machine-readable error contract. Codes are part of the v1 API. */
public class ErrorResponse {

    private String code;
    private String message;
    private boolean retryable;
    private String correlationId;

    public ErrorResponse() {
    }

    public ErrorResponse(String code, String message, boolean retryable, String correlationId) {
        this.code = code;
        this.message = message;
        this.retryable = retryable;
        this.correlationId = correlationId;
    }

    public String getCode() {
        return code;
    }

    public void setCode(String code) {
        this.code = code;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public boolean isRetryable() {
        return retryable;
    }

    public void setRetryable(boolean retryable) {
        this.retryable = retryable;
    }

    public String getCorrelationId() {
        return correlationId;
    }

    public void setCorrelationId(String correlationId) {
        this.correlationId = correlationId;
    }
}
