package com.example.library.i18n;

import lombok.RequiredArgsConstructor;
import org.springframework.context.MessageSource;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.stereotype.Component;

import java.util.Arrays;
import java.util.Locale;

/** Resolves texts from messages*.properties. */
@Component
@RequiredArgsConstructor
public class Messages {

    private final MessageSource messageSource;

    /** Text in the locale of the current request. */
    public String get(String key, Object... args) {
        return get(LocaleContextHolder.getLocale(), key, args);
    }

    /** Text in the given locale (needed in security filters, which run before Spring MVC sets the locale). */
    public String get(Locale locale, String key, Object... args) {
        // Converted to strings so that MessageFormat does not print id 1000 as "1,000"
        Object[] texts = Arrays.stream(args).map(String::valueOf).toArray();
        return messageSource.getMessage(key, texts, locale);
    }
}
