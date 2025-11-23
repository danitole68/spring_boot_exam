package es.iesguzman.proyectos.repository;

import es.iesguzman.proyectos.model.Tarea;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface TareaRepository extends JpaRepository<Tarea, Long> {

    List<Tarea> findByProyectoId(Long proyectoId);

    List<Tarea> findByDesarrolladorAsignadoId(Long desarrolladorId);

    List<Tarea> findByEstado(String estado);

    List<Tarea> findByPrioridad(String prioridad);

    List<Tarea> findByProyectoIdAndEstado(Long proyectoId, String estado);
}