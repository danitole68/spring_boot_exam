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
public class ProyectoDTO {
    private Long id;
    private String nombre;
    private String codigo;
    private String descripcion;
    private String cliente;
    private BigDecimal presupuesto;
    private LocalDate fechaInicio;
    private LocalDate fechaFinEstimada;
    private String estado;
    private DesarrolladorDTO desarrolladorLider;
    private String tecnologias;
    private Boolean activo;
    private LocalDateTime fechaCreacion;
    private LocalDateTime fechaActualizacion;
}