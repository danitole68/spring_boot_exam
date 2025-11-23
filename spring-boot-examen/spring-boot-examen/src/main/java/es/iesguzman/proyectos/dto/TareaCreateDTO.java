package es.iesguzman.proyectos.dto;

import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class TareaCreateDTO {

    @NotNull(message = "El proyecto es obligatorio")
    private Long proyectoId;

    @NotNull(message = "El desarrollador asignado es obligatorio")
    private Long desarrolladorAsignadoId;

    @NotBlank(message = "El título es obligatorio")
    @Size(min = 10, max = 200, message = "El título debe tener entre 10 y 200 caracteres")
    private String titulo;

    @Size(max = 1000, message = "La descripción no puede superar los 1000 caracteres")
    private String descripcion;

    @NotBlank(message = "La prioridad es obligatoria")
    private String prioridad;

    @NotNull(message = "Las horas estimadas son obligatorias")
    @Min(value = 1, message = "Las horas estimadas deben ser al menos 1")
    @Max(value = 200, message = "Las horas estimadas no pueden superar 200")
    private Integer horasEstimadas;

    @NotNull(message = "La fecha límite es obligatoria")
    @Future(message = "La fecha límite debe ser posterior a hoy")
    private LocalDate fechaLimite;
}