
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
public class DesarrolladorCreateUpdateDTO {

    @NotBlank(message = "El nombre es obligatorio")
    @Size(min = 3, max = 50, message = "El nombre debe tener entre 3 y 50 caracteres")
    private String nombre;

    @NotBlank(message = "El apellido es obligatorio")
    @Size(min = 3, max = 50, message = "El apellido debe tener entre 3 y 50 caracteres")
    private String apellido;

    @NotBlank(message = "El email es obligatorio")
    @Email(message = "El email debe tener un formato válido")
    private String email;

    @NotBlank(message = "La especialidad es obligatoria")
    private String especialidad;

    @NotBlank(message = "El nivel de experiencia es obligatorio")
    private String nivelExperiencia;

    @NotNull(message = "El salario mensual es obligatorio")
    @DecimalMin(value = "800.00", message = "El salario mínimo es 800.00")
    @DecimalMax(value = "15000.00", message = "El salario máximo es 15000.00")
    private BigDecimal salarioMensual;

    @NotNull(message = "La fecha de contratación es obligatoria")
    @PastOrPresent(message = "La fecha de contratación no puede ser posterior a hoy")
    private LocalDate fechaContratacion;
}
