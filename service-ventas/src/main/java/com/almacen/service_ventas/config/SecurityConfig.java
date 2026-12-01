package com.almacen.service_ventas.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {

        http
            .csrf(csrf -> csrf.disable())
            .sessionManagement(sess -> sess.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
            .authorizeHttpRequests(auth -> auth
                .requestMatchers(HttpMethod.OPTIONS, "/**").permitAll()
                // Swagger
                .requestMatchers(
                    "/swagger-ui/**",
                    "/swagger-ui.html",
                    "/v3/api-docs/**",
                    "/api/v1/ventas/v3/api-docs",
                    "/api/v1/ventas/v3/api-docs/**",
                    "/webjars/**"
                ).permitAll()

                // Lectura de órdenes y detalles: ADMINISTRADOR y VENDEDOR (o TRABAJADOR)
                .requestMatchers(HttpMethod.GET, "/api/v1/ventas/**")
                .hasAnyAuthority("ADMINISTRADOR", "VENDEDOR", "TRABAJADOR")

                // Crear orden / boleta desde checkout: CLIENTE, VENDEDOR o ADMINISTRADOR
                .requestMatchers(HttpMethod.POST, "/api/v1/ventas/**")
                .hasAnyAuthority("ADMINISTRADOR", "VENDEDOR", "TRABAJADOR", "CLIENTE")

                // Editar estado de orden: solo ADMINISTRADOR
                .requestMatchers(HttpMethod.PUT, "/api/v1/ventas/**")
                .hasAuthority("ADMINISTRADOR")

                // Eliminar orden: solo ADMINISTRADOR
                .requestMatchers(HttpMethod.DELETE, "/api/v1/ventas/**")
                .hasAuthority("ADMINISTRADOR")

                .anyRequest().authenticated()
            )
            .exceptionHandling(exception -> exception
                .accessDeniedHandler(new CustomAccessDeniedHandler())
                .authenticationEntryPoint((request, response, authException) -> {
                    response.setContentType("application/json;charset=UTF-8");
                    response.setStatus(401);
                    response.getWriter().write(
                        "{\"status\":401,\"mensaje\":\"Debes iniciar sesión y enviar un token válido.\"}"
                    );
                })
            )
            .addFilterBefore(
                new RequestHeaderAuthenticationFilter(),
                UsernamePasswordAuthenticationFilter.class
            );

        return http.build();
    }
}
