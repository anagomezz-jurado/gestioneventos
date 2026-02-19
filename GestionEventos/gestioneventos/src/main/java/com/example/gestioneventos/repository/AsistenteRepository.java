package com.example.gestioneventos.repository;

import com.example.gestioneventos.model.Asistente;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface AsistenteRepository extends JpaRepository<Asistente, Long> {
    boolean existsByEmail(String email); // Opcional: evita duplicados de asistentes
}
