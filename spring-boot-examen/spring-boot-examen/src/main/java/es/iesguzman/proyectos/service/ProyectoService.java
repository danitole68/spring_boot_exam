package es.iesguzman.proyectos.service;

import es.iesguzman.proyectos.dto.DesarrolladorDTO;
import es.iesguzman.proyectos.dto.ProyectoCreateUpdateDTO;
import es.iesguzman.proyectos.dto.ProyectoDTO;
import es.iesguzman.proyectos.exception.DesarrolladorNoValidoException;
import es.iesguzman.proyectos.exception.ProyectoNoDisponibleException;
import es.iesguzman.proyectos.model.Desarrollador;
import es.iesguzman.proyectos.model.Proyecto;
import es.iesguzman.proyectos.repository.DesarrolladorRepository;
import es.iesguzman.proyectos.repository.ProyectoRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional
public class ProyectoService {

    private final ProyectoRepository proyectoRepository;
    private final DesarrolladorRepository desarrolladorRepository;

    public ProyectoDTO obtenerPorId(Long id) {
        Proyecto proyecto = proyectoRepository.findById(id)
                .orElseThrow(() -> new ProyectoNoDisponibleException("Proyecto con id " + id + " no encontrado"));
        return convertirADTO(proyecto);
    }

    public List<ProyectoDTO> obtenerTodos() {
        return proyectoRepository.findAll().stream()
                .map(this::convertirADTO)
                .collect(Collectors.toList());
    }

    public List<ProyectoDTO> obtenerActivos() {
        return proyectoRepository.findByActivoTrue().stream()
                .map(this::convertirADTO)
                .collect(Collectors.toList());
    }

    public List<ProyectoDTO> obtenerPorEstado(String estado) {
        return proyectoRepository.findByEstado(estado).stream()
                .map(this::convertirADTO)
                .collect(Collectors.toList());
    }

    public List<ProyectoDTO> obtenerPorLider(Long desarrolladorId) {
        return proyectoRepository.findByDesarrolladorLiderId(desarrolladorId).stream()
                .map(this::convertirADTO)
                .collect(Collectors.toList());
    }

    public ProyectoDTO crear(ProyectoCreateUpdateDTO dto) {
        validarCodigoUnico(dto.getCodigo(), null);
        validarNombreUnico(dto.getNombre(), null);
        validarFechas(dto.getFechaInicio(), dto.getFechaFinEstimada());
        validarLiderValido(dto.getDesarrolladorLiderId());

        Desarrollador lider = desarrolladorRepository.findById(dto.getDesarrolladorLiderId())
                .orElseThrow(() -> new DesarrolladorNoValidoException("Desarrollador líder no encontrado"));

        Proyecto proyecto = new Proyecto();
        proyecto.setNombre(dto.getNombre());
        proyecto.setCodigo(dto.getCodigo());
        proyecto.setDescripcion(dto.getDescripcion());
        proyecto.setCliente(dto.getCliente());
        proyecto.setPresupuesto(dto.getPresupuesto());
        proyecto.setFechaInicio(dto.getFechaInicio());
        proyecto.setFechaFinEstimada(dto.getFechaFinEstimada());
        proyecto.setEstado("PLANIFICACION");
        proyecto.setDesarrolladorLider(lider);
        proyecto.setTecnologias(dto.getTecnologias());
        proyecto.setActivo(true);
        proyecto.setFechaCreacion(LocalDateTime.now());
        proyecto.setFechaActualizacion(LocalDateTime.now());

        Proyecto guardado = proyectoRepository.save(proyecto);
        return convertirADTO(guardado);
    }

    public ProyectoDTO actualizar(Long id, ProyectoCreateUpdateDTO dto) {
        Proyecto proyecto = proyectoRepository.findById(id)
                .orElseThrow(() -> new ProyectoNoDisponibleException("Proyecto con id " + id + " no encontrado"));

        if (!proyecto.getCodigo().equals(dto.getCodigo())) {
            validarCodigoUnico(dto.getCodigo(), id);
        }

        if (!proyecto.getNombre().equals(dto.getNombre())) {
            validarNombreUnico(dto.getNombre(), id);
        }

        validarFechas(dto.getFechaInicio(), dto.getFechaFinEstimada());
        validarLiderValido(dto.getDesarrolladorLiderId());

        Desarrollador lider = desarrolladorRepository.findById(dto.getDesarrolladorLiderId())
                .orElseThrow(() -> new DesarrolladorNoValidoException("Desarrollador líder no encontrado"));

        proyecto.setNombre(dto.getNombre());
        proyecto.setCodigo(dto.getCodigo());
        proyecto.setDescripcion(dto.getDescripcion());
        proyecto.setCliente(dto.getCliente());
        proyecto.setPresupuesto(dto.getPresupuesto());
        proyecto.setFechaInicio(dto.getFechaInicio());
        proyecto.setFechaFinEstimada(dto.getFechaFinEstimada());
        proyecto.setDesarrolladorLider(lider);
        proyecto.setTecnologias(dto.getTecnologias());
        proyecto.setFechaActualizacion(LocalDateTime.now());

        Proyecto actualizado = proyectoRepository.save(proyecto);
        return convertirADTO(actualizado);
    }

    public void eliminar(Long id) {
        Proyecto proyecto = proyectoRepository.findById(id)
                .orElseThrow(() -> new ProyectoNoDisponibleException("Proyecto con id " + id + " no encontrado"));

        if (!proyecto.getTareas().isEmpty()) {
            boolean tieneTareasActivas = proyecto.getTareas().stream()
                    .anyMatch(t -> !"COMPLETADA".equals(t.getEstado()) && !"CANCELADA".equals(t.getEstado()));

            if (tieneTareasActivas) {
                throw new ProyectoNoDisponibleException("No se puede eliminar el proyecto porque tiene tareas activas");
            }
        }

        proyectoRepository.deleteById(id);
    }

    public void validarCodigoUnico(String codigo, Long idExcluido) {
        if (proyectoRepository.existsByCodigo(codigo)) {
            proyectoRepository.findByCodigo(codigo).ifPresent(proy -> {
                if (idExcluido == null || !proy.getId().equals(idExcluido)) {
                    throw new ProyectoNoDisponibleException("El código de proyecto '" + codigo + "' ya existe en el sistema");
                }
            });
        }
    }

    public void validarNombreUnico(String nombre, Long idExcluido) {
        if (proyectoRepository.existsByNombre(nombre)) {
            List<Proyecto> proyectos = proyectoRepository.findAll().stream()
                    .filter(p -> p.getNombre().equals(nombre))
                    .filter(p -> idExcluido == null || !p.getId().equals(idExcluido))
                    .collect(Collectors.toList());

            if (!proyectos.isEmpty()) {
                throw new ProyectoNoDisponibleException("El nombre de proyecto '" + nombre + "' ya existe");
            }
        }
    }

    public void validarLiderValido(Long desarrolladorId) {
        Desarrollador desarrollador = desarrolladorRepository.findById(desarrolladorId)
                .orElseThrow(() -> new DesarrolladorNoValidoException("Desarrollador no encontrado"));

        if (!desarrollador.getActivo()) {
            throw new DesarrolladorNoValidoException(desarrolladorId, "no está activo");
        }

        String nivel = desarrollador.getNivelExperiencia();
        if (!"SENIOR".equals(nivel) && !"LEAD".equals(nivel)) {
            throw new DesarrolladorNoValidoException(desarrolladorId, "debe ser SENIOR o LEAD para ser líder de proyecto");
        }
    }

    public void validarFechas(LocalDate fechaInicio, LocalDate fechaFin) {
        if (fechaFin.isBefore(fechaInicio)) {
            throw new ProyectoNoDisponibleException("La fecha de fin estimada no puede ser anterior a la fecha de inicio");
        }
    }

    private ProyectoDTO convertirADTO(Proyecto proyecto) {
        ProyectoDTO dto = new ProyectoDTO();
        dto.setId(proyecto.getId());
        dto.setNombre(proyecto.getNombre());
        dto.setCodigo(proyecto.getCodigo());
        dto.setDescripcion(proyecto.getDescripcion());
        dto.setCliente(proyecto.getCliente());
        dto.setPresupuesto(proyecto.getPresupuesto());
        dto.setFechaInicio(proyecto.getFechaInicio());
        dto.setFechaFinEstimada(proyecto.getFechaFinEstimada());
        dto.setEstado(proyecto.getEstado());
        dto.setTecnologias(proyecto.getTecnologias());
        dto.setActivo(proyecto.getActivo());
        dto.setFechaCreacion(proyecto.getFechaCreacion());
        dto.setFechaActualizacion(proyecto.getFechaActualizacion());

        // Convertir desarrollador líder
        Desarrollador lider = proyecto.getDesarrolladorLider();
        DesarrolladorDTO liderDTO = new DesarrolladorDTO();
        liderDTO.setId(lider.getId());
        liderDTO.setNombre(lider.getNombre());
        liderDTO.setApellido(lider.getApellido());
        liderDTO.setEmail(lider.getEmail());
        liderDTO.setEspecialidad(lider.getEspecialidad());
        liderDTO.setNivelExperiencia(lider.getNivelExperiencia());
        dto.setDesarrolladorLider(liderDTO);

        return dto;
    }
}