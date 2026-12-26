package com.example.library.i18n;

import jakarta.servlet.http.HttpServletRequest;
import org.springframework.web.servlet.i18n.AcceptHeaderLocaleResolver;

import java.util.List;
import java.util.Locale;

/**
 * Stateless locale resolution for the REST API, in this order:
 * {@code ?lang=en} parameter, {@code Accept-Language} header, default locale (Georgian).
 * Unsupported languages are skipped.
 */
public class RequestLocaleResolver extends AcceptHeaderLocaleResolver {

    public static final String LANG_PARAMETER = "lang";

    public RequestLocaleResolver(Locale defaultLocale, List<Locale> supportedLocales) {
        setDefaultLocale(defaultLocale);
        setSupportedLocales(supportedLocales);
    }

    @Override
    public Locale resolveLocale(HttpServletRequest request) {
        String lang = request.getParameter(LANG_PARAMETER);
        if (lang != null) {
            String language = Locale.forLanguageTag(lang.trim().replace('_', '-')).getLanguage();
            for (Locale supported : getSupportedLocales()) {
                if (supported.getLanguage().equals(language)) {
                    return supported;
                }
            }
        }
        return super.resolveLocale(request);
    }
}
