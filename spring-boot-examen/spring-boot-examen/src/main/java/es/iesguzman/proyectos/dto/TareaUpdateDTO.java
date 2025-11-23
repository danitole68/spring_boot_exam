package es.iesguzman.proyectos.dto;

import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class TareaUpdateDTO {

    @Size(min = 10, max = 200, message = "El título debe tener entre 10 y 200 caracteres")
    private String titulo;

    @Size(max = 1000, message = "La descripción no puede superar los 1000 caracteres")
    private String descripcion;

    private String prioridad;

    private String estado;

    @Min(value = 0, message = "Las horas reales no pueden ser negativas")
    private Integer horasReales;

    @Future(message = "La fecha límite debe ser posterior a hoy")
    private LocalDate fechaLimite;
}