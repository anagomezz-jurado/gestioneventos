package com.example.gestioneventos.security.rest.dto;

import lombok.Data;

@Data
public class LoginRequest {
    private String username; // En nuestro caso será el email
    private String password;
}