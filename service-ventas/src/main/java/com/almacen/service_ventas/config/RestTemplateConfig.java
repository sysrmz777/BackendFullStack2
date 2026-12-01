package com.almacen.service_ventas.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.client.ClientHttpRequestInterceptor;
import org.springframework.web.client.RestTemplate;

@Configuration
public class RestTemplateConfig {

    // Interceptor de headers internos
    @Bean
    public RestTemplate restTemplate() {
        RestTemplate restTemplate = new RestTemplate();
        ClientHttpRequestInterceptor headerInterceptor = (request, body, execution) -> {
            request.getHeaders().add("X-User-Username", "sistema-ventas");
            request.getHeaders().add("X-User-Roles", "ADMINISTRADOR");
            return execution.execute(request, body);
        };
        restTemplate.getInterceptors().add(headerInterceptor);
        return restTemplate;
    }
}