package com.enterprise.knowledge.exception;

public class InvalidRefreshTokenException extends RuntimeException {

    public InvalidRefreshTokenException() {
        super("The refresh token is invalid, expired, or has already been used.");
    }
}
