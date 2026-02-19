package com.example.gestioneventos.security.init;

import com.example.gestioneventos.security.model.Rol;
import com.example.gestioneventos.security.model.Usuario;
import com.example.gestioneventos.repository.RolRepository;
import com.example.gestioneventos.security.repo.UsuarioRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
public class SecurityDataLoader implements CommandLineRunner {

    @Autowired
    private RolRepository rolRepository;

    @Autowired
    private UsuarioRepository usuarioRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) {

        // Crear roles si no existen
        Rol admin = rolRepository.findByNombre("ADMIN")
                .orElseGet(() -> rolRepository.save(new Rol(null, "ADMIN")));

        rolRepository.findByNombre("USUARIO")
                .orElseGet(() -> rolRepository.save(new Rol(null, "USUARIO")));

        // Crear usuario admin por defecto
        if (!usuarioRepository.existsByEmail("admin@eventos.com")) {
            Usuario u = new Usuario();
            u.setNombre("Administrador");
            u.setEmail("admin@eventos.com");
            u.setPassword(passwordEncoder.encode("admin123"));
            u.setRol(admin);
            usuarioRepository.save(u);
        }
    }
}
