package com.example.library.exception;

import com.example.library.i18n.Messages;
import com.example.library.logging.LogSanitizer;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.mapping.PropertyReferenceException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.HttpMediaTypeException;
import org.springframework.web.HttpMediaTypeNotAcceptableException;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.multipart.MaxUploadSizeExceededException;
import org.springframework.web.multipart.support.MissingServletRequestPartException;
import org.springframework.web.servlet.resource.NoResourceFoundException;

import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Centralized exception handling: every error is returned as a structured JSON {@link ErrorResponse}
 * in the language of the request. Client errors are logged as WARN, unexpected ones as ERROR with a stack trace.
 * Log entries contain message keys and field names, not the submitted values.
 */
@Slf4j
@RestControllerAdvice
@RequiredArgsConstructor
public class GlobalExceptionHandler {

    private final Messages messages;

    // 400 - request body failed @Valid validation (texts are already localized by the validator)
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErrorResponse> handleValidation(MethodArgumentNotValidException ex, HttpServletRequest request) {
        Map<String, String> errors = new LinkedHashMap<>();
        ex.getBindingResult().getFieldErrors()
                .forEach(e -> errors.put(e.getField(), e.getDefaultMessage()));
        logClientError(HttpStatus.BAD_REQUEST, request, "validation failed for fields " + errors.keySet());
        return build(HttpStatus.BAD_REQUEST, request, errors, "error.validation");
    }

    // 404 - entity with the requested id does not exist
    @ExceptionHandler(ResourceNotFoundException.class)
    public ResponseEntity<ErrorResponse> handleNotFound(ResourceNotFoundException ex, HttpServletRequest request) {
        return clientError(HttpStatus.NOT_FOUND, request, ex.getMessageKey(), ex.getArgs());
    }

    // 404 - URL does not exist
    @ExceptionHandler(NoResourceFoundException.class)
    public ResponseEntity<ErrorResponse> handleNoResource(NoResourceFoundException ex, HttpServletRequest request) {
        return clientError(HttpStatus.NOT_FOUND, request, "error.endpoint.not-found", request.getRequestURI());
    }

    // 400 - business rule violations (duplicate email/ISBN, bad file type, ...)
    @ExceptionHandler(BadRequestException.class)
    public ResponseEntity<ErrorResponse> handleBadRequest(BadRequestException ex, HttpServletRequest request) {
        return clientError(HttpStatus.BAD_REQUEST, request, ex.getMessageKey(), ex.getArgs());
    }

    // 400 - invalid values rejected by the framework, e.g. ?direction=foo or ?size=0
    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<ErrorResponse> handleIllegalArgument(IllegalArgumentException ex, HttpServletRequest request) {
        logClientError(HttpStatus.BAD_REQUEST, request, LogSanitizer.clean(ex.getMessage()));
        return build(HttpStatus.BAD_REQUEST, request, null, "error.invalid-argument");
    }

    // 400 - wrong parameter type, e.g. /api/books/abc
    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<ErrorResponse> handleTypeMismatch(MethodArgumentTypeMismatchException ex, HttpServletRequest request) {
        return clientError(HttpStatus.BAD_REQUEST, request, "error.type-mismatch", ex.getValue(), ex.getName());
    }

    // 400 - required query parameter or file is missing
    @ExceptionHandler(MissingServletRequestParameterException.class)
    public ResponseEntity<ErrorResponse> handleMissingParameter(MissingServletRequestParameterException ex, HttpServletRequest request) {
        return clientError(HttpStatus.BAD_REQUEST, request, "error.missing-parameter", ex.getParameterName());
    }

    @ExceptionHandler(MissingServletRequestPartException.class)
    public ResponseEntity<ErrorResponse> handleMissingPart(MissingServletRequestPartException ex, HttpServletRequest request) {
        return clientError(HttpStatus.BAD_REQUEST, request, "error.missing-parameter", ex.getRequestPartName());
    }

    // 400 - malformed or missing JSON body
    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ErrorResponse> handleNotReadable(HttpMessageNotReadableException ex, HttpServletRequest request) {
        return clientError(HttpStatus.BAD_REQUEST, request, "error.malformed-json");
    }

    // 400 - unknown sort field, e.g. ?sortBy=foo
    @ExceptionHandler(PropertyReferenceException.class)
    public ResponseEntity<ErrorResponse> handlePropertyReference(PropertyReferenceException ex, HttpServletRequest request) {
        return clientError(HttpStatus.BAD_REQUEST, request, "error.unknown-sort-field", ex.getPropertyName());
    }

    // 405 - e.g. PATCH /api/books/1
    @ExceptionHandler(HttpRequestMethodNotSupportedException.class)
    public ResponseEntity<ErrorResponse> handleMethodNotSupported(HttpRequestMethodNotSupportedException ex, HttpServletRequest request) {
        ResponseEntity<ErrorResponse> response =
                clientError(HttpStatus.METHOD_NOT_ALLOWED, request, "error.method-not-supported", ex.getMethod());
        return ResponseEntity.status(response.getStatusCode()).headers(ex.getHeaders()).body(response.getBody());
    }

    // 406 / 415 - unsupported Accept or Content-Type
    @ExceptionHandler(HttpMediaTypeException.class)
    public ResponseEntity<ErrorResponse> handleMediaType(HttpMediaTypeException ex, HttpServletRequest request) {
        HttpStatus status = ex instanceof HttpMediaTypeNotAcceptableException
                ? HttpStatus.NOT_ACCEPTABLE : HttpStatus.UNSUPPORTED_MEDIA_TYPE;
        return clientError(status, request, "error.media-type");
    }

    // 413 - uploaded file is larger than spring.servlet.multipart.max-file-size
    @ExceptionHandler(MaxUploadSizeExceededException.class)
    public ResponseEntity<ErrorResponse> handleTooLarge(MaxUploadSizeExceededException ex, HttpServletRequest request) {
        return clientError(HttpStatus.PAYLOAD_TOO_LARGE, request, "error.file.too-large");
    }

    // 409 - database constraint violated, e.g. update to an email that another author uses
    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<ErrorResponse> handleDataIntegrity(DataIntegrityViolationException ex, HttpServletRequest request) {
        return clientError(HttpStatus.CONFLICT, request, "error.data-conflict");
    }

    // 500 - anything else; details go to the log only, not to the client
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorResponse> handleOther(Exception ex, HttpServletRequest request) {
        log.error("{} {} -> 500: unexpected error", request.getMethod(),
                LogSanitizer.clean(request.getRequestURI()), ex);
        return build(HttpStatus.INTERNAL_SERVER_ERROR, request, null, "error.unexpected");
    }

    private ResponseEntity<ErrorResponse> clientError(HttpStatus status, HttpServletRequest request,
                                                      String messageKey, Object... args) {
        logClientError(status, request, messageKey);
        return build(status, request, null, messageKey, args);
    }

    private void logClientError(HttpStatus status, HttpServletRequest request, String reason) {
        log.warn("{} {} -> {}: {}", request.getMethod(), LogSanitizer.clean(request.getRequestURI()),
                status.value(), reason);
    }

    private ResponseEntity<ErrorResponse> build(HttpStatus status, HttpServletRequest request,
                                                Map<String, String> validationErrors, String messageKey, Object... args) {
        ErrorResponse body = new ErrorResponse(LocalDateTime.now(), status.value(),
                messages.get("http." + status.value()), messages.get(messageKey, args),
                request.getRequestURI(), validationErrors);
        return ResponseEntity.status(status).body(body);
    }
}
