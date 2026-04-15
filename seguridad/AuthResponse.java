package org.example.boletosviajes.seguridad;

import lombok.Data;

@Data
public class AuthResponse {
    private String token;
    // --- AGREGAR ESTOS 3 CAMPOS ---
    private Long usuarioId;
    private String nombre;
    private String rol;

    // --- ACTUALIZAR EL CONSTRUCTOR ---
    public AuthResponse(String token, Long usuarioId, String nombre, String rol) {
        this.token = token;
        this.usuarioId = usuarioId;
        this.nombre = nombre;
        this.rol = rol;
    }
}