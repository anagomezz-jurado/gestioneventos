package com.example.gestioneventos.controller;

import com.example.gestioneventos.model.Evento;
import com.example.gestioneventos.model.Inscripcion;
import com.example.gestioneventos.repository.InscripcionRepository;
import com.example.gestioneventos.security.model.Usuario;
import com.example.gestioneventos.security.repo.UsuarioRepository;
import com.example.gestioneventos.service.AsistenteService;
import com.example.gestioneventos.service.EventoService;
import com.example.gestioneventos.service.InscripcionService;
import com.example.gestioneventos.service.UsuarioService;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;
import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

@Controller
public class EventosController {

    private final EventoService eventoService;
    private final UsuarioService usuarioService;
    private final InscripcionService inscripcionService;
    private final AsistenteService asistenteService;
    private final InscripcionRepository inscripcionRepository;
    private final UsuarioRepository usuarioRepository;

    public EventosController(EventoService eventoService,
            UsuarioService usuarioService,
            InscripcionService inscripcionService,
            AsistenteService asistenteService,
            InscripcionRepository inscripcionRepository,
            UsuarioRepository usuarioRepository) {
        this.eventoService = eventoService;
        this.usuarioService = usuarioService;
        this.inscripcionService = inscripcionService;
        this.asistenteService = asistenteService;
        this.inscripcionRepository = inscripcionRepository;
        this.usuarioRepository = usuarioRepository;
    }

    // LISTADO DE EVENTOS
    @GetMapping("/eventos")
    public String listarEventos(Model model,
            @AuthenticationPrincipal UserDetails userDetails,
            @RequestParam(required = false) String lugar,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fecha) {

        List<Evento> eventos;

        if (fecha != null && lugar != null) {
            eventos = eventoService.buscarPorFechaYLugar(fecha, lugar);
        } else if (fecha != null) {
            eventos = eventoService.buscarPorFecha(fecha);
        } else if (lugar != null) {
            eventos = eventoService.buscarPorLugar(lugar);
        } else {
            eventos = eventoService.listarTodos();
        }

        model.addAttribute("eventos", eventos);

        if (userDetails != null) {
            Usuario usuario = usuarioService.buscarPorEmail(userDetails.getUsername());
            List<Long> eventosInscritosIds = inscripcionService.buscarPorUsuario(usuario.getId())
                    .stream()
                    .map(i -> i.getEvento().getId())
                    .collect(Collectors.toList());

            model.addAttribute("eventosInscritosIds", eventosInscritosIds);
        }

        return "eventos/lista";
    }

    // LISTADO DE USUARIOS (VISTA MVC)
    @GetMapping("/usuarios")
    @PreAuthorize("hasAuthority('ADMIN')")
    public String listarUsuarios(Model model) {
        List<Usuario> usuarios = usuarioService.listarUsuarios();
        model.addAttribute("usuarios", usuarios);
        return "usuarios/lista-usuarios";
    }

    // CRUD EVENTOS
    @GetMapping("/eventos/nuevo")
    @PreAuthorize("hasAuthority('ADMIN')")
    public String formularioNuevo(Model model) {
        model.addAttribute("evento", new Evento());
        return "eventos/nuevo";
    }

    @GetMapping("/eventos/editar/{id}")
    @PreAuthorize("hasAuthority('ADMIN')")
    public String formularioEditar(@PathVariable Long id, Model model) {
        model.addAttribute("evento", eventoService.buscarPorId(id));
        return "eventos/nuevo";
    }

    @PostMapping("/eventos/guardar")
    @PreAuthorize("hasAuthority('ADMIN')")
    public String guardar(@ModelAttribute Evento evento) {
        eventoService.guardar(evento);
        return "redirect:/eventos";
    }

    @PostMapping("/eventos/eliminar/{id}")
    @PreAuthorize("hasAuthority('ADMIN')")
    public String eliminar(@PathVariable Long id) {
        eventoService.eliminar(id);
        return "redirect:/eventos";
    }

    // MOSTRAR ASISTENTES
    @GetMapping("/eventos/mostrar-asistentes/{id}")
    @PreAuthorize("hasAuthority('ADMIN')")
    public String mostrarAsistentes(@PathVariable Long id, Model model) {
        Evento evento = eventoService.buscarPorId(id);
        List<Inscripcion> asistentes = inscripcionService.buscarPorEvento(id);
        model.addAttribute("evento", evento);
        model.addAttribute("asistentes", asistentes);
        return "eventos/mostrar-asistentes";
    }

    // INSCRIPCIONES USUARIO
    @PostMapping("/eventos/inscribir/{eventoId}")
    public String inscribir(@PathVariable Long eventoId,
            @AuthenticationPrincipal UserDetails userDetails) {
        Usuario usuario = usuarioService.buscarPorEmail(userDetails.getUsername());
        inscripcionService.inscribirUsuario(usuario.getId(), eventoId);
        return "redirect:/inscripciones/mis-inscripciones";
    }

    @GetMapping("/inscripciones/mis-inscripciones")
    public String misInscripciones(Model model, Principal principal) {
        Usuario usuario = usuarioRepository.findByEmail(principal.getName())
                .orElseThrow(() -> new RuntimeException("Usuario no encontrado"));
        List<Inscripcion> inscripciones = inscripcionRepository.findByUsuario(usuario);
        model.addAttribute("inscripciones", inscripciones);
        return "inscripciones/mis-inscripciones";
    }

    @PostMapping("/inscripciones/cancelar/{id}")
    public String cancelarInscripcion(@PathVariable Long id,
            @RequestHeader("referer") String referer) {
        inscripcionRepository.deleteById(id);
        return "redirect:" + referer;
    }

    // AGREGAR Y ELIMINAR ASISTENTES
    @GetMapping("/eventos/agregar-asistente/{id}")
    @PreAuthorize("hasAuthority('ADMIN')")
    public String agregarAsistenteForm(@PathVariable Long id, Model model) {
        Evento evento = eventoService.buscarPorId(id);
        model.addAttribute("evento", evento);
        return "eventos/agregar-asistente";
    }

    @PostMapping("/eventos/agregar-asistente/{eventoId}")
    @PreAuthorize("hasAuthority('ADMIN')")
    public String agregarAsistente(@PathVariable Long eventoId,
            @RequestParam String nombre,
            @RequestParam String email) {
        asistenteService.agregarAsistenteAlEvento(eventoId, nombre, email);
        return "redirect:/eventos/mostrar-asistentes/" + eventoId;
    }

    @PostMapping("/eventos/eliminar-asistente/{id}")
    @PreAuthorize("hasAuthority('ADMIN')")
    public String eliminarAsistente(@PathVariable Long id,
            @RequestHeader("referer") String referer) {
        asistenteService.eliminarPorId(id);
        return "redirect:" + referer;
    }

}
