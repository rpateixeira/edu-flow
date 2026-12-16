package com.eduflow.infra.shared.rest;

import org.springframework.http.ResponseEntity;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

public final class RestResponses {
    private RestResponses() {
    }

    /** 201 Created with an absolute Location header (same behaviour as the previous JAX-RS resources). */
    public static <T> ResponseEntity<T> created(String path, T body) {
        return ResponseEntity.created(ServletUriComponentsBuilder.fromCurrentContextPath().path(path).build().toUri())
                .body(body);
    }
}
