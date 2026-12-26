package com.example.library.dto;

/** Localized status message, e.g. after a successful delete. */
public record MessageResponse(int status, String message) {
}
