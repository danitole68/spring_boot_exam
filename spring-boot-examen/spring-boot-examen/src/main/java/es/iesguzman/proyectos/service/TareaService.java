package es.iesguzman.proyectos.service;

import es.iesguzman.proyectos.dto.DesarrolladorDTO;
import es.iesguzman.proyectos.dto.ProyectoDTO;
import es.iesguzman.proyectos.dto.TareaCreateDTO;
import es.iesguzman.proyectos.dto.TareaDTO;
import es.iesguzman.proyectos.dto.TareaUpdateDTO;
import es.iesguzman.proyectos.exception.DesarrolladorNoValidoException;
import es.iesguzman.proyectos.exception.ProyectoNoDisponibleException;
import es.iesguzman.proyectos.exception.TareaNoModificableException;
import es.iesguzman.proyectos.model.Desarrollador;
import es.iesguzman.proyectos.model.Proyecto;
import es.iesguzman.proyectos.model.Tarea;
import es.iesguzman.proyectos.repository.DesarrolladorRepository;
import es.iesguzman.proyectos.repository.ProyectoRepository;
import es.iesguzman.proyectos.repository.TareaRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional
public class TareaService {

    private final TareaRepository tareaRepository;
    private final ProyectoRepository proyectoRepository;
    private final DesarrolladorRepository desarrolladorRepository;

    public TareaDTO obtenerPorId(Long id) {
        Tarea tarea = tareaRepository.findById(id)
                .orElseThrow(() -> new TareaNoModificableException("Tarea con id " + id + " no encontrada"));
        return convertirADTO(tarea);
    }

    public List<TareaDTO> obtenerTodas() {
        return tareaRepository.findAll().stream()
                .map(this::convertirADTO)
                .collect(Collectors.toList());
    }

    public List<TareaDTO> obtenerPorProyecto(Long proyectoId) {
        return tareaRepository.findByProyectoId(proyectoId).stream()
                .map(this::convertirADTO)
                .collect(Collectors.toList());
    }

    public List<TareaDTO> obtenerPorDesarrollador(Long desarrolladorId) {
        return tareaRepository.findByDesarrolladorAsignadoId(desarrolladorId).stream()
                .map(this::convertirADTO)
                .collect(Collectors.toList());
    }

    public List<TareaDTO> obtenerPorEstado(String estado) {
        return tareaRepository.findByEstado(estado).stream()
                .map(this::convertirADTO)
                .collect(Collectors.toList());
    }

    public TareaDTO crear(TareaCreateDTO dto) {
        validarProyectoDisponible(dto.getProyectoId());
        validarDesarrolladorDisponible(dto.getDesarrolladorAsignadoId());

        Proyecto proyecto = proyectoRepository.findById(dto.getProyectoId())
                .orElseThrow(() -> new ProyectoNoDisponibleException("Proyecto no encontrado"));

        Desarrollador desarrollador = desarrolladorRepository.findById(dto.getDesarrolladorAsignadoId())
                .orElseThrow(() -> new DesarrolladorNoValidoException("Desarrollador no encontrado"));

        Tarea tarea = new Tarea();
        tarea.setProyecto(proyecto);
        tarea.setDesarrolladorAsignado(desarrollador);
        tarea.setTitulo(dto.getTitulo());
        tarea.setDescripcion(dto.getDescripcion());
        tarea.setPrioridad(dto.getPrioridad());
        tarea.setEstado("PENDIENTE");
        tarea.setHorasEstimadas(dto.getHorasEstimadas());
        tarea.setFechaLimite(dto.getFechaLimite());
        tarea.setFechaAsignacion(LocalDateTime.now());
        tarea.setFechaActualizacion(LocalDateTime.now());

        Tarea guardada = tareaRepository.save(tarea);
        return convertirADTO(guardada);
    }

    public TareaDTO actualizar(Long id, TareaUpdateDTO dto) {
        Tarea tarea = tareaRepository.findById(id)
                .orElseThrow(() -> new TareaNoModificableException("Tarea con id " + id + " no encontrada"));

        if ("COMPLETADA".equals(tarea.getEstado()) || "CANCELADA".equals(tarea.getEstado())) {
            throw new TareaNoModificableException(id, tarea.getEstado());
        }

        if (dto.getTitulo() != null) {
            tarea.setTitulo(dto.getTitulo());
        }
        if (dto.getDescripcion() != null) {
            tarea.setDescripcion(dto.getDescripcion());
        }
        if (dto.getPrioridad() != null) {
            tarea.setPrioridad(dto.getPrioridad());
        }
        if (dto.getEstado() != null) {
            tarea.setEstado(dto.getEstado());
            if ("COMPLETADA".equals(dto.getEstado())) {
                tarea.setFechaCompletada(LocalDateTime.now());
            }
        }
        if (dto.getHorasReales() != null) {
            tarea.setHorasReales(dto.getHorasReales());
        }
        if (dto.getFechaLimite() != null) {
            tarea.setFechaLimite(dto.getFechaLimite());
        }
        tarea.setFechaActualizacion(LocalDateTime.now());

        Tarea actualizada = tareaRepository.save(tarea);
        return convertirADTO(actualizada);
    }

    public void eliminar(Long id) {
        Tarea tarea = tareaRepository.findById(id)
                .orElseThrow(() -> new TareaNoModificableException("Tarea con id " + id + " no encontrada"));

        tareaRepository.deleteById(id);
    }

    public void validarProyectoDisponible(Long proyectoId) {
        Proyecto proyecto = proyectoRepository.findById(proyectoId)
                .orElseThrow(() -> new ProyectoNoDisponibleException("Proyecto no encontrado"));

        if (!proyecto.getActivo()) {
            throw new ProyectoNoDisponibleException(proyectoId, "no está activo");
        }

        String estado = proyecto.getEstado();
        if (!"EN_DESARROLLO".equals(estado) && !"EN_PRUEBAS".equals(estado)) {
            throw new ProyectoNoDisponibleException(proyectoId, "debe estar EN_DESARROLLO o EN_PRUEBAS para asignar tareas");
        }
    }

    public void validarDesarrolladorDisponible(Long desarrolladorId) {
        Desarrollador desarrollador = desarrolladorRepository.findById(desarrolladorId)
                .orElseThrow(() -> new DesarrolladorNoValidoException("Desarrollador no encontrado"));

        if (!desarrollador.getActivo()) {
            throw new DesarrolladorNoValidoException(desarrolladorId, "no está activo");
        }
    }

    public void completarTarea(Long tareaId) {
        Tarea tarea = tareaRepository.findById(tareaId)
                .orElseThrow(() -> new TareaNoModificableException("Tarea con id " + tareaId + " no encontrada"));

        if ("COMPLETADA".equals(tarea.getEstado())) {
            throw new TareaNoModificableException(tareaId, "COMPLETADA");
        }

        tarea.setEstado("COMPLETADA");
        tarea.setFechaCompletada(LocalDateTime.now());
        tareaRepository.save(tarea);
    }

    private TareaDTO convertirADTO(Tarea tarea) {
        TareaDTO dto = new TareaDTO();
        dto.setId(tarea.getId());
        dto.setTitulo(tarea.getTitulo());
        dto.setDescripcion(tarea.getDescripcion());
        dto.setPrioridad(tarea.getPrioridad());
        dto.setEstado(tarea.getEstado());
        dto.setHorasEstimadas(tarea.getHorasEstimadas());
        dto.setHorasReales(tarea.getHorasReales());
        dto.setFechaAsignacion(tarea.getFechaAsignacion());
        dto.setFechaLimite(tarea.getFechaLimite());
        dto.setFechaCompletada(tarea.getFechaCompletada());
        dto.setFechaActualizacion(tarea.getFechaActualizacion());

        // Convertir proyecto (simplificado)
        Proyecto proyecto = tarea.getProyecto();
        ProyectoDTO proyectoDTO = new ProyectoDTO();
        proyectoDTO.setId(proyecto.getId());
        proyectoDTO.setNombre(proyecto.getNombre());
        proyectoDTO.setCodigo(proyecto.getCodigo());
        dto.setProyecto(proyectoDTO);

        // Convertir desarrollador asignado
        Desarrollador dev = tarea.getDesarrolladorAsignado();
        DesarrolladorDTO devDTO = new DesarrolladorDTO();
        devDTO.setId(dev.getId());
        devDTO.setNombre(dev.getNombre());
        devDTO.setApellido(dev.getApellido());
        devDTO.setEmail(dev.getEmail());
        dto.setDesarrolladorAsignado(devDTO);

        return dto;
    }
}