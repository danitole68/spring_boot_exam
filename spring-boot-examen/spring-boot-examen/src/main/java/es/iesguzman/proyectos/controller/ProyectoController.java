package es.iesguzman.proyectos.controller;

import es.iesguzman.proyectos.dto.ProyectoCreateUpdateDTO;
import es.iesguzman.proyectos.dto.ProyectoDTO;
import es.iesguzman.proyectos.service.ProyectoService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/proyectos")
@RequiredArgsConstructor
public class ProyectoController {

    private final ProyectoService proyectoService;

    @GetMapping("/{id}")
    public ResponseEntity<ProyectoDTO> obtenerPorId(@PathVariable Long id) {
        ProyectoDTO dto = proyectoService.obtenerPorId(id);
        return ResponseEntity.ok(dto);
    }

    @GetMapping
    public ResponseEntity<List<ProyectoDTO>> obtenerTodos() {
        List<ProyectoDTO> proyectos = proyectoService.obtenerTodos();
        return ResponseEntity.ok(proyectos);
    }

    @GetMapping("/activos")
    public ResponseEntity<List<ProyectoDTO>> obtenerActivos() {
        List<ProyectoDTO> proyectos = proyectoService.obtenerActivos();
        return ResponseEntity.ok(proyectos);
    }

    @GetMapping("/estado/{estado}")
    public ResponseEntity<List<ProyectoDTO>> obtenerPorEstado(@PathVariable String estado) {
        List<ProyectoDTO> proyectos = proyectoService.obtenerPorEstado(estado);
        return ResponseEntity.ok(proyectos);
    }

    @GetMapping("/lider/{desarrolladorId}")
    public ResponseEntity<List<ProyectoDTO>> obtenerPorLider(@PathVariable Long desarrolladorId) {
        List<ProyectoDTO> proyectos = proyectoService.obtenerPorLider(desarrolladorId);
        return ResponseEntity.ok(proyectos);
    }

    @PostMapping
    public ResponseEntity<ProyectoDTO> crear(@Valid @RequestBody ProyectoCreateUpdateDTO dto) {
        ProyectoDTO creado = proyectoService.crear(dto);
        return ResponseEntity.status(HttpStatus.CREATED).body(creado);
    }

    @PutMapping("/{id}")
    public ResponseEntity<ProyectoDTO> actualizar(
            @PathVariable Long id,
            @Valid @RequestBody ProyectoCreateUpdateDTO dto) {
        ProyectoDTO actualizado = proyectoService.actualizar(id, dto);
        return ResponseEntity.ok(actualizado);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        proyectoService.eliminar(id);
        return ResponseEntity.noContent().build();
    }
}