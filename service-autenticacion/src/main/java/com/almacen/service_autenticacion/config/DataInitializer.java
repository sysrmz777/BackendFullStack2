package com.almacen.service_autenticacion.config;

import com.almacen.service_autenticacion.model.Rol;
import com.almacen.service_autenticacion.model.Usuario;
import com.almacen.service_autenticacion.repository.RolRepository;
import com.almacen.service_autenticacion.repository.UsuarioRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class DataInitializer implements CommandLineRunner {

    private final RolRepository rolRepository;
    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;

    public DataInitializer(RolRepository rolRepository, UsuarioRepository usuarioRepository, PasswordEncoder passwordEncoder) {
        this.rolRepository = rolRepository;
        this.usuarioRepository = usuarioRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(String... args) {
        List<String> rolesBase = List.of("ADMINISTRADOR", "VENDEDOR", "CLIENTE", "TRABAJADOR", "PROVEEDOR");
        for (String nombreRol : rolesBase) {
            rolRepository.findByNombreRol(nombreRol).orElseGet(() -> {
                Rol nuevo = new Rol();
                nuevo.setNombreRol(nombreRol);
                return rolRepository.save(nuevo);
            });
        }

        crearUsuarioSiNoExiste("alvaro.ramirez", "Alvaro Ramirez", "19011029K", "alvaro.ramirez@duoc.cl", "admin", "+56 9 9111 2222", "ADMINISTRADOR");
        crearUsuarioSiNoExiste("fernando.reyes", "Fernando Reyes", "111111111", "fernando.reyes@duoc.cl", "admin", "+56 9 8765 4321", "ADMINISTRADOR");
        crearUsuarioSiNoExiste("carlos.rodriguez", "Carlos Rodríguez", "111111111", "carlos.rodriguez@duoc.cl", "1234", "+56 9 8765 4321", "VENDEDOR");
        crearUsuarioSiNoExiste("seba.orrego", "Sebastián Orrego", "19011029K", "seba.orrego@profesor.duoc.cl", "1234", "+56 9 4444 3333", "VENDEDOR");
        crearUsuarioSiNoExiste("laura.fernandez", "Laura Fernández", "19011029K", "laura.fernandez@gmail.com", "1234", "+56 9 5555 6666", "CLIENTE");
        crearUsuarioSiNoExiste("vale.guajardo", "Valentina Guajardo", "111111111", "vale.guajardo@duoc.cl", "1234", "+56 9 6543 2109", "CLIENTE");
        crearUsuarioSiNoExiste("valeria.pena", "Valeria Peña", "111111111", "valeria.pena@gmail.com", "1234", "+56 9 3334 4444", "CLIENTE");
    }

    private void crearUsuarioSiNoExiste(String username, String nombreCompleto, String run,
                                        String email, String passwordPlana, String telefono, String nombreRol) {
        if (usuarioRepository.existsByEmailIgnoreCase(email) || usuarioRepository.existsByNombreUsuarioIgnoreCase(username)) {
            return;
        }
        Rol rol = rolRepository.findByNombreRol(nombreRol).orElseThrow();
        Usuario u = new Usuario();
        u.setNombreUsuario(username);
        u.setNombreCompleto(nombreCompleto);
        u.setRun(run);
        u.setEmail(email);
        u.setTelefono(telefono);
        u.setContrasena(passwordEncoder.encode(passwordPlana));
        u.getRoles().add(rol);
        usuarioRepository.save(u);
    }
}
