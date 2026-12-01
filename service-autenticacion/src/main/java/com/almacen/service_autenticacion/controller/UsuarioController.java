package com.almacen.service_autenticacion.controller;

import com.almacen.service_autenticacion.dto.AuthRequest;
import com.almacen.service_autenticacion.dto.AuthResponse;
import com.almacen.service_autenticacion.dto.UsuarioDTO;
import com.almacen.service_autenticacion.service.AuthService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/usuarios")
@Tag(name = "Usuarios (Admin)", description = "Gestión CRUD de usuarios restringida al rol ADMINISTRADOR")
public class UsuarioController {

    private final AuthService authService;

    public UsuarioController(AuthService authService) {
        this.authService = authService;
    }

    @Operation(summary = "Listar todos los usuarios")
    @GetMapping
    public ResponseEntity<List<UsuarioDTO>> listar() {
        return ResponseEntity.ok(authService.listarUsuarios());
    }

    @Operation(summary = "Obtener usuario por ID")
    @GetMapping("/{id}")
    public ResponseEntity<UsuarioDTO> obtener(@PathVariable Long id) {
        return ResponseEntity.ok(authService.obtenerUsuarioPorId(id));
    }

    @Operation(summary = "Crear nuevo usuario (Administrador)")
    @PostMapping
    public ResponseEntity<UsuarioDTO> crear(@RequestBody AuthRequest request) {
        AuthResponse res = authService.registrar(request, true);
        return ResponseEntity.ok(res.getUsuario());
    }

    @Operation(summary = "Actualizar usuario existente")
    @PutMapping("/{id}")
    public ResponseEntity<UsuarioDTO> actualizar(@PathVariable Long id, @RequestBody AuthRequest request) {
        return ResponseEntity.ok(authService.actualizarUsuarioAdmin(id, request));
    }

    @Operation(summary = "Eliminar usuario por ID")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        authService.eliminarUsuario(id);
        return ResponseEntity.noContent().build();
    }
}
