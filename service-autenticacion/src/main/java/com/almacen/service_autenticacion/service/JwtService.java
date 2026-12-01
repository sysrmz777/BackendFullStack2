package com.almacen.service_autenticacion.service;

import com.almacen.service_autenticacion.model.Rol;
import com.almacen.service_autenticacion.model.Usuario;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.security.Keys;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseCookie;
import org.springframework.stereotype.Service;

import java.nio.charset.StandardCharsets;
import java.security.Key;
import java.time.Duration;
import java.util.Date;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class JwtService {

    public static final String COOKIE_TOKEN_NAME = "access_token";
    private static final long EXPIRATION_MS = 1000L * 60 * 60 * 2; // 2 horas

    @Value("${jwt.secret}")
    private String secret;

    @Value("${jwt.cookie.secure:false}")
    private boolean cookieSecure;

    private Key getSignKey() {
        return Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
    }

    public String generarToken(Usuario user) {
        List<String> roleNames = user.getRoles().stream()
                .map(Rol::getNombreRol)
                .map(String::toUpperCase)
                .collect(Collectors.toList());

        return Jwts.builder()
                .setSubject(user.getNombreUsuario())
                .claim("userId", user.getIdUsuario())
                .claim("email", user.getEmail())
                .claim("roles", roleNames)
                .setIssuedAt(new Date(System.currentTimeMillis()))
                .setExpiration(new Date(System.currentTimeMillis() + EXPIRATION_MS))
                .signWith(getSignKey(), SignatureAlgorithm.HS256)
                .compact();
    }

    public String generarToken(String username, Set<Rol> roles) {
        List<String> roleNames = roles.stream()
                .map(Rol::getNombreRol)
                .map(String::toUpperCase)
                .collect(Collectors.toList());

        return Jwts.builder()
                .setSubject(username)
                .claim("roles", roleNames)
                .setIssuedAt(new Date(System.currentTimeMillis()))
                .setExpiration(new Date(System.currentTimeMillis() + EXPIRATION_MS))
                .signWith(getSignKey(), SignatureAlgorithm.HS256)
                .compact();
    }

    public Claims validarYExtraerClaims(String token) {
        return Jwts.parserBuilder()
                .setSigningKey(getSignKey())
                .build()
                .parseClaimsJws(token)
                .getBody();
    }

    public String extraerToken(HttpServletRequest request) {
        String authHeader = request.getHeader("Authorization");
        if (authHeader != null && authHeader.startsWith("Bearer ")) {
            return authHeader.substring(7).trim();
        }
        if (request.getCookies() != null) {
            for (Cookie cookie : request.getCookies()) {
                if (COOKIE_TOKEN_NAME.equals(cookie.getName()) && cookie.getValue() != null && !cookie.getValue().isBlank()) {
                    return cookie.getValue().trim();
                }
            }
        }
        return null;
    }

    public ResponseCookie crearCookieToken(String token) {
        return ResponseCookie.from(COOKIE_TOKEN_NAME, token)
                .httpOnly(true)
                .secure(cookieSecure)
                .sameSite("Lax")
                .path("/")
                .maxAge(Duration.ofHours(2))
                .build();
    }

    public ResponseCookie crearCookieLogout() {
        return ResponseCookie.from(COOKIE_TOKEN_NAME, "")
                .httpOnly(true)
                .secure(cookieSecure)
                .sameSite("Lax")
                .path("/")
                .maxAge(0)
                .build();
    }
}
