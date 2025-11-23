package es.iesguzman.proyectos.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class TareaDTO {
    private Long id;
    private ProyectoDTO proyecto;
    private DesarrolladorDTO desarrolladorAsignado;
    private String titulo;
    private String descripcion;
    private String prioridad;
    private String estado;
    private Integer horasEstimadas;
    private Integer horasReales;
    private LocalDateTime fechaAsignacion;
    private LocalDate fechaLimite;
    private LocalDateTime fechaCompletada;
    private LocalDateTime fechaActualizacion;
}