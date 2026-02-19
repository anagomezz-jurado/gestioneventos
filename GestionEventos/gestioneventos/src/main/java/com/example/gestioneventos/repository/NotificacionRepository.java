package com.example.gestioneventos.repository;

import com.example.gestioneventos.model.Notificacion;
import com.example.gestioneventos.model.Evento;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface NotificacionRepository extends JpaRepository<Notificacion, Integer> {
    List<Notificacion> findByEvento(Evento evento);
}
