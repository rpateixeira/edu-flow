package com.eduflow.infra.shared.rest;

import com.eduflow.infra.shared.rest.dto.ApiDtos.ApiError;
import jakarta.ws.rs.WebApplicationException;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.ext.ExceptionMapper;
import jakarta.ws.rs.ext.Provider;
import java.time.Instant;

@Provider
public class WebApplicationExceptionMapper implements ExceptionMapper<WebApplicationException> {
    @Override
    public Response toResponse(WebApplicationException exception) {
        int status = exception.getResponse().getStatus();
        String message = switch (status) {
            case 400 -> "Requisição inválida.";
            case 401, 403 -> "Acesso não autorizado.";
            case 404 -> "Recurso não encontrado.";
            case 405 -> "Método HTTP não permitido.";
            default -> status >= 500 ? "Erro inesperado ao processar a requisição." : "Não foi possível processar a requisição.";
        };
        String code = status >= 500 ? "internal_error" : "http_error";
        return Response.status(status)
                .entity(new ApiError(code, message, Instant.now().toString()))
                .build();
    }
}
