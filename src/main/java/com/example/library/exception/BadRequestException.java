package com.example.library.exception;

/** Business rule violation: duplicate email/ISBN, bad file type, ... */
public class BadRequestException extends LocalizedException {
    public BadRequestException(String messageKey, Object... args) {
        super(messageKey, args);
    }
}
