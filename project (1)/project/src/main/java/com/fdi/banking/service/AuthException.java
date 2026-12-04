package com.fdi.banking.service;

public class AuthException extends RuntimeException {
    public AuthException(String message) {
        super(message);
    }
}
