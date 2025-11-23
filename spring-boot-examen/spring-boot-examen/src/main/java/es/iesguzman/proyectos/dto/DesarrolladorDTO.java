package es.iesguzman.proyectos.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class DesarrolladorDTO {
    private Long id;
    private String nombre;
    private String apellido;
    private String email;
    private String especialidad;
    private String nivelExperiencia;
    private BigDecimal salarioMensual;
    private LocalDate fechaContratacion;
    private Boolean activo;
    private LocalDateTime fechaCreacion;
}