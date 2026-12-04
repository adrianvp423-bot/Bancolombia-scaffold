package co.com.bancolombia.model.excepcion;

public class CorreoExistenteException extends RuntimeException {
    public CorreoExistenteException(String correo) {
        super("El correo electrónico ya está registrado por otro usuario");
    }
}
