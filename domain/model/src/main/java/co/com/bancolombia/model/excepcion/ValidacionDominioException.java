package co.com.bancolombia.model.excepcion;

import java.util.List;

public class ValidacionDominioException extends RuntimeException {
    public static final String CODIGO_CUERPO_REQUERIDO = "USR-001";
    public static final String CODIGO_DATOS_INVALIDOS = "USR-002";

    private final String codigo;
    private final List<String> detalles;

    public ValidacionDominioException(String codigo, String mensaje, List<String> detalles) {
        super(mensaje);
        this.codigo = codigo;
        this.detalles = detalles == null ? List.of() : List.copyOf(detalles);
    }

    public static ValidacionDominioException cuerpoRequerido() {
        return new ValidacionDominioException(CODIGO_CUERPO_REQUERIDO,
                "El cuerpo de la petición es obligatorio", List.of());
    }

    public static ValidacionDominioException datosInvalidos(List<String> detalles) {
        return new ValidacionDominioException(CODIGO_DATOS_INVALIDOS,
                "La información enviada no es válida", detalles);
    }

    public String getCodigo() {
        return codigo;
    }

    public List<String> getDetalles() {
        return detalles;
    }
}
