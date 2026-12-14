package com.eduflow.infra.shared.rest;

import com.eduflow.domain.shared.DomainException;
import com.eduflow.infra.shared.rest.dto.ApiDtos.ApiError;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.ext.ExceptionMapper;
import jakarta.ws.rs.ext.Provider;
import java.time.Instant;

@Provider
public class DomainExceptionMapper implements ExceptionMapper<DomainException> {
    @Override
    public Response toResponse(DomainException exception) {
        Response.Status status = switch (exception.kind()) {
            case BAD_REQUEST -> Response.Status.BAD_REQUEST;
            case NOT_FOUND -> Response.Status.NOT_FOUND;
            case CONFLICT -> Response.Status.CONFLICT;
        };
        String code = switch (exception.kind()) {
            case BAD_REQUEST -> "invalid_request";
            case NOT_FOUND -> "not_found";
            case CONFLICT -> "business_conflict";
        };
        return Response.status(status)
                .entity(new ApiError(code, exception.getMessage(), Instant.now().toString()))
                .build();
    }
}
