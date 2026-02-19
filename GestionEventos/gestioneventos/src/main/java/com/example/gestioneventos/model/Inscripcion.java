package com.example.gestioneventos.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;

import com.example.gestioneventos.security.model.Usuario;
import org.springframework.format.annotation.DateTimeFormat;

@Entity
@Table(name = "inscripciones", uniqueConstraints = @UniqueConstraint(columnNames = { "evento_id", "usuario_id" }))
public class Inscripcion {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "usuario_id")
    private Usuario usuario; // opcional

    @ManyToOne
    @JoinColumn(name = "asistente_id")
    private Asistente asistente; // opcional

    @ManyToOne
    @JoinColumn(name = "evento_id", nullable = false)
    private Evento evento;

    private LocalDateTime fechaInscripcion = LocalDateTime.now();

    private String estado = "ACTIVA"; // ACTIVA | CANCELADA

    // ===== Getters y Setters =====

    public Long getId() {
        return id;
    }

    public Evento getEvento() {
        return evento;
    }

    public void setEvento(Evento evento) {
        this.evento = evento;
    }

    public Usuario getUsuario() {
        return usuario;
    }

    public void setUsuario(Usuario usuario) {
        this.usuario = usuario;
    }

    public LocalDateTime getFechaInscripcion() {
        return fechaInscripcion;
    }

    public void setFechaInscripcion(LocalDateTime fechaInscripcion) {
        this.fechaInscripcion = fechaInscripcion;
    }

    public String getEstado() {
        return estado;
    }

    public void setEstado(String estado) {
        this.estado = estado;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Asistente getAsistente() {
        return asistente;
    }

    public void setAsistente(Asistente asistente) {
        this.asistente = asistente;
    }

}
