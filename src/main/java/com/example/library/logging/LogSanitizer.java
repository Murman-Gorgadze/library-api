package com.example.library.logging;

/** Makes client-supplied text safe to log: no line breaks (forged log entries) and limited length. */
public final class LogSanitizer {

    private static final int MAX_LENGTH = 100;

    private LogSanitizer() {
    }

    public static String clean(String value) {
        if (value == null) {
            return "-";
        }
        String text = value.replaceAll("[\\p{Cntrl}\\u0085\\u2028\\u2029]", "_");
        return text.length() > MAX_LENGTH ? text.substring(0, MAX_LENGTH) + "..." : text;
    }
}
