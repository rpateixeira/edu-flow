package com.eduflow.infra.shared.rest;

import java.util.Arrays;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/** Allows the Angular frontend (localhost and the LAN origin exported by start-lan.sh) to call the API. */
@Configuration
public class CorsConfiguration implements WebMvcConfigurer {
    private final String[] origins;
    private final String[] methods;
    private final String[] headers;

    public CorsConfiguration(
            @Value("${eduflow.cors.origins}") String origins,
            @Value("${eduflow.cors.methods}") String methods,
            @Value("${eduflow.cors.headers}") String headers) {
        this.origins = split(origins);
        this.methods = split(methods);
        this.headers = split(headers);
    }

    @Override
    public void addCorsMappings(CorsRegistry registry) {
        registry.addMapping("/**").allowedOrigins(origins).allowedMethods(methods).allowedHeaders(headers);
    }

    private static String[] split(String value) {
        return Arrays.stream(value.split(",")).map(String::trim).filter(item -> !item.isEmpty()).distinct()
                .toArray(String[]::new);
    }
}
