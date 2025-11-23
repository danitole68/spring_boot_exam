package es.iesguzman.proyectos.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "tareas")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Tarea {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "proyecto_id", nullable = false)
    private Proyecto proyecto;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "desarrollador_asignado_id", nullable = false)
    private Desarrollador desarrolladorAsignado;

    @Column(nullable = false, length = 200)
    private String titulo;

    @Column(length = 1000)
    private String descripcion;

    @Column(nullable = false, length = 20)
    private String prioridad;

    @Column(nullable = false, length = 20)
    private String estado;

    @Column(nullable = false)
    private Integer horasEstimadas;

    @Column
    private Integer horasReales;

    @Column(nullable = false, updatable = false)
    private LocalDateTime fechaAsignacion;

    @Column(nullable = false)
    private LocalDate fechaLimite;

    @Column
    private LocalDateTime fechaCompletada;

    @Column(nullable = false)
    private LocalDateTime fechaActualizacion;
}