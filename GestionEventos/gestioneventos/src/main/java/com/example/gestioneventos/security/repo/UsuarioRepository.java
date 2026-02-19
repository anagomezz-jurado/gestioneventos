package com.example.gestioneventos.security.repo;

import com.example.gestioneventos.security.model.Usuario;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface UsuarioRepository extends JpaRepository<Usuario, Long> {

    // Buscar usuario por email (clave para autenticación)
    Optional<Usuario> findByEmail(String email);

    // Verificar existencia de email antes de registrar
    Boolean existsByEmail(String email);
}
