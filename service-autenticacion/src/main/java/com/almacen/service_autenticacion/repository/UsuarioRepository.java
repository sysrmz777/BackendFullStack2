package com.almacen.service_autenticacion.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import com.almacen.service_autenticacion.model.Usuario;
import java.util.Optional;

public interface UsuarioRepository extends JpaRepository<Usuario, Long> {
    Optional<Usuario> findByNombreUsuario(String nombreUsuario);
    Optional<Usuario> findByNombreUsuarioIgnoreCase(String nombreUsuario);
    Optional<Usuario> findByEmailIgnoreCase(String email);
    boolean existsByEmailIgnoreCase(String email);
    boolean existsByNombreUsuarioIgnoreCase(String nombreUsuario);
}
