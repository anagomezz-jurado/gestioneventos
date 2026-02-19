package com.example.gestioneventos.security.rest.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class RegisterRequest {

    private String nombre;
    private String email; // Cambiado de username a email
    private String password;
    private String nombreRol; // "ROLE_USER" o "ROLE_ADMIN"
}