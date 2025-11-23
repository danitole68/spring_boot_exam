package es.iesguzman.proyectos.exception;

public class ProyectoNoDisponibleException extends RuntimeException {
    public ProyectoNoDisponibleException(String mensaje) {
        super(mensaje);
    }

    public ProyectoNoDisponibleException(Long proyectoId, String razon) {
        super("El proyecto con id " + proyectoId + " no está disponible: " + razon);
    }
}