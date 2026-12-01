package com.almacen.service_autenticacion.dto;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class AuthResponse {
    private String token;
    private String mensaje;
    private UsuarioDTO usuario;

    public AuthResponse(String token) {
        this.token = token;
    }
}
