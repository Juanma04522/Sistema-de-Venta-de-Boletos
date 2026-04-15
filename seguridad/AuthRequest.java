package org.example.boletosviajes.seguridad;

import lombok.Data;

@Data
public class AuthRequest {
    private String email;
    private String password;
}
