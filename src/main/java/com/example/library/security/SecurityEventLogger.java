package com.example.library.security;

import com.example.library.logging.LogSanitizer;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.event.EventListener;
import org.springframework.security.authentication.event.AbstractAuthenticationFailureEvent;
import org.springframework.security.authentication.event.AuthenticationSuccessEvent;
import org.springframework.stereotype.Component;

/** Logs authentication results. Only the username is logged, never the password or the Authorization header. */
@Slf4j
@Component
public class SecurityEventLogger {

    @EventListener
    public void onSuccess(AuthenticationSuccessEvent event) {
        log.info("Authentication succeeded: user={}, roles={}",
                LogSanitizer.clean(event.getAuthentication().getName()), event.getAuthentication().getAuthorities());
    }

    @EventListener
    public void onFailure(AbstractAuthenticationFailureEvent event) {
        log.warn("Authentication failed: user={}, reason={}",
                LogSanitizer.clean(event.getAuthentication().getName()),
                event.getException().getClass().getSimpleName());
    }
}
