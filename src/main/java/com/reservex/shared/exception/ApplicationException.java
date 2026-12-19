package com.reservex.shared.exception;

public class ApplicationException extends RuntimeException {
    public enum Reason {
        INVALID_INPUT,
        AUTHENTICATION_REQUIRED,
        ACCESS_DENIED,
        NOT_FOUND,
        CONFLICT
    }

    private final Reason reason;

    public ApplicationException(Reason reason, String message) {
        this(reason, message, null);
    }

    public ApplicationException(Reason reason, String message, Throwable cause) {
        super(message, cause);
        this.reason = reason;
    }

    public Reason getReason() {
        return reason;
    }
}
