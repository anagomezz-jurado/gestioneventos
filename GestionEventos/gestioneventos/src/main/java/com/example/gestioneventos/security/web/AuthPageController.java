package com.example.gestioneventos.security.web;

import com.example.gestioneventos.security.model.Usuario;
import com.example.gestioneventos.service.UsuarioService;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
public class AuthPageController {

    private final UsuarioService usuarioService;

    public AuthPageController(UsuarioService usuarioService) {
        this.usuarioService = usuarioService;
    }

    // PÁGINA DE LOGIN
    @GetMapping("/login")
    public String loginPage() {
        // Retorna la vista Thymeleaf: templates/auth/login.html
        return "auth/login";
    }

    // PÁGINA DE REGISTRO
    @GetMapping("/signup")
    public String signupPage() {
        // Retorna la vista Thymeleaf: templates/auth/signup.html
        return "auth/signup";
    }

    // PROCESAR FORMULARIO DE REGISTRO
    @PostMapping("/signup")
    public String registrarUsuario(
            @RequestParam String nombre,
            @RequestParam String email,
            @RequestParam String password) {

        try {
            // Crear objeto Usuario desde el formulario
            Usuario usuario = new Usuario();
            usuario.setNombre(nombre);
            usuario.setEmail(email);
            usuario.setPassword(password);

            // Registrar como usuario normal (no asistente, no admin)
            usuarioService.crearUsuario(usuario, false);

            // Redirige al login con flag "registered"
            return "redirect:/login?registered=true";

        } catch (Exception e) {
            // Redirige a signup si ocurre algún error (email duplicado, etc.)
            return "redirect:/signup?error=true";
        }
    }
}
