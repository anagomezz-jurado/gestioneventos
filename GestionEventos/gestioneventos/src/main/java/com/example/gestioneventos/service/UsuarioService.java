package com.example.gestioneventos.service;

import com.example.gestioneventos.security.model.Rol;
import com.example.gestioneventos.security.model.Usuario;
import com.example.gestioneventos.model.Evento;
import com.example.gestioneventos.model.Inscripcion;
import com.example.gestioneventos.repository.EventoRepository;
import com.example.gestioneventos.repository.InscripcionRepository;
import com.example.gestioneventos.repository.RolRepository;
import com.example.gestioneventos.security.repo.UsuarioRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
public class UsuarioService {

    @Autowired
    private UsuarioRepository usuarioRepository;

    @Autowired
    private EventoRepository eventoRepository;

    @Autowired
    private InscripcionRepository inscripcionRepository;

    @Autowired
    private RolRepository rolRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    // LISTAR USUARIOS
    public List<Usuario> listarUsuarios() {
        return usuarioRepository.findAll();
    }

    public Optional<Usuario> buscarPorId(Long id) {
        return usuarioRepository.findById(id);
    }

    public Usuario buscarPorEmail(String email) {
        return usuarioRepository.findByEmail(email).orElse(null);
    }

    // CREAR USUARIO
    public Usuario crearUsuario(Usuario usuario, boolean esAsistente) {
        usuario.setId(null);

        if (usuarioRepository.existsByEmail(usuario.getEmail())) {
            throw new RuntimeException("El email ya existe");
        }

        usuario.setPassword(passwordEncoder.encode(
                usuario.getPassword() == null || usuario.getPassword().isBlank() ? "Temp1234" : usuario.getPassword()));
        usuario.setEsAsistente(esAsistente);

        Rol rol = rolRepository.findByNombre("USUARIO")
                .orElseThrow(() -> new RuntimeException("Rol USUARIO no encontrado"));
        usuario.setRol(rol);

        return usuarioRepository.save(usuario);
    }

    // ACTUALIZAR USUARIO
    public Usuario actualizarUsuario(Long id, Usuario datos) {
        Usuario usuario = usuarioRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Usuario no encontrado"));

        usuario.setNombre(datos.getNombre());
        usuario.setEmail(datos.getEmail());
        usuario.setEsAsistente(datos.isEsAsistente());

        if (datos.getPassword() != null && !datos.getPassword().isBlank()) {
            usuario.setPassword(passwordEncoder.encode(datos.getPassword()));
        }

        return usuarioRepository.save(usuario);
    }

    // ELIMINAR USUARIO
    public void eliminarUsuario(Long id) {
        usuarioRepository.deleteById(id);
    }

    // AGREGAR ASISTENTE A EVENTO (USUARIO)
    public Usuario agregarAsistente(Long eventoId, String nombre, String email) {
        Usuario usuario = usuarioRepository.findByEmail(email).orElse(null);

        if (usuario == null) {
            usuario = new Usuario();
            usuario.setNombre(nombre);
            usuario.setEmail(email);
            usuario.setEsAsistente(true);
            usuario.setPassword(passwordEncoder.encode("Temp1234"));

            Rol rol = rolRepository.findByNombre("USUARIO")
                    .orElseThrow(() -> new RuntimeException("Rol USUARIO no encontrado"));
            usuario.setRol(rol);
            usuario = usuarioRepository.save(usuario);
        } else {
            usuario.setEsAsistente(true);
            usuario = usuarioRepository.save(usuario);
        }

        Evento evento = eventoRepository.findById(eventoId)
                .orElseThrow(() -> new RuntimeException("Evento no encontrado"));

        if (inscripcionRepository.existsByUsuarioAndEvento(usuario, evento)) {
            throw new RuntimeException("Ya está inscrito en el evento");
        }

        Inscripcion inscripcion = new Inscripcion();
        inscripcion.setUsuario(usuario);
        inscripcion.setEvento(evento);
        inscripcion.setFechaInscripcion(LocalDateTime.now());
        inscripcionRepository.save(inscripcion);

        return usuario;
    }

}
