package com.example.gestioneventos.repository;

import com.example.gestioneventos.model.Registro;
import com.example.gestioneventos.model.Evento;
import com.example.gestioneventos.security.model.Usuario;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface RegistroRepository extends JpaRepository<Registro, Long> {
    List<Registro> findByEvento(Evento evento);

    List<Registro> findByUsuario(Usuario usuario);
}
