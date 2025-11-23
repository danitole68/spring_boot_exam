package es.iesguzman.proyectos.repository;

import es.iesguzman.proyectos.model.Desarrollador;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface DesarrolladorRepository extends JpaRepository<Desarrollador, Long> {

    Optional<Desarrollador> findByEmail(String email);

    List<Desarrollador> findByActivoTrue();

    List<Desarrollador> findByEspecialidad(String especialidad);

    List<Desarrollador> findByNivelExperiencia(String nivelExperiencia);

    boolean existsByEmail(String email);
}