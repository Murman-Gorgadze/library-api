package com.example.library.security;

import com.example.library.dto.MessageResponse;
import com.example.library.exception.ErrorResponse;
import com.example.library.i18n.Messages;
import com.example.library.logging.LogSanitizer;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.InsufficientAuthenticationException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.security.web.access.AccessDeniedHandler;
import org.springframework.security.web.authentication.logout.LogoutSuccessHandler;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.LocaleResolver;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.util.Locale;

/**
 * Localized JSON responses for 401, 403 and logout. These are produced inside the security filter chain,
 * where GlobalExceptionHandler is not reached.
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class SecurityResponseHandler implements AuthenticationEntryPoint, AccessDeniedHandler, LogoutSuccessHandler {

    private final Messages messages;
    private final LocaleResolver localeResolver;
    private final ObjectMapper objectMapper;

    // 401 - credentials are missing or wrong
    @Override
    public void commence(HttpServletRequest request, HttpServletResponse response, AuthenticationException ex)
            throws IOException {
        boolean missing = ex instanceof InsufficientAuthenticationException;
        log.warn("Unauthorized: {} {} ({})", request.getMethod(), LogSanitizer.clean(request.getRequestURI()),
                missing ? "no credentials" : "invalid credentials");
        response.setHeader(HttpHeaders.WWW_AUTHENTICATE, "Basic realm=\"Library API\"");
        writeError(request, response, HttpStatus.UNAUTHORIZED,
                missing ? "error.auth.required" : "error.auth.bad-credentials");
    }

    // 403 - authenticated, but not allowed
    @Override
    public void handle(HttpServletRequest request, HttpServletResponse response, AccessDeniedException ex)
            throws IOException {
        log.warn("Access denied: {} {}, user={}", request.getMethod(), LogSanitizer.clean(request.getRequestURI()),
                LogSanitizer.clean(request.getRemoteUser()));
        writeError(request, response, HttpStatus.FORBIDDEN, "error.auth.forbidden");
    }

    @Override
    public void onLogoutSuccess(HttpServletRequest request, HttpServletResponse response, Authentication authentication)
            throws IOException {
        log.info("Logout completed");
        String message = messages.get(localeResolver.resolveLocale(request), "success.logout");
        write(response, HttpStatus.OK, new MessageResponse(HttpStatus.OK.value(), message));
    }

    private void writeError(HttpServletRequest request, HttpServletResponse response, HttpStatus status, String key)
            throws IOException {
        Locale locale = localeResolver.resolveLocale(request);
        write(response, status, new ErrorResponse(LocalDateTime.now(), status.value(),
                messages.get(locale, "http." + status.value()), messages.get(locale, key),
                request.getRequestURI(), null));
    }

    private void write(HttpServletResponse response, HttpStatus status, Object body) throws IOException {
        response.setStatus(status.value());
        response.setContentType(MediaType.APPLICATION_JSON_VALUE);
        response.setCharacterEncoding(StandardCharsets.UTF_8.name());
        objectMapper.writeValue(response.getWriter(), body);
    }
}
