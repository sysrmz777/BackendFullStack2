package com.almacen.service_autenticacion.service;

import com.almacen.service_autenticacion.dto.AuthRequest;
import com.almacen.service_autenticacion.dto.AuthResponse;
import com.almacen.service_autenticacion.dto.UsuarioDTO;
import com.almacen.service_autenticacion.model.Rol;
import com.almacen.service_autenticacion.model.Usuario;
import com.almacen.service_autenticacion.repository.RolRepository;
import com.almacen.service_autenticacion.repository.UsuarioRepository;
import io.jsonwebtoken.Claims;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class AuthService {

    private final UsuarioRepository usuarioRepository;
    private final RolRepository rolRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    public AuthService(UsuarioRepository usuarioRepository, RolRepository rolRepository,
                       PasswordEncoder passwordEncoder, JwtService jwtService) {
        this.usuarioRepository = usuarioRepository;
        this.rolRepository = rolRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
    }

    public AuthResponse registrar(AuthRequest request, boolean esRegistroAdmin) {
        String correo = request.getCorreo() != null ? request.getCorreo().trim().toLowerCase() : "";
        if (correo.isBlank()) {
            throw new IllegalArgumentException("El correo electrónico es obligatorio.");
        }
        if (usuarioRepository.existsByEmailIgnoreCase(correo)) {
            throw new IllegalArgumentException("Ya existe una cuenta registrada con ese correo.");
        }

        String nombreUsuario = (request.getNombreUsuario() != null && !request.getNombreUsuario().isBlank())
                ? request.getNombreUsuario().trim()
                : generarNombreUsuarioUnico(correo);

        if (usuarioRepository.existsByNombreUsuarioIgnoreCase(nombreUsuario)) {
            throw new IllegalArgumentException("El nombre de usuario ya existe.");
        }

        String contrasenaPlana = (request.getContrasena() != null && !request.getContrasena().isBlank())
                ? request.getContrasena()
                : "1234";

        // Por seguridad, el registro público siempre asigna CLIENTE salvo que venga desde un administrador
        String nombreRol = "CLIENTE";
        if (esRegistroAdmin && request.getRol() != null && !request.getRol().isBlank()) {
            nombreRol = normalizarRol(request.getRol());
        } else if (!esRegistroAdmin && request.getRol() != null && !request.getRol().isBlank()) {
            // Permitir CLIENTE en registro público; roles privilegiados solo vía Admin
            String solicitado = normalizarRol(request.getRol());
            if ("CLIENTE".equals(solicitado)) {
                nombreRol = solicitado;
            }
        }

        final String rolFinal = nombreRol;
        Rol rol = rolRepository.findByNombreRol(rolFinal)
                .orElseThrow(() -> new IllegalArgumentException("Rol no válido: " + rolFinal));

        Usuario user = new Usuario();
        user.setNombreUsuario(nombreUsuario);
        user.setNombreCompleto(
                request.getNombreCompleto() != null && !request.getNombreCompleto().isBlank()
                        ? request.getNombreCompleto().trim()
                        : nombreUsuario
        );
        user.setRun(request.getRun() != null ? request.getRun().trim().toUpperCase() : "");
        user.setEmail(correo);
        user.setTelefono(request.getTelefono() != null ? request.getTelefono().trim() : "");
        user.setRegionId(request.getRegionId() != null ? request.getRegionId() : "");
        user.setComunaId(request.getComunaId() != null ? request.getComunaId() : "");
        user.setContrasena(passwordEncoder.encode(contrasenaPlana));
        user.getRoles().add(rol);

        Usuario guardado = usuarioRepository.save(user);
        String token = jwtService.generarToken(guardado);
        return new AuthResponse(token, "Usuario registrado con éxito como: " + rol.getNombreRol(), UsuarioDTO.fromEntity(guardado));
    }

    public AuthResponse login(AuthRequest request) {
        String identificador = (request.getCorreo() != null && !request.getCorreo().isBlank())
                ? request.getCorreo().trim()
                : (request.getNombreUsuario() != null ? request.getNombreUsuario().trim() : "");

        if (identificador.isBlank() || request.getContrasena() == null || request.getContrasena().isBlank()) {
            throw new RuntimeException("Debes ingresar correo/usuario y contraseña.");
        }

        Optional<Usuario> optUser = usuarioRepository.findByEmailIgnoreCase(identificador);
        if (optUser.isEmpty()) {
            optUser = usuarioRepository.findByNombreUsuarioIgnoreCase(identificador);
        }

        Usuario user = optUser.orElseThrow(() -> new RuntimeException("Credenciales inválidas"));

        if (!passwordEncoder.matches(request.getContrasena(), user.getContrasena())) {
            throw new RuntimeException("Credenciales inválidas");
        }

        String token = jwtService.generarToken(user);
        return new AuthResponse(token, "Inicio de sesión exitoso", UsuarioDTO.fromEntity(user));
    }

    public UsuarioDTO obtenerUsuarioPorToken(String token) {
        Usuario user = resolverUsuarioDesdeToken(token);
        return UsuarioDTO.fromEntity(user);
    }

    public AuthResponse refrescarSesion(String token) {
        Usuario user = resolverUsuarioDesdeToken(token);
        String nuevoToken = jwtService.generarToken(user);
        return new AuthResponse(nuevoToken, "Sesión renovada correctamente", UsuarioDTO.fromEntity(user));
    }

    public AuthResponse actualizarPerfil(String token, AuthRequest datos) {
        Usuario user = resolverUsuarioDesdeToken(token);

        if (datos.getNombreCompleto() != null && !datos.getNombreCompleto().isBlank()) {
            user.setNombreCompleto(datos.getNombreCompleto().trim());
        }
        if (datos.getCorreo() != null && !datos.getCorreo().isBlank()) {
            String nuevoCorreo = datos.getCorreo().trim().toLowerCase();
            if (!nuevoCorreo.equalsIgnoreCase(user.getEmail()) && usuarioRepository.existsByEmailIgnoreCase(nuevoCorreo)) {
                throw new IllegalArgumentException("Ya existe otra cuenta usando ese correo.");
            }
            user.setEmail(nuevoCorreo);
        }
        if (datos.getTelefono() != null) {
            user.setTelefono(datos.getTelefono().trim());
        }

        Usuario actualizado = usuarioRepository.save(user);
        String nuevoToken = jwtService.generarToken(actualizado);
        return new AuthResponse(nuevoToken, "Perfil actualizado correctamente", UsuarioDTO.fromEntity(actualizado));
    }

    // --- CRUD ADMINISTRADOR DE USUARIOS ---

    public List<UsuarioDTO> listarUsuarios() {
        return usuarioRepository.findAll().stream()
                .map(UsuarioDTO::fromEntity)
                .collect(Collectors.toList());
    }

    public UsuarioDTO obtenerUsuarioPorId(Long id) {
        Usuario user = usuarioRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Usuario no encontrado."));
        return UsuarioDTO.fromEntity(user);
    }

    public UsuarioDTO actualizarUsuarioAdmin(Long id, AuthRequest datos) {
        Usuario user = usuarioRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Usuario no encontrado."));

        if (datos.getNombreCompleto() != null && !datos.getNombreCompleto().isBlank()) {
            user.setNombreCompleto(datos.getNombreCompleto().trim());
        }
        if (datos.getRun() != null) {
            user.setRun(datos.getRun().trim().toUpperCase());
        }
        if (datos.getCorreo() != null && !datos.getCorreo().isBlank()) {
            String nuevoCorreo = datos.getCorreo().trim().toLowerCase();
            if (!nuevoCorreo.equalsIgnoreCase(user.getEmail()) && usuarioRepository.existsByEmailIgnoreCase(nuevoCorreo)) {
                throw new IllegalArgumentException("Ese correo ya está registrado.");
            }
            user.setEmail(nuevoCorreo);
        }
        if (datos.getTelefono() != null) {
            user.setTelefono(datos.getTelefono().trim());
        }
        if (datos.getContrasena() != null && !datos.getContrasena().isBlank()) {
            user.setContrasena(passwordEncoder.encode(datos.getContrasena()));
        }
        if (datos.getRol() != null && !datos.getRol().isBlank()) {
            String nombreRol = normalizarRol(datos.getRol());
            Rol rol = rolRepository.findByNombreRol(nombreRol)
                    .orElseThrow(() -> new IllegalArgumentException("Rol no válido: " + nombreRol));
            user.getRoles().clear();
            user.getRoles().add(rol);
        }

        return UsuarioDTO.fromEntity(usuarioRepository.save(user));
    }

    public void eliminarUsuario(Long id) {
        if (!usuarioRepository.existsById(id)) {
            throw new IllegalArgumentException("Usuario no encontrado.");
        }
        usuarioRepository.deleteById(id);
    }

    private Usuario resolverUsuarioDesdeToken(String token) {
        if (token == null || token.isBlank()) {
            throw new RuntimeException("Sesión no encontrada o token ausente.");
        }
        Claims claims;
        try {
            claims = jwtService.validarYExtraerClaims(token);
        } catch (Exception e) {
            throw new RuntimeException("Token inválido o expirado.");
        }

        Object userIdObj = claims.get("userId");
        if (userIdObj instanceof Number) {
            Optional<Usuario> byId = usuarioRepository.findById(((Number) userIdObj).longValue());
            if (byId.isPresent()) return byId.get();
        }
        String subject = claims.getSubject();
        return usuarioRepository.findByNombreUsuarioIgnoreCase(subject)
                .orElseThrow(() -> new RuntimeException("Usuario asociado al token no existe."));
    }

    private String generarNombreUsuarioUnico(String correo) {
        String base = correo.split("@")[0].replaceAll("[^a-zA-Z0-9._-]", "");
        if (base.isBlank()) base = "usuario";
        String candidato = base;
        int contador = 1;
        while (usuarioRepository.existsByNombreUsuarioIgnoreCase(candidato)) {
            candidato = base + contador;
            contador++;
        }
        return candidato;
    }

    private String normalizarRol(String rol) {
        String r = rol.trim().toUpperCase();
        if ("1".equals(r) || "ADMIN".equals(r)) return "ADMINISTRADOR";
        if ("2".equals(r) || "TRABAJADOR".equals(r)) return "VENDEDOR";
        if ("3".equals(r)) return "CLIENTE";
        return r;
    }
}
