package com.example.gestioneventos.service;

import com.example.gestioneventos.model.Evento;
import com.example.gestioneventos.repository.EventoRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;

@Service
public class EventoService {

    @Autowired
    private EventoRepository eventoRepository;

    // LISTADOS
    public List<Evento> listarTodos() {
        return eventoRepository.findAll();
    }

    public List<Evento> listarFuturos() {
        return eventoRepository.findByFechaAfter(LocalDateTime.now());
    }

    // CRUD
    public Evento guardar(Evento evento) {
        if (evento.getId() != null) {
            // Edición
            Evento existente = eventoRepository.findById(evento.getId())
                    .orElseThrow(() -> new RuntimeException("Evento no encontrado"));
            existente.setNombre(evento.getNombre());
            existente.setDescripcion(evento.getDescripcion());
            existente.setFecha(evento.getFecha());
            existente.setLugar(evento.getLugar());
            existente.setCapacidad(evento.getCapacidad());
            return eventoRepository.save(existente);
        } else {
            // Nuevo evento
            return eventoRepository.save(evento);
        }
    }

    public Evento buscarPorId(Long id) {
        return eventoRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Evento no encontrado"));
    }

    public void eliminar(Long id) {
        eventoRepository.deleteById(id);
    }

    public List<Evento> buscarPorFecha(LocalDate fecha) {
        return eventoRepository.findByFechaBetween(
                fecha.atStartOfDay(),
                fecha.atTime(LocalTime.MAX));
    }

    public List<Evento> buscarPorLugar(String lugar) {
        return eventoRepository.findByLugarContainingIgnoreCase(lugar);
    }

    public List<Evento> buscarPorFechaYLugar(LocalDate fecha, String lugar) {
        return eventoRepository.findByFechaBetweenAndLugarContainingIgnoreCase(
                fecha.atStartOfDay(),
                fecha.atTime(LocalTime.MAX),
                lugar);
    }

}
