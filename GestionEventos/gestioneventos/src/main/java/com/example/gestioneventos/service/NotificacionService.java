package com.example.gestioneventos.service;

import com.example.gestioneventos.model.Notificacion;
import com.example.gestioneventos.model.Evento;
import com.example.gestioneventos.repository.NotificacionRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class NotificacionService {

    private final NotificacionRepository notiRepo;

    public NotificacionService(NotificacionRepository notiRepo) {
        this.notiRepo = notiRepo;
    }

    // LISTAR NOTIFICACIONES POR EVENTO
    public List<Notificacion> listarPorEvento(Evento evento) {
        return notiRepo.findByEvento(evento);
    }

    // GUARDAR NOTIFICACIÓN
    public Notificacion guardar(Notificacion notificacion) {
        return notiRepo.save(notificacion);
    }

}
