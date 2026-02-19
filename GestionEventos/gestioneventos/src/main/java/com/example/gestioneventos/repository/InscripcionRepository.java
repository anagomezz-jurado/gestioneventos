package com.example.gestioneventos.repository;

import com.example.gestioneventos.model.Inscripcion;
import com.example.gestioneventos.model.Evento;
import com.example.gestioneventos.security.model.Usuario;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface InscripcionRepository extends JpaRepository<Inscripcion, Long> {

    // Listar inscripciones de un usuario específico
    List<Inscripcion> findByUsuario(Usuario usuario);

    // Listar inscripciones de un evento específico
    List<Inscripcion> findByEvento(Evento evento);

    List<Inscripcion> findByEventoId(Long eventoId);

    // Contar inscripciones de un evento para validar la capacidad
    long countByEvento(Evento evento);

    // Verificar si un usuario ya está inscrito en un evento
    boolean existsByUsuarioAndEvento(Usuario usuario, Evento evento);

    // Buscar inscripción específica de un usuario en un evento
    Optional<Inscripcion> findByEventoAndUsuario(Evento evento, Usuario usuario);

    // Obtener todos los usuarios de un evento
    @Query("SELECT i.usuario FROM Inscripcion i WHERE i.evento.id = :eventoId")
    List<Usuario> findUsuariosByEventoId(@Param("eventoId") Long eventoId);
}
