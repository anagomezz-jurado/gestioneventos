package com.example.gestioneventos.repository;

import com.example.gestioneventos.security.model.Rol;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.Optional;

@Repository
public interface RolRepository extends JpaRepository<Rol, Long> {

    // ESTA ES LA LÍNEA QUE FALTA:
    // Al añadirla, el error en AuthPageController y SecurityDataLoader
    // desaparecerá.
    Optional<Rol> findByNombre(String nombre);
}