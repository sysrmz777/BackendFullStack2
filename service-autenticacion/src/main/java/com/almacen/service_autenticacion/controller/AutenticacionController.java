package com.almacen.service_autenticacion.controller;

import com.almacen.service_autenticacion.dto.AuthRequest;
import com.almacen.service_autenticacion.dto.AuthResponse;
import com.almacen.service_autenticacion.dto.UsuarioDTO;
import com.almacen.service_autenticacion.service.AuthService;
import com.almacen.service_autenticacion.service.JwtService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseCookie;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/auth")
@Tag(name = "Autenticación", description = "Endpoints de login, registro, validación de sesión (cookie HttpOnly + JWT), renovación y perfil")
public class AutenticacionController {

    private final AuthService authService;
    private final JwtService jwtService;

    public AutenticacionController(AuthService authService, JwtService jwtService) {
        this.authService = authService;
        this.jwtService = jwtService;
    }

    @Operation(summary = "Registrar nuevo usuario cliente y emitir JWT + Cookie HttpOnly")
    @PostMapping("/registrar")
    public ResponseEntity<AuthResponse> registrar(@RequestBody AuthRequest request) {
        AuthResponse res = authService.registrar(request, false);
        ResponseCookie cookie = jwtService.crearCookieToken(res.getToken());
        return ResponseEntity.ok()
                .header(HttpHeaders.SET_COOKIE, cookie.toString())
                .body(res);
    }

    @Operation(summary = "Iniciar sesión con correo o nombre de usuario y emitir JWT + Cookie HttpOnly")
    @PostMapping("/login")
    public ResponseEntity<AuthResponse> login(@RequestBody AuthRequest request) {
        AuthResponse res = authService.login(request);
        ResponseCookie cookie = jwtService.crearCookieToken(res.getToken());
        return ResponseEntity.ok()
                .header(HttpHeaders.SET_COOKIE, cookie.toString())
                .body(res);
    }

    @Operation(summary = "Obtener usuario autenticado actual desde JWT o Cookie HttpOnly")
    @GetMapping("/me")
    public ResponseEntity<Map<String, Object>> me(HttpServletRequest request) {
        String token = jwtService.extraerToken(request);
        Map<String, Object> body = new HashMap<>();
        if (token == null || token.isBlank()) {
            body.put("autenticado", false);
            body.put("usuario", null);
            return ResponseEntity.ok(body);
        }
        try {
            UsuarioDTO usuario = authService.obtenerUsuarioPorToken(token);
            body.put("autenticado", true);
            body.put("usuario", usuario);
            return ResponseEntity.ok(body);
        } catch (RuntimeException ex) {
            body.put("autenticado", false);
            body.put("usuario", null);
            return ResponseEntity.ok(body);
        }
    }

    @Operation(summary = "Renovar token JWT y actualizar Cookie HttpOnly")
    @PostMapping("/refresh")
    public ResponseEntity<AuthResponse> refresh(HttpServletRequest request) {
        String token = jwtService.extraerToken(request);
        AuthResponse res = authService.refrescarSesion(token);
        ResponseCookie cookie = jwtService.crearCookieToken(res.getToken());
        return ResponseEntity.ok()
                .header(HttpHeaders.SET_COOKIE, cookie.toString())
                .body(res);
    }

    @Operation(summary = "Cerrar sesión y eliminar Cookie HttpOnly")
    @PostMapping("/logout")
    public ResponseEntity<Map<String, String>> logout() {
        ResponseCookie cookie = jwtService.crearCookieLogout();
        Map<String, String> body = new HashMap<>();
        body.put("mensaje", "Sesión cerrada correctamente");
        return ResponseEntity.ok()
                .header(HttpHeaders.SET_COOKIE, cookie.toString())
                .body(body);
    }

    @Operation(summary = "Actualizar perfil del usuario autenticado")
    @PutMapping("/perfil")
    public ResponseEntity<AuthResponse> actualizarPerfil(HttpServletRequest request, @RequestBody AuthRequest datos) {
        String token = jwtService.extraerToken(request);
        AuthResponse res = authService.actualizarPerfil(token, datos);
        ResponseCookie cookie = jwtService.crearCookieToken(res.getToken());
        return ResponseEntity.ok()
                .header(HttpHeaders.SET_COOKIE, cookie.toString())
                .body(res);
    }
}
