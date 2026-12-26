package com.example.library.config;

import com.example.library.security.SecurityResponseHandler;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http, SecurityResponseHandler responseHandler) throws Exception {
        http
                // Pure REST API -> CSRF protection is not needed
                .csrf(csrf -> csrf.disable())
                // Allow the H2 console to be shown inside a frame
                .headers(headers -> headers.frameOptions(frame -> frame.sameOrigin()))
                .authorizeHttpRequests(auth -> auth
                        // Swagger UI / OpenAPI docs are public
                        .requestMatchers("/swagger-ui.html", "/swagger-ui/**", "/v3/api-docs/**").permitAll()
                        // Static pages, uploaded files and H2 console are public
                        .requestMatchers("/", "/index.html", "/upload.html", "/uploads/**", "/h2-console/**", "/error").permitAll()
                        // Profile of the logged-in user requires authentication
                        .requestMatchers("/api/profile").authenticated()
                        // Reading data is public
                        .requestMatchers(HttpMethod.GET, "/api/**").permitAll()
                        // Write operations (POST, PUT, DELETE) require authentication
                        .requestMatchers(HttpMethod.POST, "/api/**").authenticated()
                        .requestMatchers(HttpMethod.PUT, "/api/**").authenticated()
                        .requestMatchers(HttpMethod.DELETE, "/api/**").authenticated()
                        .anyRequest().authenticated())
                // HTTP Basic authentication (no HTML login form)
                .httpBasic(basic -> basic.authenticationEntryPoint(responseHandler))
                // Localized JSON for 401, 403 and logout
                .exceptionHandling(errors -> errors
                        .authenticationEntryPoint(responseHandler)
                        .accessDeniedHandler(responseHandler))
                .logout(logout -> logout.logoutSuccessHandler(responseHandler));
        return http.build();
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
}
