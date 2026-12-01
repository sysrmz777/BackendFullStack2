package com.almacen.service_autenticacion.dto;

import com.almacen.service_autenticacion.model.Rol;
import com.almacen.service_autenticacion.model.Usuario;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;
import java.util.stream.Collectors;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class UsuarioDTO {
    private Long id;
    private String nombreUsuario;
    private String nombre;
    private String run;
    private String correo;
    private String telefono;
    private String regionId;
    private String comunaId;
    private String rol;
    private List<String> roles;
    private int tipo;

    public static UsuarioDTO fromEntity(Usuario u) {
        List<String> roleNames = u.getRoles().stream()
                .map(Rol::getNombreRol)
                .map(String::toUpperCase)
                .collect(Collectors.toList());

        String rolPrincipal = "CLIENTE";
        int tipo = 3;
        if (roleNames.contains("ADMINISTRADOR")) {
            rolPrincipal = "ADMINISTRADOR";
            tipo = 1;
        } else if (roleNames.contains("VENDEDOR") || roleNames.contains("TRABAJADOR")) {
            rolPrincipal = "VENDEDOR";
            tipo = 2;
        } else if (!roleNames.isEmpty()) {
            rolPrincipal = roleNames.get(0);
        }

        String nombreMostrar = (u.getNombreCompleto() != null && !u.getNombreCompleto().isBlank())
                ? u.getNombreCompleto()
                : u.getNombreUsuario();

        return new UsuarioDTO(
                u.getIdUsuario(),
                u.getNombreUsuario(),
                nombreMostrar,
                u.getRun() != null ? u.getRun() : "",
                u.getEmail(),
                u.getTelefono() != null ? u.getTelefono() : "",
                u.getRegionId() != null ? u.getRegionId() : "",
                u.getComunaId() != null ? u.getComunaId() : "",
                rolPrincipal,
                roleNames,
                tipo
        );
    }
}
