package es.iesguzman.proyectos.exception;

public class TareaNoModificableException extends RuntimeException {
    public TareaNoModificableException(String mensaje) {
        super(mensaje);
    }

    public TareaNoModificableException(Long tareaId, String estado) {
        super("La tarea con id " + tareaId + " no puede ser modificada porque está en estado: " + estado);
    }
}