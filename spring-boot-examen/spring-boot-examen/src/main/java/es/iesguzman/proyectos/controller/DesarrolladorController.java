package es.iesguzman.proyectos.controller;

import es.iesguzman.proyectos.dto.DesarrolladorCreateUpdateDTO;
import es.iesguzman.proyectos.dto.DesarrolladorDTO;
import es.iesguzman.proyectos.service.DesarrolladorService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/desarrolladores")
@RequiredArgsConstructor
public class DesarrolladorController {

    private final DesarrolladorService desarrolladorService;

    @GetMapping("/{id}")
    public ResponseEntity<DesarrolladorDTO> obtenerPorId(@PathVariable Long id) {
        DesarrolladorDTO dto = desarrolladorService.obtenerPorId(id);
        return ResponseEntity.ok(dto);
    }

    @GetMapping
    public ResponseEntity<List<DesarrolladorDTO>> obtenerTodos() {
        List<DesarrolladorDTO> desarrolladores = desarrolladorService.obtenerTodos();
        return ResponseEntity.ok(desarrolladores);
    }

    @GetMapping("/activos")
    public ResponseEntity<List<DesarrolladorDTO>> obtenerActivos() {
        List<DesarrolladorDTO> desarrolladores = desarrolladorService.obtenerActivos();
        return ResponseEntity.ok(desarrolladores);
    }

    @GetMapping("/especialidad/{especialidad}")
    public ResponseEntity<List<DesarrolladorDTO>> obtenerPorEspecialidad(@PathVariable String especialidad) {
        List<DesarrolladorDTO> desarrolladores = desarrolladorService.obtenerPorEspecialidad(especialidad);
        return ResponseEntity.ok(desarrolladores);
    }

    @PostMapping
    public ResponseEntity<DesarrolladorDTO> crear(@Valid @RequestBody DesarrolladorCreateUpdateDTO dto) {
        DesarrolladorDTO creado = desarrolladorService.crear(dto);
        return ResponseEntity.status(HttpStatus.CREATED).body(creado);
    }

    @PutMapping("/{id}")
    public ResponseEntity<DesarrolladorDTO> actualizar(
            @PathVariable Long id,
            @Valid @RequestBody DesarrolladorCreateUpdateDTO dto) {
        DesarrolladorDTO actualizado = desarrolladorService.actualizar(id, dto);
        return ResponseEntity.ok(actualizado);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        desarrolladorService.eliminar(id);
        return ResponseEntity.noContent().build();
    }
}