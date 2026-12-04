package co.com.bancolombia.model.excepcion;

public class DocumentoExistenteException extends RuntimeException {
    public DocumentoExistenteException() {
        super("El documento de identidad ya está registrado por otro usuario");
    }
}
