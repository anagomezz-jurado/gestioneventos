package com.example.gestioneventos.service;

import com.example.gestioneventos.model.Asistente;
import com.example.gestioneventos.model.Evento;
import com.example.gestioneventos.model.Inscripcion;
import com.example.gestioneventos.repository.AsistenteRepository;
import com.example.gestioneventos.repository.EventoRepository;
import com.example.gestioneventos.repository.InscripcionRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class AsistenteService {

    private final AsistenteRepository asistenteRepository;
    private final EventoRepository eventoRepository;
    private final InscripcionRepository inscripcionRepository;

    // AGREGAR ASISTENTE A EVENTO
    public Asistente agregarAsistenteAlEvento(Long eventoId, String nombre, String email) {
        Evento evento = eventoRepository.findById(eventoId)
                .orElseThrow(() -> new RuntimeException("Evento no encontrado"));

        // Evitar duplicados de asistentes por email
        Asistente asistente;
        if (asistenteRepository.existsByEmail(email)) {
            asistente = asistenteRepository.findAll()
                    .stream()
                    .filter(a -> a.getEmail().equals(email))
                    .findFirst()
                    .orElseThrow();
        } else {
            asistente = new Asistente();
            asistente.setNombre(nombre);
            asistente.setEmail(email);
            asistente = asistenteRepository.save(asistente);
        }

        // Crear inscripción para el evento
        Inscripcion inscripcion = new Inscripcion();
        inscripcion.setAsistente(asistente);
        inscripcion.setEvento(evento);
        inscripcion.setFechaInscripcion(LocalDateTime.now());

        inscripcionRepository.save(inscripcion);
        return asistente;
    }

    // ELIMINAR ASISTENTE POR ID
    @Transactional
    public void eliminarPorId(Long id) {
        Asistente asistente = asistenteRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Asistente no encontrado"));
        asistenteRepository.delete(asistente);
    }

}
