package es.iesguzman.proyectos.repository;

import es.iesguzman.proyectos.model.Proyecto;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ProyectoRepository extends JpaRepository<Proyecto, Long> {

    Optional<Proyecto> findByCodigo(String codigo);

    List<Proyecto> findByActivoTrue();

    List<Proyecto> findByEstado(String estado);

    List<Proyecto> findByDesarrolladorLiderId(Long desarrolladorId);

    boolean existsByCodigo(String codigo);

    boolean existsByNombre(String nombre);
}