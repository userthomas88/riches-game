package com.riches.engine;

/**
 * Rule violation raised by the pure engine. The web layer maps the stable
 * machine code to an HTTP status and structured error body.
 */
public class RuleException extends RuntimeException {

    private final String code;

    public RuleException(String code, String message) {
        super(message);
        this.code = code;
    }

    public String getCode() {
        return code;
    }
}
