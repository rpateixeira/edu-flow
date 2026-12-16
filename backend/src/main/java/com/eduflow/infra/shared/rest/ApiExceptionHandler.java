package com.eduflow.infra.shared.rest;

import com.eduflow.domain.shared.DomainException;
import com.eduflow.infra.shared.rest.dto.ApiDtos.ApiError;
import jakarta.servlet.ServletException;
import jakarta.validation.ConstraintViolationException;
import java.time.Instant;
import java.util.Comparator;
import java.util.stream.Stream;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.MessageSourceResolvable;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.validation.FieldError;
import org.springframework.web.ErrorResponse;
import org.springframework.web.ErrorResponseException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.HandlerMethodValidationException;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

/** Translates every API failure into the {@link ApiError} contract (code, message, timestamp). */
@RestControllerAdvice
public class ApiExceptionHandler {
    private static final Logger LOG = LoggerFactory.getLogger(ApiExceptionHandler.class);
    private static final String INVALID_DATA = "Os dados enviados são inválidos.";

    @ExceptionHandler(DomainException.class)
    public ResponseEntity<ApiError> domain(DomainException exception) {
        HttpStatus status = switch (exception.kind()) {
            case BAD_REQUEST -> HttpStatus.BAD_REQUEST;
            case NOT_FOUND -> HttpStatus.NOT_FOUND;
            case CONFLICT -> HttpStatus.CONFLICT;
        };
        String code = switch (exception.kind()) {
            case BAD_REQUEST -> "invalid_request";
            case NOT_FOUND -> "not_found";
            case CONFLICT -> "business_conflict";
        };
        return error(status, code, exception.getMessage());
    }

    @ExceptionHandler(ConstraintViolationException.class)
    public ResponseEntity<ApiError> constraintViolation(ConstraintViolationException exception) {
        return validation(exception.getConstraintViolations().stream()
                .map(violation -> violation.getPropertyPath() + ": " + violation.getMessage()));
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ApiError> invalidBody(MethodArgumentNotValidException exception) {
        return validation(Stream.concat(
                exception.getBindingResult().getFieldErrors().stream()
                        .map(error -> parameterName(exception) + "." + error.getField() + ": " + error.getDefaultMessage()),
                exception.getBindingResult().getGlobalErrors().stream()
                        .map(error -> parameterName(exception) + ": " + error.getDefaultMessage())));
    }

    @ExceptionHandler(HandlerMethodValidationException.class)
    public ResponseEntity<ApiError> invalidParameters(HandlerMethodValidationException exception) {
        return validation(exception.getParameterValidationResults().stream()
                .flatMap(result -> result.getResolvableErrors().stream()
                        .map(error -> path(result.getMethodParameter().getExecutable().getName() + "."
                                + result.getMethodParameter().getParameterName(), result.getContainerIndex(), error)
                                + ": " + error.getDefaultMessage())));
    }

    @ExceptionHandler({HttpMessageNotReadableException.class, MethodArgumentTypeMismatchException.class})
    public ResponseEntity<ApiError> unreadable(Exception exception) {
        return http(HttpStatus.BAD_REQUEST);
    }

    @ExceptionHandler({ServletException.class, ErrorResponseException.class})
    public ResponseEntity<ApiError> httpFailure(Exception exception) {
        if (exception instanceof ErrorResponse response) {
            return http(response.getStatusCode());
        }
        return unexpected(exception);
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ApiError> unexpected(Exception exception) {
        LOG.error("Unexpected failure while processing an API request", exception);
        return error(HttpStatus.INTERNAL_SERVER_ERROR, "internal_error", "Erro inesperado ao processar a requisição.");
    }

    private ResponseEntity<ApiError> validation(Stream<String> messages) {
        String message = messages.sorted(Comparator.naturalOrder()).findFirst().orElse(INVALID_DATA);
        return error(HttpStatus.BAD_REQUEST, "validation_error", message);
    }

    private ResponseEntity<ApiError> http(HttpStatusCode status) {
        int value = status.value();
        String message = switch (value) {
            case 400 -> "Requisição inválida.";
            case 401, 403 -> "Acesso não autorizado.";
            case 404 -> "Recurso não encontrado.";
            case 405 -> "Método HTTP não permitido.";
            default -> value >= 500 ? "Erro inesperado ao processar a requisição." : "Não foi possível processar a requisição.";
        };
        return error(status, value >= 500 ? "internal_error" : "http_error", message);
    }

    private static ResponseEntity<ApiError> error(HttpStatusCode status, String code, String message) {
        return ResponseEntity.status(status).body(new ApiError(code, message, Instant.now().toString()));
    }

    private static String parameterName(MethodArgumentNotValidException exception) {
        String name = exception.getParameter().getParameterName();
        return exception.getParameter().getExecutable().getName() + "." + (name == null ? "request" : name);
    }

    private static String path(String parameter, Integer index, MessageSourceResolvable error) {
        String base = (parameter == null ? "request" : parameter) + (index == null ? "" : "[" + index + "]");
        return error instanceof FieldError fieldError ? base + "." + fieldError.getField() : base;
    }
}
