package es.iesguzman.proyectos.controller;

import es.iesguzman.proyectos.dto.TareaCreateDTO;
import es.iesguzman.proyectos.dto.TareaDTO;
import es.iesguzman.proyectos.dto.TareaUpdateDTO;
import es.iesguzman.proyectos.service.TareaService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/tareas")
@RequiredArgsConstructor
public class TareaController {

    private final TareaService tareaService;

    @GetMapping("/{id}")
    public ResponseEntity<TareaDTO> obtenerPorId(@PathVariable Long id) {
        TareaDTO dto = tareaService.obtenerPorId(id);
        return ResponseEntity.ok(dto);
    }

    @GetMapping
    public ResponseEntity<List<TareaDTO>> obtenerTodas() {
        List<TareaDTO> tareas = tareaService.obtenerTodas();
        return ResponseEntity.ok(tareas);
    }

    @GetMapping("/proyecto/{proyectoId}")
    public ResponseEntity<List<TareaDTO>> obtenerPorProyecto(@PathVariable Long proyectoId) {
        List<TareaDTO> tareas = tareaService.obtenerPorProyecto(proyectoId);
        return ResponseEntity.ok(tareas);
    }

    @GetMapping("/desarrollador/{desarrolladorId}")
    public ResponseEntity<List<TareaDTO>> obtenerPorDesarrollador(@PathVariable Long desarrolladorId) {
        List<TareaDTO> tareas = tareaService.obtenerPorDesarrollador(desarrolladorId);
        return ResponseEntity.ok(tareas);
    }

    @GetMapping("/estado/{estado}")
    public ResponseEntity<List<TareaDTO>> obtenerPorEstado(@PathVariable String estado) {
        List<TareaDTO> tareas = tareaService.obtenerPorEstado(estado);
        return ResponseEntity.ok(tareas);
    }

    @PostMapping
    public ResponseEntity<TareaDTO> crear(@Valid @RequestBody TareaCreateDTO dto) {
        TareaDTO creada = tareaService.crear(dto);
        return ResponseEntity.status(HttpStatus.CREATED).body(creada);
    }

    @PutMapping("/{id}")
    public ResponseEntity<TareaDTO> actualizar(
            @PathVariable Long id,
            @Valid @RequestBody TareaUpdateDTO dto) {
        TareaDTO actualizada = tareaService.actualizar(id, dto);
        return ResponseEntity.ok(actualizada);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        tareaService.eliminar(id);
        return ResponseEntity.noContent().build();
    }
}