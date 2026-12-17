package com.asheef.talentflow.modules.auth.excpetion;

public class InvalidRefreshTokenException extends RuntimeException {

    private final String message;

    public InvalidRefreshTokenException(String message) {
        super(message);
        this.message = message;
    }

    @Override
    public String getMessage() {
        return message;
    }
}