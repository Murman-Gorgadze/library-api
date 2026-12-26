package com.example.library.exception;

import lombok.Getter;

/** Base for exceptions whose client message is a key in messages*.properties. */
@Getter
public abstract class LocalizedException extends RuntimeException {

    private final String messageKey;
    private final transient Object[] args;

    protected LocalizedException(String messageKey, Object... args) {
        super(messageKey);
        this.messageKey = messageKey;
        this.args = args;
    }
}
