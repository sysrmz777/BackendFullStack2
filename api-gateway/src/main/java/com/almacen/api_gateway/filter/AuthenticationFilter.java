package com.almacen.api_gateway.filter;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cloud.gateway.filter.GatewayFilter;
import org.springframework.cloud.gateway.filter.factory.AbstractGatewayFilterFactory;
import org.springframework.core.io.buffer.DataBuffer;
import org.springframework.http.HttpCookie;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

import java.nio.charset.StandardCharsets;
import java.util.List;

@Component
public class AuthenticationFilter extends AbstractGatewayFilterFactory<AuthenticationFilter.Config> {

    public static final String COOKIE_TOKEN_NAME = "access_token";

    @Value("${jwt.secret}")
    private String secret;

    private static final List<String> RUTAS_PUBLICAS = List.of(
        "/v3/api-docs",
        "/swagger-ui",
        "/swagger-resources",
        "/webjars"
    );

    public AuthenticationFilter() {
        super(Config.class);
    }

    public static class Config {
    }

    private boolean esRutaSwagger(ServerHttpRequest request) {
        String path = request.getURI().getPath();
        return RUTAS_PUBLICAS.stream().anyMatch(path::contains);
    }

    private boolean esLecturaCatalogoPublico(ServerHttpRequest request) {
        if (!HttpMethod.GET.equals(request.getMethod())) {
            return false;
        }
        String path = request.getURI().getPath();
        return path.startsWith("/api/v1/productos") || path.startsWith("/api/v1/categorias");
    }

    private String extraerToken(ServerHttpRequest request) {
        String authHeader = request.getHeaders().getFirst(HttpHeaders.AUTHORIZATION);
        if (authHeader != null && authHeader.startsWith("Bearer ")) {
            return authHeader.substring(7).trim();
        }
        HttpCookie cookie = request.getCookies().getFirst(COOKIE_TOKEN_NAME);
        if (cookie != null && cookie.getValue() != null && !cookie.getValue().isBlank()) {
            return cookie.getValue().trim();
        }
        return null;
    }

    @Override
    public GatewayFilter apply(Config config) {
        return (exchange, chain) -> {
            ServerHttpRequest request = exchange.getRequest();

            // Permitir preflight CORS (OPTIONS) y rutas Swagger sin validar JWT
            if (HttpMethod.OPTIONS.equals(request.getMethod()) || esRutaSwagger(request)) {
                return chain.filter(exchange);
            }

            // Limpiar headers internos para evitar suplantación desde el cliente
            ServerHttpRequest sanitizedRequest = request.mutate()
                    .headers(headers -> {
                        headers.remove("X-User-Username");
                        headers.remove("X-User-Roles");
                        headers.remove("X-User-Id");
                    })
                    .build();

            String token = extraerToken(request);

            // Permitir lectura pública del catálogo (GET /productos y GET /categorias)
            if (token == null || token.isBlank()) {
                if (esLecturaCatalogoPublico(request)) {
                    return chain.filter(exchange.mutate().request(sanitizedRequest).build());
                }
                return onError(exchange, "Acceso Denegado: Falta el token de autenticación", HttpStatus.UNAUTHORIZED);
            }

            try {
                Claims claims = Jwts.parserBuilder()
                        .setSigningKey(Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8)))
                        .build()
                        .parseClaimsJws(token)
                        .getBody();

                @SuppressWarnings("unchecked")
                List<String> roles = claims.get("roles", List.class);
                String rolesHeader = (roles != null) ? String.join(",", roles) : "";
                Object userIdObj = claims.get("userId");
                String userIdHeader = (userIdObj != null) ? String.valueOf(userIdObj) : "";

                ServerHttpRequest modifiedRequest = sanitizedRequest.mutate()
                        .header("X-User-Username", claims.getSubject() != null ? claims.getSubject() : "")
                        .header("X-User-Roles", rolesHeader)
                        .header("X-User-Id", userIdHeader)
                        .build();

                return chain.filter(exchange.mutate().request(modifiedRequest).build());

            } catch (Exception e) {
                if (esLecturaCatalogoPublico(request)) {
                    return chain.filter(exchange.mutate().request(sanitizedRequest).build());
                }
                return onError(exchange, "Acceso Denegado: Token inválido o expirado", HttpStatus.UNAUTHORIZED);
            }
        };
    }

    private Mono<Void> onError(ServerWebExchange exchange, String err, HttpStatus httpStatus) {
        exchange.getResponse().setStatusCode(httpStatus);
        exchange.getResponse().getHeaders().setContentType(MediaType.APPLICATION_JSON);
        String body = "{\"status\":" + httpStatus.value() + ",\"mensaje\":\"" + err + "\"}";
        DataBuffer buffer = exchange.getResponse().bufferFactory().wrap(body.getBytes(StandardCharsets.UTF_8));
        return exchange.getResponse().writeWith(Mono.just(buffer));
    }
}
