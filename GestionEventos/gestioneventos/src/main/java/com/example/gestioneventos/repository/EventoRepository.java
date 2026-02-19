package com.example.gestioneventos.repository;

import com.example.gestioneventos.model.Evento;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface EventoRepository extends JpaRepository<Evento, Long> {

    // Spring entiende que debe buscar por el campo "fecha" donde sea "After"
    List<Evento> findByFechaAfter(LocalDateTime fecha);

    List<Evento> findByLugarContainingIgnoreCase(String lugar);

    List<Evento> findByFechaBetween(LocalDateTime inicio, LocalDateTime fin);

    List<Evento> findByFechaBetweenAndLugarContainingIgnoreCase(LocalDateTime inicio, LocalDateTime fin, String lugar);

}