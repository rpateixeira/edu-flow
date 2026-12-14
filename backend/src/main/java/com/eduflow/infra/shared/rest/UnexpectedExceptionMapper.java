package com.eduflow.infra.shared.rest;

import com.eduflow.infra.shared.rest.dto.ApiDtos.ApiError;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.ext.ExceptionMapper;
import jakarta.ws.rs.ext.Provider;
import java.time.Instant;
import org.jboss.logging.Logger;

@Provider
public class UnexpectedExceptionMapper implements ExceptionMapper<Exception> {
    private static final Logger LOG = Logger.getLogger(UnexpectedExceptionMapper.class);

    @Override
    public Response toResponse(Exception exception) {
        LOG.error("Unexpected failure while processing an API request", exception);
        return Response.serverError()
                .entity(new ApiError(
                        "internal_error",
                        "Erro inesperado ao processar a requisição.",
                        Instant.now().toString()))
                .build();
    }
}
