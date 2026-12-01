package com.almacen.service_autenticacion.service;

import com.almacen.service_autenticacion.dto.AuthRequest;
import com.almacen.service_autenticacion.dto.AuthResponse;
import com.almacen.service_autenticacion.model.Rol;
import com.almacen.service_autenticacion.model.Usuario;
import com.almacen.service_autenticacion.repository.RolRepository;
import com.almacen.service_autenticacion.repository.UsuarioRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

    @Mock
    private UsuarioRepository usuarioRepository;

    @Mock
    private RolRepository rolRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private JwtService jwtService;

    @InjectMocks
    private AuthService authService;

    @Test
    void loginExitosoConCorreoDevuelveTokenYUsuario() {
        Rol rolAdmin = new Rol(1L, "ADMINISTRADOR");
        Usuario admin = new Usuario();
        admin.setIdUsuario(1L);
        admin.setNombreUsuario("alvaro.ramirez");
        admin.setNombreCompleto("Alvaro Ramirez");
        admin.setEmail("alvaro.ramirez@duoc.cl");
        admin.setContrasena("$2a$10$hash");
        admin.setRoles(Set.of(rolAdmin));

        when(usuarioRepository.findByEmailIgnoreCase("alvaro.ramirez@duoc.cl")).thenReturn(Optional.of(admin));
        when(passwordEncoder.matches("admin", "$2a$10$hash")).thenReturn(true);
        when(jwtService.generarToken(admin)).thenReturn("jwt-token-valido");

        AuthRequest req = new AuthRequest();
        req.setCorreo("alvaro.ramirez@duoc.cl");
        req.setContrasena("admin");

        AuthResponse res = authService.login(req);

        assertEquals("jwt-token-valido", res.getToken());
        assertEquals("ADMINISTRADOR", res.getUsuario().getRol());
        assertEquals(1, res.getUsuario().getTipo());
    }

    @Test
    void loginConContrasenaIncorrectaLanzaExcepcion() {
        Usuario user = new Usuario();
        user.setEmail("cliente@gmail.com");
        user.setContrasena("$2a$10$hash");

        when(usuarioRepository.findByEmailIgnoreCase("cliente@gmail.com")).thenReturn(Optional.of(user));
        when(passwordEncoder.matches("malaclave", "$2a$10$hash")).thenReturn(false);

        AuthRequest req = new AuthRequest();
        req.setCorreo("cliente@gmail.com");
        req.setContrasena("malaclave");

        assertThrows(RuntimeException.class, () -> authService.login(req));
    }

    @Test
    void registrarPublicoSiempreAsignaRolCliente() {
        Rol rolCliente = new Rol(3L, "CLIENTE");
        when(usuarioRepository.existsByEmailIgnoreCase("nuevo@gmail.com")).thenReturn(false);
        when(usuarioRepository.existsByNombreUsuarioIgnoreCase("nuevo")).thenReturn(false);
        when(rolRepository.findByNombreRol("CLIENTE")).thenReturn(Optional.of(rolCliente));
        when(passwordEncoder.encode("1234")).thenReturn("$2a$10$encoded");
        when(usuarioRepository.save(any(Usuario.class))).thenAnswer(inv -> {
            Usuario u = inv.getArgument(0);
            u.setIdUsuario(10L);
            return u;
        });
        when(jwtService.generarToken(any(Usuario.class))).thenReturn("jwt-nuevo");

        AuthRequest req = new AuthRequest();
        req.setCorreo("nuevo@gmail.com");
        req.setNombreCompleto("Usuario Nuevo");
        req.setContrasena("1234");
        req.setRol("ADMINISTRADOR"); // Aunque intente escalar rol en registro público, se fuerza CLIENTE

        AuthResponse res = authService.registrar(req, false);

        assertEquals("CLIENTE", res.getUsuario().getRol());
        assertEquals("jwt-nuevo", res.getToken());
    }
}
