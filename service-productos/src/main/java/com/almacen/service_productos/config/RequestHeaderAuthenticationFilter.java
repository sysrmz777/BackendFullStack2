package com.almacen.service_productos.config;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

public class RequestHeaderAuthenticationFilter extends OncePerRequestFilter {

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
            throws ServletException, IOException {
        String username = request.getHeader("X-User-Username");
        String rolesStr = request.getHeader("X-User-Roles");
        if (username != null && !username.isBlank() && rolesStr != null && !rolesStr.isBlank()) {
            List<SimpleGrantedAuthority> authorities = Arrays.stream(rolesStr.split(","))
                    .map(String::trim)
                    .filter(s -> !s.isBlank())
                    .map(rol -> new SimpleGrantedAuthority(rol.toUpperCase()))
                    .collect(Collectors.toList());
            SecurityContextHolder.getContext().setAuthentication(
                    new UsernamePasswordAuthenticationToken(username, null, authorities)
            );
        }
        filterChain.doFilter(request, response);
    }
}
