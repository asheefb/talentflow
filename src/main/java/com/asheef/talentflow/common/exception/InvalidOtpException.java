package com.asheef.talentflow.common.exception;

public class InvalidOtpException extends RuntimeException {
    private final String message;

    public InvalidOtpException(String message) {
        super(message);
        this.message = message;
    }

    @Override
    public String getMessage() {
        return message;
    }
}
