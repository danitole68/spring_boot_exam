package es.iesguzman.proyectos.exception;

public class DesarrolladorNoValidoException extends RuntimeException {
    public DesarrolladorNoValidoException(String mensaje) {
        super(mensaje);
    }

    public DesarrolladorNoValidoException(Long desarrolladorId, String razon) {
        super("El desarrollador con id " + desarrolladorId + " no es válido: " + razon);
    }
}