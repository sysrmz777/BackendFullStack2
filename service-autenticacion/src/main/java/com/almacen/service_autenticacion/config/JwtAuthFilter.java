package com.almacen.service_autenticacion.config;

import com.almacen.service_autenticacion.service.JwtService;
import io.jsonwebtoken.Claims;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

@Component
public class JwtAuthFilter extends OncePerRequestFilter {

    private final JwtService jwtService;

    public JwtAuthFilter(JwtService jwtService) {
        this.jwtService = jwtService;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
            throws ServletException, IOException {

        // 1. Intentar autenticar por headers inyectados por el API Gateway
        String headerUser = request.getHeader("X-User-Username");
        String headerRoles = request.getHeader("X-User-Roles");
        if (headerUser != null && !headerUser.isBlank() && headerRoles != null && !headerRoles.isBlank()) {
            List<SimpleGrantedAuthority> authorities = Arrays.stream(headerRoles.split(","))
                    .map(String::trim)
                    .filter(s -> !s.isBlank())
                    .map(r -> new SimpleGrantedAuthority(r.toUpperCase()))
                    .collect(Collectors.toList());
            SecurityContextHolder.getContext().setAuthentication(
                    new UsernamePasswordAuthenticationToken(headerUser, null, authorities)
            );
            filterChain.doFilter(request, response);
            return;
        }

        // 2. Alternativamente validar JWT desde Header Authorization o Cookie HttpOnly
        String token = jwtService.extraerToken(request);
        if (token != null && !token.isBlank()) {
            try {
                Claims claims = jwtService.validarYExtraerClaims(token);
                @SuppressWarnings("unchecked")
                List<String> roles = claims.get("roles", List.class);
                List<SimpleGrantedAuthority> authorities = roles != null
                        ? roles.stream().map(r -> new SimpleGrantedAuthority(r.toUpperCase())).collect(Collectors.toList())
                        : List.of();
                SecurityContextHolder.getContext().setAuthentication(
                        new UsernamePasswordAuthenticationToken(claims.getSubject(), null, authorities)
                );
            } catch (Exception ignored) {
                SecurityContextHolder.clearContext();
            }
        }

        filterChain.doFilter(request, response);
    }
}
