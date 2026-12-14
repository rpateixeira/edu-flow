package com.eduflow.infra.shared.rest;

import com.eduflow.infra.shared.rest.dto.ApiDtos.ApiError;
import jakarta.validation.ConstraintViolationException;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.ext.ExceptionMapper;
import jakarta.ws.rs.ext.Provider;
import java.time.Instant;

@Provider
public class ValidationExceptionMapper implements ExceptionMapper<ConstraintViolationException> {
    @Override
    public Response toResponse(ConstraintViolationException exception) {
        String message = exception.getConstraintViolations().stream()
                .map(violation -> violation.getPropertyPath() + ": " + violation.getMessage())
                .sorted()
                .findFirst()
                .orElse("Os dados enviados são inválidos.");
        return Response.status(Response.Status.BAD_REQUEST)
                .entity(new ApiError("validation_error", message, Instant.now().toString()))
                .build();
    }
}
