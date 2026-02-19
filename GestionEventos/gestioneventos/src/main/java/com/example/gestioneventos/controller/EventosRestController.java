package com.example.gestioneventos.controller;

import com.example.gestioneventos.model.Evento;
import com.example.gestioneventos.model.Inscripcion;
import com.example.gestioneventos.model.Notificacion;
import com.example.gestioneventos.security.model.Usuario;
import com.example.gestioneventos.service.EmailService;
import com.example.gestioneventos.service.EventoService;
import com.example.gestioneventos.service.InscripcionService;
import com.example.gestioneventos.service.UsuarioService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api")
public class EventosRestController {

    @Autowired
    private EventoService eventoService;
    @Autowired
    private EmailService emailService;
    @Autowired
    private UsuarioService usuarioService;
    @Autowired
    private InscripcionService inscripcionService;

    // EVENTOS REST
    @GetMapping("/eventos")
    public List<Evento> listarEventos() {
        return eventoService.listarTodos();
    }

    @GetMapping("/eventos/buscar")
    public List<Evento> filtrarEventos(@RequestParam(required = false) String lugar,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fecha) {
        if (fecha != null && lugar != null)
            return eventoService.buscarPorFechaYLugar(fecha, lugar);
        if (fecha != null)
            return eventoService.buscarPorFecha(fecha);
        if (lugar != null)
            return eventoService.buscarPorLugar(lugar);
        return eventoService.listarTodos();
    }

    @PostMapping("/eventos")
    public Evento crearEvento(@RequestBody Evento evento) {
        Evento e = eventoService.guardar(evento);
        emailService.enviarATodos("Nuevo Evento", "Se ha publicado un nuevo evento: " + evento.getNombre());
        return e;
    }

    @DeleteMapping("/eventos/{id}")
    public void eliminarEvento(@PathVariable Long id) {
        eventoService.eliminar(id);
    }

    // USUARIOS REST
    @GetMapping("/usuarios")
    public List<Usuario> listarUsuarios() {
        return usuarioService.listarUsuarios();
    }

    @PostMapping("/usuarios")
    public Usuario crearUsuario(@RequestBody Usuario usuario) {
        return usuarioService.crearUsuario(usuario, usuario.isEsAsistente());
    }

    @PutMapping("/usuarios/{id}")
    public Usuario editarUsuario(@PathVariable Long id, @RequestBody Usuario usuario) {
        return usuarioService.actualizarUsuario(id, usuario);
    }

    @DeleteMapping("/usuarios/{id}")
    public void eliminarUsuario(@PathVariable Long id) {
        usuarioService.eliminarUsuario(id);
    }

    // INSCRIPCIONES REST
    @PostMapping("/inscripciones")
    public Inscripcion crearInscripcion(@RequestBody Map<String, Long> body) {
        Long usuarioId = body.get("usuarioId");
        Long eventoId = body.get("eventoId");

        inscripcionService.inscribirUsuario(usuarioId, eventoId);

        return inscripcionService.buscarPorEvento(eventoId).stream()
                .filter(i -> i.getUsuario().getId().equals(usuarioId))
                .findFirst()
                .orElseThrow(() -> new RuntimeException("Error al crear inscripción"));
    }

    @PostMapping("/eventos/{id}/inscribirse")
    public void inscribirse(@PathVariable Long id, @RequestBody Map<String, Long> body) {
        Long usuarioId = body.get("asistenteId");
        inscripcionService.inscribirUsuario(id, usuarioId);
    }

    // NOTIFICACIONES REST
    @PostMapping("/notificaciones")
    public void notificar(@RequestBody Notificacion notificacion) {
        // Implementar envío de emails o notificaciones
    }

}
