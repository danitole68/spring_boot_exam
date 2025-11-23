package es.iesguzman.proyectos.dto;

import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ProyectoCreateUpdateDTO {

    @NotBlank(message = "El nombre es obligatorio")
    @Size(min = 5, max = 100, message = "El nombre debe tener entre 5 y 100 caracteres")
    private String nombre;

    @NotBlank(message = "El código es obligatorio")
    @Pattern(regexp = "PRJ-\\d{4}-\\d{3}", message = "El código debe tener el formato PRJ-YYYY-XXX")
    private String codigo;

    @Size(max = 500, message = "La descripción no puede superar los 500 caracteres")
    private String descripcion;

    @NotBlank(message = "El cliente es obligatorio")
    @Size(min = 3, max = 100, message = "El cliente debe tener entre 3 y 100 caracteres")
    private String cliente;

    @NotNull(message = "El presupuesto es obligatorio")
    @DecimalMin(value = "1000.00", message = "El presupuesto mínimo es 1000.00")
    @DecimalMax(value = "500000.00", message = "El presupuesto máximo es 500000.00")
    private BigDecimal presupuesto;

    @NotNull(message = "La fecha de inicio es obligatoria")
    private LocalDate fechaInicio;

    @NotNull(message = "La fecha de fin estimada es obligatoria")
    private LocalDate fechaFinEstimada;

    @NotNull(message = "El desarrollador líder es obligatorio")
    private Long desarrolladorLiderId;

    @NotBlank(message = "Las tecnologías son obligatorias")
    private String tecnologias;
}