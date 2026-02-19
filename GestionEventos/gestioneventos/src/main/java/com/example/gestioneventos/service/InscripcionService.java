package com.example.gestioneventos.service;

import com.example.gestioneventos.model.Evento;
import com.example.gestioneventos.model.Inscripcion;
import com.example.gestioneventos.security.model.Usuario;
import com.example.gestioneventos.repository.EventoRepository;
import com.example.gestioneventos.repository.InscripcionRepository;
import com.example.gestioneventos.security.repo.UsuarioRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class InscripcionService {

        @Autowired
        private InscripcionRepository inscripcionRepository;

        @Autowired
        private EventoRepository eventoRepository;

        @Autowired
        private UsuarioRepository usuarioRepository;

        @Autowired
        private EmailService emailService;

        // INSCRIBIR USUARIO
        public void inscribirUsuario(Long usuarioId, Long eventoId) {
                Usuario usuario = usuarioRepository.findById(usuarioId)
                                .orElseThrow(() -> new RuntimeException("Usuario no encontrado"));
                Evento evento = eventoRepository.findById(eventoId)
                                .orElseThrow(() -> new RuntimeException("Evento no encontrado"));

                if (inscripcionRepository.existsByUsuarioAndEvento(usuario, evento)) {
                        throw new RuntimeException("Usuario ya inscrito");
                }

                long inscritos = inscripcionRepository.countByEvento(evento);
                if (inscritos >= evento.getCapacidad()) {
                        throw new RuntimeException("Evento lleno");
                }

                Inscripcion inscripcion = new Inscripcion();
                inscripcion.setUsuario(usuario);
                inscripcion.setEvento(evento);
                inscripcion.setFechaInscripcion(LocalDateTime.now());

                inscripcionRepository.save(inscripcion);

                emailService.enviarCorreo(usuario.getEmail(),
                                "Inscripción confirmada",
                                "Te has inscrito en: " + evento.getNombre());
        }

        // ELIMINAR INSCRIPCIÓN
        public void eliminarInscripcionEvento(Long usuarioId, Long eventoId) {
                Usuario usuario = usuarioRepository.findById(usuarioId)
                                .orElseThrow(() -> new RuntimeException("Usuario no encontrado"));
                Evento evento = eventoRepository.findById(eventoId)
                                .orElseThrow(() -> new RuntimeException("Evento no encontrado"));

                Inscripcion inscripcion = inscripcionRepository.findByEventoAndUsuario(evento, usuario)
                                .orElseThrow(() -> new RuntimeException("Inscripción no encontrada"));

                inscripcionRepository.delete(inscripcion);

                emailService.enviarCorreo(usuario.getEmail(),
                                "Cancelación de inscripción",
                                "Has sido eliminado del evento: " + evento.getNombre());
        }

        // LISTAR INSCRIPCIONES POR USUARIO
        public List<Inscripcion> buscarPorUsuario(Long usuarioId) {
                Usuario usuario = usuarioRepository.findById(usuarioId)
                                .orElseThrow(() -> new RuntimeException("Usuario no encontrado"));
                return inscripcionRepository.findByUsuario(usuario);
        }

        // LISTAR INSCRIPCIONES POR EVENTO
        public List<Inscripcion> buscarPorEvento(Long eventoId) {
                Evento evento = eventoRepository.findById(eventoId)
                                .orElseThrow(() -> new RuntimeException("Evento no encontrado"));
                return inscripcionRepository.findByEvento(evento);
        }

        // VERIFICAR INSCRIPCIÓN
        public boolean estaInscrito(Long usuarioId, Long eventoId) {
                Usuario usuario = usuarioRepository.findById(usuarioId)
                                .orElseThrow(() -> new RuntimeException("Usuario no encontrado"));
                Evento evento = eventoRepository.findById(eventoId)
                                .orElseThrow(() -> new RuntimeException("Evento no encontrado"));
                return inscripcionRepository.existsByUsuarioAndEvento(usuario, evento);
        }

        // BUSCAR INSCRIPCIÓN POR ID
        public Inscripcion buscarPorId(Long id) {
                return inscripcionRepository.findById(id)
                                .orElseThrow(() -> new RuntimeException("Inscripción no encontrada"));
        }

}
