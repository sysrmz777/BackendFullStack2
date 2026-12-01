package com.almacen.service_autenticacion.dto;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class AuthRequest {
    private String nombreUsuario;
    private String nombreCompleto;
    private String run;
    private String contrasena;
    private String correo;
    private String telefono;
    private String regionId;
    private String comunaId;
    private String rol;
}
