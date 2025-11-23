package es.iesguzman.proyectos.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "desarrolladores")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Desarrollador {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 50)
    private String nombre;

    @Column(nullable = false, length = 50)
    private String apellido;

    @Column(nullable = false, unique = true, length = 100)
    private String email;

    @Column(nullable = false, length = 50)
    private String especialidad;

    @Column(nullable = false, length = 20)
    private String nivelExperiencia;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal salarioMensual;

    @Column(nullable = false)
    private LocalDate fechaContratacion;

    @Column(nullable = false)
    private Boolean activo = true;

    @Column(nullable = false, updatable = false)
    private LocalDateTime fechaCreacion;

    @OneToMany(mappedBy = "desarrolladorLider")
    private List<Proyecto> proyectosLiderados = new ArrayList<>();

    @OneToMany(mappedBy = "desarrolladorAsignado")
    private List<Tarea> tareasAsignadas = new ArrayList<>();
}