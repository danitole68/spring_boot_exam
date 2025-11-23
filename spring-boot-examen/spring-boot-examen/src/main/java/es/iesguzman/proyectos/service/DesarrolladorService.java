package es.iesguzman.proyectos.service;

import es.iesguzman.proyectos.dto.DesarrolladorCreateUpdateDTO;
import es.iesguzman.proyectos.dto.DesarrolladorDTO;
import es.iesguzman.proyectos.exception.EmailDuplicadoException;
import es.iesguzman.proyectos.exception.DesarrolladorNoValidoException;
import es.iesguzman.proyectos.model.Desarrollador;
import es.iesguzman.proyectos.repository.DesarrolladorRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.CachePut;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional
public class DesarrolladorService {

    private final DesarrolladorRepository desarrolladorRepository;

    @Cacheable(value = "desarrolladores", key = "#id")
    public DesarrolladorDTO obtenerPorId(Long id) {
        Desarrollador desarrollador = desarrolladorRepository.findById(id)
                .orElseThrow(() -> new DesarrolladorNoValidoException("Desarrollador con id " + id + " no encontrado"));
        return convertirADTO(desarrollador);
    }

    @Cacheable(value = "desarrolladoresList")
    public List<DesarrolladorDTO> obtenerTodos() {
        return desarrolladorRepository.findAll().stream()
                .map(this::convertirADTO)
                .collect(Collectors.toList());
    }

    @Cacheable(value = "desarrolladoresActivos")
    public List<DesarrolladorDTO> obtenerActivos() {
        return desarrolladorRepository.findByActivoTrue().stream()
                .map(this::convertirADTO)
                .collect(Collectors.toList());
    }

    @Cacheable(value = "desarrolladoresPorEspecialidad", key = "#especialidad")
    public List<DesarrolladorDTO> obtenerPorEspecialidad(String especialidad) {
        return desarrolladorRepository.findByEspecialidad(especialidad).stream()
                .map(this::convertirADTO)
                .collect(Collectors.toList());
    }

    @CacheEvict(value = {"desarrolladoresList", "desarrolladoresActivos", "desarrolladoresPorEspecialidad"}, allEntries = true)
    public DesarrolladorDTO crear(DesarrolladorCreateUpdateDTO dto) {
        validarEmailUnico(dto.getEmail(), null);

        Desarrollador desarrollador = new Desarrollador();
        desarrollador.setNombre(dto.getNombre());
        desarrollador.setApellido(dto.getApellido());
        desarrollador.setEmail(dto.getEmail());
        desarrollador.setEspecialidad(dto.getEspecialidad());
        desarrollador.setNivelExperiencia(dto.getNivelExperiencia());
        desarrollador.setSalarioMensual(dto.getSalarioMensual());
        desarrollador.setFechaContratacion(dto.getFechaContratacion());
        desarrollador.setActivo(true);
        desarrollador.setFechaCreacion(LocalDateTime.now());

        Desarrollador guardado = desarrolladorRepository.save(desarrollador);
        return convertirADTO(guardado);
    }

    @CachePut(value = "desarrolladores", key = "#id")
    @CacheEvict(value = {"desarrolladoresList", "desarrolladoresActivos", "desarrolladoresPorEspecialidad"}, allEntries = true)
    public DesarrolladorDTO actualizar(Long id, DesarrolladorCreateUpdateDTO dto) {
        Desarrollador desarrollador = desarrolladorRepository.findById(id)
                .orElseThrow(() -> new DesarrolladorNoValidoException("Desarrollador con id " + id + " no encontrado"));

        if (!desarrollador.getEmail().equals(dto.getEmail())) {
            validarEmailUnico(dto.getEmail(), id);
        }

        desarrollador.setNombre(dto.getNombre());
        desarrollador.setApellido(dto.getApellido());
        desarrollador.setEmail(dto.getEmail());
        desarrollador.setEspecialidad(dto.getEspecialidad());
        desarrollador.setNivelExperiencia(dto.getNivelExperiencia());
        desarrollador.setSalarioMensual(dto.getSalarioMensual());
        desarrollador.setFechaContratacion(dto.getFechaContratacion());

        Desarrollador actualizado = desarrolladorRepository.save(desarrollador);
        return convertirADTO(actualizado);
    }

    @CacheEvict(value = {"desarrolladores", "desarrolladoresList", "desarrolladoresActivos", "desarrolladoresPorEspecialidad"}, allEntries = true)
    public void eliminar(Long id) {
        Desarrollador desarrollador = desarrolladorRepository.findById(id)
                .orElseThrow(() -> new DesarrolladorNoValidoException("Desarrollador con id " + id + " no encontrado"));

        if (!desarrollador.getTareasAsignadas().isEmpty()) {
            throw new DesarrolladorNoValidoException("No se puede eliminar el desarrollador porque tiene tareas asignadas");
        }

        desarrolladorRepository.deleteById(id);
    }

    public void validarEmailUnico(String email, Long idExcluido) {
        if (desarrolladorRepository.existsByEmail(email)) {
            desarrolladorRepository.findByEmail(email).ifPresent(dev -> {
                if (idExcluido == null || !dev.getId().equals(idExcluido)) {
                    throw new EmailDuplicadoException(email);
                }
            });
        }
    }

    public boolean esSeniorOLead(Long desarrolladorId) {
        Desarrollador desarrollador = desarrolladorRepository.findById(desarrolladorId)
                .orElseThrow(() -> new DesarrolladorNoValidoException("Desarrollador con id " + desarrolladorId + " no encontrado"));

        String nivel = desarrollador.getNivelExperiencia();
        return "SENIOR".equals(nivel) || "LEAD".equals(nivel);
    }

    private DesarrolladorDTO convertirADTO(Desarrollador desarrollador) {
        DesarrolladorDTO dto = new DesarrolladorDTO();
        dto.setId(desarrollador.getId());
        dto.setNombre(desarrollador.getNombre());
        dto.setApellido(desarrollador.getApellido());
        dto.setEmail(desarrollador.getEmail());
        dto.setEspecialidad(desarrollador.getEspecialidad());
        dto.setNivelExperiencia(desarrollador.getNivelExperiencia());
        dto.setSalarioMensual(desarrollador.getSalarioMensual());
        dto.setFechaContratacion(desarrollador.getFechaContratacion());
        dto.setActivo(desarrollador.getActivo());
        dto.setFechaCreacion(desarrollador.getFechaCreacion());
        return dto;
    }
}